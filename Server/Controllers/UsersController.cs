using Server.Data;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using System.Security.Claims;
using Server.Hubs;

namespace Server.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class UsersController : ControllerBase
    {
        private readonly AppDbContext _context;

        public UsersController(AppDbContext context)
        {
            _context = context;
        }

        [HttpGet]
        public async Task<IActionResult> GetUsers()
        {
            var myIdClaim = User.FindFirstValue(ClaimTypes.NameIdentifier);
            if (string.IsNullOrEmpty(myIdClaim) || !int.TryParse(myIdClaim, out int myId))
            {
                return Unauthorized();
            }

            var dbUsers = await _context.Users
                .Where(u => u.Id != myId)
                .OrderBy(u => u.Username)
                .Select(u => new
                {
                    u.Id,
                    u.Username
                })
                .ToListAsync();

            var userList = dbUsers.Select(u => new
            {
                u.Id,
                u.Username,
                IsOnline = ChatHub.OnlineUsers.ContainsKey(u.Id)
            }).ToList();

            return Ok(userList);
        }
    }
}