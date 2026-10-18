using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.SignalR;
using Microsoft.EntityFrameworkCore;
using Server.Data;
using Server.Hubs;

namespace Server.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class SystemController : ControllerBase
    {
        private readonly AppDbContext _context;
        private readonly IHubContext<ChatHub> _hubContext;

        // Statik global şifreleme anahtarı (Varsayılan: AES-256 AÇIK)
        public static bool IsEncryptionEnabled { get; set; } = true;

        public SystemController(AppDbContext context, IHubContext<ChatHub> hubContext)
        {
            _context = context;
            _hubContext = hubContext;
        }

        // GET: /api/system/security
        [HttpGet("security")]
        public IActionResult GetSecurityStatus()
        {
            return Ok(new
            {
                encryptionEnabled = IsEncryptionEnabled,
                mode = IsEncryptionEnabled ? "AES-256" : "Plaintext (Açık İletim)",
                algorithm = IsEncryptionEnabled ? "AES-256-CBC / PKCS7 / 128-bit Random IV" : "Yok (Ham Metin)",
                message = IsEncryptionEnabled 
                    ? "Askeri düzey AES-256 şifreleme aktif." 
                    : "UYARI: Şifreleme devre dışı! Mesajlar ağda ve veritabanında açık metin olarak iletiliyor."
            });
        }

        // POST: /api/system/security?enabled=true/false veya ?mode=aes256/plaintext
        [HttpPost("security")]
        public async Task<IActionResult> SetSecurityStatus([FromQuery] bool? enabled, [FromQuery] string? mode)
        {
            if (enabled.HasValue)
            {
                IsEncryptionEnabled = enabled.Value;
            }
            else if (!string.IsNullOrEmpty(mode))
            {
                IsEncryptionEnabled = mode.ToLower() switch
                {
                    "aes256" or "aes" or "encrypted" or "true" or "1" => true,
                    "plaintext" or "plain" or "raw" or "false" or "0" => false,
                    _ => IsEncryptionEnabled
                };
            }

            // Tüm bağlı Web ve Mobil istemcilere SignalR üzerinden anlık yayın yap
            await _hubContext.Clients.All.SendAsync("SecurityModeChanged", IsEncryptionEnabled);

            return Ok(new
            {
                success = true,
                encryptionEnabled = IsEncryptionEnabled,
                mode = IsEncryptionEnabled ? "AES-256" : "Plaintext (Açık İletim)",
                message = IsEncryptionEnabled 
                    ? "[+] AES-256 şifreleme kalkanı devreye sokuldu." 
                    : "[!] UYARI: Şifreleme kapatıldı. Mesajlar açık iletiliyor."
            });
        }

        // GET: /api/system/last-message (Konsolda paket röntgeni çekmek için)
        [HttpGet("last-message")]
        public async Task<IActionResult> GetLastMessage()
        {
            var lastMsg = await _context.Messages
                .OrderByDescending(m => m.Id)
                .FirstOrDefaultAsync();

            if (lastMsg == null)
            {
                return NotFound(new { message = "Henüz veritabanında kayıtlı mesaj yok." });
            }

            var sender = await _context.Users.FindAsync(lastMsg.SenderId);
            var receiver = await _context.Users.FindAsync(lastMsg.ReceiverId);

            return Ok(new
            {
                id = lastMsg.Id,
                senderId = lastMsg.SenderId,
                senderUsername = sender?.Username ?? "Bilinmiyor",
                receiverId = lastMsg.ReceiverId,
                receiverUsername = receiver?.Username ?? "Bilinmiyor",
                content = lastMsg.Content,
                timestamp = lastMsg.Timestamp
            });
        }

        // GET: /api/system/messages?limit=10 (Canlı veritabanı akışı izleme için)
        [HttpGet("messages")]
        public async Task<IActionResult> GetRecentMessages([FromQuery] int limit = 10)
        {
            var msgs = await _context.Messages
                .OrderByDescending(m => m.Id)
                .Take(limit)
                .ToListAsync();

            var userIds = msgs.Select(m => m.SenderId).Concat(msgs.Select(m => m.ReceiverId)).Distinct().ToList();
            var users = await _context.Users.Where(u => userIds.Contains(u.Id)).ToDictionaryAsync(u => u.Id, u => u.Username);

            var result = msgs.Select(m => new
            {
                id = m.Id,
                senderId = m.SenderId,
                senderUsername = users.GetValueOrDefault(m.SenderId, "Bilinmiyor"),
                receiverId = m.ReceiverId,
                receiverUsername = users.GetValueOrDefault(m.ReceiverId, "Bilinmiyor"),
                content = m.Content,
                timestamp = m.Timestamp
            });

            return Ok(result);
        }
    }
}
