// src/pages/Register.jsx
import React, { useState } from 'react';      //useState: React'ın hafıza mekanizması
import { Link, useNavigate } from 'react-router-dom';   //useNavigate: Sayfalar arası pragmatik geçiş
import { MessageSquare, User, Lock } from 'lucide-react';

function Register() {
  
  //Hafıza tanımlamaları
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  //Ekranda gözükecek baaşarı/hata mesajları
  const [alertMessage, setAlertMessage] = useState({text: "", type: ""});

  //Kayıt başarılı olduğunda kullanıcıyı otomatik login sayfasına atmak için
  const navigate = useNavigate();

  //Kayıt butonu
  const handleRegister = async (e) => {
    e.preventDefault();   //Formun sayfayı yenilemesini engeller
    setAlertMessage({text: "", type: ""});  //Önceki mesajları ekrandan temizle

    //Kontroller
    if(!username || !password || !confirmPassword){
      setAlertMessage({ text: "Lütfen tüm alanları doldurun.", type: "error"});
      return; //Return diyerek kodun ilerlemesini ve sunucuya gitmesini durdurur
    }

    if(password !== confirmPassword){
      setAlertMessage({ text: "Şifreler birbiriyle eşleşmiyor!", type: "error"});
      return;
    }

    if(password.length < 6){
      setAlertMessage({ text: "Şifreniz en az 6 karakter olmalıdır.", type: "error"});
      return;
    }

    //Sunucuya veri gönderme
    try{
      const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/auth/register`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        //Sunucunun beklediği JSON formatı
        body: JSON.stringify({
          username: username,
          password: password
        })
      });

      //Sunucudan gelen cevap
      if(response.ok){
        //Kayıt başarılıysa (200 OK)
        setAlertMessage({ text: "Kayıt başarılı! Giriş sayfasına yönlendiriliyorsunuz...", type: "success"});

        //2 sanoye bekle /login sayfasına gönder
        setTimeout(() => {
          navigate("/login");
        }, 2000);
      }else{
        //Sunucudan hata geldiyse
        const errorText = await response.text();
        setAlertMessage({ text: errorText, type: "error"});
      }
    }catch(error){
      //Sunucu tamamen kapalıysa
      setAlertMessage({ text: "Sunucuya bağlanılmaadı.", type: "error"});
    }
  };
  
  return (
    <div className="min-h-screen flex items-center justify-center bg-background p-4">
      <div className="w-full max-w-md">
        
        {/* Üst Logo ve Başlık Bölümü */}
        <div className="flex flex-col items-center mb-8">
          <div className="w-14 h-14 bg-primary rounded-2xl flex items-center justify-center mb-4 shadow-lg shadow-primary/30">
            <MessageSquare className="text-white w-7 h-7" />
          </div>
          <h1 className="text-3xl font-bold text-white mb-2">Aramıza Katıl</h1>
          <p className="text-gray-400 text-sm">✨ Yeni bir hesap oluşturun</p>
        </div>

        {/* Ana Form Kartı */}
        <div className="bg-card rounded-3xl p-8 shadow-xl border border-gray-800">
          
          {/* SAYAÇLAR / GEÇİŞ SEKMELERİ */}
          <div className="flex bg-gray-900/50 rounded-xl p-1 mb-8">
            <Link to="/login" className="flex-1 text-center text-gray-400 hover:text-white py-2 rounded-lg text-sm font-medium transition-all">
              Giriş Yap
            </Link>
            <Link to="/register" className="flex-1 text-center bg-primary text-white py-2 rounded-lg text-sm font-medium shadow-sm transition-all">
              Kayıt Ol
            </Link>
          </div>

          {/* Hata/Başarı bildirim kutusu */}
           {alertMessage.text && (
            <div className={`p-3 mb-6 rounded-lg text-sm font-medium text-center ${
              alertMessage.type === "error" ? "bg-red-500/10 text-red-400 border border-red-500/20" : "bg-green-500/10 text-green-400 border border-green-500/20"
            }`}>
              {alertMessage.text}
            </div>
           )}

          {/* Form onSubmit - handleRegister bağlantısı */}
          <form onSubmit={handleRegister} className="space-y-5">
            {/* 1. KULLANICI ADI ALANI */}
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Kullanıcı Adı Belirleyin</label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  {/* Sol taraftaki ikon */}
                  <User className="h-5 w-5 text-gray-500" />
                </div>
                <input 
                  type="text"
                  // Kutuları hafızaya bağlama
                  value={username} //Kutunun değeri hafızadaki username değişkeni olsun
                  onChange={(e) => setUsername(e.target.value)} //Tuşa basıldıkça hafızayı güncelle 
                  className="block w-full pl-10 pr-3 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                  placeholder="Örn: admin_ali" 
                />
              </div>
            </div>

            {/* 2. ŞİFRE ALANI */}
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Şifre Belirleyin</label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <Lock className="h-5 w-5 text-gray-500" />
                </div>
                <input 
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="block w-full pl-10 pr-10 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                  placeholder="En az 6 karakter" 
                />
              </div>
            </div>

            {/* İFRE ONAY ALANI */}
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Şifrenizi Doğrulayın</label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <Lock className="h-5 w-5 text-gray-500" />
                </div>
                <input 
                  type="password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  className="block w-full pl-10 pr-10 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                  placeholder="Şifrenizi tekrar girin" 
                  
                />
              </div>
            </div>

            {/* KAYIT BUTONU */}
            {/* form tetiklenebilmesi için type button yerine submit */}
            <button type="submit" className="w-full flex justify-center py-3 px-4 rounded-xl text-sm font-bold text-white bg-primary hover:bg-primaryHover transition-all mt-6">
              Hesabımı Oluştur
            </button>
          </form>

        </div>
      </div>
    </div>
  );
}

export default Register;