# Start the health-service backend locally (no Claude needed).
#   .\run.ps1            -> run with Gradle (bootRun)
#   .\run.ps1 -Build     -> build the WAR only (build\libs\health-service-*.war)
param([switch]$Build)

Set-Location $PSScriptRoot

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Error "Java 21 not found on PATH. Install a JDK 21 and retry."; exit 1
}
if (-not (Test-Path "secrets.properties")) {
    Copy-Item "secrets.properties.example" "secrets.properties"
    Write-Host "Created secrets.properties from the template. Edit it (DB_USERNAME, DB_PASSWORD, MONGODB_URI, JWT keys), then re-run." -ForegroundColor Yellow
    exit 1
}

$env:SPRING_CONFIG_ADDITIONAL_LOCATION = "optional:file:./secrets.properties"

if ($Build) { & .\gradlew.bat bootWar -x test; exit $LASTEXITCODE }
& .\gradlew.bat bootRun
