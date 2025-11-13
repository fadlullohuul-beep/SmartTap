using System.ComponentModel.DataAnnotations;

namespace SmartTap.Server.Entities;

public class AttendanceRecord
{
    public Guid Id { get; set; } = Guid.NewGuid();

    public Guid StudentId { get; set; }

    public Student Student { get; set; } = null!;

    public DateOnly AttendanceDate { get; set; }

    public TimeOnly? CheckInTime { get; set; }

    public TimeOnly? CheckOutTime { get; set; }

    public AttendanceStatus Status { get; set; } = AttendanceStatus.Alpha;

    [MaxLength(250)]
    public string? Remarks { get; set; }

    public int ViolationPoints { get; set; }

    public ICollection<ViolationRecord> Violations { get; set; } = new List<ViolationRecord>();
}




