using System.Windows;
using SmartTap.Client.Infrastructure;

namespace SmartTap.Client;

public partial class App : Application
{
    protected override void OnStartup(StartupEventArgs e)
    {
        base.OnStartup(e);
        ServiceLocator.Initialize();
    }
}




