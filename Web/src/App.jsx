import React from "react";
//Yönlendirme araçları
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Chat from "./pages/Chat";

function App(){
  return (
    //Uygulamayı Router sarmalayıcısına al
    <BrowserRouter>
      {/* Routes: Tüm sayfların listelendiği ana kapsayıcı */}
      <Routes>

        {/* Kullanıcı iteye ilk girdiğinde /login sayfasına yönlendir */}
        <Route path="/" element={<Navigate to="/login" replace />} />

        {/* URL /login ise Login sayfasını yükle */}
        <Route path="/login" element={<Login />} />

        {/* URL /register ise Register sayfasını yükle */}
        <Route path="/register" element={<Register />} />

        {/* URL /chat ise Chat sayfasını yükle */}
        <Route path="/chat" element={<Chat />} />

      </Routes>
    </BrowserRouter>
  );
}

export default App;