using SmartTap.Server.Entities;

namespace SmartTap.Server.Requests;

public record AttendanceScanRequest(
    string CardUid,
    DateTime ScanTime,
    AttendanceStatus Status,
    bool IsCheckout = false
);




