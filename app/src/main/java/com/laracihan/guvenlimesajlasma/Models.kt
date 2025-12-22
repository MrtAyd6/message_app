package com.laracihan.guvenlimesajlasma

import java.io.Serializable

// Sunucuya kayıt olurken gönderilen paket
data class RegisterPacket(
    val username: String,
    val imageBytes: ByteArray // Resmi byte dizisi olarak gönderiyoruz
) : Serializable

// Mesajlaşma sırasında gönderilen paket
data class MessagePacket(
    val sender: String,
    val receiver: String,
    val content: String // Şifrelenmiş mesaj buraya gelecek
) : Serializable