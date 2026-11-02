param(
    [Parameter(Mandatory)][string]$HtmlDirectory,
    [Parameter(Mandatory)][string]$OutputDirectory,
    [string]$Chrome = "C:\Program Files\Google\Chrome\Application\chrome.exe",
    [int]$Quality = 88
)

# Renders code-drawn sign pages (tools/sign-illustrations.mjs) to 960x720 JPEG files.
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq "image/jpeg" }
$parameters = [System.Drawing.Imaging.EncoderParameters]::new(1)
$parameters.Param[0] = [System.Drawing.Imaging.EncoderParameter]::new([System.Drawing.Imaging.Encoder]::Quality, [long]$Quality)
[System.IO.Directory]::CreateDirectory($OutputDirectory) | Out-Null
$profile = Join-Path ([System.IO.Path]::GetTempPath()) "feeling-sign-render"

foreach ($page in Get-ChildItem $HtmlDirectory -Filter *.html) {
    $png = Join-Path ([System.IO.Path]::GetTempPath()) "$($page.BaseName).png"
    $uri = [System.Uri]::new($page.FullName).AbsoluteUri
    # Chrome logs harmless warnings to stderr; run it as a separate process so they do not stop the script.
    $arguments = @("--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
        "--user-data-dir=`"$profile`"", "--window-size=960,720", "--screenshot=`"$png`"", $uri)
    Start-Process -FilePath $Chrome -ArgumentList $arguments -Wait -WindowStyle Hidden
    if (-not (Test-Path $png)) { throw "Chrome did not render $($page.Name)" }
    $image = [System.Drawing.Image]::FromFile($png)
    try {
        if ($image.Width -ne 960 -or $image.Height -ne 720) { throw "Unexpected size $($image.Width)x$($image.Height) for $($page.Name)" }
        $image.Save((Join-Path $OutputDirectory "$($page.BaseName).jpg"), $codec, $parameters)
    } finally { $image.Dispose() }
    Remove-Item $png
    Write-Output "Rendered $($page.BaseName).jpg"
}
