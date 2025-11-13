using Refit;
using SmartTap.Client.Shared;

namespace SmartTap.Client.Services;

public interface IAttendanceApi
{
    [Post("/auth/login")]
    Task<LoginResponse> LoginAsync([Body] LoginRequest request);

    [Get("/students")]
    Task<ApiResponse<List<StudentDto>>> GetStudentsAsync([Query] bool activeOnly = true);

    [Post("/attendance/scan")]
    Task<ApiResponse<AttendanceRecordDto>> LogScanAsync([Body] AttendanceScanDto request);

    [Get("/attendance/{date}")]
    Task<ApiResponse<List<AttendanceRecordDto>>> GetDailyAsync(string date);

    [Get("/attendance/recap/{year}/{month}")]
    Task<ApiResponse<List<MonthlyRecapDto>>> GetMonthlyRecapAsync(int year, int month);

    [Get("/attendance/dashboard")]
    Task<ApiResponse<List<DashboardSummaryDto>>> GetDashboardSummaryAsync();

    [Get("/violations/{studentId}")]
    Task<ApiResponse<List<ViolationDto>>> GetViolationsAsync(Guid studentId);

    [Post("/violations")]
    Task<ApiResponse<ViolationDto>> CreateViolationAsync([Body] CreateViolationDto request);

    [Get("/settings")]
    Task<ApiResponse<AppSettingDto>> GetSettingsAsync();

    [Put("/settings")]
    Task<ApiResponse<object>> UpdateSettingsAsync([Body] AppSettingDto setting);
}


