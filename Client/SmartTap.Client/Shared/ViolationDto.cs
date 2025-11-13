namespace SmartTap.Client.Shared;

public record ViolationDto(
    Guid Id,
    Guid StudentId,
    Guid? AttendanceRecordId,
    string ViolationName,
    int Points,
    DateTime CreatedAt);




