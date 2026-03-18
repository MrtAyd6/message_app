using Server.Data;
using Server.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.SignalR;
using System.Collections.Concurrent;

namespace Server.Hubs
{
    [Authorize]         //Sadece tokenı olanlar bu odaya girebilir
    public class ChatHub : Hub
    {
        private readonly AppDbContext _context;     //Veri tabanı bağlantısı

        public static readonly ConcurrentDictionary<int, int> OnlineUsers = new();  //çevrimiçi listesi

        public ChatHub(AppDbContext context)
        {
            _context = context;
        }

        // Kullanıcı sekme açtığında
        public override async Task OnConnectedAsync()
        {
            var userId = int.Parse(Context.UserIdentifier!);
            await Groups.AddToGroupAsync(Context.ConnectionId, userId.ToString());

            var currentConnections = OnlineUsers.AddOrUpdate(userId, 1, (key, count) => count + 1); //listeye ekle ve bağlantı sayısını bir arttır

            //Eğer ilk kez bağlandıysa herkese bildir
            if(currentConnections == 1)
            {
                await Clients.Others.SendAsync("UserStatusChanged", userId, true);
            }

            await base.OnConnectedAsync();
        }

        // Kullanıcı bağlantı kestiğinde
        public override async Task OnDisconnectedAsync(Exception? exception)
        {
            var userId = int.Parse(Context.UserIdentifier!);

            //Bağlantı sayısını azalt
            if(OnlineUsers.TryGetValue(userId, out int count))
            {
                var newCount = count - 1;
                if(newCount <= 0)
                {
                    //sayı 0a düşerse çevrimiçi listesinden sil
                    OnlineUsers.TryRemove(userId, out _);
                    await Clients.Others.SendAsync("UserStatusChanged", userId, false);
                }
                else
                {
                    OnlineUsers[userId] = newCount;
                }
            }

            await base.OnDisconnectedAsync(exception);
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