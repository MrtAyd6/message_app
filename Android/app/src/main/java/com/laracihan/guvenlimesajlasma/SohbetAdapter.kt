package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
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

        //resim yükleme
        if(sohbet.image_url != null ){
            //backendden gelen yolun başına site urlsini ekle
            val tamUrl = "https://catrina-klephtic-semivolcanically.ngrok-free.dev/"+sohbet.image_url

            Glide.with(holder.itemView.context)
                .load(tamUrl)
                .circleCrop()   //resmi yuvarlak yapar
                .placeholder(android.R.drawable.ic_menu_camera) //yuklenirken ne görünsün
                .error(android.R.drawable.sym_def_app_icon) //hata olursa ne görünsün
                .into(holder.binding.profilResmi)
        }else{
            //Resim yoksa varsayılan android ikonu
            holder.binding.profilResmi.setImageResource(android.R.drawable.sym_def_app_icon)
        }

        //Tıklanan kişinin adını yolla
        holder.itemView.setOnClickListener {
            onSohbetClick(sohbet.username)
        }

        //Online kontrolü
        if(sohbet.isOnline){
            holder.binding.onlineDurumView.visibility = View.VISIBLE
        }else{
            holder.binding.onlineDurumView.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = sohbetListesi.size
}
