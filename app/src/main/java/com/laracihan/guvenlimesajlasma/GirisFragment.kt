package com.laracihan.guvenlimesajlasma

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.laracihan.guvenlimesajlasma.databinding.FragmentGirisBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.content.Context
import android.widget.Toast
import androidx.navigation.NavOptions
import com.laracihan.guvenlimesajlasma.SocketManager


class GirisFragment : Fragment() {
    private var _binding : FragmentGirisBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentGirisBinding.inflate(inflater,container,false)
        val view = binding.root
        return view

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Retrofit kurulumu
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

/*
        //Test için: giriş yapmayı dene
        apiService.girisYap("ahmet","123456").enqueue(object : Callback<GirisCevap> {
            override fun onResponse(call: Call<GirisCevap?>, response: Response<GirisCevap?>) {
                val cevap = response.body()

                if(cevap?.durum == "BAŞARILI") {
                    Log.e("GİRİŞ", "Hoşgeldin ${cevap.kullanici_adi} (ID: ${cevap.kullanici_id}")

                    //telefona kaydet
                    val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
                    with(sharedPref.edit()){
                        putInt("USER_ID", cevap.kullanici_id!!) //ID'yi kaydet
                        putString("USERNAME", cevap.kullanici_adi) // İsmi kaydet
                        apply() //Değişiklikleri uygula
                    }
                    // 2. SOCKET BAĞLANTISINI BURADA BAŞLATIYORUZ
                    // Kullanıcı ID'sini socket sunucusuna tanıtmak için gönderiyoruz
                    SocketManager.socketiBaslat(cevap.kullanici_id!!)
                    SocketManager.baglan()
                    Log.d("SOCKET", "Socket bağlantısı tetiklendi.")
                    // 3. Mesajlar ekranına yönlendir...

                    SocketManager.mesajGonder("selam canım", 1)



                    Log.d("HAFIZA", "Kullanıcı bilgileri telefona kaydedildi")
                } else{
                    Log.e("GİRİŞ", "HATA: ${cevap?.mesaj}")
                }
            }

            override fun onFailure(call: Call<GirisCevap?>, t: Throwable) {
                Log.e("HATA", "Bağlantı yok")
            }
        })
        */
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.kayitOlButton.setOnClickListener {
            val action = GirisFragmentDirections.actionGirisFragmentToKayitOlFragment()
            findNavController().navigate(action)
        }

        binding.girisButton.setOnClickListener {
            val kAdi = binding.emailText.text.toString().trim()
            val sifre = binding.parolaText.text.toString().trim()

            if (kAdi.isNotEmpty() && sifre.isNotEmpty()){
                girisIslemiYap(kAdi, sifre)
            }else{
                Toast.makeText(requireContext(),"Alanları doldurun!", Toast.LENGTH_SHORT).show()
            }
        }

    }




    private fun girisIslemiYap(kAdi: String, sifre: String){
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        val istek = GirisIstegi(kAdi, sifre)

        apiService.girisYap(istek).enqueue(object : Callback<GirisCevabi> {
            override fun onResponse(call: Call<GirisCevabi?>, response: Response<GirisCevabi?>) {
                if(response.isSuccessful){
                    val cevap = response.body()

                    if (cevap != null && cevap.success) {
                        //Hafızaya kaydet
                        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
                        val editor = sharedPref.edit()
                        editor.putString("USERNAME", kAdi)  //ismi kaydet
                        editor.apply()

                        Toast.makeText(requireContext(), "Giriş Başarılı!", Toast.LENGTH_SHORT).show()

                        //Kişi listesi ekranına geç
                        val navOption = NavOptions.Builder()
                            .setPopUpTo(R.id.girisFragment, true)
                            .build()
                        val action = GirisFragmentDirections.actionGirisFragmentToAnaSayfaFragment()
                        findNavController().navigate(action, navOption)
                    }else{
                        Toast.makeText(requireContext(), "Hata: ${cevap?.message}", Toast.LENGTH_LONG).show()
                    }
                }else{
                    Toast.makeText(requireContext(), "Sunucu Hatası: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(
                call: Call<GirisCevabi?>,
                t: Throwable
            ) {
                Toast.makeText(requireContext(), "Bağlantı yok: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}