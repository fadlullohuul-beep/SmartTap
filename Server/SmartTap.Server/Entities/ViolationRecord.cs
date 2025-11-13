using System.ComponentModel.DataAnnotations;

namespace SmartTap.Server.Entities;

public class ViolationRecord
{
    public Guid Id { get; set; } = Guid.NewGuid();

    public Guid StudentId { get; set; }

    public Student Student { get; set; } = null!;

    public Guid? AttendanceRecordId { get; set; }

    public AttendanceRecord? AttendanceRecord { get; set; }

    [MaxLength(120)]
    public string ViolationName { get; set; } = string.Empty;

    public int Points { get; set; }

    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
}




