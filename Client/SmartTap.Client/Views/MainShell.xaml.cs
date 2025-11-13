using System.Windows;
using Microsoft.Extensions.DependencyInjection;
using SmartTap.Client.Infrastructure;
using SmartTap.Client.ViewModels;

namespace SmartTap.Client.Views;

public partial class MainShell : MahApps.Metro.Controls.MetroWindow
{
    public MainShell()
    {
        InitializeComponent();
        DataContext = ServiceLocator.Provider.GetRequiredService<MainShellViewModel>();
    }
}


