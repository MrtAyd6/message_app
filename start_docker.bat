@echo off
chcp 65001 > nul
title NovaChat Docker Baslatici

echo ======================================================================
echo           NovaChat - Docker Sistemi Baslatiliyor...
echo ======================================================================
echo.

where docker >nul 2>nul
if %errorlevel% neq 0 (
    echo [HATA] Docker bulunamadi! Lutfen bilgisayariniza Docker Desktop kurun.
    echo Indirme linki: https://www.docker.com/products/docker-desktop/
    echo.
    pause
    exit /b 1
)

echo [*] Konteynerler insa ediliyor ve arka planda ayaga kaldiriliyor...
docker compose up -d --build

if %errorlevel% equ 0 (
    echo.
    echo ======================================================================
    echo  [+] SISTEM BASARIYLA AYAGA KALDIRILDI!
    echo ======================================================================
    echo  1. Web Mesajlasma Arayuzu:    http://localhost:3000
    echo  2. .NET 9 API & SignalR Hub:   http://localhost:5186
    echo  3. Swagger API Test Dokumani:  http://localhost:5186/swagger
    echo  4. pgAdmin Veritabani Paneli:  http://localhost:5050
    echo     (Giris: admin@novachat.com / admin123)
    echo  5. PostgreSQL Veritabani Portu: 5432 (Kullanici: postgres / Sifre: 7350)
    echo ======================================================================
    echo.
    echo [*] Tarayicida Web arayuzu aciliyor...
    start http://localhost:3000
) else (
    echo.
    echo [!] Bir hata olustu. Docker Desktop uygulamasinin calistigindan emin olun.
)

pause
