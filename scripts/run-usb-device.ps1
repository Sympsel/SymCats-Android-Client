#Requires -Version 7.0

[CmdletBinding()]
param(
    [string]$Serial,
    [string]$BackendHost = "127.0.0.1",
    [switch]$SkipBuild
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$apkPath = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"

function Resolve-AdbPath {
    $candidates = @()
    if (-not [string]::IsNullOrWhiteSpace($env:ANDROID_HOME)) {
        $candidates += Join-Path $env:ANDROID_HOME "platform-tools\adb.exe"
    }
    if (-not [string]::IsNullOrWhiteSpace($env:ANDROID_SDK_ROOT)) {
        $candidates += Join-Path $env:ANDROID_SDK_ROOT "platform-tools\adb.exe"
    }

    $localProperties = Join-Path $projectRoot "local.properties"
    if (Test-Path -LiteralPath $localProperties) {
        $sdkLine = Get-Content -LiteralPath $localProperties |
            Where-Object { $_ -match '^\s*sdk\.dir\s*=\s*(.+)$' } |
            Select-Object -First 1
        if ($null -ne $sdkLine -and $sdkLine -match '^\s*sdk\.dir\s*=\s*(.+)$') {
            $sdkDir = $Matches[1].Trim().Replace('\:', ':').Replace('\\', '\')
            $candidates += Join-Path $sdkDir "platform-tools\adb.exe"
        }
    }

    foreach ($candidate in $candidates) {
        if (Test-Path -LiteralPath $candidate) {
            return $candidate
        }
    }

    $adbCommand = Get-Command adb -ErrorAction SilentlyContinue
    if ($null -ne $adbCommand) {
        return $adbCommand.Source
    }

    throw "adb was not found. Install Android platform-tools or set ANDROID_HOME."
}

function Invoke-Adb {
    param(
        [Parameter(Mandatory)]
        [string[]]$Arguments
    )

    & $adbPath @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "adb command failed: adb $($Arguments -join ' ')"
    }
}

$adbPath = Resolve-AdbPath

try {
    $healthUri = "http://127.0.0.1:8080/api/v1/pets?page=1&size=1"
    Invoke-WebRequest -UseBasicParsing -TimeoutSec 5 -Uri $healthUri | Out-Null
} catch {
    throw "The backend is not reachable at http://127.0.0.1:8080. Start it before running this script."
}

$connectedSerials = & $adbPath devices |
    Select-Object -Skip 1 |
    Where-Object { $_ -match '^\S+\s+device(?:\s|$)' } |
    ForEach-Object { ($_ -split '\s+')[0] }

if ([string]::IsNullOrWhiteSpace($Serial)) {
    $Serial = $connectedSerials |
        Where-Object { $_ -notlike "emulator-*" } |
        Select-Object -First 1
}

if ([string]::IsNullOrWhiteSpace($Serial)) {
    throw "No USB Android device is connected. Enable USB debugging and approve the computer."
}
if ($connectedSerials -notcontains $Serial) {
    throw "Android device '$Serial' is not connected."
}

Invoke-Adb -Arguments @("-s", $Serial, "reverse", "tcp:8080", "tcp:8080")
Write-Host "USB reverse is active for $Serial."

if (-not $SkipBuild) {
    Push-Location $projectRoot
    try {
        & .\gradlew.bat :app:assembleDebug "-PsymcatsBackendHost=$BackendHost"
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle build failed."
        }
    } finally {
        Pop-Location
    }
}

if (-not (Test-Path -LiteralPath $apkPath)) {
    throw "Debug APK was not found at $apkPath."
}

Invoke-Adb -Arguments @("-s", $Serial, "install", "-r", $apkPath)
Invoke-Adb -Arguments @(
    "-s", $Serial, "shell", "am", "force-stop", "com.sympsel.symcats"
)
Invoke-Adb -Arguments @(
    "-s", $Serial,
    "shell", "am", "start", "-n",
    "com.sympsel.symcats/.activity.LoginActivity"
)

Write-Host "Installed and launched SymCats with API host $BackendHost on $Serial."
