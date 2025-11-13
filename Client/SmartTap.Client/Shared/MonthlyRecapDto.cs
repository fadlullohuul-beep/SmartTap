namespace SmartTap.Client.Shared;

public class MonthlyRecapDto
{
    public Guid StudentId { get; set; }
    public string StudentName { get; set; } = string.Empty;
    public string ClassName { get; set; } = string.Empty;
    public int PresentCount { get; set; }
    public int LateCount { get; set; }
    public int AlphaCount { get; set; }
    public int PermitCount { get; set; }
    public int SickCount { get; set; }
}

public class DashboardSummaryDto
{
    public Guid StudentId { get; set; }
    public string StudentName { get; set; } = string.Empty;
    public string ClassName { get; set; } = string.Empty;
    public int TotalPoints { get; set; }
}



