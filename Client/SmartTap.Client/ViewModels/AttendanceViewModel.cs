using System.Collections.ObjectModel;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Infrastructure;
using SmartTap.Client.Services;
using SmartTap.Client.Shared;

namespace SmartTap.Client.ViewModels;

public partial class AttendanceViewModel : ViewModelBase
{
    private readonly AppState _appState;
    private readonly IAttendanceApi _api;
    private readonly NfcService _nfcService;

    public ObservableCollection<AttendanceRecordDto> Records { get; } = new();

    [ObservableProperty] private DateOnly _selectedDate = DateOnly.FromDateTime(DateTime.Now);
    [ObservableProperty] private string? _statusMessage;

    public AttendanceViewModel(AppState appState, IAttendanceApi api, NfcService nfcService)
    {
        _appState = appState;
        _api = api;
        _nfcService = nfcService;

        _nfcService.CardScanned += OnCardScanned;
    }

    [RelayCommand]
    private async Task RefreshAsync()
    {
        var response = await _api.GetDailyAsync(_selectedDate.ToString("yyyy-MM-dd"));
        if (!response.IsSuccessStatusCode || response.Content is null)
        {
            StatusMessage = "Gagal memuat data absensi";
            return;
        }

        Records.Clear();
        foreach (var record in response.Content)
        {
            Records.Add(record);
        }
        StatusMessage = $"Memuat {Records.Count} data";
    }

    private async void OnCardScanned(object? sender, string cardUid)
    {
        var request = new AttendanceScanDto(cardUid, DateTime.UtcNow, "Present");
        var response = await _api.LogScanAsync(request);
        StatusMessage = response.IsSuccessStatusCode ? $"Kartu {cardUid} tercatat" : "Kartu tidak terdaftar";
        await RefreshAsync();
    }
}




