$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$buildDir = Join-Path $projectRoot "bin"
$libJar = Join-Path $projectRoot "lib\\mysql-connector-j-9.6.0.jar"
$preferredJava = "C:\\Program Files\\OpenJDK\\jdk-22.0.2\\bin\\java.exe"
$javaCommand = if (Test-Path $preferredJava) {
    $preferredJava
} elseif ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\\java.exe"))) {
    Join-Path $env:JAVA_HOME "bin\\java.exe"
} else {
    "java"
}

if (-not (Test-Path (Join-Path $buildDir "Main.class"))) {
    Write-Host "Build output not found. Running build.ps1 first..."
    & (Join-Path $projectRoot "build.ps1")
}

if (-not (Test-Path $libJar)) {
    throw "MySQL connector jar not found at $libJar"
}

Write-Host "Launching College Placement Management System..."
Push-Location $projectRoot
try {
    & $javaCommand "-Dcpms.projectRoot=$projectRoot" -cp "$buildDir;$libJar" Main
} finally {
    Pop-Location
}
