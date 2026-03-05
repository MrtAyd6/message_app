// src/pages/Login.jsx
import React, { use, useState} from 'react';
//Sayfalar arası geçiş için Link bileşeni
import { Link, useNavigate } from 'react-router-dom';
import { MessageSquare, Mail, Lock, Eye} from 'lucide-react';

function Login(){
    //Hafıza tanımlamaları
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [alertMessage, setAlertMessage] = useState("");

    const navigate = useNavigate();

    //Giriş butonu
    const handleLogin = async (e) => {
        e.preventDefault();
        setAlertMessage({ text: "", type : ""});

        //Boş alan kontrolü
        if(!username || !password){
            setAlertMessage({text: "Lütfen kullanıcı adı ve şifrenizi girin.", type: "error"});
            return;
        }

        try{
            //API'ye giriş isteği at
            const response = await fetch("http://localhost:5186/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });

            //Sunucu cevabı
            if(response.ok){
                //sunucu {token: "...", message: "..."} şeklinde JSON döndürüyor
                const data = await response.json();

                //tokenı tarayacının localStorage'ına kaydet
                localStorage.setItem("jwtToken", data.token);

                //Kullanıcı adını kaydet
                localStorage.setItem("username", username);

                setAlertMessage({ text: "Giriş başarılı! Sohbete yönlendiriliyorsunuz...", type: "success"});

                //1 saniye beklet sohbet odasına gönder
                setTimeout(() => {
                    navigate("/chat");
                }, 1000);
            }else{
                //şifre yanlışsa
                const errorText = await response.text();
                setAlertMessage({ text: errorText, type: "error"});
            }
        }catch(error){
            setAlertMessage({ text: "Sunucuya bağlanılamadı.", type: "error"});
        }
    };

    return(
        <div className="min-h-screen flex items-center justify-center bg-background p-4">
            <div className="w-full max-w-md">
        
                {/* Üst Logo ve Başlık */}
                <div className="flex flex-col items-center mb-8">
                    <div className="w-14 h-14 bg-primary rounded-2xl flex items-center justify-center mb-4 shadow-lg shadow-primary/30">
                        <MessageSquare className="text-white w-7 h-7" />
                    </div>
                    <h1 className="text-3xl font-bold text-white mb-2">NovaChat</h1>
                    <p className="text-gray-400 text-sm">✨ Geleceğin mesajlaşma deneyimi</p>
                </div>

                <div className="bg-card rounded-3xl p-8 shadow-xl border border-gray-800">
          
                    {/* YÖNLENDİRME SEKMELERİ (Linkler) */}
                    <div className="flex bg-gray-900/50 rounded-xl p-1 mb-8">
                        {/* Şu an Login sayfasında olduğumuz için bu buton aktif (mor) görünüyor */}
                        <Link to="/login" className="flex-1 text-center bg-primary text-white py-2 rounded-lg text-sm font-medium shadow-sm transition-all">
                            Giriş Yap
                        </Link>
                        {/* Kayıt ol butonu artık bir yönlendirici. Tıklayınca /register rotasına gidecek */}
                        <Link to="/register" className="flex-1 text-center text-gray-400 hover:text-white py-2 rounded-lg text-sm font-medium transition-all">
                            Kayıt Ol
                        </Link>
                    </div>

                    {/* UYARI MESAJI KUTUSU */}
                    {alertMessage.text && (
                        <div className={`p-3 mb-6 rounded-lg text-sm font-medium text-center ${
                            alertMessage.type === "error" ? "bg-red-500/10 text-red-400 border border-red-500/20" : "bg-green-500/10 text-green-400 border border-green-500/20"
                            }`}>
                            {alertMessage.text}
                        </div>
                    )}

                    {/* Form onSubmit-handleLogin bağlantısı */}
                    <form onSubmit={handleLogin} className="space-y-5">

                        <div>
                            <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Kullanıcı Adı</label>
                            <div className="relative">
                                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none"><Mail className="h-5 w-5 text-gray-500" /></div>
                                <input 
                                    type="text"
                                    value={username}
                                    onChange={(e) => setUsername(e.target.value)}
                                    className="block w-full pl-10 pr-3 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                                    placeholder="Kullanıcı adınızı girin" 
                                />
                            </div>
                        </div>

                        <div>
                            <div className="flex justify-between items-center mb-2">
                                <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider">Şifre</label>
                                <a href="#" className="text-xs text-primary hover:text-primaryHover font-medium">Unuttum?</a>
                            </div>
                            <div className="relative">
                                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none"><Lock className="h-5 w-5 text-gray-500" /></div>
                                <input 
                                    type="password" 
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    className="block w-full pl-10 pr-10 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                                    placeholder="••••••••" 
                                />
                                <div className="absolute inset-y-0 right-0 pr-3 flex items-center cursor-pointer"><Eye className="h-5 w-5 text-gray-500 hover:text-gray-300" /></div>
                            </div>
                        </div>

                        <button type="submit" className="w-full flex justify-center py-3 px-4 rounded-xl text-sm font-bold text-white bg-primary hover:bg-primaryHover transition-all mt-6">
                            Sohbete Başla &gt;
                        </button>
                    </form>
          
                </div>
            </div>
        </div>
    );
}

export default Login;