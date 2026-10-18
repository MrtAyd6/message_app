using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using Microsoft.IdentityModel.Tokens;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Server.Data;
using Server.DTOs;
using Server.Models;
using Microsoft.AspNetCore.Authorization;

namespace Server.Controllers
{
    [ApiController]         //API denetleyici sınıf
    [Route("api/[controller]")] //Dışarıdan ulaşılacak url (/api/auth)
    public class AuthController : ControllerBase
    {
        private readonly AppDbContext _context;     //Veritabanı
        private readonly IConfiguration _configuration;

        //Dependency Injection
        public AuthController(AppDbContext context, IConfiguration configuration)
        {
            _context = context;
            _configuration = configuration;
        }

        [HttpPost("register")]      //Dışarıdan veri göndereceğimi için post
        public async Task<IActionResult> Register(UserRegisterDto request)
        {
            //Kullanıcı adı alınmış mı?
            if(await _context.Users.AnyAsync(u => u.Username == request.Username))
            {
                return BadRequest("Bu kullanıcı adı zaten alınmış.");
            }

            //Şifreyi şifreleme
            string passwordHash = BCrypt.Net.BCrypt.HashPassword(request.Password);

            //Gelen verilerle yeni kullanıcı oluştur
            var newUser = new User
            {
                Username = request.Username,
                PasswordHash = passwordHash,
            };

            //Veritabanı listesine ekle
            _context.Users.Add(newUser);
            //Değişiklikleri veritabanına kaydet
            await _context.SaveChangesAsync();

            return Ok(new { message = "Kullanıcı başarıyla kaydedildi!"});
        }
    
        [HttpPost("login")]         //Dışarıdan giriş yapmak için post (/api/auth/login)
        public async Task<IActionResult> Login(UserLoginDto request)
        {
            //Kullanıcı kontrolü
            var user = await _context.Users.FirstOrDefaultAsync(u => u.Username == request.Username);

            if(user == null)
            {
                return BadRequest("Kullanıcı adı veya şifre hatalı.");
            }

            //Şifre kontrolü
            if(!BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash))
            {
                return BadRequest("Kullanıcı adı veya şifre hatalı.");
            }

            //Token oluşturma
            var secretKey = _configuration["Jwt:Key"];
            var key = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(secretKey!));

            //Token'ı imzala
            var creds = new SigningCredentials(key, SecurityAlgorithms.HmacSha256);

            //Kullanıcı bilgilerini tokena yaz
            var claims = new[]
            {
                new Claim(ClaimTypes.NameIdentifier, user.Id.ToString()),
                new Claim(ClaimTypes.Name, user.Username)
            };

            //Toke kuralları
            var tokenOptions = new JwtSecurityToken(
                claims: claims,
                expires: DateTime.Now.AddDays(1),
                signingCredentials: creds
            );

            //Tokenı metin formatına çevir
            string token = new JwtSecurityTokenHandler().WriteToken(tokenOptions);

            //Tokenı kullanıcıya gönder
            return Ok(new { token = token, userId = user.Id, username = user.Username, message = "Başarıyla giriş yapıldı!" });
        }
    
        [Authorize]     //Sadece tokenı olanlar girebilsin
        [HttpGet("me")]
        public IActionResult GetMyProfile()
        {
            //Tokenı onaylanan kullanıcının bilgilerini oku
            var userId = User.FindFirstValue(ClaimTypes.NameIdentifier);
            var username = User.FindFirstValue(ClaimTypes.Name);

            return Ok(new
            {
                message = "Gizli alana hoş geldin!",
                id = userId,
                user = username
            });
        }
    }
}