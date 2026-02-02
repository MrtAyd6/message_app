package com.laracihan.guvenlimesajlasma

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException

object SocketManager {
    private var mSocket: Socket? = null

    // Socket'i başlatan fonksiyon
    fun socketiBaslat(kullaniciId: Int) {
        try {
            // Sunucu adresin (Retrofit'teki adresin aynısı)
            val options = IO.Options()
            // Eğer sunucun query ile user_id istiyorsa buraya ekleyebilirsin
            options.query = "kullanici_id=$kullaniciId"

            mSocket = IO.socket("https://catrina-klephtic-semivolcanically.ngrok-free.dev/", options)
        } catch (e: URISyntaxException) {
            Log.e("SOCKET", "Adres hatası: ${e.message}")
        }
    }

    // Bağlantıyı kur
    fun baglan() {
        mSocket?.connect()
        mSocket?.on(Socket.EVENT_CONNECT) {
            Log.d("SOCKET", "Bağlantı Başarılı! Socket ID: ${mSocket?.id()}")
        }
        mSocket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
            Log.e("SOCKET", "Bağlantı Hatası: ${args[0]}")
        }
    }

    // Bağlantıyı kopar
    fun kopar() {
        mSocket?.disconnect()
        mSocket?.off()
    }

    // Mesaj gönderme örneği
    fun mesajGonder(mesaj: String, aliciId: Int) {
        // Sunucunun beklediği event adı (örn: "yeni_mesaj")
        mSocket?.emit("mesaj_gonder", mesaj, aliciId)
    }

    // Socket nesnesini dışarıdan almak istersen
    fun getSocket(): Socket? {
        return mSocket
    }
}