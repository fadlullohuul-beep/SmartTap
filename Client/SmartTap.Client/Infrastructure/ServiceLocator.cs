using Microsoft.Extensions.DependencyInjection;
using Refit;
using SmartTap.Client.Services;
using SmartTap.Client.ViewModels;

namespace SmartTap.Client.Infrastructure;

public static class ServiceLocator
{
    private static ServiceProvider? _provider;

    public static IServiceProvider Provider => _provider ?? throw new InvalidOperationException("ServiceLocator not initialized");

    public static void Initialize()
    {
        var services = new ServiceCollection();

        services.AddSingleton<AppState>();
        services.AddSingleton<NavigationStore>();

        services
            .AddRefitClient<IAttendanceApi>()
            .ConfigureHttpClient(c => c.BaseAddress = new Uri("https://localhost:5001/api/"))
            .AddHttpMessageHandler(provider =>
            {
                return new AuthHeaderHandler(provider.GetRequiredService<AppState>());
            });

        services.AddSingleton<NfcService>();
        services.AddSingleton<ThemeService>();

        services.AddTransient<DashboardViewModel>();
        services.AddTransient<AttendanceViewModel>();
        services.AddTransient<RecapViewModel>();
        services.AddTransient<ViolationsViewModel>();
        services.AddTransient<SettingsViewModel>();
        services.AddTransient<MainShellViewModel>();

        _provider = services.BuildServiceProvider();
    }
}

