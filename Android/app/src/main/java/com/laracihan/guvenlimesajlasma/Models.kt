package com.laracihan.guvenlimesajlasma

import com.google.gson.annotations.SerializedName
import java.io.Serializable

// Kayıt İsteği ve Cevabı
data class KayitIstegi(
    val username: String,
    val password: String
)

data class KayitCevabi(
    val message: String
)

// Giriş İsteği ve Cevabı (.NET AuthController uyumlu)
data class GirisIstegi(
    val username: String,
    val password: String
)

data class GirisCevabi(
    val token: String,
    val message: String
)

// Profil Bilgisi (/api/auth/me)
data class ProfilCevabi(
    val id: String,
    val user: String,
    val message: String
)

// Kullanıcı Listesi Modeli (.NET UsersController uyumlu)
data class SohbetModel(
    val id: Int = 0,
    val username: String,
    val image_url: String? = null,
    var isOnline: Boolean = false
) : Serializable

// Geçmiş Mesajlar Modeli (.NET MessagesController uyumlu)
data class GecmisMesajModel(
    val user: String,
    val message: String,
    val timestamp: String
)

// UI Mesaj Listesi İçin Paket
data class MesajPaketi(
    val sender: String,
    val receiver: String,
    var content: String,
    val time: String
) : Serializable

// Güvenlik Kalkanı Modeli (.NET /api/system/security uyumlu)
data class GuvenlikDurumuCevabi(
    val encryptionEnabled: Boolean = true,
    val mode: String? = null,
    val algorithm: String? = null,
    val message: String? = null
)