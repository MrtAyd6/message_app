package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.laracihan.guvenlimesajlasma.databinding.ItemSohbetSatirBinding // Bu satır çok önemli

class SohbetAdapter(private val sohbetListesi: List<SohbetModel>) :
    RecyclerView.Adapter<SohbetAdapter.SohbetViewHolder>() {

    // ViewHolder sınıfını içe aldık ve parantezleri düzelttik
    class SohbetViewHolder(val binding: ItemSohbetSatirBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SohbetViewHolder {
        // LayoutInflater import edilmeli veya direkt çağrılmalı
        val binding = ItemSohbetSatirBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SohbetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SohbetViewHolder, position: Int) {
        val sohbet = sohbetListesi[position]
        holder.binding.kullaniciAdi.text = sohbet.isim
        holder.binding.sonMesaj.text = sohbet.sonMesaj
    }

    override fun getItemCount(): Int = sohbetListesi.size
}
