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

        /*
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
        */

        public async Task SendPrivateMessage(int receiverId, string message)
        {
            //Gönderen kişinin bilgilerini tokendan al
            var senderId = int.Parse(Context.UserIdentifier!);
            var senderUsername = Context.User?.Identity?.Name;

            var newMessage = new Message
            {
                SenderId = senderId,
                ReceiverId = receiverId,
                Content = message,
                Timestamp = DateTime.UtcNow
            };

            _context.Messages.Add(newMessage);
            await _context.SaveChangesAsync();

            //1. mesajı alıcıya gönder
            await Clients.User(receiverId.ToString()).SendAsync("ReceiveMessage", senderUsername, message, newMessage.Timestamp);
            //2 mesajı göndericiye gönder
            await Clients.User(senderId.ToString()).SendAsync("ReceiveMessage", senderUsername, message, newMessage.Timestamp);
        }
    }
}