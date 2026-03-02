namespace Server.DTOs
{
    //Dışarıdan gelen veriyi karşılamak için
    public class UserRegisterDto
    {
        public string Username { get; set; } = string.Empty;
        public string Password { get; set; } = string.Empty;
    }
}