$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'jdk26.ps1')
Use-Jdk26
$wrapper = Join-Path $root 'mvnw.cmd'
if (-not (Test-Path $wrapper)) {
    throw 'Maven Wrapper not found. Restore mvnw.cmd and .mvn/wrapper from the repository.'
}
$preview = Join-Path $root 'output\code-sheep-preview.png'
$menuPreview = Join-Path $root 'output\code-sheep-menu-preview.png'
$levelsPreview = Join-Path $root 'output\code-sheep-levels-preview.png'
$resultPreview = Join-Path $root 'output\code-sheep-result-preview.png'
& $wrapper -f (Join-Path $root 'pom.xml') -q javafx:run "-Djavafx.args=--preview $preview"
if ($LASTEXITCODE -ne 0) {
    throw "Preview rendering failed with exit code $LASTEXITCODE."
}
& $wrapper -f (Join-Path $root 'pom.xml') -q javafx:run "-Djavafx.args=--preview-menu $menuPreview"
if ($LASTEXITCODE -ne 0) {
    throw "Menu preview rendering failed with exit code $LASTEXITCODE."
}
& $wrapper -f (Join-Path $root 'pom.xml') -q javafx:run "-Djavafx.args=--preview-levels $levelsPreview"
if ($LASTEXITCODE -ne 0) {
    throw "Level preview rendering failed with exit code $LASTEXITCODE."
}
& $wrapper -f (Join-Path $root 'pom.xml') -q javafx:run "-Djavafx.args=--preview-result $resultPreview"
if ($LASTEXITCODE -ne 0) {
    throw "Result preview rendering failed with exit code $LASTEXITCODE."
}
Write-Host "Open previews at $preview, $menuPreview, $levelsPreview and $resultPreview"
