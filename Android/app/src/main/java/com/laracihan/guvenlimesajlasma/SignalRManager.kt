package com.laracihan.guvenlimesajlasma

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import io.reactivex.rxjava3.core.Single

object SignalRManager {
    private const val TAG = "SignalRManager"
    private var hubConnection: HubConnection? = null

    // Uygulama geneli kalıcı güvenlik kalkanı durumu
    var isEncryptionEnabled: Boolean = true

    // Bağlantıyı başlat
    fun baslat(token: String, onConnected: (() -> Unit)? = null, onError: ((Throwable) -> Unit)? = null) {
        if (hubConnection != null && hubConnection?.connectionState == HubConnectionState.CONNECTED) {
            onConnected?.invoke()
            return
        }

        try {
            hubConnection = HubConnectionBuilder.create(Constants.HUB_URL)
                .withAccessTokenProvider(Single.defer { Single.just(token) })
                .build()

            hubConnection?.start()?.subscribe({
                Log.d(TAG, "🟢 SignalR Bağlantısı Başarılı!")
                Handler(Looper.getMainLooper()).post {
                    onConnected?.invoke()
                }
            }, { error ->
                Log.e(TAG, "🔴 SignalR Bağlantı Hatası: ${error.message}", error)
                Handler(Looper.getMainLooper()).post {
                    onError?.invoke(error)
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Hub yapılandırma hatası: ${e.message}", e)
            onError?.invoke(e)
        }
    }

    // Mesaj dinleyici ekle (önceki dinleyiciyi temizleyerek çakışmayı önler)
    fun onMesajGeldi(listener: (sender: String, message: String, timestamp: String) -> Unit) {
        hubConnection?.remove("ReceiveMessage")
        hubConnection?.on("ReceiveMessage", { sender: String, message: String, timestamp: String ->
            Handler(Looper.getMainLooper()).post {
                listener(sender, message, timestamp)
            }
        }, String::class.java, String::class.java, String::class.java)
    }

    // Kullanıcı çevrimiçi/çevrimdışı durumu dinleyici (önceki dinleyiciyi temizleyerek çakışmayı önler)
    fun onKullaniciDurumuDegisti(listener: (userId: Int, isOnline: Boolean) -> Unit) {
        hubConnection?.remove("UserStatusChanged")
        hubConnection?.on("UserStatusChanged", { userId: Int, isOnline: Boolean ->
            Handler(Looper.getMainLooper()).post {
                listener(userId, isOnline)
            }
        }, Int::class.javaObjectType, Boolean::class.javaObjectType)
    }

    // Güvenlik kalkanı modu dinleyici (AES-256 vs Açık Metin)
    fun onGuvenlikModuDegisti(listener: (isEncryptionEnabled: Boolean) -> Unit) {
        hubConnection?.remove("SecurityModeChanged")
        hubConnection?.on("SecurityModeChanged", { enabled: Boolean ->
            isEncryptionEnabled = enabled
            Handler(Looper.getMainLooper()).post {
                listener(enabled)
            }
        }, Boolean::class.javaObjectType)
    }

    // Birebir mesaj gönder (ChatHub.SendPrivateMessage(receiverId, message))
    fun mesajGonder(aliciId: Int, mesaj: String, onBasarili: (() -> Unit)? = null, onHata: ((Throwable) -> Unit)? = null) {
        if (hubConnection?.connectionState != HubConnectionState.CONNECTED) {
            onHata?.invoke(Exception("SignalR bağlantısı aktif değil."))
            return
        }

        try {
            hubConnection?.send("SendPrivateMessage", aliciId, mesaj)
            Log.d(TAG, "Mesaj sunucuya iletildi.")
            Handler(Looper.getMainLooper()).post {
                onBasarili?.invoke()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Mesaj gönderme hatası: ${e.message}", e)
            Handler(Looper.getMainLooper()).post {
                onHata?.invoke(e)
            }
        }
    }

    // Dinleyicileri temizle
    fun dinleyiciyiKaldir(hedefMetot: String) {
        hubConnection?.remove(hedefMetot)
    }

    // Bağlantıyı kopar
    fun baglantiyiKes() {
        try {
            if (hubConnection != null && hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                hubConnection?.stop()?.subscribe({
                    Log.d(TAG, "SignalR bağlantısı sonlandırıldı.")
                }, { error ->
                    Log.e(TAG, "Bağlantı kesme hatası: ${error.message}")
                })
            }
        } catch (e: Exception) {
            Log.e(TAG, "Kapatma hatası: ${e.message}")
        }
    }

    fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }
}
