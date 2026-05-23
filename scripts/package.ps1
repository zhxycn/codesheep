$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'jdk26.ps1')
Use-Jdk26
$wrapper = Join-Path $root 'mvnw.cmd'
if (-not (Test-Path $wrapper)) {
    throw 'Maven Wrapper not found. Restore mvnw.cmd and .mvn/wrapper from the repository.'
}
& $wrapper -f (Join-Path $root 'pom.xml') clean package
if ($LASTEXITCODE -ne 0) {
    throw "JAR packaging failed with exit code $LASTEXITCODE."
}
$originalJar = Join-Path $root 'target\original-codesheep.jar'
if (Test-Path $originalJar) {
    Remove-Item -LiteralPath $originalJar -Force
}
Write-Host 'Runnable JAR written to target\codesheep.jar'
