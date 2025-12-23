package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MesajAdapter(private val mesajListesi: ArrayList<MesajPaketi>) :
    RecyclerView.Adapter<MesajAdapter.MesajViewHolder>() {

    class MesajViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtGonderen: TextView = view.findViewById(R.id.gonderen_text)
        val txtIcerik: TextView = view.findViewById(R.id.icerik_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MesajViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mesaj, parent, false)
        return MesajViewHolder(view)
    }

    override fun onBindViewHolder(holder: MesajViewHolder, position: Int) {
        val mesaj = mesajListesi[position]
        holder.txtGonderen.text = mesaj.sender
        holder.txtIcerik.text = mesaj.content
    }

    override fun getItemCount() = mesajListesi.size
}