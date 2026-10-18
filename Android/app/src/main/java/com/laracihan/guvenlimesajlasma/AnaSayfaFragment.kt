package com.laracihan.guvenlimesajlasma

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.laracihan.guvenlimesajlasma.databinding.FragmentAnaSayfaBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AnaSayfaFragment : Fragment() {
    private var _binding: FragmentAnaSayfaBinding? = null
    private val binding get() = _binding!!

    private val sohbetListesi = ArrayList<SohbetModel>()
    private var token: String = ""
    private var benimAdim: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnaSayfaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        token = sharedPref.getString("TOKEN", "") ?: ""
        benimAdim = sharedPref.getString("USERNAME", "Kullanıcı") ?: "Kullanıcı"

        if (token.isEmpty()) {
            cikisYap()
            return
        }

        // RecyclerView kurulumu
        val adapter = SohbetAdapter(sohbetListesi) { secilenSohbet ->
            sohbetEkraniniAc(secilenSohbet.id, secilenSohbet.username)
        }
        binding.sohbetlerRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.sohbetlerRecyclerView.adapter = adapter

        // SignalR bağlantısını kur ve canlı durum değişikliklerini dinle
        signalRBaslat()

        // Kullanıcı listesini API'den çek
        kullanicilariGetir()

        // Çıkış Butonu
        binding.ekleButton.setOnClickListener {
            cikisYap()
        }
    }

    private fun signalRBaslat() {
        SignalRManager.baslat(token, onConnected = {
            Log.d("AnaSayfa", "SignalR aktif")
        }, onError = { err ->
            Log.e("AnaSayfa", "SignalR hatası: ${err.message}")
        })

        // Çevrimiçi / Çevrimdışı durum değişikliğini dinle (.NET Hub: UserStatusChanged(userId, isOnline))
        SignalRManager.onKullaniciDurumuDegisti { userId, isOnline ->
            activity?.runOnUiThread {
                val currentBinding = _binding ?: return@runOnUiThread
                var degisti = false
                for (kullanici in sohbetListesi) {
                    if (kullanici.id == userId) {
                        kullanici.isOnline = isOnline
                        degisti = true
                        break
                    }
                }
                if (degisti) {
                    currentBinding.sohbetlerRecyclerView.adapter?.notifyDataSetChanged()
                }
            }
        }
    }

    private fun kullanicilariGetir() {
        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.kullanicilariGetir("Bearer $token").enqueue(object : Callback<List<SohbetModel>> {
            override fun onResponse(
                call: Call<List<SohbetModel>>,
                response: Response<List<SohbetModel>>
            ) {
                val currentBinding = _binding ?: return
                if (response.isSuccessful && response.body() != null) {
                    sohbetListesi.clear()
                    sohbetListesi.addAll(response.body()!!)
                    currentBinding.sohbetlerRecyclerView.adapter?.notifyDataSetChanged()
                } else if (response.code() == 401) {
                    Toast.makeText(context, "Oturum süresi doldu, tekrar giriş yapın.", Toast.LENGTH_SHORT).show()
                    cikisYap()
                }
            }

            override fun onFailure(call: Call<List<SohbetModel>>, t: Throwable) {
                Log.e("AnaSayfa", "Kullanıcılar alınamadı: ${t.message}")
            }
        })
    }

    private fun sohbetEkraniniAc(hedefKisiId: Int, hedefKisiAdi: String) {
        val action = AnaSayfaFragmentDirections.actionAnaSayfaFragmentToSohbetFragment(
            hedefKisi = hedefKisiAdi,
            hedefKisiId = hedefKisiId
        )
        findNavController().navigate(action)
    }

    private fun cikisYap() {
        SignalRManager.baglantiyiKes()

        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()

        val navOption = NavOptions.Builder()
            .setPopUpTo(R.id.anaSayfaFragment, true)
            .build()
        val action = AnaSayfaFragmentDirections.actionAnaSayfaFragmentToGirisFragment()
        findNavController().navigate(action, navOption)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        SignalRManager.dinleyiciyiKaldir("UserStatusChanged")
        _binding = null
    }
}