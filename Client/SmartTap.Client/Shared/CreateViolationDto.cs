namespace SmartTap.Client.Shared;

public record CreateViolationDto(
    Guid StudentId,
    Guid? AttendanceRecordId,
    string ViolationName,
    int Points);




