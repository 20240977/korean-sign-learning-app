param(
    [Parameter(Mandatory)][string]$InputDirectory,
    [string]$OutputDirectory = (Join-Path $PSScriptRoot "..\..\assets\generated\travel"),
    [int]$Quality = 88
)

# Replaces code-drawn sign illustrations with photos named <card-id>.jpg/.jpeg/.png.
# Each photo is centre-cropped to 4:3 and saved as a 960x720 JPEG with the same card ID.
# Afterwards: raise contentVersion in tools/reviewed-copy.mjs, run node tools/export-content.mjs and the verifier.
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq "image/jpeg" }
$parameters = [System.Drawing.Imaging.EncoderParameters]::new(1)
$parameters.Param[0] = [System.Drawing.Imaging.EncoderParameter]::new([System.Drawing.Imaging.Encoder]::Quality, [long]$Quality)
Push-Location $PSScriptRoot
try { $known = (& node -e "import('./expansion-cards.mjs').then(m=>console.log(m.expansionCards.map(c=>c[0]).join(',')))").Split(',') } finally { Pop-Location }

foreach ($file in Get-ChildItem $InputDirectory -File | Where-Object { $_.Extension -match '^\.(jpe?g|png)$' }) {
    $id = $file.BaseName
    if ($id -notin $known) { Write-Warning "Skipped $($file.Name): not an expansion card ID"; continue }
    $source = [System.Drawing.Image]::FromFile($file.FullName)
    try {
        $targetRatio = 4.0 / 3.0
        $width = $source.Width; $height = $source.Height
        if ($width / $height -gt $targetRatio) { $cropW = [int]($height * $targetRatio); $cropH = $height }
        else { $cropW = $width; $cropH = [int]($width / $targetRatio) }
        $crop = [System.Drawing.Rectangle]::new([int](($width - $cropW) / 2), [int](($height - $cropH) / 2), $cropW, $cropH)
        $canvas = [System.Drawing.Bitmap]::new(960, 720)
        $graphics = [System.Drawing.Graphics]::FromImage($canvas)
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.DrawImage($source, [System.Drawing.Rectangle]::new(0, 0, 960, 720), $crop, [System.Drawing.GraphicsUnit]::Pixel)
        $canvas.Save((Join-Path $OutputDirectory "$id.jpg"), $codec, $parameters)
        $graphics.Dispose(); $canvas.Dispose()
        Write-Output "Imported $id"
    } finally { $source.Dispose() }
}
