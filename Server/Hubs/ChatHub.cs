using Server.Data;
using Server.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.SignalR;
using System.Security.Claims;
using Microsoft.AspNetCore.Http.HttpResults;

namespace Server.Hubs
{
    [Authorize]         //Sadece tokenı olanlar bu odaya girebilir
    public class ChatHub : Hub
    {
        private readonly AppDbContext _context;     //Veri tabanı bağlantısı

        public ChatHub(AppDbContext context)
        {
            _context = context;
        }

        //Tokendan kullanıcı bilgisini al
        public async Task SendMessage(string message)
        {
            //Tokendan bilgileri okuma
            var userId = int.Parse(Context.UserIdentifier!);
            var username = Context.User?.Identity?.Name;
            
            var currentTime = DateTime.UtcNow;

            var newMessage = new Message
            {
                SenderId = userId,
                ReceiverId = 0,
                Content = message,
                Timestamp = currentTime
            };

            _context.Messages.Add(newMessage);
            await _context.SaveChangesAsync();

            await Clients.All.SendAsync("ReceiveMessage", username, message, currentTime);
        }
    }
}