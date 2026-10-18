package com.laracihan.guvenlimesajlasma

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.laracihan.guvenlimesajlasma.databinding.FragmentSohbetBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class SohbetFragment : Fragment() {
    private var _binding: FragmentSohbetBinding? = null
    private val binding get() = _binding!!

    private val mesajListesi = ArrayList<MesajPaketi>()
    private lateinit var adapter: MesajAdapter

    private var benimAdim: String = "Anonim"
    private var benimId: Int = 0
    private var token: String = ""
    private var hedefKisi: String = ""
    private var hedefKisiId: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSohbetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Argümanları al
        arguments?.let {
            val args = SohbetFragmentArgs.fromBundle(it)
            hedefKisi = args.hedefKisi
            hedefKisiId = args.hedefKisiId
        }

        binding.isimText.text = hedefKisi

        // Kullanıcı bilgileri
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        benimAdim = sharedPref.getString("USERNAME", "Anonim") ?: "Anonim"
        token = sharedPref.getString("TOKEN", "") ?: ""
        benimId = sharedPref.getInt("MY_ID", 0)

        if (benimId == 0 && token.isNotEmpty()) {
            benimId = extractUserIdFromToken(token)
            if (benimId > 0) {
                sharedPref.edit().putInt("MY_ID", benimId).apply()
            }
        }

        // RecyclerView kurulumu
        adapter = MesajAdapter(mesajListesi, benimAdim)
        binding.mesajlarRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.mesajlarRecycler.adapter = adapter

        // SignalR bağlantısının açık olduğundan emin ol
        if (!SignalRManager.isConnected() && token.isNotEmpty()) {
            SignalRManager.baslat(token)
        }

        // Geçmiş mesajları API'den yükle
        gecmisMesajlariYukle()

        // Canlı SignalR dinleyicilerini ayarla
        canliSignalRBaglantisi()

        // Mesaj gönderme fonksiyonu (AES-256 Korumalı)
        val mesajiGonderVeTemizle = {
            val mesajMetni = binding.mesajText.text.toString().trim()
            if (mesajMetni.isNotEmpty()) {
                // Mesaj kutusunu anında temizle
                binding.mesajText.setText("")

                // AES-256 ile şifrele
                val sifreliMesaj = AES256Util.encrypt(mesajMetni, benimId, hedefKisiId)

                SignalRManager.mesajGonder(hedefKisiId, sifreliMesaj, onBasarili = {
                    Log.d("SohbetFragment", "AES-256 Şifreli mesaj sunucuya iletildi.")
                }, onHata = { error ->
                    Toast.makeText(context, "Mesaj iletilemedi: ${error.message}", Toast.LENGTH_SHORT).show()
                    _binding?.mesajText?.setText(mesajMetni) // Hata durumunda mesajı kutuda tut
                })
            }
        }

        // Gönder Butonu Tıklaması
        binding.gonderButton.setOnClickListener {
            mesajiGonderVeTemizle()
        }

        // Klavyeden Enter / Gönder tuşuna basıldığında da gönder
        binding.mesajText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE) {
                mesajiGonderVeTemizle()
                true
            } else {
                false
            }
        }

        // Geri butonu
        binding.geriButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun canliSignalRBaglantisi() {
        // SignalR üzerinden canlı gelen mesajları dinle (.NET Hub: ReceiveMessage(senderName, message, timestamp))
        SignalRManager.onMesajGeldi { gonderen, icerik, zamanStr ->
            activity?.runOnUiThread {
                val currentBinding = _binding ?: return@runOnUiThread
                // Sadece şu anki konuşulan kişi veya kendimiz ise ekrana bas
                if (gonderen == hedefKisi || gonderen == benimAdim) {
                    // AES-256 ile deşifre et
                    val cozulmusIcerik = AES256Util.decrypt(icerik, benimId, hedefKisiId)
                    val formatliZaman = zamaniFormatla(zamanStr)
                    mesajListesi.add(MesajPaketi(gonderen, hedefKisi, cozulmusIcerik, formatliZaman))
                    adapter.notifyItemInserted(mesajListesi.size - 1)
                    currentBinding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)
                }
            }
        }

        // Çevrimiçi durumunu dinle
        SignalRManager.onKullaniciDurumuDegisti { userId, isOnline ->
            if (userId == hedefKisiId) {
                activity?.runOnUiThread {
                    _binding?.cevrimiciText?.text = if (isOnline) "Çevrimiçi" else "Çevrimdışı"
                }
            }
        }
    }

    private fun gecmisMesajlariYukle() {
        if (hedefKisiId <= 0 || token.isEmpty()) return

        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.ozelMesajlariGetir("Bearer $token", hedefKisiId).enqueue(object : Callback<List<GecmisMesajModel>> {
            override fun onResponse(
                call: Call<List<GecmisMesajModel>>,
                response: Response<List<GecmisMesajModel>>
            ) {
                val currentBinding = _binding ?: return
                if (response.isSuccessful && response.body() != null) {
                    mesajListesi.clear()
                    val gelenMesajlar = response.body()!!
                    for (msg in gelenMesajlar) {
                        // AES-256 ile deşifre et (eski düz metinler de güvenle çözülür)
                        val cozulmusIcerik = AES256Util.decrypt(msg.message, benimId, hedefKisiId)
                        val formatliZaman = zamaniFormatla(msg.timestamp)
                        mesajListesi.add(MesajPaketi(msg.user, hedefKisi, cozulmusIcerik, formatliZaman))
                    }
                    adapter.notifyDataSetChanged()
                    if (mesajListesi.isNotEmpty()) {
                        currentBinding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)
                    }
                }
            }

            override fun onFailure(call: Call<List<GecmisMesajModel>>, t: Throwable) {
                Log.e("SohbetFragment", "Geçmiş mesajlar alınamadı: ${t.message}")
            }
        })
    }

    private fun extractUserIdFromToken(jwtToken: String): Int {
        return try {
            val parts = jwtToken.split(".")
            if (parts.size >= 2) {
                val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
                val json = org.json.JSONObject(payload)
                if (json.has("nameid")) {
                    json.getString("nameid").toIntOrNull() ?: 0
                } else {
                    var foundId = 0
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key.endsWith("nameidentifier")) {
                            foundId = json.getString(key).toIntOrNull() ?: 0
                            break
                        }
                    }
                    foundId
                }
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }

    private fun zamaniFormatla(zamanStr: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            sdfInput.timeZone = TimeZone.getTimeZone("UTC")
            val date = sdfInput.parse(zamanStr) ?: return ""

            val sdfOutput = SimpleDateFormat("HH:mm", Locale.getDefault())
            sdfOutput.format(date)
        } catch (e: Exception) {
            if (zamanStr.length >= 16 && zamanStr.contains("T")) {
                zamanStr.substring(11, 16)
            } else {
                zamanStr
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        SignalRManager.dinleyiciyiKaldir("ReceiveMessage")
        _binding = null
    }
}