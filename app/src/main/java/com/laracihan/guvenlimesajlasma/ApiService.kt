package com.laracihan.guvenlimesajlasma

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    //Backend rotası: /kayit-ol/:kadi/:sifre
    @GET("/kayit-ol/{kadi}/{sifre}")
    fun kayitOl(
        @Path("kadi") kadi: String,
        @Path("sifre") sifre: String
    ): Call <KayitCevap>

    @GET("/giris-yap/{kadi}/{sifre}")
    fun girisYap(
        @Path("kadi") kadi: String,
        @Path("sifre") sifre: String
    ): Call<GirisCevap>

    //Mesaj geçmişini getir
    @GET("/mesajlar")
    fun gecmisMesajlariGetir(): Call<List<MesajPaketi>>
}