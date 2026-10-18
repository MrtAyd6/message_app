@echo off
chcp 65001 >nul
echo ===================================================
echo   NovaChat .NET 9 & PostgreSQL Sunucusu Baslatiliyor
echo ===================================================

:: PostgreSQL 18 kontrolu ve baslatilmasi
"C:\Program Files\PostgreSQL\18\bin\pg_ctl.exe" status -D "C:\Program Files\PostgreSQL\18\data" >nul 2>&1
if %errorlevel% neq 0 (
    echo [i] PostgreSQL servisi baslatiliyor...
    "C:\Program Files\PostgreSQL\18\bin\pg_ctl.exe" start -D "C:\Program Files\PostgreSQL\18\data" -w
) else (
    echo [OK] PostgreSQL servisi calisiyor.
)

:: Server klasorune gecip dotnet run calistirma
echo [i] .NET 9 Server baslatiliyor (http://localhost:5186)...
cd /d "%~dp0Server"
dotnet run

pause
