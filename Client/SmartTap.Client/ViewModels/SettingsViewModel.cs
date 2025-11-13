using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Services;
using SmartTap.Client.Shared;

namespace SmartTap.Client.ViewModels;

public partial class SettingsViewModel : ViewModelBase
{
    private readonly IAttendanceApi _api;

    [ObservableProperty] private AppSettingDto? _settings;
    [ObservableProperty] private bool _isBusy;

    public SettingsViewModel(IAttendanceApi api)
    {
        _api = api;
    }

    [RelayCommand]
    private async Task LoadAsync()
    {
        _isBusy = true;
        var response = await _api.GetSettingsAsync();
        if (response.IsSuccessStatusCode)
        {
            Settings = response.Content;
        }
        _isBusy = false;
    }

    [RelayCommand]
    private async Task SaveAsync()
    {
        if (_settings is null) return;
        _isBusy = true;
        await _api.UpdateSettingsAsync(_settings);
        _isBusy = false;
    }
}




