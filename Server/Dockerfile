# ========================================================
# NovaChat .NET 9 Web API - Çok Katmanlı Dockerfile
# ========================================================

# 1. Aşama: Derleme (Build)
FROM mcr.microsoft.com/dotnet/sdk:9.0 AS build
WORKDIR /src

# Proje dosyasını kopyala ve bağımlılıkları önbellekle (Restore cache)
COPY ["Server.csproj", "./"]
RUN dotnet restore "Server.csproj"

# Tüm kodları kopyala ve Release olarak derle
COPY . .
RUN dotnet publish "Server.csproj" -c Release -o /app/publish /p:UseAppHost=false

# 2. Aşama: Çalıştırma (Runtime)
FROM mcr.microsoft.com/dotnet/aspnet:9.0 AS final
WORKDIR /app

# Derlenen çıktıyı kopyala
COPY --from=build /app/publish .

# Ortam değişkenleri ve port tanımı
ENV ASPNETCORE_URLS=http://+:5186
ENV ASPNETCORE_ENVIRONMENT=Production
EXPOSE 5186

ENTRYPOINT ["dotnet", "Server.dll"]
