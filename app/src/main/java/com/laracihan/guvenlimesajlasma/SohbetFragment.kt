package com.laracihan.guvenlimesajlasma

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.laracihan.guvenlimesajlasma.databinding.FragmentSohbetBinding
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject


class SohbetFragment : Fragment() {
    private var _binding : FragmentSohbetBinding? = null
    private val binding get() = _binding!!

    // Değişkenler
    private lateinit var mSocket: Socket
    private val mesajListesi = ArrayList<MesajPaketi>()
    private lateinit var adapter: MesajAdapter

    // Kullanıcı bilgileri (SharedPreferences'tan gelecek)
    private var benimAdim: String = "Anonim"



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSohbetBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MesajAdapter(mesajListesi)
        binding.mesajlarRecycler.layoutManager= LinearLayoutManager(requireContext())
        binding.mesajlarRecycler.adapter = adapter

        binding.gonderButton.setOnClickListener {
            val mesajMetni = binding.mesajText.text.toString()

            if (mesajMetni.isNotEmpty()) {

                val veriPaketi = JSONObject()
                veriPaketi.put("sender", benimAdim)
                veriPaketi.put("content", mesajMetni)
                mSocket.emit("mesaj_gonder", veriPaketi)
                binding.mesajText.setText("")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("ChatUygulamasi", Context.MODE_PRIVATE)
        benimAdim = sharedPref.getString("USERNAME", "Anonim") ?: "Anonim"

        try {
            mSocket = IO.socket("https://catrina-klephtic-semivolcanically.ngrok-free.dev/")
            mSocket.connect()

            mSocket.on("mesaj_geldi") { args ->
                if (args.isNotEmpty() && args[0] != null) {
                    val gelenVeri = args[0] as JSONObject
                    val gonderen = gelenVeri.getString("sender")
                    val icerik = gelenVeri.getString("content")

                    activity?.runOnUiThread {
                        mesajListesi.add(MesajPaketi(gonderen, icerik))
                        adapter.notifyItemInserted(mesajListesi.size - 1)
                        binding.mesajlarRecycler.scrollToPosition(mesajListesi.size - 1)
                    }
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        mSocket.disconnect()
        mSocket.off("mesaj_geldi")
    }

}