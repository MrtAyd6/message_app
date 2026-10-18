package com.laracihan.guvenlimesajlasma

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.laracihan.guvenlimesajlasma.databinding.FragmentKayitOlBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class KayitOlFragment : Fragment() {
    private var _binding: FragmentKayitOlBinding? = null
    private val binding get() = _binding!!

    private var secilenBitmap: Bitmap? = null

    // Galeriden resim seçme
    private val galeriBaslatici = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                secilenBitmap = BitmapFactory.decodeStream(inputStream)
                binding.profilView.setImageBitmap(secilenBitmap)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Resim yüklenemedi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKayitOlBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.profilView.setOnClickListener {
            galeriBaslatici.launch("image/*")
        }

        binding.kayitOlButton.setOnClickListener {
            val kAdi = binding.kullaniciAdiText.text.toString().trim()
            val sifre = binding.parolaText.text.toString().trim()
            val sifreTekrar = binding.parolaTekrarText.text.toString().trim()

            if (kAdi.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty()) {
                Toast.makeText(requireContext(), "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (sifre != sifreTekrar) {
                Toast.makeText(requireContext(), "Parolalar eşleşmiyor!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            kayitIsleminiBaslat(kAdi, sifre)
        }
    }

    private fun kayitIsleminiBaslat(kAdi: String, sifre: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        val istek = KayitIstegi(kAdi, sifre)

        apiService.kayitOl(istek).enqueue(object : Callback<KayitCevabi> {
            override fun onResponse(call: Call<KayitCevabi>, response: Response<KayitCevabi>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Kayıt Başarılı, giriş yapabilirsiniz!", Toast.LENGTH_SHORT).show()
                    val navOps = NavOptions.Builder()
                        .setPopUpTo(R.id.kayitOlFragment, true)
                        .build()
                    val action = KayitOlFragmentDirections.actionKayitOlFragmentToGirisFragment()
                    findNavController().navigate(action, navOps)
                } else {
                    val hataMesaji = response.errorBody()?.string() ?: "Kayıt sırasında bir hata oluştu!"
                    Toast.makeText(requireContext(), "Hata: $hataMesaji", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<KayitCevabi>, t: Throwable) {
                Toast.makeText(requireContext(), "Bağlantı hatası: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}