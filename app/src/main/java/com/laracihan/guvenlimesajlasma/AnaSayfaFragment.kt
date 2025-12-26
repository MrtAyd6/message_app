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
import com.laracihan.guvenlimesajlasma.databinding.FragmentAnaSayfaBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class AnaSayfaFragment : Fragment() {
    private var _binding : FragmentAnaSayfaBinding? = null
    private val binding get() = _binding!!

    private val sohbetListesi = ArrayList<SohbetModel>()
    private var benimAdim: String = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAnaSayfaBinding.inflate(inflater,container,false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //kullanan kisi
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        benimAdim = sharedPref.getString("USERNAME", "ahmet") ?: "ahmet"

        //recyclerview
        val adapter = SohbetAdapter(sohbetListesi) { tiklananKisi ->
            sohbetEkraniniAc(tiklananKisi)
        }
        binding.sohbetlerRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.sohbetlerRecyclerView.adapter = adapter

        kullanicilariGetir()

        binding.ekleButton.setOnClickListener { cikisYap() }
    }

    private fun kullanicilariGetir() {
        Log.d("KONTROL", "1. Fonksiyon çalıştı. Benim Adım: '$benimAdim'")

        val retrofit = Retrofit.Builder()
            .baseUrl("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.kullanicilariGetir(benimAdim).enqueue(object : Callback<List<SohbetModel>> {
            override fun onResponse(
                call: Call<List<SohbetModel>?>,
                response: Response<List<SohbetModel>?>
            ) {
                if(response.isSuccessful){
                    val gelenListe = response.body()
                    if (gelenListe != null){
                        sohbetListesi.clear()
                        sohbetListesi.addAll(gelenListe)
                        binding.sohbetlerRecyclerView.adapter?.notifyDataSetChanged()
                    }
                }
            }

            override fun onFailure(call: Call<List<SohbetModel>?>, t: Throwable) {
                Log.e("UsersActivity", "Hata: ${t.message}")
            }
        })
    }

    private fun cikisYap(){
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.clear()  //hafızayı temizle
        editor.apply()

        val navOption = NavOptions.Builder()
            .setPopUpTo(R.id.anaSayfaFragment, true)
            .build()
        val action = AnaSayfaFragmentDirections.actionAnaSayfaFragmentToGirisFragment()
        findNavController().navigate(action,navOption)
    }

    private fun sohbetEkraniniAc(hedefKisi: String) {
        //Sohbet ekranına geçiş yap ve kime mesaj atacacağını söyle
        val action = AnaSayfaFragmentDirections.actionAnaSayfaFragmentToSohbetFragment(hedefKisi)
        findNavController().navigate(action)
    }








    override fun onDestroy() {
        super.onDestroy()
        _binding = null

    }
}