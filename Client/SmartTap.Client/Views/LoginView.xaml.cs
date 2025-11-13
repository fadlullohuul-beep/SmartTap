using System.Windows;
using System.Windows.Controls;
using SmartTap.Client.ViewModels;
using MahApps.Metro.Controls;

namespace SmartTap.Client.Views;

public partial class LoginView : MetroWindow
{
    public LoginView()
    {
        InitializeComponent();
        DataContext = new LoginViewModel();
        PasswordBox.PasswordChanged += (s, e) =>
        {
            if (DataContext is LoginViewModel vm)
            {
                vm.Password = PasswordBox.Password;
            }
        };
    }
}



