package com.laracihan.guvenlimesajlasma

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.laracihan.guvenlimesajlasma.databinding.FragmentSohbetBinding
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class SohbetFragment : Fragment() {
    private var _binding : FragmentSohbetBinding? = null
    private val binding get() = _binding!!

    // Değişkenler
    private lateinit var mSocket: Socket
    private val mesajListesi = ArrayList<MesajPaketi>()
    private lateinit var adapter: MesajAdapter

    // Kullanıcı bilgileri (SharedPreferences'tan gelecek)
    private var benimAdim: String = "Anonim"
    private var hedefKisi: String = "" // Konuşulan kişi
    private var benimParolam: String = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSohbetBinding.inflate(inflater,container,false)
        return binding.root
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        benimAdim = sharedPref.getString("USERNAME", "Anonim") ?: "Anonim"
        benimParolam = sharedPref.getString("PASSWORD", "")!!

        try {
            mSocket = IO.socket("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            mSocket.connect()

            mSocket.on(Socket.EVENT_CONNECT){
                //Bağlanır bağlanmaz odaya gir
                val odaBilgisi = JSONObject()
                odaBilgisi.put("kim", benimAdim)
                odaBilgisi.put("kimle", hedefKisi)

                mSocket.emit("odaya_katil", odaBilgisi)
                mSocket.emit("ben_geldim", benimAdim)
            }

            mSocket.on("online_listesi") { args ->
                if(args.isNotEmpty()){
                    val onlineKullanicilar = args[0] as JSONArray
                    val onlineKullaniciIsımleri = ArrayList<String>()

                    for (i in 0 until onlineKullanicilar.length()){
                        onlineKullaniciIsımleri.add(onlineKullanicilar.getString(i))
                    }

                    activity?.runOnUiThread {
                        if(onlineKullaniciIsımleri.contains(hedefKisi)){
                            binding.cevrimiciText.text = "Çevrimiçi"
                        }else{
                            binding.cevrimiciText.text = "Çevrimdışı"
                        }
                    }
                }
            }


            mSocket.on("mesaj_geldi") { args ->
                if (args.isNotEmpty() && args[0] != null) {
                    val gelenVeri = args[0] as JSONObject
                    val gonderen = gelenVeri.getString("sender")
                    val alici = if(gelenVeri.has("receiver")) gelenVeri.getString("receiver") else ""
                    val icerik = gelenVeri.getString("content")
                    val zaman = if(gelenVeri.has("time")) gelenVeri.getString("time") else ".."

                    //des çözme
                    //benim gönderdiğim mesaj çözülemeyeceği için çözmeye uğraşma
                    var gosterilecekMesaj = ""

                    if(gonderen == benimAdim){
                        //kendi mesajını veritabanından alma
                        return@on   //kendi mesajımı ekledim işlem yapma
                    }else{
                        //Karşıdan gelen mesaj benim şifremle şifrelendi
                        gosterilecekMesaj = DESUtil.desifrele(icerik, benimParolam)
                    }


                    activity?.runOnUiThread {
                        mesajListesi.add(MesajPaketi(gonderen, alici, gosterilecekMesaj, zaman))
                        adapter.notifyItemInserted(mesajListesi.size - 1)
                        binding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)
                    }
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            hedefKisi = SohbetFragmentArgs.fromBundle(it).hedefKisi
            binding.isimText.text = hedefKisi
        }

        gecmisMesajlariYukle()
        profiliYukle(hedefKisi)

        adapter = MesajAdapter(mesajListesi, benimAdim)
        binding.mesajlarRecycler.layoutManager= LinearLayoutManager(requireContext())
        binding.mesajlarRecycler.adapter = adapter

        binding.gonderButton.setOnClickListener {
            val mesajMetni = binding.mesajText.text.toString()

            if (mesajMetni.isNotEmpty()) {
                //Des şifreleme
                val sifreliMesaj = DESUtil.sifrele(mesajMetni, benimParolam)
                Log.d("DES", "Giden Şifresiz: $mesajMetni")
                Log.d("DES", "Giden Şifreli: $sifreliMesaj")

                val veriPaketi = JSONObject()
                veriPaketi.put("sender", benimAdim)
                veriPaketi.put("receiver", hedefKisi)
                veriPaketi.put("content", sifreliMesaj)

                mSocket.emit("mesaj_gonder", veriPaketi)

                //Ekrana kendi mesajını ekle
                val simdi = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                mesajListesi.add(MesajPaketi(benimAdim, hedefKisi, mesajMetni, simdi ))
                adapter.notifyItemInserted(mesajListesi.size - 1)
                binding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)

                binding.mesajText.setText("")
            }
        }

        binding.geriButton.setOnClickListener {
            val navOption = NavOptions.Builder()
                .setPopUpTo(R.id.anaSayfaFragment, true)
                .build()
            val action = SohbetFragmentDirections.actionSohbetFragmentToAnaSayfaFragment()
            findNavController().navigate(action, navOption)
        }
    }





    private fun gecmisMesajlariYukle() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.ozelMesajlariGetir(benimAdim, hedefKisi).enqueue(object : Callback<List<MesajPaketi>> {
            override fun onResponse(
                call: Call<List<MesajPaketi>?>,
                response: Response<List<MesajPaketi>?>
            ) {
                if(response.isSuccessful){
                    val gelenListe = response.body()

                    if( gelenListe != null){
                        mesajListesi.clear()    //Eski listeyi temizle

                        //Döngü ile mesajları çöz ve ekle
                        for (mesaj in gelenListe){
                            //gelen şifreli içeriği al
                            val sifreliIcerik = mesaj.content

                            //kendi parolamla çöz
                            val cozulmusIcerik = DESUtil.desifrele(sifreliIcerik, benimParolam)

                            //mesaj nesnesinin içeriğini güncelle
                            mesaj.content = cozulmusIcerik

                            //listeye ekle
                            mesajListesi.add(mesaj)
                        }

                        adapter.notifyDataSetChanged()
                        if(mesajListesi.isNotEmpty()){
                            binding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)
                        }
                    }
                }
            }

            override fun onFailure(call: Call<List<MesajPaketi>?>, t: Throwable) {
                Log.e("HATA", "Mesajlar alınamadı: ${t.message}")
            }
        })
    }

    private fun profiliYukle(alici : String){
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.aliciGetir(alici).enqueue(object : Callback<SohbetModel> {
            override fun onResponse(call: Call<SohbetModel?>, response: Response<SohbetModel?>) {
                if (response.isSuccessful){
                    val gelenVeri = response.body()

                    if(gelenVeri?.image_url != null){
                        val tamUrl = "https://catrina-klephtic-semivolcanically.ngrok-free.dev/"+gelenVeri.image_url
                        Glide.with(requireContext())
                            .load(tamUrl)
                            .circleCrop()
                            .placeholder(android.R.drawable.ic_menu_camera)
                            .error(android.R.drawable.sym_def_app_icon)
                            .into(binding.profilView)
                    }else{
                        binding.profilView.setImageResource(android.R.drawable.sym_def_app_icon)
                    }

                }else{
                    Log.e("HATA", "Profil alınamadı: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<SohbetModel?>, t: Throwable) {
                Log.e("HATA", "Profil alınamadı: ${t.message}")
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        mSocket.disconnect()
        mSocket.off("mesaj_geldi")
    }
}