@echo off
chcp 65001 > nul
title NovaChat Docker Durdurucu

echo ======================================================================
echo           NovaChat - Docker Konteynerleri Durduruluyor...
echo ======================================================================
echo.

docker compose down

echo.
echo [+] Tum servisler basariyla durduruldu.
pause
