package com.laracihan.guvenlimesajlasma

import android.graphics.Bitmap
import android.graphics.Color

object StegoUtil {
    // Mesajın bittiğini anlamak için sonuna eklediğimiz işaret
    private const val END_MARKER = "###"

    /**
     * Verilen paroları resmin içine (Mavi kanalının son bitine) gizler.
     */
    fun hidePassword(bitmap: Bitmap, password: String): Bitmap {
        // Orijinal bitmap değiştirilemez olabilir, o yüzden kopyasını (mutable) alıyoruz
        val operationBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)

        val secretData = password + END_MARKER
        val dataBytes = secretData.toByteArray(Charsets.UTF_8)

        var dataIndex = 0
        var bitIndex = 0

        val width = operationBitmap.width
        val height = operationBitmap.height

        // Pikselleri tek tek geziyoruz
        outer@ for (y in 0 until height) {
            for (x in 0 until width) {
                // Tüm veri bittiyse döngüden çık
                if (dataIndex >= dataBytes.size) break@outer

                val pixel = operationBitmap.getPixel(x, y)

                // Gizlenecek verinin sıradaki bitini al (0 veya 1)
                // (byte >> (7 - bitIndex)) & 1 işlemi, byte'ın ilgili bitini alır.
                val currentBit = (dataBytes[dataIndex].toInt() shr (7 - bitIndex)) and 1

                // Renk kanallarını ayır
                val alpha = Color.alpha(pixel)
                val red = Color.red(pixel)
                val green = Color.green(pixel)
                var blue = Color.blue(pixel)

                // Mavinin son bitini sıfırla (xxxxxxx0) ve yeni biti ekle
                blue = (blue and 0xFE) or currentBit

                // Yeni rengi oluştur ve piksele yaz
                val newPixel = Color.argb(alpha, red, green, blue)
                operationBitmap.setPixel(x, y, newPixel)

                // Bir sonraki bite geç
                bitIndex++
                if (bitIndex == 8) { // Bir byte (8 bit) bitti, sonraki karaktere geç
                    bitIndex = 0
                    dataIndex++
                }
            }
        }
        return operationBitmap
    }

    /**
     * Resmin içindeki gizli parolayı okur.
     */
    fun revealPassword(bitmap: Bitmap): String {
        val sb = StringBuilder()
        var currentByte = 0
        var bitIndex = 0

        val width = bitmap.width
        val height = bitmap.height

        outer@ for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                val blue = Color.blue(pixel)

                // Mavinin son bitini (LSB) al
                val lsb = blue and 1

                // Byte'ı bit bit inşa et
                currentByte = (currentByte shl 1) or lsb
                bitIndex++

                if (bitIndex == 8) {
                    // 8 bit toplandı, karaktere çevir
                    val c = currentByte.toChar()
                    sb.append(c)

                    // Bitiş işaretini (###) gördüysek dur
                    if (sb.toString().endsWith(END_MARKER)) {
                        return sb.substring(0, sb.length - END_MARKER.length)
                    }

                    currentByte = 0
                    bitIndex = 0
                }
            }
        }
        return "" // Bir şey bulunamazsa boş dön
    }
}