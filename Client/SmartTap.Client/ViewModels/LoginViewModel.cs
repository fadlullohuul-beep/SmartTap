using System.Windows.Input;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Infrastructure;
using SmartTap.Client.Services;

namespace SmartTap.Client.ViewModels;

public partial class LoginViewModel : ViewModelBase
{
    private readonly IAttendanceApi _api;
    private readonly AppState _appState;

    [ObservableProperty]
    private string _username = string.Empty;

    [ObservableProperty]
    private string _password = string.Empty;

    [ObservableProperty]
    private string _serverUrl = "https://localhost:5001/api/";

    [ObservableProperty]
    private bool _isLoading;

    [ObservableProperty]
    private string? _errorMessage;

    public LoginViewModel()
    {
        _api = ServiceLocator.Provider.GetRequiredService<IAttendanceApi>();
        _appState = ServiceLocator.Provider.GetRequiredService<AppState>();
    }

    [RelayCommand]
    private async Task LoginAsync()
    {
        if (string.IsNullOrWhiteSpace(Username) || string.IsNullOrWhiteSpace(Password))
        {
            ErrorMessage = "Username dan password harus diisi";
            return;
        }

        IsLoading = true;
        ErrorMessage = null;

        try
        {
            var response = await _api.LoginAsync(new Shared.LoginRequest
            {
                UserName = Username,
                Password = Password
            });

            _appState.Token = response.Token;
            _appState.Username = response.Username;

            var navStore = ServiceLocator.Provider.GetRequiredService<NavigationStore>();
            navStore.CurrentViewModel = ServiceLocator.Provider.GetRequiredService<MainShellViewModel>();
        }
        catch (Exception ex)
        {
            ErrorMessage = $"Login gagal: {ex.Message}";
        }
        finally
        {
            IsLoading = false;
        }
    }
}

