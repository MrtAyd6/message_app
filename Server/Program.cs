using Server.Data;
using Microsoft.EntityFrameworkCore;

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

var app = builder.Build();


//2- HTTP istek tüneli (MiddleWare)

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

//Gelen istekleri https'e yönlendir
app.UseHttpsRedirection();

//Kimlik Doğrulama
app.UseAuthorization();

//URL isteklerini yönlendir
app.MapControllers();

app.Run();