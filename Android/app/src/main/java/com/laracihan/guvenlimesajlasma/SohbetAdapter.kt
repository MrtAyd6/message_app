package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.laracihan.guvenlimesajlasma.databinding.ItemSohbetSatirBinding

class SohbetAdapter(
    private val sohbetListesi: List<SohbetModel>,
    private val onSohbetClick: (SohbetModel) -> Unit
) : RecyclerView.Adapter<SohbetAdapter.SohbetViewHolder>() {

    class SohbetViewHolder(val binding: ItemSohbetSatirBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SohbetViewHolder {
        val binding = ItemSohbetSatirBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SohbetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SohbetViewHolder, position: Int) {
        val sohbet = sohbetListesi[position]
        holder.binding.kullaniciAdi.text = sohbet.username

        if (!sohbet.image_url.isNullOrEmpty()) {
            val tamUrl = if (sohbet.image_url.startsWith("http")) sohbet.image_url else Constants.BASE_URL + "/" + sohbet.image_url
            Glide.with(holder.itemView.context)
                .load(tamUrl)
                .circleCrop()
                .placeholder(android.R.drawable.ic_menu_camera)
                .error(android.R.drawable.sym_def_app_icon)
                .into(holder.binding.profilResmi)
        } else {
            holder.binding.profilResmi.setImageResource(android.R.drawable.sym_def_app_icon)
        }

        holder.itemView.setOnClickListener {
            onSohbetClick(sohbet)
        }

        if (sohbet.isOnline) {
            holder.binding.onlineDurumView.visibility = View.VISIBLE
        } else {
            holder.binding.onlineDurumView.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = sohbetListesi.size
}
