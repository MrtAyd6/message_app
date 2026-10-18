param(
    [string]$Mode,
    [switch]$Status,
    [switch]$InspectLast
)

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$ApiUrl = "http://localhost:5186/api"

function Show-Banner {
    Write-Host ""
    Write-Host "======================================================================" -ForegroundColor Cyan
    Write-Host "       [+] NovaChat Cryptographic & Security Controller CLI           " -ForegroundColor White
    Write-Host "======================================================================" -ForegroundColor Cyan
}

# Durum Sorgulama
if ($Status -or ($PSBoundParameters.Count -eq 0 -and [string]::IsNullOrEmpty($Mode))) {
    Show-Banner
    try {
        $res = Invoke-RestMethod -Uri "$ApiUrl/system/security" -Method Get
        Write-Host ""
        Write-Host "  [+] GUVENLIK DURUMU:" -ForegroundColor Yellow
        if ($res.encryptionEnabled) {
            Write-Host "      Mod:           " -NoNewline; Write-Host "[AKTIF] AES-256 (Sifreli Iletim)" -ForegroundColor Green
            Write-Host "      Algoritma:     " -NoNewline; Write-Host $res.algorithm -ForegroundColor Green
            Write-Host "      Aciklama:      " -NoNewline; Write-Host $res.message -ForegroundColor DarkGreen
        }
        else {
            Write-Host "      Mod:           " -NoNewline; Write-Host "[KAPALI] PLAINTEXT (Acik Iletim / Sifreleme Devre Disi)" -ForegroundColor Red
            Write-Host "      Algoritma:     " -NoNewline; Write-Host $res.algorithm -ForegroundColor Red
            Write-Host "      Aciklama:      " -NoNewline; Write-Host $res.message -ForegroundColor DarkYellow
        }
        Write-Host ""
    }
    catch {
        Write-Host "  [-] Hata: Sunucuya erisilemedi! ($($_.Exception.Message))" -ForegroundColor Red
    }
    return
}

# Mod Degistirme
if (![string]::IsNullOrEmpty($Mode)) {
    Show-Banner
    $targetMode = $Mode.ToLower()
    $enable = $true
    if ($targetMode -in @("plain", "plaintext", "raw", "0", "false", "off", "acik", "kapali")) {
        $enable = $false
    }
    elseif ($targetMode -in @("aes", "aes256", "1", "true", "on", "sifreli")) {
        $enable = $true
    }

    try {
        $res = Invoke-RestMethod -Uri "$ApiUrl/system/security?enabled=$($enable.ToString().ToLower())" -Method Post
        Write-Host ""
        if ($res.encryptionEnabled) {
            Write-Host "  [OK] SIFRELEME DEVREYE ALINDI (AES-256)!" -ForegroundColor Green
            Write-Host "      Mod:       " -NoNewline; Write-Host "AES-256-CBC Uctan Uca Sifreleme" -ForegroundColor Green
            Write-Host "      Istemciler:" -NoNewline; Write-Host " SignalR uzerinden tum Web ve Mobil istemcilere aninda yayinlandi." -ForegroundColor Cyan
            Write-Host "      Ag/DB:     " -NoNewline; Write-Host " Wireshark paketlerinde ve DB'de mesajlar Base64(IV + Ciphertext) olarak akacak." -ForegroundColor Gray
        }
        else {
            Write-Host "  [WARN] SIFRELEME DEVRE DISI BIRAKILDI (ANALIZ / SUNUM MODU)!" -ForegroundColor Red
            Write-Host "      Mod:       " -NoNewline; Write-Host "PLAINTEXT / Acik Metin Iletimi" -ForegroundColor Red
            Write-Host "      Istemciler:" -NoNewline; Write-Host " SignalR uzerinden tum Web ve Mobil istemcilere aninda yayinlandi." -ForegroundColor Cyan
            Write-Host "      Ag/DB:     " -NoNewline; Write-Host " Wireshark paketlerinde ve DB'de mesajlar dogrudan okunabilir acik metin olarak akacak." -ForegroundColor DarkYellow
        }
        Write-Host ""
    }
    catch {
        Write-Host "  [-] Hata: Guvenlik modu degistirilemedi! ($($_.Exception.Message))" -ForegroundColor Red
    }
    return
}

# Son Mesaji Analiz Etme
if ($InspectLast) {
    Show-Banner
    Write-Host ""
    Write-Host "  [+] SON MESAJIN PAKET VE KRIPTOGRAFI ANALIZI:" -ForegroundColor Yellow
    try {
        $msg = Invoke-RestMethod -Uri "$ApiUrl/system/last-message" -Method Get
        if ($null -eq $msg -or $null -eq $msg.content) {
            Write-Host "      Veritabaninda henuz incelenecek mesaj bulunmuyor." -ForegroundColor Gray
            return
        }

        Write-Host "      Mesaj ID:     #$($msg.id)" -ForegroundColor Cyan
        Write-Host "      Gonderen:     $($msg.senderUsername) (ID: $($msg.senderId))" -ForegroundColor White
        Write-Host "      Alici:        $($msg.receiverUsername) (ID: $($msg.receiverId))" -ForegroundColor White
        Write-Host "      Zaman (UTC):  $($msg.timestamp)" -ForegroundColor Gray
        Write-Host "----------------------------------------------------------------------" -ForegroundColor DarkGray

        $rawContent = [string]$msg.content
        $isAes = $false
        $combinedBytes = $null

        try {
            $combinedBytes = [Convert]::FromBase64String($rawContent)
            if ($combinedBytes.Length -gt 16 -and (($combinedBytes.Length - 16) % 16 -eq 0)) {
                $isAes = $true
            }
        }
        catch {
            $isAes = $false
        }

        if ($isAes) {
            Write-Host "  [LOCK] TESPIT: AES-256-CBC SIFRELI PAKET" -ForegroundColor Green
            Write-Host "      Veritabanindaki Ham Paket (Base64):" -ForegroundColor Gray
            Write-Host "      $rawContent" -ForegroundColor Cyan
            Write-Host ""

            # 1. IV (Ilk 16 byte)
            $ivBytes = [byte[]]::new(16)
            [Array]::Copy($combinedBytes, 0, $ivBytes, 0, 16)
            $ivHex = ($ivBytes | ForEach-Object { $_.ToString("X2") }) -join " "
            Write-Host "      [1] Rastgele Baslatma Vektoru (IV - 16 Bytes / 128-bit):" -ForegroundColor Yellow
            Write-Host "          HEX: $ivHex" -ForegroundColor Gray

            # 2. Key Derivation (SHA-256)
            $minId = [Math]::Min([int]$msg.senderId, [int]$msg.receiverId)
            $maxId = [Math]::Max([int]$msg.senderId, [int]$msg.receiverId)
            $seedStr = "NovaChat_AES256_Salt_${minId}_${maxId}"
            $sha256 = [System.Security.Cryptography.SHA256]::Create()
            $keyBytes = $sha256.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($seedStr))
            $keyHex = ($keyBytes | ForEach-Object { $_.ToString("X2") }) -join " "
            Write-Host "      [2] SHA-256 Ile Turetilmis Oturum Anahtari (Key - 32 Bytes / 256-bit):" -ForegroundColor Yellow
            Write-Host "          Tohum: $seedStr" -ForegroundColor DarkGray
            Write-Host "          HEX:   $keyHex" -ForegroundColor Gray

            # 3. Ciphertext
            $cipherLen = $combinedBytes.Length - 16
            $cipherBytes = [byte[]]::new($cipherLen)
            [Array]::Copy($combinedBytes, 16, $cipherBytes, 0, $cipherLen)
            $cipherHex = ($cipherBytes | ForEach-Object { $_.ToString("X2") }) -join " "
            Write-Host "      [3] Sifreli Bloklar (Ciphertext - $cipherLen Bytes):" -ForegroundColor Yellow
            Write-Host "          HEX: $cipherHex" -ForegroundColor Gray

            # 4. Decrypt
            $aes = [System.Security.Cryptography.Aes]::Create()
            $aes.Mode = [System.Security.Cryptography.CipherMode]::CBC
            $aes.Padding = [System.Security.Cryptography.PaddingMode]::PKCS7
            $aes.Key = $keyBytes
            $aes.IV = $ivBytes
            $decryptor = $aes.CreateDecryptor()
            $plainBytes = $decryptor.TransformFinalBlock($cipherBytes, 0, $cipherBytes.Length)
            $plainText = [System.Text.Encoding]::UTF8.GetString($plainBytes)

            Write-Host ""
            Write-Host "  [UNLOCK] KRIPTOGRAFIK DESIFRELEME SONUCU (PLAINTEXT):" -ForegroundColor Green
            Write-Host "      `"$plainText`"" -ForegroundColor White -BackgroundColor DarkGreen
        }
        else {
            Write-Host "  [WARN] TESPIT: ACIK METIN (PLAINTEXT / UNENCRYPTED) PAKET" -ForegroundColor Red
            Write-Host "      Veritabanindaki ve Agdaki Acik Veri:" -ForegroundColor Gray
            Write-Host "      `"$rawContent`"" -ForegroundColor Red -BackgroundColor DarkRed
            Write-Host ""
            Write-Host "      UYARI: Mesaj paketleri hicbir sifreleme uygulanmadan aktarilmistir." -ForegroundColor DarkYellow
            Write-Host "      Wireshark ag dinleyicisi (Sniffer) bu mesaji dogrudan yakalayabilir!" -ForegroundColor DarkYellow
        }
        Write-Host ""
    }
    catch {
        Write-Host "  [-] Hata: Mesaj analizi yapilamadi! ($($_.Exception.Message))" -ForegroundColor Red
    }
}
