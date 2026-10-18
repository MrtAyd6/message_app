using Server.Data;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authorization;
using System.Security.Claims;

namespace Server.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class MessagesController : ControllerBase
    {
        private readonly AppDbContext _context;

        public MessagesController(AppDbContext context)
        {
            _context = context;
        }

        // GET: /api/messages/{otherUserId}
        [HttpGet("{otherUserId}")]
        public async Task<IActionResult> GetPrivateMessages(int otherUserId)
        {
            var myIdClaim = User.FindFirstValue(ClaimTypes.NameIdentifier);
            if (string.IsNullOrEmpty(myIdClaim) || !int.TryParse(myIdClaim, out int myId))
            {
                return Unauthorized();
            }

            var currentUsername = User.Identity?.Name ?? "Ben";

            var messages = await _context.Messages
                .Where(m => (m.SenderId == myId && m.ReceiverId == otherUserId) ||
                            (m.SenderId == otherUserId && m.ReceiverId == myId))
                .OrderBy(m => m.Timestamp)
                .Select(m => new
                {
                    user = m.SenderId == myId
                            ? currentUsername
                            : _context.Users.Where(u => u.Id == m.SenderId).Select(u => u.Username).FirstOrDefault() ?? "Kullanıcı",
                    message = m.Content,
                    timestamp = m.Timestamp
                })
                .ToListAsync();

            return Ok(messages);
        }
    }
}