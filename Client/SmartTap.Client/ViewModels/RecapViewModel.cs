using System.Collections.ObjectModel;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Services;

namespace SmartTap.Client.ViewModels;

public partial class RecapViewModel : ViewModelBase
{
    private readonly IAttendanceApi _api;

    public ObservableCollection<MonthlyRecapItem> Items { get; } = new();

    [ObservableProperty] private DateOnly _month = DateOnly.FromDateTime(DateTime.Today);
    [ObservableProperty] private bool _isBusy;

    public RecapViewModel(IAttendanceApi api)
    {
        _api = api;
    }

    [RelayCommand]
    private async Task LoadAsync()
    {
        _isBusy = true;
        Items.Clear();
        // Placeholder: actual API endpoint to be defined
        await Task.Delay(100);
        _isBusy = false;
    }
}

public record MonthlyRecapItem(Guid StudentId, string Name, string ClassName, int Present, int Late, int Alpha, int Permit, int Sick);




