using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartTap.Server.Data;
using SmartTap.Server.Entities;
using SmartTap.Server.Requests;

namespace SmartTap.Server.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class AttendanceController(AppDbContext db) : ControllerBase
{
    [HttpGet("{date}")]
    public async Task<ActionResult<IEnumerable<AttendanceRecord>>> GetDaily(DateOnly date)
    {
        var records = await db.AttendanceRecords
            .Include(a => a.Student)
            .Where(a => a.AttendanceDate == date)
            .OrderBy(a => a.CheckInTime)
            .AsNoTracking()
            .ToListAsync();

        return Ok(records);
    }

    [HttpPost("scan")]
    public async Task<ActionResult<AttendanceRecord>> LogScan([FromBody] AttendanceScanRequest request)
    {
        var student = await db.Students.SingleOrDefaultAsync(s => s.CardUid == request.CardUid);
        if (student is null)
        {
            return NotFound("Card not registered");
        }

        var date = request.ScanTime.Date;
        var time = TimeOnly.FromDateTime(request.ScanTime);

        var record = await db.AttendanceRecords
            .FirstOrDefaultAsync(a => a.StudentId == student.Id && a.AttendanceDate == DateOnly.FromDateTime(date));

        if (record is null)
        {
            record = new AttendanceRecord
            {
                StudentId = student.Id,
                AttendanceDate = DateOnly.FromDateTime(date),
                CheckInTime = time,
                Status = request.Status
            };
            db.AttendanceRecords.Add(record);
        }
        else if (record.CheckOutTime is null && request.IsCheckout)
        {
            record.CheckOutTime = time;
        }
        else
        {
            record.CheckInTime ??= time;
            record.Status = request.Status;
        }

        await db.SaveChangesAsync();
        return Ok(record);
    }

    [HttpPut("{id:guid}/status")]
    public async Task<IActionResult> UpdateStatus(Guid id, [FromBody] AttendanceStatusUpdate request)
    {
        var record = await db.AttendanceRecords.FindAsync(id);
        if (record is null) return NotFound();

        record.Status = request.Status;
        record.Remarks = request.Remarks;
        await db.SaveChangesAsync();

        return NoContent();
    }

    [HttpGet("recap/{year:int}/{month:int}")]
    public async Task<ActionResult> GetMonthlyRecap(int year, int month)
    {
        var startDate = new DateOnly(year, month, 1);
        var endDate = startDate.AddMonths(1).AddDays(-1);

        var recap = await db.Students
            .Select(s => new
            {
                StudentId = s.Id,
                StudentName = s.Name,
                ClassName = s.ClassName,
                PresentCount = db.AttendanceRecords
                    .Count(a => a.StudentId == s.Id &&
                               a.AttendanceDate >= startDate &&
                               a.AttendanceDate <= endDate &&
                               a.Status == AttendanceStatus.Present),
                LateCount = db.AttendanceRecords
                    .Count(a => a.StudentId == s.Id &&
                               a.AttendanceDate >= startDate &&
                               a.AttendanceDate <= endDate &&
                               a.Status == AttendanceStatus.Late),
                AlphaCount = db.AttendanceRecords
                    .Count(a => a.StudentId == s.Id &&
                               a.AttendanceDate >= startDate &&
                               a.AttendanceDate <= endDate &&
                               a.Status == AttendanceStatus.Alpha),
                PermitCount = db.AttendanceRecords
                    .Count(a => a.StudentId == s.Id &&
                               a.AttendanceDate >= startDate &&
                               a.AttendanceDate <= endDate &&
                               a.Status == AttendanceStatus.Permit),
                SickCount = db.AttendanceRecords
                    .Count(a => a.StudentId == s.Id &&
                               a.AttendanceDate >= startDate &&
                               a.AttendanceDate <= endDate &&
                               a.Status == AttendanceStatus.Sick)
            })
            .AsNoTracking()
            .ToListAsync();

        return Ok(recap);
    }

    [HttpGet("dashboard")]
    public async Task<ActionResult> GetDashboardSummary()
    {
        var summary = await db.Students
            .Select(s => new
            {
                StudentId = s.Id,
                StudentName = s.Name,
                ClassName = s.ClassName,
                TotalPoints = db.ViolationRecords
                    .Where(v => v.StudentId == s.Id)
                    .Sum(v => (int?)v.Points) ?? 0
            })
            .AsNoTracking()
            .OrderByDescending(x => x.TotalPoints)
            .ToListAsync();

        return Ok(summary);
    }
}


