# NovaChat & Güvenli Mesajlaşma Sistemi - Mimari ve Kullanma Kılavuzu

Bu belge, uygulamanın uçtan uca mimarisini, kullanılan teknolojileri, bileşenlerin birbirleriyle nasıl haberleştiğini ve adım adım çalıştırma talimatlarını içeren kapsamlı sistem dokümantasyonudur.

---

## 1. Genel Bakış ve Sistem Mimarisi

Uygulama, çok katmanlı, gerçek zamanlı ve güvenli bir mesajlaşma ekosistemidir. Web ve Mobil (Android) platformları tek bir merkezi omurga üzerinden birleştirilmiştir:

1. **Birleşik Modern .NET 9 & SignalR Mimarisi (`Server`, `Web` ve `Android`)**: 
   - ASP.NET Core Web API, SignalR WebSocket Hub, Entity Framework Core 9, PostgreSQL ve JWT kimlik doğrulama.
   - İstemci tarafında hafif Vanilla HTML5/CSS3/JS arayüzü (`Web/`), modern React 19 SPA (`Web/ex`) ve yerel Android istemcisi (`Android/app`).
2. **Kimlik ve Mesaj Güvenliği**:
   - Kayıt ve girişte endüstri standardı **BCrypt + Dinamik Salt** ile tek yönlü geri dönüşsüz parola özetleme.
   - Durumsuz (stateless) **JWT Bearer (HMAC-SHA256)** token mekanizması.
   - Birebir anlık mesajlaşma ve çevrimiçi varlık takibi için **SignalR Core WebSockets**.

```mermaid
graph TD
    subgraph "İstemci Katmanı (Clients)"
        W1["Web İstemcisi<br/>(HTML5 / CSS3 / Vanilla JS)"]
        W2["React 19 SPA Alternatifi<br/>(Web/ex - Vite & Tailwind)"]
        A1["Android Mobil İstemcisi<br/>(Kotlin / SignalR Client / Retrofit)"]
    end

    subgraph "Sunucu & Hub Katmanı (Backend)"
        API[".NET 9 Web API<br/>(/api/auth, /api/users, /api/messages)"]
        HUB["SignalR Canlı Hub<br/>(/chatHub - ChatHub.cs)"]
    end

    subgraph "Veritabanı Katmanı (Database)"
        DB[("PostgreSQL 18<br/>ChatAppDb")]
    end

    W1 -->|REST API & JWT| API
    W1 <-->|WebSocket / SignalR| HUB
    W2 -->|REST API & JWT| API
    W2 <-->|WebSocket / SignalR| HUB
    A1 -->|REST API & JWT| API
    A1 <-->|WebSocket / SignalR (10.0.2.2 / Yerel Ağ)| HUB

    API <-->|EF Core 9 / Npgsql| DB
    HUB <-->|EF Core 9 / Npgsql| DB
```

---

## 2. Kullanılan Teknolojiler ve Entegrasyon Haritası

| Katman | Teknoloji / Kütüphane | Konum | Görevi ve Kullanım Amacı |
| :--- | :--- | :--- | :--- |
| **Backend** | **.NET 9 (C#) / ASP.NET Core** | `Server/` | REST API uç noktaları, HTTP pipeline, CORS ve DI yönetimi. |
| **Backend** | **SignalR Core** | `Server/Hubs/ChatHub.cs` | Gerçek zamanlı WebSocket iletişimi, çevrimiçi varlık ve birebir mesaj yönlendirme. |
| **Backend** | **Entity Framework Core 9** | `Server/Data/AppDbContext.cs` | Code-First veritabanı modellemesi ve migration yönetimi. |
| **Backend** | **Npgsql (PostgreSQL 18)** | `Server/Program.cs` | PostgreSQL veritabanı bağlantı sürücüsü. |
| **Backend** | **JWT Bearer (HMAC-SHA256)** | `Server/Controllers/AuthController.cs` | Güvenli durumsuz (stateless) kimlik doğrulama. |
| **Backend** | **BCrypt.Net-Next** | `Server/Controllers/AuthController.cs` | Kullanıcı parolalarını tuzlayarak (salt) tek yönlü hash'leme. |
| **Web İstemcisi** | **HTML5, CSS3, Vanilla JS** | `Web/` | Modern arayüz, DOM manipülasyonu, `@microsoft/signalr` CDN entegrasyonu. |
| **Web (SPA)** | **React 19, Vite, TailwindCSS** | `Web/ex/` | Bileşen tabanlı yönlendirme (`App.jsx`), Lucide ikonları ve reaktif SignalR istemcisi. |
| **Android İstemcisi** | **Kotlin, Android SDK 35** | `Android/app/` | ViewBinding, Navigation Component (`nav_graph.xml`) ve Fragment yaşam döngüsü. |
| **Android İstemcisi** | **SignalR Java Client 8.0** | `Android/.../SignalRManager.kt` | .NET 9 SignalR Hub'ına anlık tam çift yönlü WebSocket bağlantısı. |
| **Android İstemcisi** | **Retrofit 2 & Gson** | `Android/.../ApiService.kt` | REST istekleri (Giriş, Kayıt, Profil, Geçmiş Mesajlar). |
| **Android İstemcisi** | **RxJava 3** | `Android/app/build.gradle.kts` | SignalR Java istemcisinin asenkron akış motoru. |

---

## 3. Bileşen İncelemesi ve Kod Mimarisi

### A. Modern Web ve React Yönlendirme Mimarisi (`Web/ex/src/App.jsx`)
React SPA tarafında tek sayfadan yönetilen dinamik sayfa yönlendirmesi bulunur:

```javascript
import React from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Chat from "./pages/Chat";

function App(){
  return (
    <BrowserRouter>
      <Routes>
        {/* Kullanıcı siteye ilk girdiğinde otomatik olarak /login sayfasına gider */}
        <Route path="/" element={<Navigate to="/login" replace />} />

        {/* /login rotası -> Giriş ekranı bileşeni */}
        <Route path="/login" element={<Login />} />

        {/* /register rotası -> Yeni hesap oluşturma ekranı */}
        <Route path="/register" element={<Register />} />

        {/* /chat rotası -> SignalR ile canlı mesajlaşma ekranı */}
        <Route path="/chat" element={<Chat />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
```

- **Kimlik Kontrolü**: Sayfa açıldığında `Chat.jsx` `localStorage` üzerinde `jwtToken` arar; token yoksa kullanıcıyı otomatik olarak `/login`'e yönlendirir.
- **Canlı WebSocket Bağlantısı**: Giriş yapan kullanıcı için `HubConnectionBuilder` üzerinden SignalR başlatılır ve kullanıcı listesi ile anlık mesajlar reaktif state'e bağlanır.

---

### B. SignalR Canlı Hub Mekanizması (`Server/Hubs/ChatHub.cs`)
- `[Authorize]`: Yalnızca geçerli JWT token sahibi istemciler bağlanabilir.
- `ConcurrentDictionary<int, int> OnlineUsers`: Bir kullanıcının birden fazla tarayıcı sekmesi veya cihazdan bağlanması durumunda bağlantı sayısını güvenle takip eder.
- `OnConnectedAsync`: Kullanıcıyı kendi `userId` grubu içine ekler ve ilk bağlantısında `Clients.Others.SendAsync("UserStatusChanged", userId, true)` ile diğer tüm kullanıcılara çevrimiçi bilgisini ulaştırır.
- `SendPrivateMessage`: Mesajı veritabanına kaydeder ve yalnızca alıcı ve göndericinin soketlerine dağıtır (`Clients.User(...)`).

---

### C. Parola ve Mesaj Güvenlik Mekanizması
1. **BCrypt Kriptografik Parola Hashleme**:
   - Kullanıcı kaydı sırasında parola doğrudan BCrypt algoritması ve dinamik rastgele tuz (salt) ile tek yönlü hash'lenir (`BCrypt.Net.BCrypt.HashPassword`).
   - Veritabanına asla düz metin şifre yazılmaz; veritabanı sızdırılsa dahi gökkuşağı tabloları ve kaba kuvvet saldırıları etkisizdir.
2. **SignalR Birebir Yönlendirme ve JWT Güvenliği**:
   - Giriş yapan her kullanıcıya 24 saat geçerli bir JWT (JSON Web Token) atanır.
   - SignalR hub bağlantısı kurulurken token doğrulanır ve kullanıcı kendi kullanıcı ID'sine özel gruba atanır.
   - Birebir mesajlar yalnızca hedeflenen alıcıya ve göndericiye iletilir (`Clients.User(...)`), diğer istemciler mesajı göremez.

3. **Uçtan Uca AES-256-CBC Şifreleme ve Kriptografi**:
   - **Algoritma:** AES-256-CBC / PKCS7 Padding / 128-bit Rastgele IV.
   - **Oturum Anahtarı:** İki kullanıcının ID'lerinden deterministik olarak türetilen `SHA256("NovaChat_AES256_Salt_" + minId + "_" + maxId)` 256-bit simetrik anahtar.
   - **Zero-Knowledge (Kör Sunucu):** Sunucu ve veritabanı mesajın düz metnini asla görmez, yalnızca `Base64(IV + Ciphertext)` saklar ve iletir.

---

### D. Canlı Konsol ve Güvenlik Yönetim Araçları (PowerShell CLI)
- **`.\security.ps1 -Status`**: Mevcut şifreleme modunu görüntüler.
- **`.\security.ps1 -Mode Plaintext`**: Şifrelemeyi canlı kapatır (Wireshark açık paket testi için).
- **`.\security.ps1 -Mode AES256`**: Şifrelemeyi anında geri açar.
- **`.\security.ps1 -InspectLast`**: Son paketin IV (HEX), Key (HEX), Ciphertext (HEX) ve deşifrelenmiş Plaintext dökümünü terminale basar.
- **`.\watch_db.ps1`**: PostgreSQL `ChatAppDb.Messages` tablosundaki mesajları canlı renkli akış halinde izler.

---

## 4. Kullanım ve Çalıştırma Kılavuzu

### Adım 1: Veritabanı ve Sunucuyu Başlatma
1. PostgreSQL servisinin çalıştığından emin olun.
2. `Server/` klasörüne gidip .NET 9 sunucusunu başlatın:
   ```powershell
   cd Server
   dotnet run
   ```
   - Sunucu `http://localhost:5186` adresinde yayına başlar.
   - Swagger test arayüzü: `http://localhost:5186/swagger`
3. İlk kurulumda veya veritabanı sıfırlandığında:
   ```powershell
   cd Server
   dotnet ef database update
   ```

### Adım 2: Web Arayüzünü Çalıştırma
- `Web/Index.html` veya `Web/Auth.html` dosyasını tarayıcınızda açın (örneğin VS Code Live Server veya `npx serve Web`).
- Tarayıcıda `http://localhost:3000/Auth.html` veya doğrudan dosya üzerinden erişin.
- **Kayıt Ol** sekmesinden hesap oluşturun ve ardından **Giriş Yap** ile sohbete başlayın.

### Adım 3: Mobil Uygulamayı (Android) Çalıştırma
1. Android Studio'da `Android/` klasörünü açıp Run butonuna basın veya terminalden derleyin:
   ```powershell
   cd Android
   gradlew installDebug
   ```
2. **Emülatörde Kullanım:**
   - Emülatör otomatik olarak `http://10.0.2.2:5186` üzerinden bilgisayarınızdaki .NET 9 sunucusuna ve SignalR hub'ına bağlanır.
3. **Gerçek Cihazda Kullanım (Yerel Ağ Wi-Fi):**
   - Bilgisayarınızın yerel IP adresini (örn: `http://192.168.1.x:5186`) `Constants.kt` içine girin.
4. Kayıt olun veya giriş yapın; Web'deki kullanıcılarla anlık olarak mesajlaşın ve çevrimiçi durumlarını canlı izleyin.

---

## 5. API ve Soket Olayları Referansı

### .NET REST API Uç Noktaları
- `POST /api/auth/register`: Yeni kullanıcı kaydı (BCrypt ile hash'lenir).
- `POST /api/auth/login`: Kullanıcı girişi ve JWT Token üretimi.
- `GET /api/auth/me`: Giriş yapmış kullanıcının profil doğrulaması (`[Authorize]`).
- `GET /api/users`: Kayıtlı kullanıcı listesi ve anlık çevrimiçi (`isOnline`) durumları.
- `GET /api/messages/{otherUserId}`: Belirtilen kullanıcı ile geçmiş mesaj dökümü.

### SignalR Hub Olayları (`/chatHub`)
- `SendPrivateMessage(receiverId, message)`: İstemciden sunucuya birebir mesaj fırlatma.
- `ReceiveMessage(username, message, timestamp)`: Sunucudan istemciye mesaj düştüğünde tetiklenir.
- `UserStatusChanged(userId, isOnline)`: Bir kullanıcı çevrimiçi/çevrimdışı olduğunda tüm istemcileri uyarır.

---

## 6. Güvenlik ve Geliştirme Notları
- **Parola Güvenliği**: Parolalar .NET sunucusunda BCrypt ile tek yönlü hash'lenerek saklanır; düz metin olarak asla tutulmaz.
- **WebSockets / JWT**: Web tarayıcıları WebSocket el sıkışmasında standart `Authorization` başlığını doğrudan geçiremediği için token URL query parametresi (`?access_token=`) olarak iletilir ve `JwtBearerEvents.OnMessageReceived` içinde yakalanır.
- **Birleşik Ekosistem**: Web ve Mobil istemcilerin her ikisi de aynı SignalR Hub'ı üzerinden gecikmesiz ve kesintisiz haberleşir.
