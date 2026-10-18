#!/usr/bin/env bash
# ======================================================================
# NovaChat - Linux Canli Veritabani ve Sifreleme Izleme Konsolu
# Bu betik Linux sistemlerde PostgreSQL ChatAppDb mesajlarini anlik izler.
#
# Kullanim:
#   chmod +x watch_db.sh
#   ./watch_db.sh
# ======================================================================

API_URL="${API_URL:-http://localhost:5186/api}"
INTERVAL=2
LIMIT=12

# Tek seferlik calisma kontrolu
ONCE=false
if [ "$1" == "--once" ] || [ "$1" == "-Once" ]; then
    ONCE=true
fi

echo -e "\033[1;36mNovaChat Canli Veritabani Monitoru (Linux) Baslatiliyor...\033[0m"

while true; do
    python3 -c "
import urllib.request, json, sys, base64
from datetime import datetime

API_URL = '$API_URL'
LIMIT = $LIMIT

# Renkler
CYAN = '\033[1;36m'
WHITE = '\033[1;37m'
GREEN = '\033[1;32m'
RED = '\033[1;31m'
YELLOW = '\033[1;33m'
GRAY = '\033[0;90m'
DARK_CYAN = '\033[0;36m'
RESET = '\033[0m'

try:
    with urllib.request.urlopen(f'{API_URL}/system/security', timeout=2) as r:
        sec = json.loads(r.read().decode('utf-8'))
    with urllib.request.urlopen(f'{API_URL}/system/messages?limit={LIMIT}', timeout=2) as r:
        messages = json.loads(r.read().decode('utf-8'))
except Exception as e:
    print(f'{RED}[-] Sunucu baglantisi bekleniyor... ({e}){RESET}')
    sys.exit(0)

# Ekrani temizle
sys.stdout.write('\033[2J\033[H')

print(f'{CYAN}=========================================================================================={RESET}')
print(f'{WHITE}            [+] NovaChat CANLI VERITABANI VE GUVENLIK IZLEME PANELI (Linux)               {RESET}')
print(f'{CYAN}=========================================================================================={RESET}')
print(f' {WHITE}[Veritabani]:{RESET} {GREEN}PostgreSQL (ChatAppDb.Messages){RESET}  |  {GRAY}[Yenileme]: ${INTERVAL}s{RESET}  |  {YELLOW}[Cikis]: Ctrl+C{RESET}')

enc = sec.get('encryptionEnabled', False)
if enc:
    print(f' {WHITE}[Sifreleme Modu]:{RESET} {GREEN}[AKTIF] AES-256 (Uctan Uca Sifreli Iletim){RESET}')
else:
    print(f' {WHITE}[Sifreleme Modu]:{RESET} {RED}[KAPALI] PLAINTEXT / ACIK ILETIM (Sifreleme Devre Disi - Wireshark Acik Okuma){RESET}')

print(f'{GRAY}------------------------------------------------------------------------------------------{RESET}')
header = f'{\"ID\":<5} | {\"SAAT\":<8} | {\"GONDEREN -> ALICI\":<24} | {\"DURUM\":<12} | VERITABANINDAKI MESAJ ICERIGI'
print(f'{YELLOW}{header}{RESET}')
print(f'{GRAY}------------------------------------------------------------------------------------------{RESET}')

if not messages:
    print(f'{GRAY}  Henuz veritabaninda kayitli mesaj bulunmuyor.{RESET}')
else:
    for m in messages:
        raw = str(m.get('content', ''))
        is_aes = False
        try:
            raw_bytes = base64.b64decode(raw)
            if len(raw_bytes) > 16 and (len(raw_bytes) - 16) % 16 == 0:
                is_aes = True
        except:
            is_aes = False

        time_str = 'N/A'
        ts = m.get('timestamp')
        if ts:
            try:
                dt = datetime.fromisoformat(ts.replace('Z', '+00:00'))
                time_str = dt.strftime('%H:%M:%S')
            except:
                time_str = str(ts)[11:19]

        sender = m.get('senderUsername', '?')
        receiver = m.get('receiverUsername', '?')
        flow = f'{sender} -> {receiver}'
        if len(flow) > 24:
            flow = flow[:21] + '...'

        mid = m.get('id', 0)
        prefix = f'{mid:<5} | {time_str:<8} | {flow:<24} | '

        if is_aes:
            print(f'{GRAY}{prefix}{RESET}{GREEN}[AES-256]   | {RESET}{CYAN}{raw}{RESET}')
        else:
            print(f'{GRAY}{prefix}{RESET}{RED}[PLAINTEXT] | \"{raw}\"{RESET}')

print(f'{GRAY}------------------------------------------------------------------------------------------{RESET}')
print(f'{DARK_CYAN} Canli akis dinleniyor... Yeni mesaj gonderildiginde tablo aninda guncellenir.{RESET}')
" 2>/dev/null

    if [ "$ONCE" = true ]; then
        break
    fi
    sleep $INTERVAL
done
