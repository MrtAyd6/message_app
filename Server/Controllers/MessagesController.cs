using Server.Data;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authorization;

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
    }
}