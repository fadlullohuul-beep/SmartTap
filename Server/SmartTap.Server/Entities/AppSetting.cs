namespace SmartTap.Server.Entities;

public class AppSetting
{
    public int Id { get; set; } = 1;

    public TimeOnly CheckInStart { get; set; } = new(6, 0);

    public TimeOnly CheckInLateAfter { get; set; } = new(7, 0);

    public TimeOnly PrayerBreakStart { get; set; } = new(12, 0);

    public TimeOnly PrayerBreakEnd { get; set; } = new(13, 0);

    public TimeOnly CheckOutStart { get; set; } = new(15, 0);

    public TimeOnly CheckOutEnd { get; set; } = new(17, 0);

    public int TermMonth { get; set; } = DateTime.UtcNow.Month;

    public int TermYear { get; set; } = DateTime.UtcNow.Year;
}




