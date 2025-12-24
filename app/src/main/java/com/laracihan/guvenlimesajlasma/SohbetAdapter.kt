package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.laracihan.guvenlimesajlasma.databinding.ItemSohbetSatirBinding // Bu satır çok önemli

class SohbetAdapter(
    private val sohbetListesi: List<SohbetModel>,
    private val onSohbetClick: (String) -> Unit //Tıklama olayını dışarı aktarır
) : RecyclerView.Adapter<SohbetAdapter.SohbetViewHolder>() {

    class SohbetViewHolder(val binding: ItemSohbetSatirBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SohbetViewHolder {
        // LayoutInflater import edilmeli veya direkt çağrılmalı
        val binding = ItemSohbetSatirBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SohbetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SohbetViewHolder, position: Int) {
        val sohbet = sohbetListesi[position]
        holder.binding.kullaniciAdi.text = sohbet.username
        //holder.binding.sonMesaj.text = sohbet.sonMesaj

        //Tıklanan kişinin adını yolla
        holder.itemView.setOnClickListener {
            onSohbetClick(sohbet.username)
        }
    }

    override fun getItemCount(): Int = sohbetListesi.size
}
