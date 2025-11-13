using Microsoft.AspNetCore.Identity.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore;
using SmartTap.Server.Entities;
using SmartTap.Server.Models;

namespace SmartTap.Server.Data;

public class AppDbContext(DbContextOptions<AppDbContext> options)
    : IdentityDbContext<ApplicationUser>(options)
{
    public DbSet<Student> Students => Set<Student>();
    public DbSet<AttendanceRecord> AttendanceRecords => Set<AttendanceRecord>();
    public DbSet<ViolationRecord> ViolationRecords => Set<ViolationRecord>();
    public DbSet<AppSetting> AppSettings => Set<AppSetting>();

    protected override void OnModelCreating(ModelBuilder builder)
    {
        base.OnModelCreating(builder);

        builder.Entity<Student>()
            .HasIndex(s => s.CardUid)
            .IsUnique();

        builder.Entity<AttendanceRecord>()
            .HasOne(a => a.Student)
            .WithMany(s => s.AttendanceRecords)
            .HasForeignKey(a => a.StudentId)
            .OnDelete(DeleteBehavior.Cascade);

        builder.Entity<ViolationRecord>()
            .HasOne(v => v.Student)
            .WithMany(s => s.ViolationRecords)
            .HasForeignKey(v => v.StudentId)
            .OnDelete(DeleteBehavior.Cascade);

        builder.Entity<ViolationRecord>()
            .HasOne(v => v.AttendanceRecord)
            .WithMany(a => a.Violations)
            .HasForeignKey(v => v.AttendanceRecordId)
            .OnDelete(DeleteBehavior.SetNull);
    }
}




