package com.laracihan.guvenlimesajlasma

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {


    //Resimli kayıt rotası
    @Multipart
    @POST("/kayit-ol")
    fun kayitOl(
        @Part("username") username: RequestBody,    //Kullanıcı adı metin
        @Part image: MultipartBody.Part                    //resim dosya olarak
    ): Call<ResponseBody>   //String cevap bekle

    @POST("/giris-yap")
    fun girisYap(
        @Body istek: GirisIstegi
    ): Call<GirisCevabi>


    //İki kişi arasındaki mesajları getir
    @GET("/mesajlar/{user1}/{user2}")
    fun ozelMesajlariGetir(
        @Path("user1") user1: String,
        @Path("user2") user2: String
    ): Call<List<MesajPaketi>>

    //diğer kullanıcıları getir
    @GET("/kullanicilar/{benimAdim}")
    fun kullanicilariGetir(@Path("benimAdim") benimAdim: String): Call<List<SohbetModel>>

    @GET("/kullanici/{alici}")
    fun aliciGetir(@Path("alici") alici: String): Call<SohbetModel>
}