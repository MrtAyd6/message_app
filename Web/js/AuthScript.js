const SERVER_URL = "http://localhost:5186";

const btnGiris = document.getElementById('btn-giris');
const btnKayit = document.getElementById('btn-kayit');
const formGiris = document.getElementById('form-giris');
const formKayit = document.getElementById('form-kayit');
const formlarKapsayicisi = document.querySelector('.formlar-kapsayicisi');

function kutuBoyutunuAyarla(aktifOlanForm){
    const yeniBoyut = aktifOlanForm.offsetHeight;
    formlarKapsayicisi.style.height = yeniBoyut + 'px';
}

window.addEventListener('load', () => {
    kutuBoyutunuAyarla(formGiris);
})

btnKayit.addEventListener('click', () => {
    document.getElementById('form-giris').reset();

    btnGiris.classList.remove('aktif');
    btnKayit.classList.add('aktif');

    formGiris.classList.remove('aktif-form');
    formKayit.classList.add('aktif-form');

    kutuBoyutunuAyarla(formKayit);
});

btnGiris.addEventListener('click', () => {
    document.getElementById('form-kayit').reset();

    btnGiris.classList.add('aktif');
    btnKayit.classList.remove('aktif');

    formGiris.classList.add('aktif-form');
    formKayit.classList.remove('aktif-form');

    kutuBoyutunuAyarla(formGiris);
});

async function girisYap(){
    const usernameInput = document.getElementById('login-username').value;
    const passwordInput = document.getElementById('login-password').value;

    if(!usernameInput || !passwordInput){
        alert("Lütfen kullanıcı adı ve şifrenizi girin.");
        return;
    }

    try{
        const response = await fetch(SERVER_URL + '/api/auth/login' , {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'  //Sunucuya json gönderdiğini söyle
            },
            body: JSON.stringify({
                Username: usernameInput,
                Password: passwordInput
            })
        });

        if(response.ok){
            const data = await response.json();     //200 OK döndüyse JSON verisini çıkar( token ve message )
            
            sessionStorage.setItem('jwtToken', data.token);  //tokenı tarayıcıya kaydet
            sessionStorage.setItem('username', String(usernameInput));
            alert(data.message);

            window.location.href = 'Chat.html';
        } else {
            //400 Bdrequest döndüyse
            const errorMessage = await response.text();
            alert("Giriş Başarısız: " + errorMessage);
        }
    } catch(error){
        //Sunucu kapalıysa
        console.error("API Bağlantı Hatası:", error);
        alert("Sunucuya ulaşılamıyor.");
    }
}

async function kayitOl(){
    const usernameInput = document.getElementById('register-username').value;
    const passwordInput = document.getElementById('register-password').value;
    const passwordVerifyInput = document.getElementById('register-password-verify').value;

    if(!usernameInput || !passwordInput || !passwordVerifyInput){
        alert("Lütfen tüm alanları doldurun.");
        return;
    }

    if(passwordInput != passwordVerifyInput){
        alert("Şifreler aynı değil.");
        return;
    }

    try{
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

        if(response.ok){
            const data = await response.json();

            alert(data.message);
            btnGiris.click();
        }else{
            const errorMessage = await response.text();
            alert("Kayıt başarısız: " + errorMessage);
        }
    }catch(error){
        console.error("API Bağlantı hatası:", error);
        alert("Sunucuya ulaşılamıyor")
    }
}

