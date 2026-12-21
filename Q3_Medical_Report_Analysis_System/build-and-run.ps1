$ErrorActionPreference = "Stop"

$jdkBin = "C:\Program Files\Java\jdk-17\bin"
$javac = if (Test-Path "$jdkBin\javac.exe") { "$jdkBin\javac.exe" } else { "javac" }
$java  = if (Test-Path "$jdkBin\java.exe")  { "$jdkBin\java.exe" }  else { "java" }

$outDir = Join-Path $PSScriptRoot "out"
if (Test-Path $outDir) { Remove-Item -Recurse -Force $outDir }
New-Item -ItemType Directory -Path $outDir | Out-Null

$sources = Get-ChildItem -Path (Join-Path $PSScriptRoot "src\main\java") -Filter "*.java" -Recurse |
           Select-Object -ExpandProperty FullName

Write-Host "Compiling $($sources.Count) Java source files..." -ForegroundColor Cyan
& $javac -d $outDir $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Running AI-Based Medical Report Analysis System..." -ForegroundColor Green
Push-Location $PSScriptRoot
try {
    & $java -cp $outDir com.se423l.medical.Main "sample-reports"
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
