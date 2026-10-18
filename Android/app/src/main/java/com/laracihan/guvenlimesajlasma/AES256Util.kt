package com.laracihan.guvenlimesajlasma

import android.util.Base64
import android.util.Log
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.max
import kotlin.math.min

object AES256Util {
    private const val TAG = "AES256Util"
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"

    // İki kullanıcı ID'sinden deterministik 256-bit oturum anahtarı türet
    fun getConversationKey(userId1: Int, userId2: Int): ByteArray {
        val minId = min(userId1, userId2)
        val maxId = max(userId1, userId2)
        val seed = "NovaChat_AES256_Salt_${minId}_${maxId}"
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(seed.toByteArray(Charsets.UTF_8))
    }

    // AES-256-CBC Şifreleme (Rastgele 16 Byte IV + Şifreli Metin -> Base64)
    fun encrypt(plainText: String, userId1: Int, userId2: Int): String {
        return try {
            if (userId1 <= 0 || userId2 <= 0) return plainText

            val keyBytes = getConversationKey(userId1, userId2)
            val iv = ByteArray(16)
            SecureRandom().nextBytes(iv)

            val cipher = Cipher.getInstance(ALGORITHM)
            val keySpec = SecretKeySpec(keyBytes, "AES")
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)

            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e(TAG, "AES-256 Şifreleme Hatası: ${e.message}", e)
            plainText
        }
    }

    // AES-256-CBC Deşifreleme (Base64 -> IV + Şifreli Metin -> Düz Metin)
    fun decrypt(cipherBase64: String, userId1: Int, userId2: Int): String {
        return try {
            if (cipherBase64.isEmpty() || userId1 <= 0 || userId2 <= 0) return cipherBase64

            val combined = Base64.decode(cipherBase64, Base64.NO_WRAP)
            if (combined.size <= 16) return cipherBase64 // Eski düz metin veya geçersiz veri

            val iv = ByteArray(16)
            val cipherBytes = ByteArray(combined.size - 16)
            System.arraycopy(combined, 0, iv, 0, 16)
            System.arraycopy(combined, 16, cipherBytes, 0, cipherBytes.size)

            val keyBytes = getConversationKey(userId1, userId2)
            val cipher = Cipher.getInstance(ALGORITHM)
            val keySpec = SecretKeySpec(keyBytes, "AES")
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)

            val decryptedBytes = cipher.doFinal(cipherBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            // Çözülemezse (örneğin eski düz metin mesajlar) olduğu gibi göster
            cipherBase64
        }
    }
}
