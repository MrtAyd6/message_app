import React, {useState, useEffect, useRef} from "react";
import { useNavigate } from "react-router-dom";
import { HubConnectionBuilder } from "@microsoft/signalr";
import { Send, LogOut, MessageSquare, User, Search, Hash} from 'lucide-react';

function Chat(){
    //Hafıza tanımlamaları
    const [users, setUsers] = useState([]); //Kayıtlı kişiler
    const [selectedUser, setSelectedUser] = useState(null); //Anlık konuşulan kişi
    const [messages, setMessages] = useState([]); //seçili kişiyle olan mesajların listesi
    const [inputMessage, setInputMessage] = useState("");   //Yazdığımız anlık mesaj
    const [connection, setConnection] = useState(null); //SignalR bağlantı motoru

    const navigate = useNavigate();
    //mesaj ekranını otomatik aşağı kadırmak için referans noktası
    const messagesEndRef = useRef(null);

    //konuşulan kişiyi tutmak için referans
    const selectedUserRef = useRef(null);

    //Kendi ismimizi kasadan al
    const myUsername = localStorage.getItem("username");
    const token = localStorage.getItem("jwtToken");

    //Gelen Tarih metninin saat ve dakikaya çevir
    const formatTime = (dateString) => {
        if(!dateString) return "";
        const date = new Date(dateString);

        const hours = date.getHours().toString().padStart(2, '0');
        const minutes = date.getMinutes().toString().padStart(2,'0');

        return `${hours}:${minutes}`;
    };

    //Tarih Formatı değiştirme
    const formatDateDivider = (dateString) => {
        if(!dateString) return "";

        const messageDate = new Date(dateString);
        const today = new Date();
        const yesterday = new Date(today);
        yesterday.setDate(yesterday.getDate() - 1);

        //Saatleri sıfırla günler kalsın
        if(messageDate.toDateString() === today.toDateString()){
            return "Bugün";
        }else if(messageDate.toDateString() === yesterday.toDateString()){
            return "Dün";
        }else{
            return messageDate.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric'});
        }
    };

    //her yeni mesajda ekranı en aşağı kaydır
    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth"});
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    //Sistem başlangıcı ve signalr bağlantısı
    useEffect(() => {
        //Token kontrolü
        if(!token){
            navigate("/login");
            return;
        }

        //Kullanıcıları getir
        const fetchUsers = async () => {
            try {
                const response = await fetch("http://localhost:5186/api/users", {
                    headers: { "Authorization": `Bearer ${token}` }
                });
                if(response.ok){
                    const data = await response.json();
                    setUsers(data); //Kişileri hafızaya al
                }
            }catch (error) { console.error("Kullanıcılar çekilemedi: ", error); }
        };
        fetchUsers();

        /*
        //Geçmiş mesajları getir
        const fetchPastMessages = async () => {
            try {
                const response = await fetch("http://localhost:5186/api/messages", {
                    headers: { "Authorization": `Bearer ${token}`}
                });

                if(response.ok){
                    const data = await response.json();
                    setMessages(data);  //Veritabanından gelen mesajları hafızaya al
                }else if(response.status === 401){
                    //Token süresi dolmulsa çıkış yap
                    handleLogout();
                }
            }catch (error){
                console.error("Geçmiş mesajlar çekilemedi: ", error);
            }
        };
        fetchPastMessages();
        */

        //Canlı SignalR bağlantısı
        const newConnection = new HubConnectionBuilder()
            .withUrl("http://localhost:5186/chatHub", {
                //WebSocket üzerinden bağlanırken tokenı ilet
                accessTokenFactory: () => token
            })
            .withAutomaticReconnect() //Bağlantı koparsa otomatik tekrar dene
            .build();

        newConnection.start()
            .then(() => {
                console.log("🟢 Birebir Sohbet Motoru Aktif!");

                //Sunucudan mesaj geldiğinde
                newConnection.on("ReceiveMessage", (senderName, message, timestamp) => {
                    const currentUser = selectedUserRef.current;

                    if(senderName === myUsername || (currentUser && senderName === currentUser.username)){
                        setMessages(prev => [...prev, { user: senderName, message, timestamp }]);
                    }else{
                        //Başkası mesaj atarsa
                        console.log(`🔔 ${senderName} sana mesaj gönderdi ama şu an ona bakmıyorsun.`);
                    }
                });
            })
            .catch(err => console.error("SignalR Hatası: ", err));
        
        setConnection(newConnection);

        //Kullanıcı sayfadan ayrılırsa bağlantıyı kopar
        return () => {
            if(newConnection){
                newConnection.stop();
            }
        };
    }, [navigate, token, myUsername]);

    //Kişi seçildiğinde geçmişi getir
    const handleSelectedUser = async (user) => {
        setSelectedUser(user);
        selectedUserRef.current = user; //Sihnalr hafızasını güncelle
        setMessages([]);    //Eski sohbeti temizle

        try{
            //sadece iki kişi arasındaki mesajları getir
            const response = await fetch(`http://localhost:5186/api/messages/${user.id}`, {
                headers: { "Authorization": `Bearer ${token}`}
            });
            if(response.ok){
                const data = await response.json();
                setMessages(data);
            }
        }catch(error) { console.error("Geçmiş mesajlar çekilemedi: ", error);}
    };
    /*
    //Bağlantı hazır olduğunda dinlemeye başla
    useEffect(() => {
        if (connection) {
            connection.start()
                .then(() => {
                    console.log("🟢 SignalR Bağlantısı Başarılı!");

                    //sunucudan "ReceiveMessage" tetiklendiğinde mesajları listeye ekle
                    connection.on("ReceiveMessage", (user, message, timestamp) => {
                        //Önceki mesajları al üstüne yeni geleni ekle
                        setMessages(prev => [...prev, {user, message, timestamp }]);
                    });
                })
                .catch(err => console.error("🔴 SignalR Hatası:", err));
        }
    }, [connection]);
    */

    //Mesaj gönderme
    const handleSendMessage = async (e) => {
        e.preventDefault();
        if(!inputMessage.trim() || !connection || !selectedUser) return; //Boş mesajı engelle

        try{
            //mesajı ve kime olduğunu yolla ve "SendPrivateMessage"ı tetikle
            await connection.invoke("SendPrivateMessage", selectedUser.id, inputMessage);
            setInputMessage("");    //Gönderdikten sonra kutuyu temizle
        }catch(error){
            console.error("Messaj gönderme hatası: ", error);
        }
    };

    //Çıkış yapma
    const handleLogout = () => {
        localStorage.removeItem("jwtToken");
        localStorage.removeItem("username");
        if(connection) connection.stop();
        navigate("/login");
    };

    //Arayüz
    return(
        <div className="flex  h-screen bg-background overflow-hidden">
            
            {/* Sol Menü (kişler listesi) */}
            <aside className="w-80 bg-card border-r border-gray-800 flex flex-col">
                {/*Sol üst profil ve arama */}
                <div className="p-4 border-b border-gray-800">
                    <div className="flex items-center justify-between mb-4">
                        <div className="flex items-center gap-3">
                            <div className="w-10 h-10 bg-primary/20 rounded-xl flex items-center border border-primary/30">
                                <User className="text-primary w-5 h-5" />
                            </div>
                            <div>
                                <h2 className="text-sm font-bold text-white">{myUsername}</h2>
                                <span className="text-xs text-green-400">Çevrimiçi</span>
                            </div>
                        </div>
                        <button onClick={handleLogout} className="text-gray-500 hover:text-red-400 transition-colors p-2">
                            <LogOut className="w-4 h-4" />
                        </button>
                    </div>
                    <div className="relative">
                        <Search className="w-4 h-4 absolute left-3 top-3 text-gray-500" />
                        <input type="text" placeholder="Kişi ara..." className="w-full bg-gray-900/50 border border-gray-800 text-sm text-gray-200 rounded-xl pl-9 pr-3 py-2.5 focus:outline-none focus:border-primary transition-colors" />
                    </div>
                </div>

                {/* Kullanıcılar Listesi */}
                <div className="flex-1 overflow-y-auto p-2">
                    <h3 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2 px-3 pt-2">kişiler</h3>
                    {users.map((user) => (
                        <button
                            key={user.id}
                            onClick={() => handleSelectedUser(user)}
                            className={`w-full flex items-center gap-3 p-3 rounded-xl transition-all mb-1 ${
                                selectedUser?.id === user.id ? "bg-primary/20 border border-primary/30" : "hover:bg-gray-800/50 border border-transparent"
                            }`}
                        >
                            <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-purple-500 to-primary flex items-center justify-center shadow-md">
                                <span className="text-white font-bold text-sm">{user.username.charAt(0).toUpperCase()}</span>
                            </div>
                            <div className="text-left flex-1">
                                <h4 className="text-sm font-semibold text-gray-200">{user.username}</h4>
                                <p className="text-xs text-gray-500">Sohbeti başlat</p>
                            </div>
                        </button>
                    ))}
                    {users.length === 0 && (
                        <p className="text-xs text-center text-gray-500 mt-5">Henüz kayıtlı başka kullanıcı yok</p>
                    )}
                </div>
            </aside>
            
            {/* Mesajların aktığı alan */}
            <main className="flex-1 flex flex-col relative bg-[#0a0f1c]">
                {selectedUser ? (
                    <>
                        {/*Sohbet Başlığı */}
                        <header className="px-6 py-4 bg-card/50 backdrop-blur-md border-b border-gray-800 flex items-center gap-4 z-10 sticky top-0">
                            <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-purple-500 to-primary flex items-center justify-center">
                                <span className="text-white font-bold text-sm">{selectedUser.username.charAt(0).toUpperCase()}</span>
                            </div>
                            <div>
                                <h2 className="text-md font-bold text-white">{selectedUser.username}</h2>
                                <p className="text-xs text-gray-400">Şifrelenmiş Birebir Sohbet</p>
                            </div>
                        </header>

                        {/* Mesajların aktığı yer */}
                        <div className="flex-1 overflow-y-auto p-6 space-y-4">
                            {messages.map((msg, index) => {
                                const isMyMessage = msg.user === myUsername;
                                let showDivider = false;

                                if(index === 0){
                                    showDivider = true;
                                }else{
                                    const prevMsgDate = new Date(messages[index - 1].timestamp).toDateString();
                                    const currentMsgDate = new Date(msg.timestamp).toDateString();
                                    if(prevMsgDate !== currentMsgDate) showDivider = true;
                                }

                                return (
                                    <React.Fragment key={index}>
                                        {showDivider && (
                                            <div className="flex justify-center my-6">
                                                <span className="bg-gray-800/80 text-gray-400 text-[11px] font-medium px-4 py-1.5 rounded-full shadow-sm border border-gray-700/50 backdrop-blur-sm">
                                                    {formatDateDivider(msg.timestamp)}
                                                </span>
                                            </div>
                                        )}

                                        <div className={`flex ${isMyMessage ? "justify-end" : "justify-start"}`}>
                                            <div className={`max-w-[70%] rounded-2xl px-4 py-2.5 shadow-md flex flex-col ${
                                                isMyMessage
                                                    ? "bg-primary text-white rounded-tr-sm"
                                                    : "bg-[#1e293b] border border-gray-700/50 text-gray-100 rounded-tl-sm"
                                            }`}>
                                                <p className="text-[15px] leading-relaxed break-words">{msg.message}</p>
                                                <span className={`text-[10px] mt-1 text-right ${isMyMessage ? "text-purple-200/80" : "text-gray-500"}`}>
                                                    {formatTime(msg.timestamp)}
                                                </span>
                                            </div>
                                        </div>
                                    </React.Fragment>
                                );
                            })}
                            {/* Sayfanın en altına kaydırmak için görünmez div */}
                            <div ref={messagesEndRef} />
                        </div>

                        {/* Mesaj yazma ve gönderme alanı */}
                        <footer className="p-4 bg-card/80 backdrop-blur-md border-t border-gray-800">
                            <form onSubmit={handleSendMessage} className="flex gap-3 relative max-w-5xl mx-auto ">
                                <input 
                                    type="text"
                                    value={inputMessage}
                                    onChange={(e) => setInputMessage(e.target.value)}
                                    placeholder={`${selectedUser.username} kişisine mesaj yaz...`}
                                    className="flex-1 bg-gray-900/80 border border-gray-700 text-gray-100 placeholder-gray-500 rounded-2xl pl-5 pr-14 py-3.5 focus:outline-none focus:ring-1 focus:ring-primary focus:border-primary transition-all" 
                                />
                                <button
                                    type="submit"
                                    disabled={!inputMessage.trim()}
                                    className="absolute right-2 top-2 bottom-2 w-10 bg-primary hover:bg-primaryHover disabled:bg-gray-800 disabled:text-gray-600 rounded-xl flex items-center justify-center transition-all text-white shadow-md"
                                >
                                    <Send className="w-4 h-4 ml-0.5" />
                                </button>
                            </form>
                        </footer>
                    </>
                ) : (
                    //Kimse seçili değilse
                    <div className="flex-1 flex flex-col items-center justify-center text-center opacity-60">
                        <div className="w-24 h-24 bg-gray-800/50 rounded-full flex items-center justify-center mb-6 border border-gray-700">
                            <MessageSquare className="w-10 h-10 text-gray-500" />
                        </div>
                        <h2 className="text-xl font-bold text-gray-300 mb-2">NovaChat for Web</h2>
                        <p className="text-sm text-gray-500 max-w-sm leading-relaxed">
                            Mesajlaşmaya başlamak için sol taraftatik menüden bir kişi seçin. Tüm mesajlarınız şifrelenmiş olarak iletilir.
                        </p>
                    </div>
                )}
            </main>
        </div>
    );
}

export default Chat;