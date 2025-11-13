namespace SmartTap.Client.Shared;

public record AttendanceScanDto(
    string CardUid,
    DateTime ScanTime,
    string Status,
    bool IsCheckout = false);




