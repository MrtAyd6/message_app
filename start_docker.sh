#!/bin/bash
echo "======================================================================"
echo "          NovaChat - Docker Sistemi Baslatiliyor..."
echo "======================================================================"

if ! command -v docker &> /dev/null; then
    echo "[HATA] Docker bulunamadi! Lutfen Docker kurun."
    exit 1
fi

docker compose up -d --build

if [ $? -eq 0 ]; then
    echo ""
    echo "======================================================================"
    echo " [+] SISTEM BASARIYLA AYAGA KALDIRILDI!"
    echo "======================================================================"
    echo " 1. Web Mesajlasma Arayuzu:    http://localhost:3000"
    echo " 2. .NET 9 API & SignalR Hub:   http://localhost:5186"
    echo " 3. Swagger API Test Dokumani:  http://localhost:5186/swagger"
    echo " 4. pgAdmin Veritabani Paneli:  http://localhost:5050"
    echo "    (Giris: admin@novachat.com / admin123)"
    echo " 5. PostgreSQL Veritabani Portu: 5432 (Kullanici: postgres / Sifre: 7350)"
    echo "======================================================================"
fi
