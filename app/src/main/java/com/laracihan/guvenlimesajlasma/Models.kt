package com.laracihan.guvenlimesajlasma

import java.io.Serializable

// Sunucuya kayıt olurken gönderilen paket
data class RegisterPacket(
    val username: String,
    val imageBytes: ByteArray // Resmi byte dizisi olarak gönderiyoruz
) : Serializable

//Gönderilen giriş paketi
data class GirisIstegi(
    val username: String,
    val password: String
)

//Alınan giriş cevabı
data class GirisCevabi(
    val success: Boolean,
    val message: String,
    val user: String?
)


// Mesajlaşma sırasında gönderilen paket
data class MesajPaketi(
    val sender: String,
    val receiver: String,
    val content: String, // Şifrelenmiş mesaj buraya gelecek
    val time: String
) : Serializable