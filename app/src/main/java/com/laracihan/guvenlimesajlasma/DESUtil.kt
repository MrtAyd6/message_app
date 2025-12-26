package com.laracihan.guvenlimesajlasma

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.DESKeySpec

object DESUtil {

    //DES anahtarı 8 karakter(byte) olmalı
    private fun anahtariAyarla(parola: String) : String
    {
        var yeniParola = parola
        if(parola.length < 8){
            //8 karaktere tamamla
            while (yeniParola.length < 8){
                yeniParola += " "
            }
        }else if(parola.length > 8){
            //ilk 8 karakteri al
            yeniParola = parola.substring(0,8)
        }
        return yeniParola
    }

    //Şifreleme
    fun sifrele( mesaj: String, parola: String) : String {
        try {
            val keySpec = DESKeySpec(anahtariAyarla(parola).toByteArray(Charsets.UTF_8))
            val keyFactory = SecretKeyFactory.getInstance("DES")
            val key = keyFactory.generateSecret((keySpec))

            val cipher = Cipher.getInstance("DES") //des algoritması
            cipher.init(Cipher.ENCRYPT_MODE, key)

            val encryptedBytes = cipher.doFinal(mesaj.toByteArray(Charsets.UTF_8))
            //Byte dizisini string olarak taşımak için base64
            return Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        }catch (e: Exception){
            e.printStackTrace()
            return mesaj // hata olursa şifresiz döndür
        }
    }

    //Şifre çözme
    fun desifrele(sifreliMesaj: String, parola: String): String {
        try {
            val keySpec = DESKeySpec(anahtariAyarla(parola).toByteArray(Charsets.UTF_8))
            val keyFactory = SecretKeyFactory.getInstance("DES")
            val key = keyFactory.generateSecret(keySpec)

            val cipher = Cipher.getInstance("DES")
            cipher.init(Cipher.DECRYPT_MODE, key)

            val decodedBytes = Base64.decode(sifreliMesaj, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(decodedBytes)

            return String(decryptedBytes, Charsets.UTF_8)
        }catch (e: Exception){
            e.printStackTrace()
            return "Şifre Çözülemedi.."
        }
    }

}