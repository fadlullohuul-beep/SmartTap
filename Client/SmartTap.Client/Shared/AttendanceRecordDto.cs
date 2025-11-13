namespace SmartTap.Client.Shared;

public record AttendanceRecordDto(
    Guid Id,
    Guid StudentId,
    DateOnly AttendanceDate,
    TimeOnly? CheckInTime,
    TimeOnly? CheckOutTime,
    string Status,
    string? Remarks,
    int ViolationPoints);




