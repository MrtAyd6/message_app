using Server.Data;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using System.Security.Claims;

namespace Server.Controllers
{
    [Authorize]     //Sadece giris yapanlar listeyi görebilir
    [ApiController]
    [Route("api/[controller]")]
    public class UsersController : ControllerBase
    {
        private readonly AppDbContext _context;
        public UsersController(AppDbContext context) { _context = context; }

        [HttpGet]
        public async Task<IActionResult> GetUsers()
        {
            //Kendi ID'mizi tokendan okuyoruz
            var myId = int.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);

            // diğer kullanıcıların ID ve isimlerini al
            var users = await _context.Messages.Select(m => m.SenderId).Distinct().ToListAsync();   //Hata önleme
            var userList = await _context.Users
                .Where(u => u.Id != myId)
                .Select( u => new { u.Id, u.Username })
                .ToListAsync();

            return Ok(userList);
        }
    }
}