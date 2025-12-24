package com.laracihan.guvenlimesajlasma

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MesajAdapter(
    private val mesajListesi: ArrayList<MesajPaketi>,
    private val benimAdim: String
) : RecyclerView.Adapter<MesajAdapter.MesajViewHolder>() {

    class MesajViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        //Gelen Kutusu (sol)
        val gelenLayout: LinearLayout = view.findViewById(R.id.gelenLayout)
        val gonderenGelenTxt: TextView = view.findViewById(R.id.GonderenGelenTxt)
        val gelenIcerikTxt: TextView = view.findViewById(R.id.GelenIcerikTxt)

        //Giden kutusu (sağ)
        val gidenLayout: LinearLayout = view.findViewById(R.id.gidenLayout)
        val gidenIcerikTxt: TextView = view.findViewById(R.id.gidenIcerikTxt)

        //Saat tanımları
        val gelenZamanTxt: TextView = view.findViewById(R.id.gelenZamanTxt)
        val gidenZamanTxt: TextView = view.findViewById(R.id.gidenZamanTxt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MesajViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mesaj, parent, false)
        return MesajViewHolder(view)
    }

    override fun onBindViewHolder(holder: MesajViewHolder, position: Int) {
        val mesaj = mesajListesi[position]

        if(mesaj.sender == benimAdim){
            //Mesajı ben attım -> sağ tarafta
            holder.gidenLayout.visibility = View.VISIBLE
            holder.gelenLayout.visibility = View.GONE

            holder.gidenIcerikTxt.text = mesaj.content
            holder.gidenZamanTxt.text = mesaj.time
        }else{
            //Mesajı başkası attı -> sol tarafta
            holder.gelenLayout.visibility = View.VISIBLE
            holder.gidenLayout.visibility = View.GONE

            holder.gonderenGelenTxt.text = mesaj.sender
            holder.gelenIcerikTxt.text = mesaj.content
            holder.gelenZamanTxt.text = mesaj.time
        }
    }

    override fun getItemCount() = mesajListesi.size
}