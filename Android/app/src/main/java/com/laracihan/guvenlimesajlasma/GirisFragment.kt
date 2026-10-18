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
import com.laracihan.guvenlimesajlasma.databinding.FragmentGirisBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GirisFragment : Fragment() {
    private var _binding: FragmentGirisBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGirisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        val kayitliToken = sharedPref.getString("TOKEN", null)

        // Eğer kayıtlı token varsa doğrudan ana sayfaya yönlendir
        if (kayitliToken != null) {
            val navOption = NavOptions.Builder()
                .setPopUpTo(R.id.girisFragment, true)
                .build()
            val action = GirisFragmentDirections.actionGirisFragmentToAnaSayfaFragment()
            findNavController().navigate(action, navOption)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.kayitOlButton.setOnClickListener {
            val action = GirisFragmentDirections.actionGirisFragmentToKayitOlFragment()
            findNavController().navigate(action)
        }

        binding.girisButton.setOnClickListener {
            val kAdi = binding.kullaniciAdiText.text.toString().trim()
            val sifre = binding.parolaText.text.toString().trim()

            if (kAdi.isNotEmpty() && sifre.isNotEmpty()) {
                girisIslemiYap(kAdi, sifre)
            } else {
                Toast.makeText(requireContext(), "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun girisIslemiYap(kAdi: String, sifre: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        val istek = GirisIstegi(kAdi, sifre)

        apiService.girisYap(istek).enqueue(object : Callback<GirisCevabi> {
            override fun onResponse(call: Call<GirisCevabi>, response: Response<GirisCevabi>) {
                if (response.isSuccessful && response.body() != null) {
                    val cevap = response.body()!!
                    val token = cevap.token

                    val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("TOKEN", token)
                    editor.putString("USERNAME", kAdi)
                    editor.apply()

                    // Profil bilgilerini (/api/auth/me) çekip kendi ID'mizi öğrenelim
                    kendiProfiliniGetir(apiService, token)

                } else {
                    val hataMesaji = response.errorBody()?.string() ?: "Kullanıcı adı veya şifre hatalı!"
                    Toast.makeText(requireContext(), "Giriş Başarısız: $hataMesaji", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<GirisCevabi>, t: Throwable) {
                Toast.makeText(requireContext(), "Sunucuya bağlanılamadı: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun kendiProfiliniGetir(apiService: ApiService, token: String) {
        apiService.profilGetir("Bearer $token").enqueue(object : Callback<ProfilCevabi> {
            override fun onResponse(call: Call<ProfilCevabi>, response: Response<ProfilCevabi>) {
                if (response.isSuccessful && response.body() != null) {
                    val profil = response.body()!!
                    val myId = profil.id.toIntOrNull() ?: 0

                    val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
                    sharedPref.edit().putInt("MY_ID", myId).apply()
                }

                // Ana Sayfaya geç
                Toast.makeText(requireContext(), "Giriş Başarılı!", Toast.LENGTH_SHORT).show()
                val navOption = NavOptions.Builder()
                    .setPopUpTo(R.id.girisFragment, true)
                    .build()
                val action = GirisFragmentDirections.actionGirisFragmentToAnaSayfaFragment()
                findNavController().navigate(action, navOption)
            }

            override fun onFailure(call: Call<ProfilCevabi>, t: Throwable) {
                // Hata olsa bile ana sayfaya geç
                val navOption = NavOptions.Builder()
                    .setPopUpTo(R.id.girisFragment, true)
                    .build()
                val action = GirisFragmentDirections.actionGirisFragmentToAnaSayfaFragment()
                findNavController().navigate(action, navOption)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}