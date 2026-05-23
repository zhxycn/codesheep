$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'jdk26.ps1')
Use-Jdk26
$wrapper = Join-Path $root 'mvnw.cmd'
if (-not (Test-Path $wrapper)) {
    throw 'Maven Wrapper not found. Restore mvnw.cmd and .mvn/wrapper from the repository.'
}
& $wrapper -f (Join-Path $root 'pom.xml') -q -DskipTests compile
if ($LASTEXITCODE -ne 0) {
    throw "Maven compilation failed with exit code $LASTEXITCODE."
}
