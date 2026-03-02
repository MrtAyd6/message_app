// src/pages/Register.jsx
import React from 'react';
import { Link } from 'react-router-dom';
import { MessageSquare, User, Lock } from 'lucide-react';

function Register() {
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

          <form className="space-y-5">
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
                  className="block w-full pl-10 pr-10 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                  placeholder="En az 6 karakter" 
                />
              </div>
            </div>

            {/* 3. YENİ EKLENEN: ŞİFRE ONAY ALANI */}
            {/* Kullanıcının şifreyi yanlış yazmasını engellemek için ikinci kez soruyoruz. 
                İleride JavaScript ile "Bu iki kutudaki şifreler birbiriyle eşleşiyor mu?" kontrolü yapacağız. */}
            <div>
              <label className="block text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Şifrenizi Doğrulayın</label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  {/* Yine kilit ikonu kullanıyoruz ki UI (Kullanıcı Arayüzü) bütünlüğü bozulmasın */}
                  <Lock className="h-5 w-5 text-gray-500" />
                </div>
                <input 
                  type="password" 
                  className="block w-full pl-10 pr-10 py-3 border border-gray-700 rounded-xl bg-gray-900/50 text-gray-100 placeholder-gray-500 focus:ring-1 focus:ring-primary focus:outline-none transition-all" 
                  placeholder="Şifrenizi tekrar girin" 
                />
              </div>
            </div>

            {/* KAYIT BUTONU */}
            <button type="button" className="w-full flex justify-center py-3 px-4 rounded-xl text-sm font-bold text-white bg-primary hover:bg-primaryHover transition-all mt-6">
              Hesabımı Oluştur
            </button>
          </form>
          
        </div>
      </div>
    </div>
  );
}

export default Register;