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

## SLAYT 4: Mesaj Güvenliği: Neden AES-256-GCM?
* **Çalışma Prensibi:** Mesaj tarayıcıdan veya telefondan çıkmadan önce yerel bellekte kilitlenir:
  $$\text{Şifreli Metin} = \text{AES-256-GCM}(\text{Düz Metin}, \text{256-Bit Anahtar}, \text{Rastgele IV})$$
* **AES-256'nın 3 Büyük Avantajı:**
  1. **Askeri & Bankacılık Standardı:** $2^{256}$ olası kombinasyon kaba kuvvetle (brute-force) kırılamaz.
  2. **GCM (Galois/Counter Mode):** Şifrelemenin yanında bir Doğrulama Etiketi (Auth Tag) üretir; yolda mesajın 1 biti bile değiştirilirse sistem bunu anında reddeder (Bütünlük/Integrity).
  3. **Kör Sunucu (Zero-Knowledge):** Sunucu mesajı çözemez, veritabanına sadece anlamsız şifreli metin kaydedilir.

---

## SLAYT 5: Şifreleme Yöntemleri Karşılaştırma Matrisi

| Algoritma | Tür | Artıları (+) | Eksileri (-) | Değerlendirme / Kullanım |
| :--- | :--- | :--- | :--- | :--- |
| **DES / 3DES** | Simetrik Blok | Düşük işlem gücü | 56-bit anahtar çok zayıftır, dakikalar içinde kırılır | ❌ **GÜVENSİZ (Terk Edildi)** |
| **RSA (2048/4096)** | Asimetrik | Açık anahtarlı paylaşım güvenlidir | Aşırı yavaştır, canlı soket akışını kilitler | ⚠️ Sadece Anahtar Değişiminde |
| **ECC (ECDH)** | Asimetrik (Eliptik) | Küçük anahtarla devasa güvenlik (Curve25519) | Doğrudan mesaj şifrelemez, ortak anahtar türetir | 🟡 Hibrit Yapı İçin İdeal |
| **AES-256-GCM** | Simetrik Blok | Işık hızında, donanım destekli, kırılamaz | Anahtarın iki uçta da bilinmesi gerekir |  **EN İYİ SEÇİM (Bizim Modelimiz)** |

> 🗣️ **Konuşmacı Notu:** *"Neden canlı sohbette RSA kullanmadık? Çünkü RSA gibi asimetrik algoritmalar bin kat daha yavaştır ve canlı soketi kilitler. Endüstriyel çözüm; oturumu AES-256 ile ışık hızında şifrelemektir."*

---

## SLAYT 6: Sunumun Zirvesi: Wireshark ile Paket Analizi (Canlı Kanıt)

###  Vaka A: Şifresiz İletim (Açık Tehdit)
```text
Frame 46290 (TCP Data - Port 5186):
{"type":1,"target":"ReceiveMessage",
 "arguments":["mrt", "asdasd", "2026-10-16T13:46:25Z"]}
```
* **Risk Analizi:** Ağdaki herhangi bir saldırgan (Wireshark çalıştıran biri) mesaj içeriğini (`"asdasd"`), göndereni ve saati doğrudan düz metin olarak okur. Gizlilik sıfırdır!

---

###  Vaka B: AES-256 Şifreli İletim (Tam Savunma)
```text
Frame 48102 (TCP Data - Port 5186):
{"type":1,"target":"ReceiveMessage",
 "arguments":["mrt", "U2FsdGVkX1+vGz8XQ9A4kP7w9mQ...", "2026-10-16T13:46:25Z"]}
```
* **Savunma Analizi:** Saldırgan paketi yakalasa bile eline geçen tek şey anlamsız rastgele karakter yığınıdır (`U2FsdGVk...`).
* Şifreleme anahtarı yalnızca uç cihazlarda bulunduğu için sunucu sahibi dahil hiç kimse mesajı çözemez.

---

## SLAYT 7: Kapanış & Sonuç
* **Çok Katmanlı Güvenlik (Defense-in-Depth):**
  1. **İletişim:** SignalR ile Web ve Mobil tek çatı altında birleştirildi.
  2. **Kimlik:** Parolalar tek yönlü BCrypt + Salt ile koruma altına alındı.
  3. **Mesajlaşma:** AES-256-GCM ile şifrelenerek Wireshark ve ortadaki adam saldırıları tamamen etkisiz hale getirildi.
