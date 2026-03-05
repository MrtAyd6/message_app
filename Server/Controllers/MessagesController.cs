using Server.Data;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authorization;
using System.Security.Claims;

namespace Server.Controllers
{
    [Authorize]     //Giriş yapanlar mesajları görebilir
    [ApiController]
    [Route("api/[controller]")]
    public class MessagesController : ControllerBase
    {
        private readonly AppDbContext _context;

        public MessagesController(AppDbContext context)
        {
            _context = context;
        }
        /*
        //GET: /api/messages
        [HttpGet]
        public async Task<IActionResult> GetPastMessages()
        {
            //Veritabanındaki mesajları al ve gereklibilgileri göster
            var messages = await _context.Messages
                .OrderBy(m => m.Timestamp)  //Eskiden yeniye doğru sırala
                .Select(m => new
                {
                    user = _context.Users.FirstOrDefault(u => u.Id == m.SenderId) != null
                        ? _context.Users.FirstOrDefault(u => u.Id == m.SenderId)!.Username
                        : "Anonim",     //Eğer sender id 0 ise anonim yaz
                    message = m.Content,
                    timestamp = m.Timestamp
                })
                .ToListAsync();
            
            return Ok(messages);
        }
        */

        //GET: /api/messages/{otherUserId}
        [HttpGet("{otherUserId}")]
        public async Task<IActionResult> GetPrivateMessages(int otherUserId)
        {
            var myId = int.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);

            //Veritabanından iki kişi arasındaki mesajları al
            var messages = await _context.Messages
                .Where(m => (m.SenderId == myId && m.ReceiverId == otherUserId) ||
                            (m.SenderId == otherUserId && m.ReceiverId == myId))
                .OrderBy(m => m.Timestamp)  //Tarihe göre sırala
                .Select(m => new
                {
                    user = m.SenderId == myId
                            ? User.Identity!.Name
                            : _context.Users.FirstOrDefault(u => u.Id == m.SenderId)!.Username,
                    messages = m.Content,
                    timestamp = m.Timestamp
                })
                .ToListAsync();
            
            return Ok(messages);
        }
    }
}