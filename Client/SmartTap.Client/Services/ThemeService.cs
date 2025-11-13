using MahApps.Metro.Controls;
using MahApps.Metro.Theming;

namespace SmartTap.Client.Services;

public class ThemeService
{
    public void ApplyTheme(string colorScheme = "Blue", bool isDark = true)
    {
        var themeManager = ThemeManager.Current;
        var theme = themeManager.GetTheme(isDark ? "Dark" : "Light", colorScheme);
        if (theme is null) return;

        themeManager.ChangeTheme(App.Current, theme);

        if (Application.Current.MainWindow is MetroWindow window)
        {
            themeManager.ChangeTheme(window, theme);
        }
    }
}




