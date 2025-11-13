using SmartTap.Server.Entities;

namespace SmartTap.Server.Requests;

public record AttendanceStatusUpdate(
    AttendanceStatus Status,
    string? Remarks
);




