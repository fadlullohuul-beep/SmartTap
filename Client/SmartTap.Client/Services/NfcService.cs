using PCSC;
using PCSC.Monitoring;

namespace SmartTap.Client.Services;

public class NfcService : IDisposable
{
    private readonly SCardContext _context = new();
    private ISCardMonitor? _monitor;
    public event EventHandler<string>? CardScanned;

    public void Start()
    {
        _context.Establish(SCardScope.System);
        var readerNames = _context.GetReaders();
        if (readerNames is null || readerNames.Length == 0)
        {
            throw new InvalidOperationException("No NFC reader detected");
        }

        _monitor = MonitorFactory.Instance.Create(SCardScope.System);
        _monitor.CardInserted += MonitorOnCardInserted;
        _monitor.Start(readerNames[0]);
    }

    private void MonitorOnCardInserted(object? sender, CardStatusEventArgs e)
    {
        if (e.Atr is null) return;
        var uid = BitConverter.ToString(e.Atr).Replace("-", string.Empty);
        CardScanned?.Invoke(this, uid);
    }

    public void Dispose()
    {
        _monitor?.Cancel();
        _monitor?.Dispose();
        _context.Dispose();
    }
}




