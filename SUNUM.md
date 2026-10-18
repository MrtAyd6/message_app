# Çok Katmanlı Güvenli Mesajlaşma Mimarisi (Sunum Metni & Slayt Notları)

Bu doküman, projenin mimarisini, kimlik/mesaj güvenliğini ve Wireshark ağ analizini içeren sunum slaytlarının tam metnini ve konuşmacı rehberini içerir.

---

## SLAYT 1: Kapak & Vizyon
**Başlık:** Çok Katmanlı Güvenli Mesajlaşma Mimarisi  
**Alt Başlık:** SignalR Canlı Hub, AES-256 Şifreleme, BCrypt Hashing ve Wireshark ile Paket Analizi  

* **Temel Prensip:** "Tek Omurga (SignalR) + Kırılamaz Mesajlaşma (AES-256) + Geri Dönüşsüz Kimlik (BCrypt)"
* **Bileşenler:**
  - **SignalR Core:** Web ve Mobil için ortak canlı WebSocket tüneli.
  - **AES-256-GCM:** İstemcide yerel kilitlenen, mesaj bütünlüğü doğrulanmış simetrik şifreleme.
  - **BCrypt + Dinamik Salt:** LSB yerine endüstri standardı geri dönüşsüz parola özetleme.

> 🗣️ **Konuşmacı Notu:** *"Değerli hocalarım / arkadaşlarım, bugün sizlere geliştirdiğimiz projede veriyi girildiği andan karşı tarafa ulaştığı ana kadar nasıl koruduğumuzu hem mimari hem de Wireshark paket analizi kanıtlarıyla sunacağız."*

---

## SLAYT 2: Mimari Tasarım: Birleşik SignalR Ekosistemi
* **Eski Durum:** Web uygulaması .NET sunucusuna, Android uygulaması ise Node.js sunucusuna bağlıydı; iki platform birbiriyle konuşamıyordu.
* **Yeni Durum (Tek Omurga):**
  - Web ve Mobil istemcilerin her ikisi de doğrudan `.NET 9 SignalR Hub (/chatHub)` uç noktasına bağlandı.
  - **Full-Duplex (Çift Yönlü İletişim):** Polling (sürekli sunucuyu sorgulama) ortadan kalktı; sunucu yeni mesaj geldiğinde alıcı istemciye anında paketi iletir.
* **Canlı Olaylar (Events):**
  - `SendPrivateMessage`: İstemciden şifreli paketi fırlatma.
  - `ReceiveMessage`: Şifreli paketi canlı karşılama.
  - `UserStatusChanged`: Çevrimiçi/Çevrimdışı durumunu anlık eşitleme.

> 🗣️ **Konuşmacı Notu:** *"Bu sayede bilgisayarındaki tarayıcıdan mesaj yazan bir kullanıcı ile telefonundaki mobil uygulamayı kullanan bir kişi, aynı SignalR odasında gecikmesiz olarak buluşabilmektedir."*

---

## SLAYT 3: Parola Güvenliği: Neden LSB'den BCrypt Hash'e Geçtik?

| Kriter | LSB Steganografi (Eski Model) | Kriptografik Hashing - BCrypt (Yeni Model) |
| :--- | :--- | :--- |
| **Mantık** | Parolayı fotoğraf piksellerinin mavi kanalına gizler. | Parolayı matematiksel tek yönlü fonksiyondan geçirir. |
| **Geri Döndürülebilirlik** | **Çözülebilir (Reversible):** Pikselleri okuyan herkes şifreyi elde eder. | **Geri Dönüşsüz (One-Way):** Matematiksel olarak şifreye geri dönülemez. |
| **Veri Kaybı Riski** | Fotoğraf sıkıştırılırsa (JPEG) parola bozulur. | Metin tabanlıdır, format ve kalite riski sıfırdır. |
| **Dinamik Tuzlama (Salt)** | Yoktur (Aynı parola hep aynı bitleri üretir). | Her kayıt için rastgele tuz üretilir (Gökkuşağı tabloları etkisizdir). |

> 🗣️ **Konuşmacı Notu:** *"Steganografi bir 'saklama' sanatıdır; fakat parola güvenliğinde dünya standardı, veritabanı çalınsa bile geri döndürülemeyen tek yönlü Hashing algoritmalarıdır."*

---

## SLAYT 4: Mesaj Güvenliği: Neden AES-256-CBC?
* **Çalışma Prensibi:** Mesaj tarayıcıdan veya telefondan çıkmadan önce yerel bellekte kilitlenir:
  $$\text{Şifreli Paket} = \text{Base64}(\text{16 Byte Rastgele IV} + \text{AES-256-CBC}(\text{Düz Metin}, \text{256-Bit Oturum Anahtarı}))$$
* **AES-256'nın 3 Büyük Avantajı:**
  1. **Askeri & Bankacılık Standardı:** $2^{256}$ olası kombinasyon kaba kuvvetle (brute-force) kırılamaz.
  2. **Rastgele IV (Initialization Vector):** Her bir mesaj için 16 baytlık yeni ve rastgele bir IV üretilir; böylece aynı kelime iki kez gönderilse bile üretilen şifreli metinler tamamen farklı görünür (Tekrar / Replay saldırılarına karşı tam koruma).
  3. **Kör Sunucu (Zero-Knowledge):** Sunucu mesajı çözemez, veritabanına sadece anlamsız şifreli Base64 metin kaydedilir.

---

## SLAYT 5: Şifreleme Yöntemleri Karşılaştırma Matrisi

| Algoritma | Tür | Artıları (+) | Eksileri (-) | Değerlendirme / Kullanım |
| :--- | :--- | :--- | :--- | :--- |
| **DES / 3DES** | Simetrik Blok | Düşük işlem gücü | 56-bit anahtar çok zayıftır, dakikalar içinde kırılır | ❌ **GÜVENSİZ (Terk Edildi)** |
| **RSA (2048/4096)** | Asimetrik | Açık anahtarlı paylaşım güvenlidir | Aşırı yavaştır, canlı soket akışını kilitler | ⚠️ Sadece Anahtar Değişiminde |
| **ECC (ECDH)** | Asimetrik (Eliptik) | Küçük anahtarla devasa güvenlik (Curve25519) | Doğrudan mesaj şifrelemez, ortak anahtar türetir | 🟡 Hibrit Yapı İçin İdeal |
| **AES-256-CBC** | Simetrik Blok | Işık hızında, donanım destekli, kırılamaz | Anahtarın iki uçta da bilinmesi gerekir | 🏆 **EN İYİ SEÇİM (Bizim Modelimiz)** |

> 🗣️ **Konuşmacı Notu:** *"Neden canlı sohbette RSA kullanmadık? Çünkü RSA gibi asimetrik algoritmalar bin kat daha yavaştır ve canlı soketi kilitler. Endüstriyel çözüm; oturumu AES-256 ile ışık hızında şifrelemektir."*

---

## SLAYT 6: Sunumun Zirvesi: Wireshark ve Canlı Konsol Analizi (Canlı Kanıt)

### 🔴 Vaka A: Şifresiz İletim (Açık Tehdit - `.\security.ps1 -Mode Plaintext`)
```text
Frame (TCP Data - Port 5186):
{"type":1,"target":"ReceiveMessage",
 "arguments":["mobil_user", "Bu Mesaj Sifresiz.", "2026-10-18T00:55:36Z"]}
```
* **Risk Analizi:** Ağdaki herhangi bir saldırgan (Wireshark çalıştıran biri) veya veritabanını inceleyen kişi mesaj içeriğini (`"Bu Mesaj Sifresiz."`), göndereni ve saati doğrudan düz metin olarak okur. Gizlilik sıfırdır!

---

### 🟢 Vaka B: AES-256 Şifreli İletim (Tam Savunma - `.\security.ps1 -Mode AES256`)
```text
Frame (TCP Data - Port 5186):
{"type":1,"target":"ReceiveMessage",
 "arguments":["mobil_user", "pHDmZXqgSKP/qijD9Eyz2q8T4jWh8Esf1gSsI/WxNoWYE+VDy1B0G0ZPV5aDE5/R", "2026-10-18T00:57:29Z"]}
```
* **Savunma Analizi:** Saldırgan paketi yakalasa bile eline geçen tek şey anlamsız rastgele Base64 dizisidir (`pHDmZXqg...`).
* Şifreleme anahtarı sunucuda tutulmadığı için sunucu yöneticisi dahi mesajı çözemez.

---

## SLAYT 7: Canlı Konsol Şovu (CLI Demonstrasyonu)
* **Canlı Veritabanı Monitörü (`.\watch_db.ps1`):** PostgreSQL `ChatAppDb` tablosuna yazılan mesajları anlık olarak `[AES-256]` (yeşil) ve `[PLAINTEXT]` (kırmızı) olarak canlı konsolda döker.
* **Kriptografik Paket Röntgeni (`.\security.ps1 -InspectLast`):** 
  - 16 Byte Rastgele IV dökümü (HEX)
  - SHA-256 Oturum Anahtarı dökümü (HEX)
  - Şifreli Bloklar dökümü (HEX)
  - Canlı Deşifrelenmiş Metin (Plaintext)

---

## SLAYT 8: Kapanış & Sonuç
* **Çok Katmanlı Güvenlik (Defense-in-Depth):**
  1. **İletişim:** SignalR ile Web ve Mobil tek çatı altında birleştirildi.
  2. **Kimlik:** Parolalar tek yönlü BCrypt + Salt ile koruma altına alındı.
  3. **Mesajlaşma:** AES-256-CBC ile şifrelenerek Wireshark ve ortadaki adam (MitM) saldırıları tamamen etkisiz hale getirildi.

