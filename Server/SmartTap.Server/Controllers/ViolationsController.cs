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
public class ViolationsController(AppDbContext db) : ControllerBase
{
    [HttpGet("{studentId:guid}")]
    public async Task<ActionResult<IEnumerable<ViolationRecord>>> GetByStudent(Guid studentId)
    {
        var records = await db.ViolationRecords
            .Where(v => v.StudentId == studentId)
            .OrderByDescending(v => v.CreatedAt)
            .AsNoTracking()
            .ToListAsync();

        return Ok(records);
    }

    [HttpPost]
    public async Task<ActionResult<ViolationRecord>> Create([FromBody] CreateViolationRequest request)
    {
        var exists = await db.Students.AnyAsync(s => s.Id == request.StudentId);
        if (!exists)
        {
            return NotFound("Student not found");
        }

        var record = new ViolationRecord
        {
            StudentId = request.StudentId,
            AttendanceRecordId = request.AttendanceRecordId,
            ViolationName = request.ViolationName,
            Points = request.Points,
            CreatedAt = DateTime.UtcNow
        };

        db.ViolationRecords.Add(record);

        if (request.AttendanceRecordId is not null)
        {
            var attendance = await db.AttendanceRecords.FindAsync(request.AttendanceRecordId);
            if (attendance is not null)
            {
                attendance.ViolationPoints += request.Points;
            }
        }

        await db.SaveChangesAsync();
        return Ok(record);
    }
}




