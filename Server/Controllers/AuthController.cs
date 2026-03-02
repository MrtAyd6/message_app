using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using Microsoft.IdentityModel.Tokens;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Server.Data;
using Server.DTOs;
using Server.Models;

namespace Server.Controllers
{
    [ApiController]         //API denetleyici sınıf
    [Route("api/[controller]")] //Dışarıdan ulaşılacak url (/api/auth)
    public class AuthController : ControllerBase
    {
        private readonly AppDbContext _context;     //Veritabanı

        //Dependency Injection
        public AuthController(AppDbContext context)
        {
            _context = context;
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
    }
}