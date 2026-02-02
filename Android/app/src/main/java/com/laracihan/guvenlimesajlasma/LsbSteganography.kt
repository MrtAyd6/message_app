package com.laracihan.guvenlimesajlasma

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log

object LsbSteganography {

    //Şifreyi resmin içine gizler
    fun sifreyiGizle(orijinalBitmap: Bitmap, sifre: String) : Bitmap? {
        //orijinal resmin kopyasını al / PNG formatı için ARGB_8888 kullan
        var bitmap = orijinalBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val width = bitmap.width
        val height = bitmap.height

        //şifrenin byte'ları ve uzunluğu
        val sifreBytes = sifre.toByteArray(Charsets.UTF_8)
        val sifreUzunlugu = sifreBytes.size

        //Toplam bit sayısı: (uzunluk bilgisi 32bit) + (şifrenin her byte'ı için 8 bit)
        val toplamBitIhtiyaci = 32 + (sifreUzunlugu * 8)
        if(toplamBitIhtiyaci > width * height){
            Log.e("LSB", "Resim çok küçük, bu şifre sığmaz!")
            return null
        }

        //şifrenin uzunluğunu gizle (ilk 32bitin mavi kanalı)
        var pixelIndex = 0
        for (i in 0 until 32){
            //uzunluğun i. biti
            val bit = (sifreUzunlugu shr i) and 1
            bitmap = embedBitIntoPixel(bitmap, pixelIndex++, bit)
        }

        //şifrenin karakterlerini gizle
        for (byte in sifreBytes){
            for (i in 0 until 8){
                //byte'ın i. bitini al
                val bit = (byte.toInt() shr i) and 1
                bitmap = embedBitIntoPixel(bitmap, pixelIndex++, bit)
            }
        }

        return bitmap   //şifrelenmiş resim
    }

    //bir biti, sıradaki pikselin MAVİ kanalının son bititne yazar
    private fun embedBitIntoPixel(bitmap: Bitmap, pixelIndex: Int, bit: Int) : Bitmap {
        val width = bitmap.width
        val x = pixelIndex % width
        val y = pixelIndex / width

        val currentColor = bitmap.getPixel(x,y)
        //renkleri ayır (alpha, red, green, blue)
        val a = Color.alpha(currentColor)
        val r = Color.red(currentColor)
        val g = Color.green(currentColor)
        var b = Color.blue(currentColor)

        //mavi rengin son bitini temizle ve yeni biti koy
        b = (b and 0xFE) or bit

        //Yeni rengi oluştur, piksele yaz
        val newColor = Color.argb(a,r,g,b)
        bitmap.setPixel(x, y, newColor)
        return bitmap
    }
}