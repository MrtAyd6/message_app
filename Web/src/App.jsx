import React from "react";
//Yönlendirme araçları
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";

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

      </Routes>
    </BrowserRouter>
  );
}

export default App;