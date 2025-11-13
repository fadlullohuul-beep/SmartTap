using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartTap.Server.Data;
using SmartTap.Server.Entities;

namespace SmartTap.Server.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class StudentsController(AppDbContext db) : ControllerBase
{
    [HttpGet]
    public async Task<ActionResult<IEnumerable<Student>>> GetStudents([FromQuery] bool activeOnly = true)
    {
        var query = db.Students.AsNoTracking();
        if (activeOnly)
        {
            query = query.Where(s => s.IsActive);
        }

        var students = await query
            .OrderBy(s => s.Name)
            .ToListAsync();

        return Ok(students);
    }

    [HttpPost]
    public async Task<ActionResult<Student>> CreateStudent([FromBody] Student student)
    {
        if (await db.Students.AnyAsync(s => s.CardUid == student.CardUid))
        {
            return Conflict("Card UID already registered.");
        }

        db.Students.Add(student);
        await db.SaveChangesAsync();

        return CreatedAtAction(nameof(GetStudents), new { id = student.Id }, student);
    }

    [HttpPut("{id:guid}")]
    public async Task<IActionResult> UpdateStudent(Guid id, [FromBody] Student updated)
    {
        var student = await db.Students.FindAsync(id);
        if (student is null) return NotFound();

        student.Name = updated.Name;
        student.ClassName = updated.ClassName;
        student.IsActive = updated.IsActive;

        await db.SaveChangesAsync();
        return NoContent();
    }
}




