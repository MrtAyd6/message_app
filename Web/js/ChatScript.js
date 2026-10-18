//-- Ayarlar ve Hafıza Değişkenleri --//
const API_BASE_URL = "http://localhost:5186/api";
const HUB_URL = "http://localhost:5186/chatHub";

const token = sessionStorage.getItem("jwtToken");
const myUsername = sessionStorage.getItem("username");

let connection = null;      // SignalR motoru
let selectedUser = null;    // Tıklanan kişi
let usersList = [];         // Kişilerin listesi
let myUserId = parseInt(sessionStorage.getItem("userId") || "0", 10);
let isEncryptionEnabled = true; // Güvenlik kalkanı (AES-256 vs Düz Metin)

if (!token) {
    window.location.replace("Auth.html");
}

document.addEventListener("DOMContentLoaded", async () => {
    const profileElement = document.getElementById("myProfileName");
    if (profileElement && myUsername) {
        profileElement.innerText = myUsername;
    }

    if (!myUserId || myUserId === 0) {
        await fetchMyProfile();
    }

    await fetchSecurityStatus();
    await fetchUsers();
    setupSignalR();
    setupMessageSending();
    setupSearchFilter();
    setupLogout();
});

//-- Sistem Güvenlik Durumunu Çek --//
async function fetchSecurityStatus() {
    try {
        const res = await fetch(`${API_BASE_URL}/system/security`);
        if (res.ok) {
            const data = await res.json();
            isEncryptionEnabled = data.encryptionEnabled !== undefined ? data.encryptionEnabled : (data.isEncryptionEnabled !== undefined ? data.isEncryptionEnabled : true);
            updateSecurityBadge(isEncryptionEnabled);
        }
    } catch (e) {
        console.error("Güvenlik durumu alınamadı:", e);
    }
}

function updateSecurityBadge(enabled) {
    const badge = document.getElementById("securityBadge");
    if (!badge) return;
    if (enabled) {
        badge.className = "security-badge";
        badge.innerHTML = `<i class="fa-solid fa-shield-halved"></i> <span>AES-256 Aktif</span>`;
        badge.title = "Uçtan Uca AES-256 Şifreleme Devrede (Güvenli)";
    } else {
        badge.className = "security-badge warning";
        badge.innerHTML = `<i class="fa-solid fa-triangle-exclamation"></i> <span>Açık İletim (Düz Metin)</span>`;
        badge.title = "Şifreleme Kapalı! Paketler Ağda Açık Metin Olarak İletiliyor";
    }
}

//-- Kendi Profilini ve ID'sini Çek --//
async function fetchMyProfile() {
    try {
        const response = await fetch(`${API_BASE_URL}/auth/me`, {
            headers: { "Authorization": `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            if (data.id) {
                myUserId = parseInt(data.id, 10);
                sessionStorage.setItem("userId", String(myUserId));
            }
        }
    } catch (e) {
        console.error("Profil ID'si alınamadı:", e);
    }
}

//-- AES-256 Kriptografik Fonksiyonlar --//

// İki kullanıcı ID'sinden deterministik 256-bit oturum anahtarı türet
function getConversationKey(userId1, userId2) {
    const minId = Math.min(userId1, userId2);
    const maxId = Math.max(userId1, userId2);
    const seed = `NovaChat_AES256_Salt_${minId}_${maxId}`;
    return CryptoJS.SHA256(seed);
}

// AES-256-CBC Şifreleme (Rastgele 16 Byte IV + Şifreli Metin -> Base64)
function encryptAES256(plainText, partnerId) {
    try {
        if (!myUserId || !partnerId || typeof CryptoJS === "undefined") return plainText;
        const key = getConversationKey(myUserId, partnerId);
        const iv = CryptoJS.lib.WordArray.random(16);
        const encrypted = CryptoJS.AES.encrypt(plainText, key, {
            iv: iv,
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7
        });
        const combined = iv.clone().concat(encrypted.ciphertext);
        return CryptoJS.enc.Base64.stringify(combined);
    } catch (e) {
        console.error("AES-256 Şifreleme Hatası:", e);
        return plainText;
    }
}

// AES-256-CBC Deşifreleme (Base64 -> IV + Şifreli Metin -> Düz Metin)
function decryptAES256(cipherBase64, partnerId) {
    try {
        if (!cipherBase64 || typeof cipherBase64 !== "string" || typeof CryptoJS === "undefined") return cipherBase64;
        if (!myUserId || !partnerId) return cipherBase64;

        const combined = CryptoJS.enc.Base64.parse(cipherBase64);
        if (combined.sigBytes <= 16) return cipherBase64; // Eski düz metin kontrolü

        const key = getConversationKey(myUserId, partnerId);
        const ivWords = combined.words.slice(0, 4);
        const iv = CryptoJS.lib.WordArray.create(ivWords, 16);

        const cipherWords = combined.words.slice(4);
        const cipherBytes = combined.sigBytes - 16;
        const ciphertext = CryptoJS.lib.WordArray.create(cipherWords, cipherBytes);

        const decrypted = CryptoJS.AES.decrypt({ ciphertext: ciphertext }, key, {
            iv: iv,
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7
        });
        const result = decrypted.toString(CryptoJS.enc.Utf8);
        return result || cipherBase64;
    } catch (e) {
        return cipherBase64; // Çözülemezse (örneğin eski düz metin mesajlar) olduğu gibi göster
    }
}

//-- Kullanıcıları Çek --//
async function fetchUsers() {
    try {
        const response = await fetch(`${API_BASE_URL}/users`, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        if (response.ok) {
            usersList = await response.json();
            renderUserList(usersList);
        } else if (response.status === 401) {
            sessionStorage.clear();
            window.location.replace("Auth.html");
        }
    } catch (error) {
        console.error("Kişiler alınamadı:", error);
        const chatListElement = document.getElementById("chatList");
        if (chatListElement) {
            chatListElement.innerHTML = `<p class="text-gray" style="padding: 16px; text-align: center; color: #ef4444;">Sunucuya bağlanılamadı.</p>`;
        }
    }
}

//-- Kullanıcı Listesini HTML'e Çiz --//
function renderUserList(users) {
    const chatListElement = document.getElementById("chatList");
    if (!chatListElement) return;

    chatListElement.innerHTML = "";

    if (!users || users.length === 0) {
        chatListElement.innerHTML = `<p class="text-gray" style="padding: 24px; text-align: center; color: #94a3b8;">Kayıtlı başka kullanıcı yok.</p>`;
        return;
    }

    users.forEach(user => {
        const chatItem = document.createElement("div");
        chatItem.className = "chat-item" + (selectedUser && selectedUser.id === user.id ? " active" : "");
        chatItem.id = `chat-item-${user.id}`;
        chatItem.onclick = () => selectUser(user, chatItem);

        chatItem.innerHTML = `
            <div class="avatar ${user.isOnline ? 'online' : ''}" id="status-avatar-${user.id}"></div>
            <div class="chat-details">
                <div class="chat-name-time">
                    <h4>${escapeHtml(user.username)}</h4>
                </div>
                <p class="last-message text-gray" id="last-msg-${user.id}">Sohbeti başlat</p>
            </div>
        `;
        chatListElement.appendChild(chatItem);
    });
}

//-- Arama Filtresi --//
function setupSearchFilter() {
    const searchInput = document.getElementById("searchInput");
    if (!searchInput) return;

    searchInput.addEventListener("input", (e) => {
        const query = e.target.value.toLowerCase().trim();
        const filtered = usersList.filter(u => u.username.toLowerCase().includes(query));
        renderUserList(filtered);
    });
}

//-- Bir Kişiye Tıklandığında --//
async function selectUser(user, clickedElement) {
    selectedUser = user;

    // Aktif kişiyi renklendir
    document.querySelectorAll(".chat-item").forEach(item => item.classList.remove("active"));
    if (clickedElement) {
        clickedElement.classList.add("active");
    }

    // Başlığı ve durum bilgisini güncelle
    const partnerName = document.getElementById("chatPartnerName");
    const partnerStatus = document.getElementById("chatPartnerStatus");
    const messageInput = document.getElementById("mesaj-girdisi");

    if (partnerName) partnerName.innerText = selectedUser.username;
    if (partnerStatus) {
        partnerStatus.innerText = selectedUser.isOnline ? "Çevrimiçi" : "Çevrimdışı";
        partnerStatus.style.color = selectedUser.isOnline ? "#10b981" : "#a4b0be";
    }

    // Mesaj giriş alanını aktif yap
    if (messageInput) {
        messageInput.disabled = false;
        messageInput.placeholder = `${selectedUser.username} kişisine mesaj yazın...`;
        messageInput.focus();
    }

    await fetchPastMessages(selectedUser.id);
}

//-- Geçmiş Mesajları Getir --//
async function fetchPastMessages(userId) {
    try {
        const response = await fetch(`${API_BASE_URL}/messages/${userId}`, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        if (response.ok) {
            const messages = await response.json();
            const messagesContainer = document.getElementById("messagesContainer");
            messagesContainer.innerHTML = "";

            if (messages.length === 0) {
                messagesContainer.innerHTML = `
                    <div style="display: flex; height: 100%; align-items: center; justify-content: center; color: #94a3b8;">
                        <p>Henüz mesaj yok. İlk mesajı siz yazın!</p>
                    </div>
                `;
            } else {
                messages.forEach(msg => {
                    const decryptedText = decryptAES256(msg.message, userId);
                    renderMessage(msg.user, decryptedText, msg.timestamp);
                });
            }
        }
    } catch (error) {
        console.error("Mesaj geçmişi alınamadı: ", error);
    }
}

//-- SignalR Canlı Bağlantı --//
function setupSignalR() {
    connection = new signalR.HubConnectionBuilder()
        .withUrl(HUB_URL, { accessTokenFactory: () => token })
        .withAutomaticReconnect()
        .build();

    connection.start()
        .then(() => console.log("🟢 SignalR Canlı Sohbet Motoru Aktif! (AES-256 Korumalı)"))
        .catch(err => console.error("🔴 SignalR Bağlantı Hatası:", err));

    // Sunucudan mesaj geldiğinde
    connection.on("ReceiveMessage", (senderName, message, timestamp) => {
        let partnerId = selectedUser?.id;
        if (senderName !== myUsername) {
            const partnerObj = usersList.find(u => u.username === senderName);
            if (partnerObj) partnerId = partnerObj.id;
        }

        const plainText = decryptAES256(message, partnerId);

        // Eğer şu anki konuşulan kişi veya kendimiz ise ekrana yaz
        if (senderName === myUsername || (selectedUser && senderName === selectedUser.username)) {
            // "Henüz mesaj yok" yazısı varsa temizle
            const messagesContainer = document.getElementById("messagesContainer");
            if (messagesContainer && messagesContainer.querySelector('div')) {
                const emptyPlaceholder = messagesContainer.querySelector('div');
                if (emptyPlaceholder && emptyPlaceholder.innerText.includes("Henüz mesaj yok")) {
                    messagesContainer.innerHTML = "";
                }
            }
            renderMessage(senderName, plainText, timestamp);
        }

        // Kullanıcı kutusundaki son mesajı güncelle
        const partnerUser = usersList.find(u => u.username === (senderName === myUsername ? selectedUser?.username : senderName));
        if (partnerUser) {
            const lastMsgEl = document.getElementById(`last-msg-${partnerUser.id}`);
            if (lastMsgEl) {
                lastMsgEl.innerText = plainText.length > 25 ? plainText.substring(0, 22) + "..." : plainText;
            }
        }
    });

    // Sunucudan çevrimiçi durumu değiştiğinde
    connection.on("UserStatusChanged", (userId, isOnline) => {
        const userInMemory = usersList.find(u => u.id === userId);
        if (userInMemory) {
            userInMemory.isOnline = isOnline;
        }

        const userAvatar = document.getElementById(`status-avatar-${userId}`);
        if (userAvatar) {
            if (isOnline) {
                userAvatar.classList.add("online");
            } else {
                userAvatar.classList.remove("online");
            }
        }

        if (selectedUser && selectedUser.id === userId) {
            selectedUser.isOnline = isOnline;
            const statusSpan = document.getElementById("chatPartnerStatus");
            if (statusSpan) {
                statusSpan.innerText = isOnline ? "Çevrimiçi" : "Çevrimdışı";
                statusSpan.style.color = isOnline ? "#10b981" : "#a4b0be";
            }
        }
    });

    // Sunucudan şifreleme/açık metin güvenlik modu değişikliği geldiğinde
    connection.on("SecurityModeChanged", (enabled) => {
        console.log(`🛡️ Güvenlik Kalkanı Modu Değişti: ${enabled ? 'AES-256 Şifreli' : 'Açık İletim (Plaintext)'}`);
        isEncryptionEnabled = enabled;
        updateSecurityBadge(enabled);
    });
}

//-- Mesaj Gönderme --//
function setupMessageSending() {
    const inputElement = document.getElementById("mesaj-girdisi");
    const sendBtn = document.getElementById("sendBtn");

    const sendMessage = async () => {
        const messageText = inputElement.value.trim();
        if (!messageText || !connection || !selectedUser) return;

        try {
            inputElement.value = "";
            inputElement.focus();
            // Güvenlik modu aktifse AES-256 ile şifrele, kapalıysa düz açık metin gönder (sunum/analiz modu)
            const payload = isEncryptionEnabled
                ? encryptAES256(messageText, selectedUser.id)
                : messageText;
            await connection.invoke("SendPrivateMessage", selectedUser.id, payload);
        } catch (error) {
            console.error("Mesaj gönderilemedi: ", error);
            inputElement.value = messageText;
            alert("Mesaj gönderilemedi: " + error);
        }
    };

    // Klavyeden Enter tuşuna basıldığında
    inputElement.addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
            e.preventDefault();
            sendMessage();
        }
    });

    // Gönder butonuna tıklandığında
    if (sendBtn) {
        sendBtn.addEventListener("click", sendMessage);
    }
}

//-- Mesajı HTML'e Ekle --//
function renderMessage(senderName, messageText, timestamp) {
    const messagesContainer = document.getElementById("messagesContainer");
    if (!messagesContainer) return;

    const isMyMessage = senderName === myUsername;
    const messageClass = isMyMessage ? "message outgoing" : "message incoming";

    const date = new Date(timestamp);
    const timeString = isNaN(date.getTime())
        ? ""
        : `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;

    const msgDiv = document.createElement("div");
    msgDiv.className = messageClass;
    msgDiv.innerHTML = `
        <p>${escapeHtml(messageText)}</p>
        <span class="msg-time">${timeString}</span>
    `;

    messagesContainer.appendChild(msgDiv);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

//-- Çıkış Yapma --//
function setupLogout() {
    const logoutBtn = document.getElementById("logoutBtn");
    if (!logoutBtn) return;

    logoutBtn.addEventListener("click", () => {
        if (confirm("Çıkış yapmak istediğinize emin misiniz?")) {
            sessionStorage.clear();
            if (connection) {
                connection.stop();
            }
            window.location.replace("Auth.html");
        }
    });
}

//-- XSS Önleme --//
function escapeHtml(text) {
    if (!text) return "";
    const div = document.createElement("div");
    div.innerText = text;
    return div.innerHTML;
}