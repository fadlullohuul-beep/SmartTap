using CommunityToolkit.Mvvm.ComponentModel;

namespace SmartTap.Client.Infrastructure;

public partial class AppState : ObservableObject
{
    [ObservableProperty] private string? _token;
    [ObservableProperty] private string? _username;
    [ObservableProperty] private bool _isBusy;
}


