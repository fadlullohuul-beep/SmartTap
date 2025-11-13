namespace SmartTap.Server.Options;

public class JwtOptions
{
    public const string SectionName = "Jwt";
    public string Issuer { get; set; } = "SmartTap.Server";
    public string Audience { get; set; } = "SmartTap.Client";
    public string SigningKey { get; set; } = "replace-this-with-a-secure-key";
    public int ExpiryMinutes { get; set; } = 480;
}




