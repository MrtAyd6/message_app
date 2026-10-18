package com.laracihan.guvenlimesajlasma

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // Kayıt olma (.NET: POST /api/auth/register)
    @POST("auth/register")
    fun kayitOl(
        @Body istek: KayitIstegi
    ): Call<KayitCevabi>

    // Giriş yapma (.NET: POST /api/auth/login)
    @POST("auth/login")
    fun girisYap(
        @Body istek: GirisIstegi
    ): Call<GirisCevabi>

    // Kendi profil bilgisi (.NET: GET /api/auth/me)
    @GET("auth/me")
    fun profilGetir(
        @Header("Authorization") authHeader: String
    ): Call<ProfilCevabi>

    // Kullanıcı listesi (.NET: GET /api/users)
    @GET("users")
    fun kullanicilariGetir(
        @Header("Authorization") authHeader: String
    ): Call<List<SohbetModel>>

    // İki kişi arasındaki geçmiş mesajlar (.NET: GET /api/messages/{otherUserId})
    @GET("messages/{otherUserId}")
    fun ozelMesajlariGetir(
        @Header("Authorization") authHeader: String,
        @Path("otherUserId") otherUserId: Int
    ): Call<List<GecmisMesajModel>>

    // Güvenlik modu sorgulama (.NET: GET /api/system/security)
    @GET("system/security")
    fun guvenlikDurumuGetir(): Call<GuvenlikDurumuCevabi>
}