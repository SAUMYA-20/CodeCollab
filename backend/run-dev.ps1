# Start backend without a global Maven install (uses mvnw.cmd).
if (-not $env:JAVA_HOME) {
    $candidates = @(
        "C:\Program Files\Java\jdk-23",
        "C:\Program Files\Java\jdk-21",
        "C:\Program Files\Java\jdk-17",
        "C:\Program Files\Eclipse Adoptium\jdk-17*"
    )
    foreach ($path in $candidates) {
        $resolved = Get-Item $path -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
        if ($resolved -and (Test-Path "$resolved\bin\java.exe")) {
            $env:JAVA_HOME = $resolved
            break
        }
    }
}

if (-not $env:JAVA_HOME) {
    Write-Error "JAVA_HOME is not set. Install JDK 17+ and set JAVA_HOME, then rerun."
    exit 1
}

Set-Location $PSScriptRoot
& .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
