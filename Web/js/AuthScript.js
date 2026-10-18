const SERVER_URL = "http://localhost:5186";

const btnGiris = document.getElementById('btn-giris');
const btnKayit = document.getElementById('btn-kayit');
const formGiris = document.getElementById('form-giris');
const formKayit = document.getElementById('form-kayit');
const formlarKapsayicisi = document.querySelector('.formlar-kapsayicisi');

function kutuBoyutunuAyarla(aktifOlanForm) {
    if (aktifOlanForm && formlarKapsayicisi) {
        const yeniBoyut = aktifOlanForm.offsetHeight;
        formlarKapsayicisi.style.height = yeniBoyut + 'px';
    }
}

window.addEventListener('load', () => {
    kutuBoyutunuAyarla(formGiris);
    setupPasswordToggle();
    setupEnterKeySupport();
});

// Sekme Değişimi: Kayıt Ol
btnKayit.addEventListener('click', () => {
    formGiris.reset();

    btnGiris.classList.remove('aktif');
    btnKayit.classList.add('aktif');

    formGiris.classList.remove('aktif-form');
    formKayit.classList.add('aktif-form');

    kutuBoyutunuAyarla(formKayit);
});

// Sekme Değişimi: Giriş Yap
btnGiris.addEventListener('click', () => {
    formKayit.reset();

    btnGiris.classList.add('aktif');
    btnKayit.classList.remove('aktif');

    formGiris.classList.add('aktif-form');
    formKayit.classList.remove('aktif-form');

    kutuBoyutunuAyarla(formGiris);
});

// Şifre Göster/Gizle (Göz İkonu) Desteği
function setupPasswordToggle() {
    document.querySelectorAll('.goz-ikonu').forEach(icon => {
        icon.style.cursor = 'pointer';
        icon.addEventListener('click', () => {
            const input = icon.parentElement.querySelector('input');
            if (!input) return;
            if (input.type === 'password') {
                input.type = 'text';
                icon.classList.remove('fa-eye');
                icon.classList.add('fa-eye-slash');
            } else {
                input.type = 'password';
                icon.classList.remove('fa-eye-slash');
                icon.classList.add('fa-eye');
            }
        });
    });
}

// Klavyeden Enter tuşuna basıldığında formu gönder
function setupEnterKeySupport() {
    formGiris.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            girisYap();
        }
    });

    formKayit.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            kayitOl();
        }
    });
}

// Giriş Yapma İşlemi
async function girisYap() {
    const usernameInput = document.getElementById('login-username').value.trim();
    const passwordInput = document.getElementById('login-password').value.trim();

    if (!usernameInput || !passwordInput) {
        alert("Lütfen kullanıcı adı ve şifrenizi girin.");
        return;
    }

    try {
        const response = await fetch(SERVER_URL + '/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                Username: usernameInput,
                Password: passwordInput
            })
        });

        if (response.ok) {
            const data = await response.json();
            sessionStorage.setItem('jwtToken', data.token);
            sessionStorage.setItem('username', String(usernameInput));
            if (data.userId) {
                sessionStorage.setItem('userId', String(data.userId));
            }

            window.location.href = 'Chat.html';
        } else {
            const errorMessage = await response.text();
            alert("Giriş Başarısız: " + errorMessage);
        }
    } catch (error) {
        console.error("API Bağlantı Hatası:", error);
        alert("Sunucuya ulaşılamıyor. Lütfen .NET sunucusunun çalıştığından emin olun.");
    }
}

// Kayıt Olma İşlemi
async function kayitOl() {
    const usernameInput = document.getElementById('register-username').value.trim();
    const passwordInput = document.getElementById('register-password').value.trim();
    const passwordVerifyInput = document.getElementById('register-password-verify').value.trim();

    if (!usernameInput || !passwordInput || !passwordVerifyInput) {
        alert("Lütfen tüm alanları doldurun.");
        return;
    }

    if (passwordInput !== passwordVerifyInput) {
        alert("Şifreler uyuşmuyor.");
        return;
    }

    try {
        const response = await fetch(SERVER_URL + '/api/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                Username: usernameInput,
                Password: passwordInput
            })
        });

        if (response.ok) {
            const data = await response.json();
            alert(data.message || "Kayıt başarılı! Şimdi giriş yapabilirsiniz.");
            btnGiris.click();
        } else {
            const errorMessage = await response.text();
            alert("Kayıt Başarısız: " + errorMessage);
        }
    } catch (error) {
        console.error("API Bağlantı hatası:", error);
        alert("Sunucuya ulaşılamıyor. Lütfen .NET sunucusunun çalıştığından emin olun.");
    }
}
