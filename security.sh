#!/usr/bin/env bash
# ======================================================================
# NovaChat - Linux Cryptographic & Security Controller CLI
#
# Kullanim:
#   chmod +x security.sh
#   ./security.sh -Status                    # Durum sorgula
#   ./security.sh -Mode plaintext            # Sifrelemeyi kapat (Acik iletim)
#   ./security.sh -Mode aes256               # AES-256'yi aktif et
#   ./security.sh -InspectLast               # Son paketi kriptografik incele
# ======================================================================

API_URL="${API_URL:-http://localhost:5186/api}"

# Banner
show_banner() {
    echo ""
    echo -e "\033[1;36m======================================================================\033[0m"
    echo -e "\033[1;37m       [+] NovaChat Cryptographic & Security Controller CLI (Linux)   \033[0m"
    echo -e "\033[1;36m======================================================================\033[0m"
}

MODE=""
ACTION="STATUS"

while [[ $# -gt 0 ]]; do
    case "$1" in
        -Status|--status|-s)
            ACTION="STATUS"
            shift
            ;;
        -InspectLast|--inspect|-i)
            ACTION="INSPECT"
            shift
            ;;
        -Mode|--mode|-m)
            ACTION="MODE"
            MODE="$2"
            shift 2
            ;;
        plaintext|plain|kapali|off|raw)
            ACTION="MODE"
            MODE="plaintext"
            shift
            ;;
        aes|aes256|aktif|on|sifreli)
            ACTION="MODE"
            MODE="aes256"
            shift
            ;;
        *)
            shift
            ;;
    esac
done

python3 -c "
import urllib.request, urllib.parse, json, sys, base64, hashlib
from Crypto.Cipher import AES 2>/dev/null or sys

API_URL = '$API_URL'
ACTION = '$ACTION'
MODE = '$MODE'.lower()

CYAN = '\033[1;36m'
WHITE = '\033[1;37m'
GREEN = '\033[1;32m'
RED = '\033[1;31m'
YELLOW = '\033[1;33m'
GRAY = '\033[0;90m'
DARK_GREEN = '\033[0;32m'
DARK_YELLOW = '\033[0;33m'
RESET = '\033[0m'

def banner():
    print('')
    print(f'{CYAN}======================================================================{RESET}')
    print(f'{WHITE}       [+] NovaChat Cryptographic & Security Controller CLI (Linux)   {RESET}')
    print(f'{CYAN}======================================================================{RESET}')

banner()

if ACTION == 'STATUS':
    try:
        with urllib.request.urlopen(f'{API_URL}/system/security', timeout=3) as r:
            res = json.loads(r.read().decode('utf-8'))
        print(f'\n  {YELLOW}[+] GUVENLIK DURUMU:{RESET}')
        enc = res.get('encryptionEnabled', False)
        algo = res.get('algorithm', '')
        msg = res.get('message', '')
        if enc:
            print(f'      Mod:           {GREEN}[AKTIF] AES-256 (Sifreli Iletim){RESET}')
            print(f'      Algoritma:     {GREEN}{algo}{RESET}')
            print(f'      Aciklama:      {DARK_GREEN}{msg}{RESET}')
        else:
            print(f'      Mod:           {RED}[KAPALI] PLAINTEXT (Acik Iletim / Sifreleme Devre Disi){RESET}')
            print(f'      Algoritma:     {RED}{algo}{RESET}')
            print(f'      Aciklama:      {DARK_YELLOW}{msg}{RESET}')
        print('')
    except Exception as e:
        print(f'  {RED}[-] Hata: Sunucuya erisilemedi! ({e}){RESET}')

elif ACTION == 'MODE':
    enable = True
    if MODE in ['plain', 'plaintext', 'raw', '0', 'false', 'off', 'acik', 'kapali']:
        enable = False
    elif MODE in ['aes', 'aes256', '1', 'true', 'on', 'sifreli']:
        enable = True

    try:
        url = f'{API_URL}/system/security?enabled={\"true\" if enable else \"false\"}'
        req = urllib.request.Request(url, data=b'', method='POST')
        with urllib.request.urlopen(req, timeout=3) as r:
            res = json.loads(r.read().decode('utf-8'))
        print('')
        if res.get('encryptionEnabled'):
            print(f'  {GREEN}[OK] SIFRELEME DEVREYE ALINDI (AES-256)!{RESET}')
            print(f'      Mod:       {GREEN}AES-256-CBC Uctan Uca Sifreleme{RESET}')
            print(f'      Istemciler:{CYAN} SignalR uzerinden tum Web ve Mobil istemcilere aninda yayinlandi.{RESET}')
            print(f'      Ag/DB:     {GRAY} Wireshark paketlerinde ve DB\'de mesajlar Base64(IV + Ciphertext) olarak akacak.{RESET}')
        else:
            print(f'  {RED}[WARN] SIFRELEME DEVRE DISI BIRAKILDI (ANALIZ / SUNUM MODU)!{RESET}')
            print(f'      Mod:       {RED}PLAINTEXT (Acik Metin / Ham Iletim){RESET}')
            print(f'      Istemciler:{YELLOW} SignalR uzerinden tum istemcilere acik iletim bildirildi.{RESET}')
            print(f'      Ag/DB:     {RED} Wireshark ve veritabaninda kullanicinin yazdigi mesajlar BIREBIR OKUNABILIR.{RESET}')
        print('')
    except Exception as e:
        print(f'  {RED}[-] Hata: Mod degistirilemedi! ({e}){RESET}')

elif ACTION == 'INSPECT':
    try:
        with urllib.request.urlopen(f'{API_URL}/system/last-message', timeout=3) as r:
            res = json.loads(r.read().decode('utf-8'))
        msg = res.get('message')
        if not msg:
            print(f'\n  {YELLOW}[!] Veritabaninda incelenecek mesaj bulunamadi.{RESET}\n')
            sys.exit(0)

        raw = str(msg.get('content', ''))
        sender_id = msg.get('senderId', 0)
        receiver_id = msg.get('receiverId', 0)
        sender_user = msg.get('senderUsername', '?')
        receiver_user = msg.get('receiverUsername', '?')
        ts = msg.get('timestamp', '')

        print(f'\n  {YELLOW}[+] SON GONDERILEN PAKETIN KRIPTOGRAFIK INCELEMESI:{RESET}')
        print(f'  {GRAY}----------------------------------------------------------------------{RESET}')
        print(f'  ID:              {msg.get(\"id\")}')
        print(f'  Zaman:           {ts}')
        print(f'  Iletim Akisi:    {CYAN}{sender_user} (ID:{sender_id})  ===>  {receiver_user} (ID:{receiver_id}){RESET}')
        print(f'  DB / Ag Verisi:  {WHITE}{raw}{RESET}')

        is_aes = False
        raw_bytes = b''
        try:
            raw_bytes = base64.b64decode(raw)
            if len(raw_bytes) > 16 and (len(raw_bytes) - 16) % 16 == 0:
                is_aes = True
        except:
            pass

        print(f'  {GRAY}----------------------------------------------------------------------{RESET}')
        if is_aes:
            iv = raw_bytes[:16]
            cipher = raw_bytes[16:]
            min_id = min(sender_id, receiver_id)
            max_id = max(sender_id, receiver_id)
            salt = f'NovaChat_AES256_Salt_{min_id}_{max_id}'
            key = hashlib.sha256(salt.encode('utf-8')).digest()

            print(f'  {GREEN}[GUVENLIK]:       [AES-256 SIFRELI VERI TESPIT EDILDI]{RESET}')
            print(f'  Paket Boyutu:     {len(raw_bytes)} byte (16 byte IV + {len(cipher)} byte Sifreli Blok)')
            print(f'  IV (Nonce):       {YELLOW}{iv.hex()}{RESET}')
            print(f'  Turetilmis Key:   {GRAY}{key.hex()}{RESET}')
            print(f'  Ciphertext (Hex): {CYAN}{cipher.hex()}{RESET}')

            # Decrypt test
            try:
                from Crypto.Cipher import AES
                c = AES.new(key, AES.MODE_CBC, iv)
                dec = c.decrypt(cipher)
                pad = dec[-1]
                plain = dec[:-pad].decode('utf-8')
                print(f'  Cozulen Metin:    {WHITE}\"{plain}\"{RESET}')
            except:
                pass
            print(f'  Wireshark Etkisi: {GREEN}Saldirgan agi dinlese bile yalnizca rastgele anlamsiz byte\'lar gorur.{RESET}')
        else:
            print(f'  {RED}[GUVENLIK]:       [TEHLIKE! ACIK METIN / PLAINTEXT TESPIT EDILDI]{RESET}')
            print(f'  Mesaj Icerigi:    {RED}\"{raw}\"{RESET}')
            print(f'  Wireshark Etkisi: {RED}Saldirgan tcp.port==5186 filtresiyle bu mesaji dogrudan okuyabilir!{RESET}')
        print(f'  {GRAY}----------------------------------------------------------------------{RESET}\n')
    except Exception as e:
        print(f'  {RED}[-] Hata: Son paket alinamadi! ({e}){RESET}')
"
