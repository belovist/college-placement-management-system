$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$srcDir = Join-Path $projectRoot "src"
$buildDir = Join-Path $projectRoot "bin"
$preferredJavac = "C:\\Program Files\\OpenJDK\\jdk-22.0.2\\bin\\javac.exe"
$javacCommand = if (Test-Path $preferredJavac) {
    $preferredJavac
} elseif ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\\javac.exe"))) {
    Join-Path $env:JAVA_HOME "bin\\javac.exe"
} else {
    "javac"
}

$javaFiles = Get-ChildItem -Path $srcDir -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $javaFiles) {
    throw "No Java source files found in $srcDir"
}

New-Item -ItemType Directory -Force $buildDir | Out-Null
Get-ChildItem -Path $buildDir -Recurse -Force -ErrorAction SilentlyContinue | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "Compiling project..."
& $javacCommand -encoding UTF-8 -d $buildDir $javaFiles

if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

Write-Host "Build completed. Classes written to $buildDir"
