using System.Collections.ObjectModel;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Services;
using SmartTap.Client.Shared;

namespace SmartTap.Client.ViewModels;

public partial class DashboardViewModel : ViewModelBase
{
    private readonly IAttendanceApi _api;

    public ObservableCollection<StudentPointItem> Students { get; } = new();

    [ObservableProperty] private bool _isLoading;
    [ObservableProperty] private string? _selectedClass;

    public DashboardViewModel(IAttendanceApi api)
    {
        _api = api;
    }

    [RelayCommand]
    private async Task LoadAsync()
    {
        IsLoading = true;
        var response = await _api.GetStudentsAsync();
        Students.Clear();
        if (response.IsSuccessStatusCode && response.Content is not null)
        {
            foreach (var item in response.Content)
            {
                Students.Add(new StudentPointItem(item.Id, item.Name, item.ClassName, 0));
            }
        }
        IsLoading = false;
    }
}

public record StudentPointItem(Guid Id, string Name, string ClassName, int TotalPoints);




