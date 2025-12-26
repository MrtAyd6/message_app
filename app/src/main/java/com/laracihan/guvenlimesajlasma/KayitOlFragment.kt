package com.laracihan.guvenlimesajlasma

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.laracihan.guvenlimesajlasma.databinding.FragmentKayitOlBinding
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.File
import java.io.FileOutputStream


class KayitOlFragment : Fragment() {
    private var _binding: FragmentKayitOlBinding? = null
    private val binding get() = _binding!!

    private var secilenBitmap: Bitmap? = null   //Galeriden gelen resim

    //Galeriden resim seçme sözleşmesi
    private val galeriBaslatici = registerForActivityResult(ActivityResultContracts.GetContent()){ uri: Uri? ->
        if(uri != null){
            try {
                //URI -> Bitmap
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                secilenBitmap = BitmapFactory.decodeStream(inputStream)
                binding.profilView.setImageBitmap(secilenBitmap)    //Ekranda göster
            }catch (e: Exception){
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

        //resim sec butonu
        binding.profilView.setOnClickListener {
            galeriBaslatici.launch("image/*")   //sadece resimleri göster
        }

        //kayıt ol butonu
        binding.kayitOlButton.setOnClickListener {
            val kAdi = binding.kullaniciAdiText.text.toString().trim()
            val sifre = binding.parolaText.text.toString().trim()
            val sifreTekrar = binding.parolaTekrarText.text.toString().trim()

            if(kAdi.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty()){
                Toast.makeText(requireContext(), "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }else if (sifre != sifreTekrar){
                Toast.makeText(requireContext(), "Parolalar eşleşmiyor...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (secilenBitmap == null){
                Toast.makeText(requireContext(), "Lütfen profil resmi seçin...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //Şifreyi resme gizle
            val gizliBitmap = LsbSteganography.sifreyiGizle(secilenBitmap!!, sifre)

            if(gizliBitmap != null){
                kayitIsleminiBaslat(kAdi, gizliBitmap)
            }else{
                Toast.makeText(requireContext(),"Resim gizlemek içim çok küçük veya uygunsuz...", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun kayitIsleminiBaslat(kAdi: String, stegoBitmap: Bitmap){
        //gizli bitmapi geçici png olarak kaydet
        val dosya = bitmapiDosyayaCevir(stegoBitmap)

        if(dosya == null){
            Toast.makeText(requireContext(), "Dosya oluşturulamadı", Toast.LENGTH_SHORT).show()
            return
        }

        //Retrofit hazırlık
        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(ScalarsConverterFactory.create())  //cevap string olduğu için scalars
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        //verileri paketle
        val requestFile = dosya.asRequestBody("image/png".toMediaTypeOrNull())
        val bodyResim = MultipartBody.Part.createFormData("image", "profil.png", requestFile)
        val bodyKadi = kAdi.toRequestBody("text/plain".toMediaTypeOrNull())

        //Gönder
        apiService.kayitOl(bodyKadi, bodyResim).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody?>, response: Response<ResponseBody?>) {
                if(response.isSuccessful){
                    Toast.makeText(requireContext(), "Kayıt Başarılı, giriş yapabilirsiniz..", Toast.LENGTH_SHORT).show()
                    //Giriş ekranına dön
                    val navOps = NavOptions.Builder()
                        .setPopUpTo(R.id.kayitOlFragment, true)
                        .build()
                    val action = KayitOlFragmentDirections.actionKayitOlFragmentToGirisFragment()
                    findNavController().navigate(action,navOps)
                }else{
                    Toast.makeText(requireContext(),"HATA: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                Toast.makeText(requireContext(), "Bağlantı hatası: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    //bitmapi telefonun önbelleğine kaydeder(cache)
    private fun bitmapiDosyayaCevir(bitmap: Bitmap): File? {
        return try{
            //Cache klasörüne oluştur
            val dosya = File(requireContext().cacheDir, "temp_stego.png")
            dosya.createNewFile()

            //bitmap -> png
            val bos = java.io.ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos) //PNG 100 kalite (kayıpsız sıkıştırma)
            val bitmapdata = bos.toByteArray()

            val fos = FileOutputStream(dosya)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            dosya
        } catch (e: Exception){
            e.printStackTrace()
            null
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}