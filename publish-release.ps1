param(
    [Parameter(Mandatory = $true)]
    [string]$Version,

    [string]$Notes = "Nowa aktualizacja gry Warzywniak!"
)

$ErrorActionPreference = "Stop"
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'

$gradlePath = "app\build.gradle.kts"
$content = Get-Content $gradlePath -Raw
if ($content -match 'versionCode\s*=\s*(\d+)') {
    $nextCode = [int]$Matches[1] + 1
    $content = $content -replace 'versionCode\s*=\s*\d+', "versionCode = $nextCode"
}
$content = $content -replace 'versionName\s*=\s*"[^"]*"', "versionName = `"$Version`""
[System.IO.File]::WriteAllText((Resolve-Path $gradlePath), $content, [System.Text.UTF8Encoding]::new($false))

.\gradlew.bat testDebugUnitTest assembleRelease
if ($LASTEXITCODE -ne 0) { throw "Gradle build/tests failed." }

$apkName = "Warzywniak-v$Version.apk"
Copy-Item "app\build\outputs\apk\release\app-release.apk" -Destination $apkName -Force

git add -A
git commit -m "Release v$Version"
git tag "v$Version"
git push origin main
git push origin "v$Version"

gh release create "v$Version" $apkName --repo sebitosan92/warzywniak --title "Warzywniak v$Version" --notes $Notes
Write-Host "Published $apkName as release v$Version!"
