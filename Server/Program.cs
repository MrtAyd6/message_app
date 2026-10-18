using Server.Data;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.IdentityModel.Tokens;
using System.Text;
 


var builder = WebApplication.CreateBuilder(args);       //Uygulamayı inşa eden builder

//1- Servis Kayıtları

//Veritabanı
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

//API denetleyicileri
builder.Services.AddControllers();

//Swagger
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

var jwtKey = builder.Configuration.GetSection("Jwt:Key").Value;
var keyByteArray = Encoding.UTF8.GetBytes(jwtKey!);

builder.Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(options =>
    {
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(keyByteArray),
            ValidateIssuer = false,
            ValidateAudience = false
        };

        //SignalR için
        options.Events = new JwtBearerEvents
        {
            OnMessageReceived = context =>
            {
                var accessToken = context.Request.Query["access_token"];
                var path = context.HttpContext.Request.Path;

                if(!string.IsNullOrEmpty(accessToken) && path.StartsWithSegments("/chatHub"))
                {
                    context.Token = accessToken;
                }
                return Task.CompletedTask;
            }
        };
    });

//Web sitelerinin sunucuya erişmesine izin ver
builder.Services.AddCors(options =>
{
    options.AddPolicy("CorsPolicy", policy =>
    {
        policy.SetIsOriginAllowed(origin => true)
            .AllowAnyHeader()
            .AllowAnyMethod()
            .AllowCredentials();
    });
});

builder.Services.AddSignalR();

var app = builder.Build();

// Otomatik Veritabanı Migration ve Bağlantı Kontrolü (Docker ve Yerel Kurulumlar için)
using (var scope = app.Services.CreateScope())
{
    var services = scope.ServiceProvider;
    var logger = services.GetRequiredService<ILogger<Program>>();
    for (int retry = 0; retry < 10; retry++)
    {
        try
        {
            var dbContext = services.GetRequiredService<AppDbContext>();
            dbContext.Database.Migrate();
            logger.LogInformation(">>> [PostgreSQL]: Veritabani ve tablolari (Migrations) basariyla hazirlandi.");
            break;
        }
        catch (Exception ex)
        {
            logger.LogWarning($">>> [PostgreSQL]: Veritabani henuz hazir degil ({retry + 1}/10). Tekrar deneniyor... Hata: {ex.Message}");
            System.Threading.Thread.Sleep(2000);
        }
    }
}

// 2- HTTP istek tüneli (Middleware)
app.UseSwagger();
app.UseSwaggerUI();

if (app.Configuration["ENABLE_HTTPS"] == "true")
{
    app.UseHttpsRedirection();
}

app.UseCors("CorsPolicy");

app.UseAuthentication();    // kimlik sorma
app.UseAuthorization();     // yetkilendirme

// URL isteklerini yönlendir
app.MapControllers();
app.MapHub<Server.Hubs.ChatHub>("/chatHub");    // Canlı bağlantı endpointi

app.Run();