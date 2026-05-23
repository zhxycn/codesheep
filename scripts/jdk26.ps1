function Test-Jdk26 {
    param([Parameter(Mandatory = $true)][string]$JavaExecutable)

    if (-not (Test-Path $JavaExecutable)) {
        return $false
    }
    $previousPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $version = (& $JavaExecutable -version 2>&1 | Out-String)
    } finally {
        $ErrorActionPreference = $previousPreference
    }
    return $version -match 'version "26(?:[."\-])'
}

function Use-Jdk26 {
    if ($env:JAVA_HOME -and (Test-Jdk26 (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        return
    }

    $pathJava = (Get-Command java -ErrorAction SilentlyContinue).Source
    if ($pathJava -and (Test-Jdk26 $pathJava)) {
        Remove-Item Env:JAVA_HOME -ErrorAction SilentlyContinue
        return
    }

    $javaRoot = Join-Path $env:ProgramFiles 'Java'
    $candidates = Get-ChildItem -Path $javaRoot -Directory -Filter 'jdk-26*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending
    foreach ($candidate in $candidates) {
        if (Test-Jdk26 (Join-Path $candidate.FullName 'bin\java.exe')) {
            $env:JAVA_HOME = $candidate.FullName
            return
        }
    }

    throw 'JDK 26 was not found. Install JDK 26 or set JAVA_HOME to its installation directory.'
}
