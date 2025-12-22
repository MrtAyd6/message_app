package com.laracihan.guvenlimesajlasma

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object CryptoUtil {

    // DES anahtarı oluşturma: Parolayı 8 byte'a tamamlar veya kırpar
    private fun getKey(password: String): SecretKeySpec {
        // Eğer parola 8 karakterden kısaysa sonuna '0' ekle, uzunsa kes
        val padded = password.padEnd(8, '0').substring(0, 8)
        return SecretKeySpec(padded.toByteArray(Charsets.UTF_8), "DES")
    }

    // Şifreleme
    fun encrypt(plainText: String, password: String): String {
        try {
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, getKey(password))
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            // Byte dizisini okunabilir String'e (Base64) çevir
            return Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    // Şifre Çözme
    fun decrypt(encryptedText: String, password: String): String {
        try {
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, getKey(password))
            // Base64 String'i tekrar byte dizisine çevir
            val decodedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
            val originalBytes = cipher.doFinal(decodedBytes)
            return String(originalBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            return "Şifre Çözülemedi"
        }
    }
}