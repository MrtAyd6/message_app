# Keeping Private Data: Dijital Çağda Veri Gizliliği, CIA Üçlüsü ve Yetkilendirme (Authorization)

> **Sunum Başlığı:** Keeping Private Data: Dijital Çağda Mahremiyet, Tehditler ve Güvenlik Mimarisi  
> **Odak Noktası:** Özel Verileri Korumak Neden Hayatidir? CIA Triad (Gizlilik, Bütünlük, Erişilebilirlik) ve Yetkilendirme (Authorization) İlkeleri  
> **Hedef Kitle:** Akademik jüri, mühendisler, siber güvenlik uzmanları ve yazılım geliştiriciler.

---

## SLAYT 1: Kapak & Vizyon

* **Başlık:** Keeping Private Data: Dijital Mahremiyet ve Erişim Denetimi Mimarisi
* **Alt Başlık:** Veri Güvenliğinin Hayati Önemi, CIA Triad ve Yetkilendirme (Authorization) Dinamikleri
* **Kilit Mesaj:**  
  *"Veri 21. yüzyılın petrolüdür; ancak iyi korunmadığında şirketleri ve bireyleri yok eden radyoaktif bir atığa dönüşür."*
* **Sunum Akışı:**
  1. Özel Veri (Private Data) Nedir? Sınıflandırma ve Kapsam
  2. Neden Hayatidir? Bireysel, Kurumsal, Hukuki ve Finansal Yıkım Senaryoları
  3. Güvenliğin Kutsal Üçgeni: **CIA Triad (Confidentiality, Integrity, Availability)**
  4. Kimlik Doğrulama vs. Yetkilendirme: **Authentication (Kimsin?) vs. Authorization (Neye İznin Var?)**
  5. Modern Yetkilendirme Modelleri: RBAC, ABAC ve BOLA/IDOR Açıkları
  6. Altın Kurallar: **Least Privilege (En Düşük Ayrıcalık)** ve **Zero Trust (Sıfır Güven)**
  7. Hukuki ve Etik Sorumluluklar: KVKK, GDPR ve Privacy by Design

> 🗣️ **Konuşmacı Notu:**  
> *"Saygıdeğer hocalarım ve arkadaşlarım, bugün dijital dünyanın en kritik ve en çok ihmal edilen konusunu ele alacağız: 'Keeping Private Data', yani özel verilerin korunması. Çoğu zaman güvenlik denildiğinde akla yalnızca karmaşık şifreleme algoritmaları gelir. Ancak bu sunumda göreceğiz ki; veriyi dünyanın en güçlü algoritmasıyla şifreleseniz bile, doğru bir 'Yetkilendirme' (Authorization) mimariniz ve sarsılmaz bir 'CIA Üçlüsü' stratejiniz yoksa o veriyi asla koruyamazsınız. Şimdi verinin neden bu kadar kritik olduğuyla başlayalım."*

---

## SLAYT 2: Özel Veri (Private Data) Nedir ve Neleri Kapsar?

Birçok kurum veriyi "yalnızca sunucuda saklanan tablolar" olarak görür. Oysa özel veri (Private Data) insan hayatının ve kurumların dijital izdüşümüdür:

### 1. Veri Kategorileri:
* **PII (Personally Identifiable Information - Kişisel Veriler):**
  * T.C. Kimlik / SSN, ad-soyad, doğum tarihi, ev adresi, telefon, e-posta.
  * Biyometrik veriler (parmak izi, yüz tanıma haritası, retina verileri).
* **Hassas Finansal & Ticari Veriler:**
  * Kredi kartı bilgileri (PAN, CVV), banka hesap hareketleri, şirket kaynak kodları, patentler.
* **Tıbbi & Sağlık Verileri (PHI - Protected Health Information):**
  * Tanı raporları, reçeteler, genetik analizler (HIPAA kapsamı).
* **İletişim & Davranışsal Veriler:**
  * Özel anlık mesajlar, konum geçmişi (GPS izleri), arama kayıtları, internet tarama profilleri.

### 2. Verinin Üç Farklı Hali (Lifecycle States):
1. **Data in Transit (Ağda Hareket Halinde):** İstemci ile sunucu arasında akan paketler (TLS, WSS/SignalR).
2. **Data at Rest (Durağan/Depolanan):** Veritabanlarında, SSD'lerde ve yedeklerde uyuyan veriler (AES-256).
3. **Data in Use (İşlem Anında):** CPU önbelleği ve RAM belleğinde aktif işlenen veriler.

> 🗣️ **Konuşmacı Notu:**  
> *"Özel veri sadece adımız ve şifremiz değildir. Sağlık raporlarımızdan tutun da sabah hangi kafede kahve içtiğimize dair GPS verilerine kadar her şeydir. Üstelik bu veri durağan halde diskte, ağ üzerinden taşınırken kablolarda ve hafızada işlem anında sürekli saldırı altındadır. Dolayısıyla koruma stratejisi bu 3 durumun tamamını kapsamalıdır."*

---

## SLAYT 3: Neden Hayatidir? Özel Veri İhlallerinin Ağır Maliyeti

Özel verilerin korunamaması, yalnızca teknik bir aksaklık değil; kurumlar için iflas, bireyler için ise hayat karartan bir felakettir.

### 1. Bireysel Boyut (İnsan Yaşamına Etkisi):
* **Kimlik Hırsızlığı & Finansal Dolandırıcılık:** Kişinin adına habersiz şirket açılması, kredi çekilmesi, icra takipleri.
* **Şantaj ve Mahremiyet İhlali:** Özel sohbetlerin veya sağlık geçmişinin internete sızdırılması; itibar suikastı ve psikolojik yıkım.

### 2. Kurumsal ve Finansal Boyut (IBM 2024 Veri İhlali Raporu):
* **Ortalama İhlal Maliyeti:** Küresel çapta tek bir veri sızıntısının ortalama maliyeti **4.45 Milyon Dolar**'dır.
* **Hisse Değeri Kaybı:** İhlal yaşayan halka açık şirketler borsada ortalama %7 ile %15 arasında anlık değer kaybeder.
* **Müşteri Güveninin Sıfırlanması:** İhlal bildiriminden sonra kullanıcıların %60'tan fazlası alternatif platformlara kaçmaktadır.

### 3. Hukuki ve Regülatif Yaptırımlar:
* **KVKK (Türkiye):** İhlal başına milyonlarca liralık idari para cezası ve yöneticilere cezai sorumluluk.
* **GDPR (Avrupa Birliği):** Şirketin **küresel yıllık cirosunun %4'üne** veya **20 Milyon Euro**'ya varan dev yaptırımlar.

### 4. Tarihin En Büyük Dersleri (Gerçek Vakalar):
* **Equifax (2017):** 147 milyon kişinin kredi geçmişi çalındı. Şirket 700 milyon dolar ceza ve tazminat ödedi.
* **Yahoo (3 Milyar Hesap):** Tüm kullanıcı tabanının verileri çalındı; şirket satış değerinde 350 milyon dolar indirim yapmak zorunda kaldı.
* **Cambridge Analytica:** Milyonlarca Facebook kullanıcısının gizli psikolojik profilleri izinsiz toplandı ve seçim sonuçları manipüle edildi.

> 🗣️ **Konuşmacı Notu:**  
> *"Bir parolanız çalınırsa değiştirebilirsiniz. Kredi kartınız çalınırsa iptal edebilirsiniz. Ama genetik bilginiz, T.C. kimlik numaranız veya özel mesajlarınız internete düştüğünde bunları 'resetleyemezsiniz'. Birey için geri dönüşü yoktur. Şirketler için ise ceza, itibar kaybı ve iflas demektir. İşte 'Keeping Private Data' konusunun kalbi burasıdır."*

---

## SLAYT 4: Güvenliğin Kutsal Üçgeni: CIA Triad (Temel İlke)

Tüm modern siber güvenlik mimarilerinin merkezinde **CIA Triad (Gizlilik, Bütünlük, Erişilebilirlik)** bulunur. Bu üçlü, özel veriyi çevreleyen üç ayrılmaz kale duvarıdır:

```
                  [ C ] - Confidentiality (Gizlilik)
                           /        \
                          /          \
                         /   PRIVATE  \
                        /     DATA     \
                       /   PROTECTION   \
                      /                  \
   [ I ] - Integrity ---------------------- [ A ] - Availability
         (Bütünlük)                             (Erişilebilirlik)
```

### Temel Prensip:
* Bu üç ayaktan **biri dahi çökerse**, sistem güvenli kabul edilemez.
* **Gizlilik:** Sadece yetkililer okusun.
* **Bütünlük:** Hiç kimse izinsiz değiştiremesin veya bozamasın.
* **Erişilebilirlik:** Yetkililer ihtiyaç duyduğunda sistem tıkır tıkır çalışsın.

> 🗣️ **Konuşmacı Notu:**  
> *"Siber güvenlikte 1970'lerden bu yana geçerliliğini hiç yitirmeyen kutsal bir üçgen vardır: CIA Triad. Gizlilik, Bütünlük ve Erişilebilirlik. Bu üç kavram bir sacayağı gibidir; bir ayağı kırarsanız tencere devrilir. Şimdi bu üç kavramı tek tek ve derinlemesine inceleyelim."*

---

## SLAYT 5: CIA - 1. Ayak: Confidentiality (Gizlilik)

**Tanım:** Hassas verinin yalnızca ve yalnızca yetkili kişi, süreç veya sistemler tarafından erişilebilir olmasıdır.

### 1. Nasıl Sağlanır?
* **Güçlü Şifreleme (Encryption):**
  * Simetrik Şifreleme: **AES-256** (Veritabanında ve dosya sistemlerinde durağan veri koruması).
  * Asimetrik Şifreleme: **RSA / ECC** (Güvenli anahtar değişimi ve el sıkışma).
* **Uçtan Uca Şifreleme (E2EE) & Zero-Knowledge:** Sunucunun dahi kullanıcı mesajını deşifre edememesi.
* **Veri Maskeleme & Tokenizasyon:** Kredi kartının sadece `**** **** **** 1234` olarak gösterilmesi; gerçek numaranın rastgele bir token ile değiştirilmesi.

### 2. Gizliliğe Yönelik Başlıca Tehditler:
* **Eavesdropping & Sniffing:** Ağ kablosundan veya Wi-Fi üzerinden geçen trafiğin Wireshark gibi araçlarla dinlenmesi.
* **Man-in-the-Middle (MitM):** İstemci ile sunucu arasına sahte sertifikayla girilerek trafiğin okunması.
* **Sosyal Mühendislik & Oltalama (Phishing):** Kullanıcının parolasının aldatma yoluyla ele geçirilmesi.

> 🗣️ **Konuşmacı Notu:**  
> *"Gizlilik, 'gözleri veriden uzak tutma' sanatıdır. Bir mesaj sunucudan geçerken veya veritabanında yatarken, araya giren sistem yöneticisi veya veritabanı saldırganı sadece anlamsız bir bayt yığını görmelidir. Bizim projemizde uyguladığımız AES-256 ve Zero-Knowledge yaklaşımı, tam olarak bu Confidentiality sütununu ayakta tutar."*

---

## SLAYT 6: CIA - 2. Ayak: Integrity (Bütünlük)

**Tanım:** Verinin saklanırken, işlenirken veya iletilirken yetkisiz kişilerce değiştirilmediğinin, silinmediğinin, manipüle edilmediğinin ve orijinal kaldığının garanti edilmesidir.

### 1. Kritik Bir Gerçek: Gizlilik Tek Başına Bütünlüğü Sağlamaz!
* **Örnek Senaryo:** Bir banka havalesi düşünün: `"Hesap A'dan Hesap B'ye 500 TL gönder"`.
* Saldırgan mesajı okuyamasa (gizlilik tam olsa) dahi, ağdaki şifreli baytların sırasını bozarak veya araya bit enjekte ederek miktarı 50.000 TL yapabilir veya alıcıyı değiştirebilir.
* **Sonuç:** Gizlilik olsa bile bütünlük bozulursa sistem iflas eder!

### 2. Bütünlük Nasıl Sağlanır?
* **Kriptografik Hashing (Tek Yönlü Özet):** **SHA-256, SHA-3, BCrypt**.
  * Veride tek bir nokta (1 bit) dahi değişse, üretilen hash tamamen başkalaşır (Avalanche Effect - Çığ Etkisi).
* **HMAC (Hash-based Message Authentication Code):** Şifreli paketin gizli bir anahtarla imzalanması.
* **Dijital İmzalar (Asymmetric Digital Signature):** Gönderenin inkâr edemeyeceği matematiksel mühür.
* **Değişmez Denetim Günlükleri (Immutable Audit Logs):** Kim, hangi veriyi, ne zaman değiştirdi kayıtlarının kilitlenmesi.

> 🗣️ **Konuşmacı Notu:**  
> *"Güvenlikte en sık düşülen hata, 'Veriyi şifreledim, o zaman güvendeyim' sanrısıdır. Hayır! Şifreli bir paketin arasına giren bir hacker paketi bozabilir veya sahte bir kayıt ekleyebilir. Bütünlük mekanizmaları (Hashing ve Dijital İmzalar), alıcıya şunu söyler: 'Bu veri, gönderildiği andaki orijinal veridir; aradaki hiç kimse ona dokunmamıştır'."*

---

## SLAYT 7: CIA - 3. Ayak: Availability (Erişilebilirlik)

**Tanım:** Bilgi sistemlerinin ve yetkili kullanıcıların ihtiyaç duydukları her an veriye, servislere ve kaynaklara gecikmesiz erişebilmesidir.

### 1. Paradoks: "En Güvenli Bilgisayar Fişi Çekilmiş Olandır!"
* Bir sunucuyu yerin 10 kat altına gömer, internet kablosunu keser ve elektriğini kapatırsanız; gizlilik (C) ve bütünlük (I) %100 olur. Ancak erişilebilirlik (A) sıfır olacağı için sistem tamamen **kullanışsız ve değersizdir**.
* Güvenliğin nihai amacı sistemleri kapatmak değil; **güvenli tutarak çalışır halde sunmaktır**.

### 2. Erişilebilirliği Yok Eden Tehditler:
* **DDoS Saldırıları (Dağıtık Hizmet Engelleme):** Milyonlarca bot cihazla sunucuyu boğarak meşru kullanıcıların erişimini kesmek.
* **Ransomware (Fidye Yazılımları):** Bütün verileri şifreleyip anahtarı saklayarak veriyi kullanılamaz hale getirmek.
* **Altyapı & Donanım Çöküşleri:** Elektrik kesintisi, disk arızası, doğal afetler.

### 3. Erişilebilirlik Savunma Mimarisi:
* **Yedeklilik ve Yük Dengeleme (Redundancy & Load Balancing):** Tek hata noktasını (SPOF - Single Point of Failure) yok etmek.
* **DDoS Savunması:** Anycast CDN mimarileri, Cloudflare, akıllı Rate Limiting algoritmaları.
* **Olağanüstü Durum Kurtarma (Disaster Recovery):** Coğrafi olarak farklı veri merkezlerinde anlık replikasyon (RTO & RPO hedefleri).

> 🗣️ **Konuşmacı Notu:**  
> *"Bir hastane sistemini düşünün. Hastanın kan grubu verisi mükemmel şifrelenmiş olabilir. Ancak acil ameliyatta doktor sisteme erişemiyorsa, o verinin gizli olmasının hastaya hiçbir faydası yoktur. Erişilebilirlik, sistemin hayatta kalma refleksidir."*

---

## SLAYT 8: Güvenliğin Kalbi: Authentication vs. Authorization

Özel verilerin korunmasında sektörün en büyük zafiyeti bu iki kavramın birbirine karıştırılmasıdır:

| Kriter | Authentication (AuthN - Kimlik Doğrulama) | Authorization (AuthZ - Yetkilendirme) |
| :--- | :--- | :--- |
| **Temel Soru** | **"Sen Kimsin?"** | **"Neye İznin Var?"** |
| **Amaç** | İstemcinin iddia ettiği kişi olduğunu ispatlaması. | Doğrulanmış kullanıcının hangi kaynağa erişebileceğini sınırlamak. |
| **Kullanılan Araçlar** | Parola, Biyometri (FaceID), 2FA/MFA, SMS Kodu, JWT imzası. | Rol denetimi (RBAC), Öznitelik kontrolü (ABAC), ACL, İzin politikaları. |
| **Gerçek Hayat Analojisi** | Havalimanında pasaport kontrolünden geçmek. | Uçağa binince First Class salonuna girip giremeyeceğinizin kontrolü. |
| **Çöküş Senaryosu** | Parolanın çalınması (Brute force, Phishing). | Odaya giren kişinin kasadaki tüm gizli evrakları okuyabilmesi (Privilege Escalation). |

> 🗣️ **Konuşmacı Notu:**  
> *"Lütfen dikkat: Sisteme başarıyla giriş yapmış (Authenticate olmuş) bir kullanıcı, her şeyi yapma hakkına sahip değildir! Ahmet'in kullanıcı adı ve şifresiyle sisteme girmesi bir Authentication başarısıdır. Ancak Ahmet'in kendi profili yerine Mehmet'in özel sağlık raporunu veya sohbetlerini okuyamaması tamamen bir AUTHORIZATION konusudur. Veri sızıntılarının %80'i kimlik doğrulamanın değil, yetkilendirmenin yetersizliğinden patlar!"*

---

## SLAYT 9: Authorization Modelleri ve BOLA/IDOR Tehlikesi

Kurumlar özel verilerini saklarken hangi yetkilendirme modellerini kullanmalıdır?

### 1. Yetkilendirme Modelleri:
* **RBAC (Role-Based Access Control - Rol Tabanlı):**
  * Kullanıcıya statik roller atanır: `Admin`, `Doktor`, `Hemşire`, `Hasta`.
  * *Eksik Yönü:* Kaba ölçeklidir. Bir doktor diğer tüm hastaların verisini görebilir mi?
* **ABAC (Attribute-Based Access Control - Öznitelik Tabanlı):**
  * Dinamik ve ayrıntılı kurallar: `Kullanıcı=Doktor` VE `Hasta.Doktoru == Kullanıcı` VE `Saat == MesaiSaatleri` VE `Konum == Hastane_IP`.
* **ReBAC (Relationship-Based Access Control):** Sosyal ağlar ve mesajlaşma: "Sadece rehberinde ekli olan veya sohbet odasında bulunanlar mesajı görebilir."

### 2. Korkulu Rüya: BOLA / IDOR (Broken Object Level Authorization)
* **OWASP API Security Top 10 Listesinin 1 Numaralı Tehdidi!**
* **Saldırı Mekanizması:**
  ```http
  GET /api/messages/user/1042 HTTP/1.1
  Host: api.sirket.com
  Authorization: Bearer <Gecerli_Ahmet_Token>
  ```
  Saldırgan ID'yi değiştirir:
  ```http
  GET /api/messages/user/1043 HTTP/1.1
  ```
* **Açık:** Sunucu token'ın geçerli olduğunu doğrular (AuthN var), ancak Ahmet'in 1043 numaralı nesneye erişim yetkisi olup olmadığını denetlemez (AuthZ yok)!
* **Sonuç:** Milyonlarca kişinin özel mesajı ve profili tek bir script ile saniyeler içinde kazınır (Scrape edilir).

> 🗣️ **Konuşmacı Notu:**  
> *"Bugün piyasadaki büyük veri sızıntılarının bir numaralı suçlusu BOLA'dır. Yazılımcı giriş kontrolünü yapar ama nesne seviyesinde 'Bu kullanıcı bu verinin gerçek sahibi mi?' sorusunu sormayı unutur. İşte bu yüzden yetkilendirme, veri gizliliğinin en kritik savunma hattıdır."*

---

## SLAYT 10: İki Altın İlke: Least Privilege & Zero Trust

Özel verileri kurşungeçirmez hale getirmek için endüstrinin kabul ettiği iki vazgeçilmez felsefe vardır:

### 1. Principle of Least Privilege (En Düşük Ayrıcalık İlkesi - PoLP):
* **Felsefe:** Bir kullanıcıya, servise, arka plan işlemine veya API'ye; yalnızca işini tamamlamasına yetecek **asgari izin** verilmelidir.
* **Kötü Uygulama:** Uygulamanın veritabanına `sa` (System Administrator) veya `root` yetkisiyle bağlanması.
* **Doğru Uygulama:** Mesajlaşma mikroservisi sadece `Messages` tablosunda `INSERT` ve `SELECT` yapabilmeli; `Users` tablosunu silememelidir (`DROP/DELETE` yasaklanmalıdır).

### 2. Zero Trust Mimarisi (Sıfır Güven):
* **Geleneksel Model (Kale ve Hendek):** "Dış ağ tehlikelidir, iç ağ güvenlidir. Duvarı aşan herkes içeride serbestçe dolaşabilir." *(Artık Çöktü!)*
* **Zero Trust Modeli:**
  * **"Never Trust, Always Verify" (Asla Güvenme, Daima Doğrula):**
  * İstek ister şirket içindeki yöneticiden, ister dışarıdan gelsin; her bir veri talebi ayrı ayrı kimlik doğrulamasına ve yetkilendirmeye tabi tutulur.
  * Ağ mikro-segmentlere bölünür. Bir sunucu ele geçirilse bile saldırgan diğer özel verilere sıçrayamaz (Lateral Movement engellenir).

> 🗣️ **Konuşmacı Notu:**  
> *"Eskiden şirketler etraflarına yüksek güvenlik duvarları örüp 'Biz içerideyiz, içerisi güvenli' derlerdi. Ancak içerideki bir çalışan oltalama linkine tıkladığında tüm kale fethediliyordu. Zero Trust diyor ki: İçerideki sunucuna dahi düşman gözüyle bak. Veriyi isteyen kim olursa olsun, her istekte yetkisini tekrar kontrol et ve ona bir damla fazladan yetki verme!"*

---

## SLAYT 11: Hukuki ve Etik Boyut: KVKK, GDPR ve "Privacy by Design"

Özel veriyi korumak sadece mühendislik başarısı değil; kanuni ve insani bir mecburiyettir.

### 1. Temel Regülasyon Standartları:
* **KVKK (Türkiye) & GDPR (Avrupa Birliği):**
  * **Açık Rıza İlkesi:** Kullanıcıdan habersiz veri toplanamaz.
  * **Veri Minimizasyonu:** "Kullanmadığın veriyi toplama ve saklama!" (Örn: Bir fener uygulaması kullanıcının konum verisini ve kişilerini isteyemez).
  * **Unutulma Hakkı (Right to be Forgotten):** Kullanıcı hesabını sildiğinde verileri veritabanından kalıcı olarak silinmeli veya anonimleştirilmelidir.

### 2. Privacy by Design (Tasarım Aşamasında Gizlilik):
* Güvenlik ve gizlilik, yazılım bittikten sonra eklenen bir yama değildir!
* Sistem mimarisi çizilirken daha ilk günden; şifreleme, yetkilendirme modelleri, log filtreleri ve maskeleme kodun genetiğine işlenmelidir.

> 🗣️ **Konuşmacı Notu:**  
> *"Bir yazılımcı olarak en büyük sorumluluğumuz şudur: İhtiyacımız olmayan veriyi toplamayacağız. Sakladığımız veriyi ise kendi ailemizin en mahrem sırrıymış gibi koruyacağız. Çünkü yasa gereği de etik olarak da o verilerin emanetçisiyiz."*

---

## SLAYT 12: Sonuç ve Eylem Planı (Takeaways)

Özel verilerin güvenliği için her mühendis ve sistem yöneticisinin cebine koyması gereken 5 altın kural:

1. **Şifreleme Yetmez, Yetkilendirme Şarttır:** Veriyi AES-256 ile şifreleseniz bile, API uç noktasında Authorization (AuthZ) kontrolü yapmazsanız veri sızar.
2. **CIA Triad Bir Bütündür:** Gizliliği korurken bütünlüğü veya erişilebilirliği feda edemezsiniz; dengeyi kurmak zorundasınız.
3. **Zero Trust ve Least Privilege Yaşam Tarzı Olmalıdır:** Kimseye fazladan yetki verilmemeli, her işlem tek tek onaylanmalıdır.
4. **Veri Minimizasyonu:** En güvenli veri, hiç toplanmamış ve saklanmamış olan veridir.
5. **Güvenlik Bir Ürün Değil, Süreçtir:** Statik güvenlik yoktur; sistemler düzenli olarak sızma testlerinden geçirilmeli ve güncellenmelidir.

---

### Soru & Cevap (Q&A)

*Dinlediğiniz için teşekkür ederiz.*  
*Sorularınız varsa yanıtlamaktan memnuniyet duyarız.*
