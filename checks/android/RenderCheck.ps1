# Run from PowerShell 7 on Windows with Android Studio and platform 37.0 installed.
param(
    [string]$Studio = "$env:ProgramFiles\Android\Android Studio",
    [string]$Sdk = "$HOME\AppData\Local\Android\Sdk",
    [string]$Output = (Join-Path $env:TEMP "Axis-Button-Test")
)
$ErrorActionPreference = "Stop"
$project = (Resolve-Path "$PSScriptRoot\..\..").Path
$source = "$project\app\src\main\java\dev\bedanta\axis"
$java = "$Studio\jbr\bin"
$platform = "$Sdk\platforms\android-37.0"
if (!(Test-Path "$platform\android.jar")) { throw "SDK platform 37.0 missing. Specify the SDK folder with -Sdk." }
$ll = "$Studio\plugins\design-tools\resources\layoutlib"
$api = "$Studio\plugins\android\lib"
$icu = (Get-ChildItem "$ll\data\icu\icudt*l.dat" | Select-Object -First 1).FullName
$classes = Join-Path $Output ("classes-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$cp = @(
    "$Studio\plugins\design-tools\lib\layoutlib.jar", "$api\layoutlib-api.jar",
    "$ll\data\layoutlib-extensions.jar", "$ll\data\framework_res.jar",
    "$api\kxml2-2.3.0.jar", "$api\android-base-common.jar", "$api\sdk-common.jar",
    "$Studio\lib\intellij.libraries.guava.jar", "$Studio\lib\util-8.jar",
    "$Studio\lib\annotations.jar", $classes
) -join ";"
& "$java\javac.exe" -encoding UTF-8 --release 11 -classpath "$platform\android.jar" -d $classes "$source\*.java"
if ($LASTEXITCODE) { throw "App compilation failed" }
& "$java\javac.exe" -proc:none -encoding UTF-8 -classpath $cp -d $classes "$PSScriptRoot\RenderCheck.java"
if ($LASTEXITCODE) { throw "RenderCheck compilation failed" }
& "$java\java.exe" "-Djava.awt.headless=true" --enable-native-access=ALL-UNNAMED -classpath $cp dev.bedanta.axis.RenderCheck $ll "$platform\data\res\values" $Output $icu
if ($LASTEXITCODE) { throw "Button verification failed" }
Write-Output "Rendered button sheets saved in $Output"
