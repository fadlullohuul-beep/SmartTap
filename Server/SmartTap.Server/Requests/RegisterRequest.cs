namespace SmartTap.Server.Requests;

public record RegisterRequest(
    string UserName,
    string Password,
    string DisplayName,
    string Role = "Operator"
);




