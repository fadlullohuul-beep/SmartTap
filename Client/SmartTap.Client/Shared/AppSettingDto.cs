namespace SmartTap.Client.Shared;

public record AppSettingDto(
    TimeOnly CheckInStart,
    TimeOnly CheckInLateAfter,
    TimeOnly PrayerBreakStart,
    TimeOnly PrayerBreakEnd,
    TimeOnly CheckOutStart,
    TimeOnly CheckOutEnd,
    int TermMonth,
    int TermYear);




