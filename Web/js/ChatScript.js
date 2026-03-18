//-- Ayarlar ve Hafıza Feğişkenleri --//
const API_BASE_URL = "http://localhost:5186/api";
const HUB_URL = "http://localhost:5186/chatHub";

const token = sessionStorage.getItem("jwtToken");
const myUsername = sessionStorage.getItem("username");

let connection = null;      //SignalR motoru
let selectedUser = null;    //Tıklanan kişi
let usersList = [];         //kişilerin listesi

if(!token){
    window.location.href = "auth.html";
}


document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("myProfileName").innerText = myUsername;
    document.getElementById("messagesContainer").innerHTML = "";

    await fetchUsers();
    setupSignalR();
    //setupEnterKeyListener();
    setupMessageSending();
});

//-- Kullanıcıları çek --//
async function fetchUsers() {
    try{
        const response = await fetch(`${API_BASE_URL}/users`, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        if(response.ok){
            const users = await response.json();
            usersList = users;
            const chatListElement = document.getElementById("chatList");
            chatListElement.innerHTML = "";     //içindeki statik htmli temizle

            users.forEach(user => {
                //Her kullanıcı için yeni kutu oluştur
                const chatItem = document.createElement("div");
                chatItem.className = "chat-item";
                chatItem.onclick = () => selectUser(user, chatItem);  //eventlistener ekle

                //Kutu içeriği
                chatItem.innerHTML = `
                    <div class="avatar ${user.isOnline ? 'online' : ''}" id="status-avatar-${user.id}"></div>
                    <div class="chat-details">
                        <div class="chat-name-time">
                            <h4>${user.username}</h4>
                        </div>
                        <p class="last-message text-gray"> Sohbeti başlat</p>
                    </div>
                `;
                chatListElement.appendChild(chatItem);
            });
        }
    } catch (error){
        console.error("Kişiler alınamadı:", error);
    }
}

//-- Bir kişiye tıklandığında --//
async function selectUser(user, clickedElement) {
    selectedUser = user;

    //Aktif kişiyi renklendir
    document.querySelectorAll(".chat-item").forEach(item => item.classList.remove("active"));
    clickedElement.classList.add("active");

    document.getElementById("chatPartnerName").innerText = selectedUser.username;       //Sağ taraftaki başlığı güncelle
    
    const chatPartnerStatusElement = document.getElementById("chatPartnerStatus");
    chatPartnerStatusElement.innerHTML = "";
    
    document.getElementById("chatPartnerStatus").innerText = selectedUser.isOnline ? "Çevrimiçi" : "Çevrimdışı";
    document.getElementById("chatPartnerStatus").style.color = selectedUser.isOnline ? "#10b981" : "#a4b0be";
    
    await fetchPastMessages(selectedUser.id);   //O kişiyle olan mesajları getir
}

//-- Geçmiş mesajları getir --//
async function fetchPastMessages(userId) {
    try{
        const response = await fetch(`${API_BASE_URL}/messages/${userId}`, {
            headers: { "Authorization": `Bearer ${token}` }
        });

        if(response.ok){
            const messages = await response.json();
            const messagesContainer = document.getElementById("messagesContainer");
            messagesContainer.innerHTML = "";   //Ekranı temizle

            messages.forEach( msg => {
                renderMessage(msg.user, msg.message, msg.timestamp);
            });
        }
    } catch ( error) {
        console.error("Mesaj geçmişi alınamadı: ", error);
    }
}

//-- SignalR canlı bağlantı --//
function setupSignalR(){
    connection = new signalR.HubConnectionBuilder()
        .withUrl(HUB_URL, {accessTokenFactory: () => token})
        .withAutomaticReconnect()
        .build();

    connection.start()
        .then(() => console.log("Sohbet motoru aktif.."))
        .catch(err => console.error("SignalR Hatası:",err));

    //Sunucudan mesaj geldiğinde
    connection.on("ReceiveMessage", (senderName, message, timestamp) => {
        if(senderName === myUsername || (selectedUser && senderName === selectedUser.username)){
            renderMessage(senderName, message, timestamp);
        }else{
            console.log(`${senderName} sana mesaj attı!`);
        }
    });

    //Sunucudan çevrimiçi bilgisi geldiğinde
    connection.on("UserStatusChanged", (userId, isOnline) => {
        const userInMemory = usersList.find(u => u.id === userId);
        if(userInMemory){
            userInMemory.isOnline = isOnline;
            userInMemory.isOnline = isOnline;
        }


        //Kullanıcının avatar kutusunu bul
        const userAvatar = document.getElementById(`status-avatar-${userId}`);
        const userStatus = document.getElementById(`status-${userId}`);
        

        if(userAvatar){
            if(isOnline){
                userAvatar.classList.add("online");
                console.log(`${userId} kullanıcısı çevrimiçi oldu..`);
                
            }else{
                userAvatar.classList.remove("online");
                console.log(`${userId} kullanıcısı çevrimdışı oldu...`);
                
            }
        }

        if(selectedUser && (selectedUser.id === userId)){
            const statusSpan = document.getElementById("chatPartnerStatus");
            if(statusSpan){
                if(isOnline){
                    statusSpan.innerText = "Çevrimiçi";
                    statusSpan.style.color = "#10b981";
                }else{
                    statusSpan.innerText = "Çevrimdışı";
                    statusSpan.style.color = "#6b7280"
                }
            }
        }
    });
}
/* 
//-- Mesaj gönderme(enter tuşu) --//
function setupEnterKeyListener(){
    const inputElement = document.getElementById("mesaj-girdisi");
    
    //Klavyedeki tuşları dinle
    inputElement.addEventListener("keypress", async function (e) {
        if(e.key === "Enter") {
            const messageText = inputElement.value.trim();

            if(!messageText || !connection || !selectedUser) return;

            try{
                //sunucuya mesajı fırlat
                await connection.invoke("SendPrivateMessage", selectedUser.id, messageText);
                inputElement.value = "";    //Gönderdikten sonra kutuyu temizle
            }catch(error){
                console.error("Mesaj gönderilemedi:", error);
            }
        }
    });
}
*/

//-- Meaj gönderme --//
function setupMessageSending(){
    const inputElement = document.getElementById("mesaj-girdisi");
    const sendBtn = document.getElementById("sendBtn");

    const sendMessage = async () => {
        const messageText = inputElement.value.trim();

        if(!messageText || !connection || !selectedUser) return;

        try{
            //sunucuya mesajı fırlat
            await connection.invoke("SendPrivateMessage", selectedUser.id, messageText);
            inputElement.value = "";
            inputElement.focus();
        }catch(error){
            console.error("Mesaj gönderilemedi: ", error);
        }
    };

    //klavyeden entera basılırsa
    inputElement.addEventListener("keypress", function (e) {
        if(e.key === "Enter"){
            sendMessage();
        }
    });

    //Gönder butonna tıklanırsa
    if(sendBtn){
        sendBtn.addEventListener("click", sendMessage);
    }
}

//-- Mesajı HTML e çizme --//
function renderMessage(senderName, messageText, timestamp){
    const messagesContainer = document.getElementById("messagesContainer");

    const isMyMessage = senderName === myUsername;
    const messageClass = isMyMessage ? "message outgoing" : "message incoming";

    const date = new Date(timestamp);
    const timeString = `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;

    const msgDiv = document.createElement("div");
    msgDiv.className = messageClass;
    msgDiv.innerHTML = `
        <p>${messageText}</p>
        <span class="msg-time">${timeString}</span>
    `;

    messagesContainer.appendChild(msgDiv);

    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

//-- Çıkış --//
document.getElementById("logoutBtn").addEventListener("click", () => {
    //Kullanıcıya sor
    if(confirm("Çıkış yapmak isteğinize emin misiniz?")){
        sessionStorage.removeItem("jwtToken");
        sessionStorage.removeItem("username");

        if(connection) { connection.stop(); }

        window.location.href = "Auth.html";
    }
});