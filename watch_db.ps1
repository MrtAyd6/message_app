# ======================================================================
# NovaChat - PostgreSQL Canli Veritabani ve Guvenlik Izleme Konsolu
# Bu betik PostgreSQL ChatAppDb veritabanina yazilan mesajlari anlik olarak
# izler ve sifreli (AES-256) veya acik metin (PLAINTEXT) olarak renklendirir.
#
# Kullanim:
#   .\watch_db.ps1
#   .\watch_db.ps1 -Once
# ======================================================================

param(
    [int]$IntervalSeconds = 2,
    [int]$Limit = 12,
    [switch]$Once
)

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$ApiUrl = "http://localhost:5186/api"

Write-Host "NovaChat Canli Veritabani Monitoru Baslatiliyor..." -ForegroundColor Cyan

while ($true) {
    try {
        $secStatus = Invoke-RestMethod -Uri "$ApiUrl/system/security" -Method Get -ErrorAction Stop
        $messages = Invoke-RestMethod -Uri "$ApiUrl/system/messages?limit=$Limit" -Method Get -ErrorAction Stop

        Clear-Host
        Write-Host "==========================================================================================" -ForegroundColor Cyan
        Write-Host "            [+] NovaChat CANLI VERITABANI VE GUVENLIK IZLEME PANELI                       " -ForegroundColor White
        Write-Host "==========================================================================================" -ForegroundColor Cyan

        Write-Host " [Veritabani]: " -NoNewline; Write-Host "PostgreSQL (ChatAppDb.Messages)" -ForegroundColor Green -NoNewline
        Write-Host "  |  [Yenileme]: " -NoNewline; Write-Host "${IntervalSeconds}s" -ForegroundColor DarkGray -NoNewline
        Write-Host "  |  [Cikis]: " -NoNewline; Write-Host "Ctrl+C" -ForegroundColor DarkYellow

        Write-Host " [Sifreleme Modu]: " -NoNewline
        if ($secStatus.encryptionEnabled) {
            Write-Host "[AKTIF] AES-256 (Uctan Uca Sifreli Iletim)" -ForegroundColor Green
        }
        else {
            Write-Host "[KAPALI] PLAINTEXT / ACIK ILETIM (Sifreleme Devre Disi - Wireshark Acik Okuma)" -ForegroundColor Red
        }
        Write-Host "------------------------------------------------------------------------------------------" -ForegroundColor DarkGray

        $headerText = "{0,-5} | {1,-8} | {2,-24} | {3,-12} | {4}" -f "ID", "SAAT", "GONDEREN -> ALICI", "DURUM", "VERITABANINDAKI MESAJ ICERIGI"
        Write-Host $headerText -ForegroundColor Yellow
        Write-Host "------------------------------------------------------------------------------------------" -ForegroundColor DarkGray

        if ($null -eq $messages -or $messages.Count -eq 0) {
            Write-Host "  Henuz veritabaninda kayitli mesaj bulunmuyor." -ForegroundColor DarkGray
        }
        else {
            foreach ($m in $messages) {
                $raw = [string]$m.content
                $isAes = $false
                try {
                    $bytes = [Convert]::FromBase64String($raw)
                    if ($bytes.Length -gt 16 -and (($bytes.Length - 16) % 16 -eq 0)) {
                        $isAes = $true
                    }
                }
                catch {
                    $isAes = $false
                }

                $timeStr = ""
                try {
                    $dt = [DateTime]::Parse($m.timestamp)
                    $timeStr = $dt.ToString("HH:mm:ss")
                }
                catch {
                    $timeStr = "N/A"
                }

                $flow = "$($m.senderUsername) -> $($m.receiverUsername)"
                if ($flow.Length -gt 24) { $flow = $flow.Substring(0, 21) + "..." }

                if ($isAes) {
                    $prefix = "{0,-5} | {1,-8} | {2,-24} | " -f $m.id, $timeStr, $flow
                    Write-Host $prefix -NoNewline -ForegroundColor Gray
                    Write-Host "[AES-256]   | " -NoNewline -ForegroundColor Green
                    Write-Host $raw -ForegroundColor Cyan
                }
                else {
                    $prefix = "{0,-5} | {1,-8} | {2,-24} | " -f $m.id, $timeStr, $flow
                    Write-Host $prefix -NoNewline -ForegroundColor Gray
                    Write-Host "[PLAINTEXT] | " -NoNewline -ForegroundColor Red
                    Write-Host "`"$raw`"" -ForegroundColor Red -BackgroundColor Black
                }
            }
        }

        Write-Host "------------------------------------------------------------------------------------------" -ForegroundColor DarkGray
        Write-Host " Canli akis dinleniyor... Yeni mesaj gonderildiginde tablo aninda guncellenir." -ForegroundColor DarkCyan
    }
    catch {
        Write-Host "[-] Sunucu veya Veritabani baglantisi bekleniyor... ($($_.Exception.Message))" -ForegroundColor Red
    }

    if ($Once) { break }
    Start-Sleep -Seconds $IntervalSeconds
}
