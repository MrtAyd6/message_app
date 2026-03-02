using Microsoft.EntityFrameworkCore;
using Server.Models;

namespace Server.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) {}

        //Veritabanı tabloları
        public DbSet<User> Users { get; set;}
        public DbSet<Message> Messages { get; set; }
    }
}