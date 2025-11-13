using System.Net.Http.Headers;
using SmartTap.Client.Infrastructure;

namespace SmartTap.Client.Infrastructure;

public class AuthHeaderHandler : DelegatingHandler
{
    private readonly AppState _appState;

    public AuthHeaderHandler(AppState appState)
    {
        _appState = appState;
    }

    protected override async Task<HttpResponseMessage> SendAsync(
        HttpRequestMessage request,
        CancellationToken cancellationToken)
    {
        if (!string.IsNullOrEmpty(_appState.Token))
        {
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _appState.Token);
        }

        return await base.SendAsync(request, cancellationToken);
    }
}



