using System.Collections.ObjectModel;
using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Services;
using SmartTap.Client.Shared;

namespace SmartTap.Client.ViewModels;

public partial class ViolationsViewModel : ViewModelBase
{
    private readonly IAttendanceApi _api;

    public ObservableCollection<ViolationDto> Records { get; } = new();

    [ObservableProperty] private StudentDto? _selectedStudent;
    [ObservableProperty] private string _violationName = string.Empty;
    [ObservableProperty] private int _points = 5;

    public ViolationsViewModel(IAttendanceApi api)
    {
        _api = api;
    }

    [RelayCommand]
    private async Task LoadAsync()
    {
        if (_selectedStudent is null) return;
        var response = await _api.GetViolationsAsync(_selectedStudent.Id);
        Records.Clear();
        if (response.IsSuccessStatusCode && response.Content is not null)
        {
            foreach (var record in response.Content)
            {
                Records.Add(record);
            }
        }
    }

    [RelayCommand]
    private async Task SaveAsync()
    {
        if (_selectedStudent is null || string.IsNullOrWhiteSpace(_violationName)) return;

        var request = new CreateViolationDto(_selectedStudent.Id, null, _violationName, _points);
        var response = await _api.CreateViolationAsync(request);
        if (response.IsSuccessStatusCode && response.Content is not null)
        {
            Records.Insert(0, response.Content);
            ViolationName = string.Empty;
        }
    }
}




