using CommunityToolkit.Mvvm.ComponentModel;
using CommunityToolkit.Mvvm.Input;
using SmartTap.Client.Infrastructure;

namespace SmartTap.Client.ViewModels;

public partial class MainShellViewModel : ViewModelBase
{
    private readonly NavigationStore _navigationStore;
    private readonly IServiceProvider _provider;

    [ObservableProperty] private string _title = "SmartTap Attendance";

    public ObservableObject? CurrentViewModel => _navigationStore.CurrentViewModel;

    public MainShellViewModel(NavigationStore navigationStore, IServiceProvider provider)
    {
        _navigationStore = navigationStore;
        _provider = provider;
        _navigationStore.PropertyChanged += (_, _) => OnPropertyChanged(nameof(CurrentViewModel));
        ShowDashboard();
    }

    [RelayCommand]
    private void ShowDashboard() => NavigateTo<DashboardViewModel>();

    [RelayCommand]
    private void ShowAttendance() => NavigateTo<AttendanceViewModel>();

    [RelayCommand]
    private void ShowRecap() => NavigateTo<RecapViewModel>();

    [RelayCommand]
    private void ShowViolations() => NavigateTo<ViolationsViewModel>();

    [RelayCommand]
    private void ShowSettings() => NavigateTo<SettingsViewModel>();

    private void NavigateTo<TViewModel>() where TViewModel : ObservableObject
    {
        _navigationStore.CurrentViewModel = (ObservableObject)_provider.GetService(typeof(TViewModel))!;
    }
}




