using Microsoft.AspNetCore.Identity;

namespace SmartTap.Server.Models;

public class ApplicationUser : IdentityUser
{
    public string? DisplayName { get; set; }
}




