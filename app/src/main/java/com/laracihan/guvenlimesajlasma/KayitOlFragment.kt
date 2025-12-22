package com.laracihan.guvenlimesajlasma

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.laracihan.guvenlimesajlasma.databinding.FragmentKayitOlBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileOutputStream

class KayitOlFragment : Fragment() {
    private var _binding: FragmentKayitOlBinding? = null
    private val binding get() = _binding!!
/*
    // Kullanıcının seçtiği orijinal resim
    private var selectedBitmap: Bitmap? = null

    // Galeriden resim seçme işlemi için başlatıcı
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                // Uri'yi Bitmap'e çevir ve ekranda göster
                selectedBitmap = uriToBitmap(uri)
                binding.profilView.setImageBitmap(selectedBitmap)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Resim yüklenemedi: ${e.message}", Toast.LENGTH_SHORT).show()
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

        // 1. Profil resmine tıklayınca galeriyi aç
        binding.profilView.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // 2. Kayıt Ol butonuna basınca işlemleri başlat
        binding.kayitOlButton.setOnClickListener {
            val email = binding.emailText.text.toString().trim()
            val parola = binding.parolaText.text.toString()
            val parolaTekrar = binding.parolaTekrarText.text.toString()

            // --- KONTROLLER ---
            if (selectedBitmap == null) {
                Toast.makeText(requireContext(), "Lütfen profil fotoğrafı seçiniz!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (parola.isEmpty() || parola != parolaTekrar) {
                Toast.makeText(requireContext(), "Parolalar boş olamaz ve eşleşmelidir!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- ŞİFRE GİZLEME İŞLEMİ ---
            try {
                // StegoUtil kullanarak şifreyi resme gömüyoruz
                val stegoBitmap = StegoUtil.hidePassword(selectedBitmap!!, parola)

                // Gizlenmiş resmi dosyaya kaydediyoruz
                val savedFile = saveBitmapToFile(stegoBitmap)

                if (savedFile != null) {
                    // BAŞARILI!
                    Toast.makeText(requireContext(), "Kayıt Başarılı! Şifre resme gizlendi.", Toast.LENGTH_LONG).show()

                    // TODO: Buradan sonra 'savedFile' dosyasını sunucuya (Firebase vb.) gönderme kodunu yazabilirsin.

                } else {
                    Toast.makeText(requireContext(), "Dosya oluşturulamadı.", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Hata oluştu: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Yardımcı Fonksiyon: Uri -> Bitmap Dönüşümü
    private fun uriToBitmap(uri: Uri): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                // Steganografi için resmin pikselleriyle oynayacağız, o yüzden "Mutable" (değiştirilebilir) olmalı
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            val bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
            // Eski cihazlar için mutable kopya
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        }
    }

    // Yardımcı Fonksiyon: Bitmap -> Dosya (PNG) Kaydı
    private fun saveBitmapToFile(bitmap: Bitmap): File? {
        return try {
            // Cache klasöründe geçici dosya oluştur
            val file = File(requireContext().cacheDir, "gizli_profil.png")
            val stream = FileOutputStream(file)

            // Mutlaka PNG formatı kullanılmalı (Kayıpsız sıkıştırma)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)

            stream.flush()
            stream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

 */
 */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKayitOlBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Retrofit kurulumu
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        Log.d("DENEME", "İstek gönderiliyor...")

        apiService.kayitOl("mehmet", "sifre123").enqueue(object : Callback<KayitCevap> {
            override fun onResponse(call: Call<KayitCevap>, response: Response<KayitCevap>) {
                if(response.isSuccessful){
                    val gelenCevap = response.body()
                    Log.d("BAŞARILI", "Sunucudan gelen: ${gelenCevap?.durum} - ${gelenCevap?.mesaj}")
                } else {
                    Log.e("HATA", "Sunucu hatası: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<KayitCevap>, t: Throwable) {
                Log.e("ÇÖKME", "Bağlantı hatası: ${t.message}")
            }
        })
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}