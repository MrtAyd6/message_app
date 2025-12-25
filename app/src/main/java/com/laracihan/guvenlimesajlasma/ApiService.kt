package com.laracihan.guvenlimesajlasma

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    //Backend rotası: /kayit-ol/:kadi/:sifre
    @GET("/kayit-ol/{kadi}/{sifre}")
    fun kayitOl(
        @Path("kadi") kadi: String,
        @Path("sifre") sifre: String
    ): Call <KayitCevap>

    @POST("/giris-yap")
    fun girisYap(
        @Body istek: GirisIstegi
    ): Call<GirisCevabi>

    //Mesaj geçmişini getir
    @GET("/mesajlar")
    fun gecmisMesajlariGetir(): Call<List<MesajPaketi>>

    //İki kişi arasındaki mesajları getir
    @GET("/mesajlar/{user1}/{user2}")
    fun ozelMesajlariGetir(
        @Path("user1") user1: String,
        @Path("user2") user2: String
    ): Call<List<MesajPaketi>>

    //diğer kullanıcıları getir
    @GET("/kullanicilar/{benimAdim}")
    fun kullanicilariGetir(@Path("benimAdim") benimAdim: String): Call<List<SohbetModel>>
}