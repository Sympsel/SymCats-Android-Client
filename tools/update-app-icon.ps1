# Usage:
# pwsh -NoProfile -File tools/update-app-icon.ps1 `
#   -SourcePath "path/to/icon.png" -OutputFormat png
#
# Supported output formats: png, jpg, webp.
# Source format is detected by ffmpeg.

[CmdletBinding()]
param(
    [string]$SourcePath = (Join-Path (Split-Path $PSScriptRoot -Parent) "icon.png"),
    [ValidateSet("png", "jpg", "webp")]
    [string]$OutputFormat = "png",
    [string]$FfmpegPath = "ffmpeg"
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path $PSScriptRoot -Parent
$resolvedSource = Resolve-Path -LiteralPath $SourcePath
$sourceFile = Get-Item -LiteralPath $resolvedSource
$extension = switch ($OutputFormat) {
    "jpg" { "jpg" }
    "webp" { "webp" }
    default { "png" }
}
$ffmpeg = (Get-Command $FfmpegPath -ErrorAction Stop).Source
$resDirectory = Join-Path $projectRoot "app/src/main/res"

$densitySizes = [ordered]@{
    "mdpi" = 48
    "hdpi" = 72
    "xhdpi" = 96
    "xxhdpi" = 144
    "xxxhdpi" = 192
}

function Invoke-IconConversion {
    param(
        [string]$TargetPath,
        [string]$VideoFilter
    )

    $arguments = @(
        "-loglevel", "error",
        "-y",
        "-i", $sourceFile.FullName,
        "-vf", $VideoFilter,
        "-frames:v", "1"
    )

    if ($extension -eq "webp") {
        $arguments += @("-c:v", "libwebp", "-quality", "90")
    } elseif ($extension -eq "jpg") {
        $arguments += @("-q:v", "2")
    }

    $arguments += $TargetPath
    & $ffmpeg @arguments
    if ($LASTEXITCODE -ne 0) {
        throw "图标生成失败：$TargetPath"
    }
}

foreach ($entry in $densitySizes.GetEnumerator()) {
    $density = $entry.Key
    $size = $entry.Value
    $densityDirectory = Join-Path $resDirectory "mipmap-$density"
    New-Item -ItemType Directory -Path $densityDirectory -Force | Out-Null

    Get-ChildItem -LiteralPath $densityDirectory -File |
        Where-Object {
            $_.BaseName -in @(
                "ic_launcher",
                "ic_launcher_round",
                "ic_launcher_foreground"
            ) -and $_.Extension -in @(".png", ".jpg", ".jpeg", ".webp")
        } |
        Remove-Item -Force

    $launcherPath = Join-Path $densityDirectory "ic_launcher.$extension"
    $roundPath = Join-Path $densityDirectory "ic_launcher_round.$extension"
    $foregroundSize = $size * 4
    $foregroundInner = [Math]::Round($foregroundSize * 0.66)
    $foregroundPath = Join-Path `
        $densityDirectory `
        "ic_launcher_foreground.$extension"

    Invoke-IconConversion `
        -TargetPath $launcherPath `
        -VideoFilter "scale=${size}:${size}:flags=lanczos"
    Copy-Item -LiteralPath $launcherPath -Destination $roundPath -Force
    Invoke-IconConversion `
        -TargetPath $foregroundPath `
        -VideoFilter (
            "scale=${foregroundInner}:${foregroundInner}:" +
            "force_original_aspect_ratio=decrease," +
            "pad=${foregroundSize}:${foregroundSize}:" +
            "(ow-iw)/2:(oh-ih)/2:color=white"
        )
}

$drawableDirectory = Join-Path $resDirectory "drawable-nodpi"
New-Item -ItemType Directory -Path $drawableDirectory -Force | Out-Null
Get-ChildItem -LiteralPath $drawableDirectory -File |
    Where-Object {
        $_.BaseName -eq "app_icon" -and
            $_.Extension -in @(".png", ".jpg", ".jpeg", ".webp")
    } |
    Remove-Item -Force
$appIconPath = Join-Path $drawableDirectory "app_icon.$extension"
Invoke-IconConversion `
    -TargetPath $appIconPath `
    -VideoFilter "scale=512:512:flags=lanczos"

Write-Host "应用图标已更新：$($sourceFile.FullName)"
Write-Host "输出格式：$OutputFormat"
