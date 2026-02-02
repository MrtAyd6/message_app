const express = require('express');
const { Pool } = require('pg');
const http = require('http');
const { Server } = require('socket.io');
const cors = require('cors'); //Güvenlik ayarı
const multer = require('multer');
const Jimp = require('jimp');
const fs = require('fs');	//Dosyayı  işimiz bitince silmek için
const path = require('path');	//path modulu
const crypto = require('crypto');

const app = express();
//uploads klasörünü internete aç
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

app.use(cors());	//Her yerden gelen isteği kabul et
app.use(express.json()); //Json verisini okur

let onlineKullanicilar = {};    // {"ahmet": "socket_id_123", "mehmet": "socket_id_456"}

//resimleri uploads klasörüne kaydet
const storage = multer.diskStorage({
	destination: function (req, file, cb) {
		cb(null, 'uploads/')
	},
	filename: function (req, file, cb) {
		//Dosya ismi: tarih + rastgele sayı + orijinal uzantı(.png)
		const uniqueSuffix = Date.now() + '-' + Math.round(Math.random() * 1E9);
		//path.extname(file.originalname) -> dosyanın uzantısını alır
		cb(null, uniqueSuffix + path.extname(file.originalname))
	}
});

const upload = multer({ storage: storage });

//Express'i HTTP sunucusuna sar
const server = http.createServer(app);

//Socket.io'yu başlat
const io = new Server(server, {
	cors: {
		origins: "*",	//Mobil uygulama için erişim izni
		methods: ["GET", "POST"]
	},
    pingTimeout: 5000,  //5 saniye boyunca cevap gelmezse bağlantı koptu say
    pingInterval: 2000  //her 2 saniyede bir orda mısın diye kontrol et
});

const port = 3000;

const pool = new Pool({
	user: 'chat_user',
	host: 'localhost',
	database: 'chat_app_db',
	password: '123456',
	port: 5432,
});

//Kayıt ol rotası
app.post('/kayit-ol', upload.single('image'), async (req, res) => {

	//Multer sayesinde dosya 'req.file', metinler 'req.body' içinde gelir
	const dosya = req.file;
	const username = req.body.username;

	if(!dosya || !username){
		return res.status(400).send('Eksik bilgi: Resim veya Kullanıcı adı yok..');
	}

	try {
		console.log(`Kayıt isteği geldi: ${username}. Resim işleniyor..`);

		//Resimdeki şfreyi çöz
		const cozulmusSifre = await sifreCoz(dosya.path);

		if(!cozulmusSifre) {
			//Resmi temizle
			fs.unlinkSync(dosya.path);
			return res.status(400).send('Resimde gizli şifre bulunamadu veya resim bozuk!');
		}

		console.log(`Şifre başarıyla çözüldü: ${cozulmusSifre}`);

		//Veritabanına kaydet
		await pool.query(
			'INSERT INTO users (username, password, profile_image) VALUES ($1, $2, $3)',
			[username, cozulmusSifre, dosya.filename]
		);

		res.send('Kayıt başarılı, gizli şifreniz sistem tarafından okundu..');

	} catch (err) {
		console.error("Kayıt Hatası:", err);

		if(fs.existsSync(dosya.path)) fs.unlinkSync(dosya.path);

		//Veritabanı hatası (aynı isimde kullanıcı varsa)
		if(err.code === '23505'){
			res.status(409).send('Bu kullanıcı adı zaten alınmış.');
		} else {
			res.status(500).send('Sunucu hatası oluştu');
		}
	}
});

//Giriş yap rotası
app.post('/giris-yap', async (req, res) => {
	const { username, password } = req.body;	//Telefondan gelen tüm veriler

	try {
		//Kullanıcı adı ve şifresi eşleşen biri var mı?
		const result = await pool.query(
			'SELECT * FROM users WHERE username = $1 AND password = $2',
			[username, password]
		);

		if (result.rows.length > 0){
			//Kullanıcı bulundu
			res.json({
				success: true,
				message: 'Giriş başarılı',
				user: username
			});
		} else {
			//Kullanıcı yok veya şifre yanlış
			res.status(401).json({
				success: false,
				message: 'Kullanıcı adi veya şifre yanlış'
			});
		}

	} catch (err) {
		console.error(err);
		res.status(500).json({success: false, message: 'Sunucu Hatası'});
	}
});

//İki kişi arasındaki mesajları getir
// /mesajlar/benimAdim/onunAdi
app.get('/mesajlar/:user1/:user2', async (req, res) => {
	const { user1, user2 } = req.params;
	try {
		//isteyen kişinin (user1) parolasını bul
		const userRes = await pool.query('SELECT password FROM users WHERE username = $1', [user1]);

		if(userRes.rows.length === 0){
			return res.status(404).json({ error: 'Kullanıcı bulunamadı'});
		}
		const userPassword = userRes.rows[0].password;

		//Mesajları çek
		//sql: (ben <-> o) veya (0 <-> ben)
		const result = await pool.query(
			`SELECT sender_username, receiver_username, content, to_char(created_at, 'HH24:MI') as time
			 FROM messages
			 WHERE (sender_username = $1 AND receiver_username = $2)
			    OR (sender_username = $2 AND receiver_username = $1)
			 ORDER BY created_at ASC`,
			[user1, user2]
		);
		
		//Hepsini şifreleyerek paketle
		const mesajlar = result.rows.map(msg => ({
			sender: msg.sender_username,
			receiver: msg.receiver_username,
			content: desSifrele(msg.content, userPassword),	//mesajları isteyen kişinin parolasıyla şifrele
			time: msg.time
		}));

		res.json(mesajlar);
	} catch (err) {
		console.error("Geçmiş mesaj hatası:", err);
		res.status(500).json({ error: 'Hata' });
	}
});

//Kullanıcıları listele
app.get('/kullanicilar/:benimAdim', async (req, res) => {
	const { benimAdim } = req.params;
	try {
		const result = await pool.query(
			'SELECT username, profile_image FROM users WHERE username != $1 ORDER BY username ASC',
			[benimAdim]
		);

		//Verileri paketle
		const users = result.rows.map(user => ({
			username: user.username,
			image_url: user.profile_image ? `uploads/${user.profile_image}` : null
		}));

		res.json(users);
	} catch (err) {
		res.status(500).json({ error: 'liste alınamadı' });
	}
});

//alıcıyı çek
app.get('/kullanici/:alici', async(req, res) => {
	const { alici } = req.params;
	try{
		const result = await pool.query(
			'SELECT username, profile_image FROM users WHERE username = $1',
			[alici]
		);

		if(result.rows.length > 0){
			const user = result.rows[0];
			const userResponse = {
				username: user.username,
				image_url: user.profile_image ? `uploads/${user.profile_image}` : null
			};

			res.json(userResponse);
		} else{
			res.status(404).json({ error: 'Kullanıcı bulunamadı..'});
		}
	}catch (err) {
		res.status(501).json({ error: 'kullanıcı alınamadı..'});
	}
});


//--Socket.ıo olayları---
io.on('connection', (socket) => {
	console.log('Bir kullanıcı bağlandı.. Socket ID: ', socket.id);

    //Kullanıcı geldiğinde
    socket.on('ben_geldim', (username) => {
        if (username) {
            socket.kullaniciAdi = username;            

            onlineKullanicilar[username] = socket.id;
            console.log(`${username} çevrimiçi oldu.`);

            //Herkese güncel listeyi gönder
            io.emit('online_listesi', Object.keys(onlineKullanicilar));
        }
    });

    //Kullanıcı ayrıldığında
    socket.on('disconnect', () => {
        const gidenKullanici = socket.kullaniciAdi;

        if (gidenKullanici && onlineKullanicilar[gidenKullanici] === socket.id) {
            delete onlineKullanicilar[gidenKullanici];
            console.log(`${gidenKullanici} çevrimdışı oldu.`);
            //Listeyi güncelle
            io.emit('online_listesi', Object.keys(onlineKullanicilar));
        }
    });



	//odaya katılma istegi
	socket.on('odaya_katil', (data) => {
		const k1 = data.kim;
		const k2 = data.kimle;

		//oda ismi üretme (alfabetik)
		const odaIsmi = [k1, k2].sort().join('-');

		socket.join(odaIsmi);	//Kullanıcıyı bu odaya sok
		console.log(`${k1}, ${odaIsmi} odasına girdi..`);

		//odayı sakla mesaj atarken kullan
		socket.aktifOda = odaIsmi;
	});

	//Mesaj gonder
	socket.on('mesaj_gonder', async(data) => {
		//data = { sender: 'ahamet', receiver: 'mehmet', content: 'şifreli_mesaj'}
		const odaIsmi = [data.sender, data.receiver].sort().join('-');

		try{
			//gonderenin şifresini bul
			const senderRes = await pool.query('SELECT password FROM users WHERE username = $1', [data.sender]);
			if (senderRes.rows.length === 0) return; //kullanıcı yoksa dur

			const senderPass = senderRes.rows[0].password;

			//gelen şifeli mesaj
			console.log(`\nGelen şifreli mesaj: ${data.content}`);
			//mesajı çöz
			const safMesaj = desCoz(data.content, senderPass);

			if(!safMesaj) {
				console.log("HATA: MEsaj şifresi çözülemedi, işlem iptal.");
				return;
			}

			console.log(`Mesaj çözüldü: ${safMesaj} (Veritabanına kaydediliyor..)\n`);

			//veritabanına okunabilir halini kaydet
			await pool.query(
				'INSERT INTO messages (sender_username, receiver_username, content) VALUES ($1, $2, $3)',
				[data.sender, data.receiver, safMesaj]
			);

			//Alıcının şifresini bul
			const receiverRes = await pool.query('SELECT password FROM users WHERE username = $1', [data.receiver]);
			let gonderilecekMesaj = safMesaj;	//eğer alıcı bulunamazsa düz gider

			if(receiverRes.rows.length > 0) {
				const receiverPass = receiverRes.rows[0].password;
				//mesajı alıcının anahtarı ile kilitle
				gonderilecekMesaj = desSifrele(safMesaj, receiverPass);
				console.log(`gonderilmek için şifrelenen mesaj: ${gonderilecekMesaj}\n`);
			}

			//zaman
			const simdi = new Date();
			const zaman = simdi.getHours().toString().padStart(2, '0') + ":" +
				      simdi.getMinutes().toString().padStart(2, '0');

			//şifrelenmiş mesajı odaya yay
			io.to(odaIsmi).emit('mesaj_geldi', {
				sender: data.sender,
				receiver: data.receiver,
				content: gonderilecekMesaj,	//şifreli mesaj
				time: zaman
			});
		} catch (err) {
			console.log("Socket hatası: ", err);
		}
	});


	socket.on('diconnect', () => {
                console.log('Kullanıcı ayrıldı: ', socket.id);
        });
});

//app.listen yerine server.listem
/*
app.listen(port, () => {
	console.log('Sunucu ${port} portunda çalışıyor...');
});
*/

server.listen(port, () => {
	console.log(`Sunucu ve Socket.io ${port} portunda hazır`);
});



//Resmi okuyup içindeki şifreyi çıkaran fonksiyon
async function sifreCoz(resimYolu) {
	const image = await Jimp.read(resimYolu);
	const width = image.bitmap.width;
	const height = image.bitmap.height;

	let pixelIndex = 0;
	let mesajUzunlugu = 0;

	//Uzunlugu çöz (ilk 32 piksel)
	for(let i = 0; i < 32; i++) {
		const x = pixelIndex % width;
		const y = Math.floor(pixelIndex / width);

		//Pikselin rengi
		const renk = Jimp.intToRGBA(image.getPixelColor(x, y));

		//Mavi kanalının son biti
		const bit  = renk.b & 1;

		//bu biti uzunluk sayısına ekle
		if(bit === 1){
			mesajUzunlugu |= (1 << i);
		}
		pixelIndex++;
	}

	console.log("Gizli şifre uzunlugu: ", mesajUzunlugu);

	//sacma uzunlukta durdur
	if(mesajUzunlugu <= 0 || mesajUzunlugu > 1000) {
		return null;
	}

	//Karakterleri çöz
	const mesajBytes = [];
	for (let i = 0; i < mesajUzunlugu; i++) {
		let byteDegeri = 0;

		for (let bitSirasi = 0; bitSirasi < 8; bitSirasi++){
			const x = pixelIndex % width;
			const y = Math.floor(pixelIndex / width);

			const renk = Jimp.intToRGBA(image.getPixelColor(x, y));
			const bit = renk.b & 1;

			if(bit === 1) {
				byteDegeri |= (1 << bitSirasi);
			}
			pixelIndex++;
		}
		mesajBytes.push(byteDegeri);
	}

	//Byte dizisini stringe çevir
	return Buffer.from(mesajBytes).toString('utf-8');
}

//Anahtarı 8byte'a ayarla
function anahtariAyarla(parola){
	let yeniParola = parola;
	if (parola.length < 8){
		while (yeniParola.length < 8) yeniParola += " ";
	} else if (parola.length > 8) {
		yeniParola = parola.substring(0, 8);
	}
	return yeniParola;
}

//DES şifreleme
function desSifrele(mesaj, parola) {
	try{
		const key = Buffer.from(anahtariAyarla(parola), 'utf-8');
		const cipher = crypto.createCipheriv('des-ecb', key, null);
		let encrypted = cipher.update(mesaj, 'utf-8', 'base64');
		encrypted += cipher.final('base64');
		return encrypted;
	} catch (e) { console.error(e); return mesaj; }
}

//DES deşifreleme
function desCoz(sifreliMesaj, parola){
	try{
		const key = Buffer.from(anahtariAyarla(parola), 'utf-8');
		const decipher = crypto.createDecipheriv('des-ecb', key, null);
		let decrypted = decipher.update(sifreliMesaj, 'base64', 'utf-8');
		decrypted += decipher.final('utf-8');
		return decrypted;
	} catch (e) {console.error("Çözme hatası:", e); return null;}
}
