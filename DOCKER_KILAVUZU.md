# NovaChat - Docker ile Tek Komutta Kurulum Kılavuzu

Bu proje, herhangi bir başka bilgisayarda (Windows, macOS veya Linux) hiçbir ek yazılım (PostgreSQL, .NET 9 SDK vb.) yüklemeye gerek kalmadan **Docker** ile saniyeler içinde çalıştırılacak şekilde konteynerize edilmiştir.

---

## 🚀 Hızlı Başlangıç (1 Adımda Çalıştırma)

### Gereksinim:
* Bilgisayarda yalnızca [Docker Desktop](https://www.docker.com/products/docker-desktop/)'ın kurulu ve açık olması yeterlidir.

### Başlatma:
* **Windows Kullanıcıları:**  
  Klasördeki `start_docker.bat` dosyasına **çift tıklayın**.
* **Terminalden (Tüm İşletim Sistemleri):**
  ```bash
  docker compose up -d --build
  ```

---

## 🌐 Açılan Servisler ve Portlar

Docker Compose çalıştığı anda aşağıdaki tüm servisler otomatik olarak ayağa kalkar:

| Servis Adı | Açıklama | Erişim Adresi / Port | Bilgiler |
| :--- | :--- | :--- | :--- |
| **Web Arayüzü** | NovaChat Web Mesajlaşma Arayüzü (Nginx) | [http://localhost:3000](http://localhost:3000) | Doğrudan tarayıcıdan girip mesajlaşabilirsiniz |
| **.NET 9 API & SignalR** | Ana Sunucu ve Canlı Soket Omurgası | [http://localhost:5186](http://localhost:5186) | WebSocket / SignalR: `/chatHub` |
| **Swagger UI** | Canlı API Test ve Dokümantasyon Ekranı | [http://localhost:5186/swagger](http://localhost:5186/swagger) | Tüm uç noktaları test etme |
| **pgAdmin 4** | Web Tabanlı Veritabanı İzleme Paneli | [http://localhost:5050](http://localhost:5050) | **E-posta:** `admin@novachat.com`<br>**Şifre:** `admin123` |
| **PostgreSQL 16** | Veritabanı Motoru | `localhost:5432` | **DB:** `ChatAppDb`<br>**User:** `postgres`<br>**Pass:** `7350` |

---

## 🔄 Otomatik Veritabanı Kurulumu (Auto-Migration)

Karşı bilgisayarda veritabanı boş olsa bile:
* Sunucu (.NET API) ilk ayağa kalktığında PostgreSQL konteynerinin hazır olmasını bekler.
* `AppDbContext.Database.Migrate()` otomatik olarak devreye girer.
* `Users` ve `Messages` tablolarını, indeksleri ve ilişkileri **sıfırdan kendisi oluşturur**.
* Elle veritabanı açma veya SQL scripti çalıştırma ihtiyacı **yoktur**.

---

## 🛑 Sistemi Durdurma

* **Windows:** `stop_docker.bat` dosyasına çift tıklayın.
* **Terminalden:**
  ```bash
  docker compose down
  ```
  *(Veriler `postgres_data` isimli Docker biriminde (volume) kalıcı olarak saklanır, kapatıp açtığınızda mesajlarınız kaybolmaz.)*

---

## 📱 Android Uygulaması ile Bağlantı

Konteyner ayağa kalktığında bilgisayarınızın yerel IP adresinden (örn: `192.168.1.X:5186`) Android telefon veya emülatörden doğrudan bağlanabilir, Web istemcisiyle mobil istemci arasında şifreli mesajlaşabilirsiniz.
