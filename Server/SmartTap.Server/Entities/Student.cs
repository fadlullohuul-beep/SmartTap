using System.ComponentModel.DataAnnotations;

namespace SmartTap.Server.Entities;

public class Student
{
    public Guid Id { get; set; } = Guid.NewGuid();

    [MaxLength(120)]
    public string Name { get; set; } = string.Empty;

    [MaxLength(50)]
    public string ClassName { get; set; } = string.Empty;

    [MaxLength(64)]
    public string CardUid { get; set; } = string.Empty;

    public bool IsActive { get; set; } = true;

    public ICollection<AttendanceRecord> AttendanceRecords { get; set; } = new List<AttendanceRecord>();

    public ICollection<ViolationRecord> ViolationRecords { get; set; } = new List<ViolationRecord>();
}




