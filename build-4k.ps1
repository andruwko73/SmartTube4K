$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$toolchainRoot = Join-Path $projectRoot ".toolchains\jdk11"
$jdkDirectory = Get-ChildItem -LiteralPath $toolchainRoot -Directory | Select-Object -First 1
$androidSdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"

if ($null -eq $jdkDirectory) {
    throw "JDK 11 was not found under $toolchainRoot"
}

if (-not (Test-Path -LiteralPath $androidSdk)) {
    throw "Android SDK was not found at $androidSdk"
}

$env:JAVA_HOME = $jdkDirectory.FullName
$env:ANDROID_SDK_ROOT = $androidSdk

# The upstream wrapper unconditionally removes this directory and reports an
# error when it does not exist. Create the ignored cache folder so a clean
# checkout can build successfully under PowerShell's stop-on-error policy.
New-Item -ItemType Directory -Path (Join-Path $projectRoot ".gradle") -Force | Out-Null

$previousErrorActionPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"
try {
    & (Join-Path $projectRoot "gradlew.bat") `
        :smarttubetv:assembleStfdroidDebug `
        --no-daemon `
        --max-workers=1 `
        --console=plain
    $gradleExitCode = $LASTEXITCODE
}
finally {
    $ErrorActionPreference = $previousErrorActionPreference
}

if ($gradleExitCode -ne 0) {
    throw "Gradle build failed with exit code $gradleExitCode"
}
