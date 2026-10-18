package com.laracihan.guvenlimesajlasma

object Constants {
    // Android Emülatör için varsayılan sunucu adresi (10.0.2.2, bilgisayarınızdaki localhost'a karşılık gelir)
    // Gerçek cihazda test ederken yerel ağ IP'nizi yazabilirsiniz (örn: "http://192.168.1.x:5186")
    const val BASE_URL = "http://10.0.2.2:5186"

    const val API_URL = "$BASE_URL/api/"
    const val HUB_URL = "$BASE_URL/chatHub"
}
