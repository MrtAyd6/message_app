package com.laracihan.guvenlimesajlasma

data class GirisCevap (
    val durum: String,
    val mesaj: String,
    val kullanici_id: Int?, //hata olursa null olabilir
    val kullanici_adi: String?
)