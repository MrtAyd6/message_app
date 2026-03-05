import React, {useState, useEffect, useRef} from "react";
import { useNavigate } from "react-router-dom";
import { HubConnectionBuilder } from "@microsoft/signalr";
import { Send, LogOut, MessageSquare, User} from 'lucide-react';

function Chat(){
    //Hafıza tanımlamaları
    const [messages, setMessages] = useState([]); //tüm mesajların listesi
    const [inputMessage, setInputMessage] = useState("");   //Yazdığımız anlık mesaj
    const [connection, setConnection] = useState(null); //SignalR bağlantı motoru

    const navigate = useNavigate();
    //mesaj ekranını otomatik aşağı kadırmak için referans noktası
    const messagesEndRef = useRef(null);

    //Kendi ismimizi kasadan al
    const myUsername = localStorage.getItem("username");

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

    //Sayfa yüklenince (useEffect)
    useEffect(() => {
        //Toke kontrolü
        const token = localStorage.getItem("jwtToken");
        if(!token){
            navigate("/login");
            return;
        }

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

        //Canlı SignalR bağlantısı
        const newConnection = new HubConnectionBuilder()
            .withUrl("http://localhost:5186/chatHub", {
                //WebSocket üzerinden bağlanırken tokenı ilet
                accessTokenFactory: () => token
            })
            .withAutomaticReconnect() //Bağlantı koparsa otomatik tekrar dene
            .build();
        
        setConnection(newConnection);

        //Kullanıcı sayfadan ayrılırsa bağlantıyı kopar
        return () => {
            if(newConnection){
                newConnection.stop();
            }
        };
    }, [navigate]);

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

    //Mesaj gönderme
    const handleSendMessage = async (e) => {
        e.preventDefault();
        if(!inputMessage.trim() || !connection) return; //Boş mesajı engelle

        try{
            //mesajı yolla ve "SendMessage"ı tetikle
            await connection.invoke("SendMessage", inputMessage);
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
        <div className="flex flex-col h-screen bg-background">

            {/* Üst bilgi çubuğu */}
            <header className="flex justify-between items-center p-4 bg-card border-b border-gray-800 shadow-md">
                <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-primary rounded-xl flex items-center justify-center shadow-lg shadow-primary/30">
                        <MessageSquare className="text-white w-5 h-5" />
                    </div>
                    <div>
                        <h1 className="text-xl font-bold text-white">NovaChat</h1>
                        <p className="text-xs text-gray-400 flex items-center gap-1">
                            <span className="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
                            Bağlı
                        </p>
                    </div>
                </div>

                <button 
                    onClick={handleLogout}
                    className="flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium text-red-400 hover:bg-red-500/10 hover:text-red-300 transition-all border border-transparent hover:border-red-500/20"
                >
                    <LogOut className="w-4 h-4" /> Çıkış Yap
                </button>
            </header>

            {/* Mesajların aktığı alan */}
            <main className="flex-1 overflow-y-auto p-4 space-y-4">
                {messages.map((msg, index) => {
                    //Mesaj kimin?
                    const isMyMessage = msg.user === myUsername;

                    let showDivider = false;    //Tarih ayracı

                    if(index === 0){
                        showDivider = true;     //ilk mesajsa tarihi kesin göster
                    }else{                      //önceki mesajla şu anki mesajın tarihi farklıysa göster
                        const prevMsgDate = new Date(messages[index - 1].timestamp).toDateString();
                        const currentMsgDate = new Date(msg.timestamp).toDateString();
                        if(prevMsgDate !== currentMsgDate){
                            showDivider = true;
                        }
                    }

                    return(
                        <React.Fragment key={index}>
                            {/* Gün değiştiyse etiketi gir */}
                            {showDivider && (
                                <div className="flex justify-center my-6">
                                    <span className="bg-gray-800/80 text-gray-400 text-xs font-medium px-4 py-1.5 rounded-full shadow-sm border border-gray-700/50 backdrop-blur-sm">
                                        {formatDateDivider(msg.timestamp)}
                                    </span>
                                </div>
                            )}

                            <div key={index} className={`flex ${isMyMessage ? "justify-end" : "justify-start"}`}>
                                <div className={`max-w-[75%] rounded-2xl px-5 py-3 shadow-sm ${
                                    isMyMessage
                                        ? "bg-primary text-white rounded-tr-sm"
                                        : "bg-card border border-gray-800 text-gray-100 rounded-tl-sm"
                                }`}>
                                    {/* Başkasının mesajıysa üstte ismini göster */}
                                    {!isMyMessage && (
                                        <span className="block text-xs font-semibold text-primary mb-1">
                                            {msg.user}
                                        </span>
                                    )}
                                    <p className="text-sm leading-relaxed">{msg.message}</p>
                                    <span className={`text-[10px] mt-1 text-right ${isMyMessage ? "text-purple-200" : "text-gray-500"}`}>
                                        {formatTime(msg.timestamp)}
                                    </span>
                                </div>
                            </div>

                        </React.Fragment>
                    );
                })}

                {/* Syfanın en altına kaydırmak için görünmez div */}
                <div ref={messagesEndRef}/>
            </main>

            {/* Mesaj yazma ve gönderme alanı */}
            <footer className="p-4 bg-card border-t border-gray-800">
                <form onSubmit={handleSendMessage} className="max-w-4xl mx-auto flex gap-3 relative">
                    <input 
                        type="text"
                        value={inputMessage}
                        onChange={(e) => setInputMessage(e.target.value)}
                        placeholder="Mesajınızı yazın..."
                        className="flex-1 bg-gray-900/50 border border-gray-700 text-gray-100 placeholder-gray-500 rounded-full pl-6 pr-14 py-4 focus:outline-none focus:ring-1 focus:ring-primary focus:border-primary transition-all" 
                    />
                    <button
                        type="submit"
                        disabled={!inputMessage.trim()}
                        className="absolute right-2 top-2 bottom-2 w-10 bg-primary hover:bg.primaryHover disabled:bg-gray-700 disabled:cursor-not-allowed rounded-full flex items-center justify-center transition-all text-white shadow-md"
                        >
                            <Send className="w-5 h-5 ml-1" />
                        </button>
                </form>
            </footer>

        </div>
    );
}

export default Chat;