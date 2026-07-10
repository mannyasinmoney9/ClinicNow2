# ClinicNow — run both tiers for development
# Usage: .\run_dev.ps1 [emulator|phone]
#   emulator  — uses http://10.0.2.2:8080   (default Android emulator)
#   phone     — uses http://127.0.0.1:8080  via adb reverse (USB-connected phone)

param([string]$target = "phone")

# ---- config ----
$FLUTTER_SDK   = "C:\Users\DELL GAMING\Documents\flutter_windows_3.41.5-stable\flutter"
$JAVA_HOME_VAL = "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot"
$MVN           = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd"
$SAMSUNG_ID    = "R58R41QZAYL"
$PROJECT_ALIAS = "P:\clinic_now"

# ---- Fix 1: Map F: so dart executable has no spaces in its path ----
if (-not (Test-Path "F:\")) {
    subst F: $FLUTTER_SDK
    Write-Host "Created F: -> $FLUTTER_SDK" -ForegroundColor Green
} else {
    Write-Host "F: drive already mapped" -ForegroundColor Green
}

# ---- Fix 2: Junction C:\pc so PUB_CACHE has no spaces ----
if (-not (Test-Path "C:\pc")) {
    cmd /c mklink /J C:\pc "C:\Users\DELL GAMING\AppData\Local\Pub\Cache" | Out-Null
    Write-Host "Created C:\pc junction for PUB_CACHE" -ForegroundColor Green
}
$env:PUB_CACHE  = "C:\pc"
$env:JAVA_HOME  = $JAVA_HOME_VAL

# ---- Fix 3: Map P: so the Flutter project path has no spaces either ----
if (-not (Test-Path "P:\")) {
    subst P: $PSScriptRoot
    Write-Host "Created P: -> $PSScriptRoot" -ForegroundColor Green
} else {
    Write-Host "P: drive already mapped" -ForegroundColor Green
}

# ---- API URL based on target ----
if ($target -eq "phone") {
    $API_BASE_URL = "http://127.0.0.1:8080"
    Write-Host "Target: Samsung phone (adb reverse)" -ForegroundColor Cyan
    # Tunnel backend port to phone over USB
    adb -s $SAMSUNG_ID reverse tcp:8080 tcp:8080 | Out-Null
    $DEVICE_FLAG = "-d $SAMSUNG_ID"
} else {
    $API_BASE_URL = "http://10.0.2.2:8080"
    Write-Host "Target: Android emulator" -ForegroundColor Cyan
    $DEVICE_FLAG = ""
}

# ---- Start backend ----
Write-Host "Starting ClinicNow backend (Spring Boot)..." -ForegroundColor Cyan
$backendCmd = "`$env:JAVA_HOME='$JAVA_HOME_VAL'; Set-Location '$PSScriptRoot\backend'; & '$MVN' spring-boot:run"
Start-Process powershell -ArgumentList @("-NoExit", "-Command", $backendCmd)

Write-Host "Waiting 20s for backend to initialise..." -ForegroundColor Yellow
Start-Sleep -Seconds 20

# ---- Start Flutter app ----
Write-Host "Starting Flutter app (API=$API_BASE_URL)..." -ForegroundColor Cyan
Push-Location $PROJECT_ALIAS
try {
    if ($target -eq "phone") {
        & "F:\bin\flutter.bat" run -d $SAMSUNG_ID "--dart-define=API_BASE_URL=$API_BASE_URL"
    } else {
        & "F:\bin\flutter.bat" run "--dart-define=API_BASE_URL=$API_BASE_URL"
    }
} finally {
    Pop-Location
}
