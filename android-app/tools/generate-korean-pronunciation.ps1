param(
    [string]$Text = "",
    [string]$OutputPath = "assets/audio/korean/pharmacy.wav",
    [string]$Language = "ko-KR"
)

$ErrorActionPreference = "Stop"
if ([string]::IsNullOrEmpty($Text)) {
    $Text = [string]::Concat([char]0xC57D, [char]0xAD6D)
}
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Media.SpeechSynthesis.SpeechSynthesizer, Windows.Media.SpeechSynthesis, ContentType = WindowsRuntime]
$null = [Windows.Media.SpeechSynthesis.SpeechSynthesisStream, Windows.Media.SpeechSynthesis, ContentType = WindowsRuntime]
$null = [Windows.Storage.Streams.DataReader, Windows.Storage.Streams, ContentType = WindowsRuntime]

function Wait-WinRtOperation {
    param(
        [Parameter(Mandatory)]$Operation,
        [Parameter(Mandatory)][Type]$ResultType
    )

    $method =
        [System.WindowsRuntimeSystemExtensions].GetMethods() |
            Where-Object {
                $_.Name -eq "AsTask" -and
                $_.IsGenericMethod -and
                $_.GetGenericArguments().Count -eq 1 -and
                $_.GetParameters().Count -eq 1 -and
                $_.ToString().Contains("IAsyncOperation")
            } |
            Select-Object -First 1
    $task = $method.MakeGenericMethod($ResultType).Invoke($null, @($Operation))
    $task.Wait()
    return $task.Result
}

$synthesizer = [Windows.Media.SpeechSynthesis.SpeechSynthesizer]::new()
$voice =
    [Windows.Media.SpeechSynthesis.SpeechSynthesizer]::AllVoices |
        Where-Object { $_.Language -eq $Language } |
        Select-Object -First 1
if ($null -eq $voice) { throw "No installed speech voice for $Language" }
$synthesizer.Voice = $voice

$escaped = [System.Security.SecurityElement]::Escape($Text)
$ssml =
    "<speak version='1.0' xml:lang='$Language'>" +
    "<break time='800ms'/><prosody rate='-8%'>$escaped</prosody><break time='500ms'/></speak>"
$operation = $synthesizer.SynthesizeSsmlToStreamAsync($ssml)
$streamType = [Windows.Media.SpeechSynthesis.SpeechSynthesisStream]
$stream = Wait-WinRtOperation $operation $streamType
$reader = [Windows.Storage.Streams.DataReader]::new($stream)
$null = Wait-WinRtOperation ($reader.LoadAsync([uint32]$stream.Size)) ([uint32])
$bytes = New-Object byte[] ([int]$stream.Size)
$reader.ReadBytes($bytes)

$resolved = [System.IO.Path]::GetFullPath($OutputPath)
$directory = [System.IO.Path]::GetDirectoryName($resolved)
[System.IO.Directory]::CreateDirectory($directory) | Out-Null
[System.IO.File]::WriteAllBytes($resolved, $bytes)
Write-Output "Generated '$Text' with $($voice.DisplayName): $resolved ($($bytes.Length) bytes)"

$reader.Dispose()
$stream.Dispose()
$synthesizer.Dispose()
