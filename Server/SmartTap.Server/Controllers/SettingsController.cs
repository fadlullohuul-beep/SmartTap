using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartTap.Server.Data;
using SmartTap.Server.Entities;

namespace SmartTap.Server.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class SettingsController(AppDbContext db) : ControllerBase
{
    [HttpGet]
    public async Task<ActionResult<AppSetting>> Get()
    {
        var settings = await db.AppSettings.FirstOrDefaultAsync() ?? new AppSetting();
        return Ok(settings);
    }

    [HttpPut]
    public async Task<IActionResult> Update([FromBody] AppSetting update)
    {
        var settings = await db.AppSettings.FirstOrDefaultAsync();
        if (settings is null)
        {
            db.AppSettings.Add(update);
        }
        else
        {
            settings.CheckInStart = update.CheckInStart;
            settings.CheckInLateAfter = update.CheckInLateAfter;
            settings.PrayerBreakStart = update.PrayerBreakStart;
            settings.PrayerBreakEnd = update.PrayerBreakEnd;
            settings.CheckOutStart = update.CheckOutStart;
            settings.CheckOutEnd = update.CheckOutEnd;
            settings.TermMonth = update.TermMonth;
            settings.TermYear = update.TermYear;
        }

        await db.SaveChangesAsync();
        return NoContent();
    }
}




