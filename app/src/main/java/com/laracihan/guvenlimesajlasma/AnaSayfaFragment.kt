package com.laracihan.guvenlimesajlasma

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.laracihan.guvenlimesajlasma.databinding.FragmentAnaSayfaBinding


class AnaSayfaFragment : Fragment() {
    private var _binding : FragmentAnaSayfaBinding? = null
    private val binding get() = _binding!!



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAnaSayfaBinding.inflate(inflater,container,false)
        val view = binding.root
        return view
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null

    }

    // AnaSayfaFragment.kt içinde
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Örnek Veri Listesi Oluşturun
        val liste = ArrayList<SohbetModel>()
        liste.add(SohbetModel("Ahmet", "Selam, nasılsın?"))
        liste.add(SohbetModel("Ayşe", "Ödevi bitirdin mi?"))
        liste.add(SohbetModel("Mehmet", "Akşam geliyorum."))

        // 2. Adapter'ı oluşturun
        val adapter = SohbetAdapter(liste)

        // 3. RecyclerView Ayarlarını Yapın
        binding.sohbetlerRecyclerView.layoutManager =
            LinearLayoutManager(context)
        binding.sohbetlerRecyclerView.adapter = adapter
    }

}