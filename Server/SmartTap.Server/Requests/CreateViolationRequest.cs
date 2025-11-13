namespace SmartTap.Server.Requests;

public record CreateViolationRequest(
    Guid StudentId,
    Guid? AttendanceRecordId,
    string ViolationName,
    int Points
);




