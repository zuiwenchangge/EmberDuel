$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$jdk = if (Test-Path 'E:\java\bin\javac.exe') { 'E:\java\bin' } elseif ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' } else { Split-Path (Get-Command javac.exe).Source }
$files = (Get-ChildItem src -Recurse -Filter '*.java').FullName
& (Join-Path $jdk 'javac.exe') --release 17 -encoding UTF-8 -d build/classes332 @files
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
$drivers = @('lib/mysql-connector-j-8.0.33.jar','lib/sqlite-jdbc-3.50.3.0.jar','lib/slf4j-api-2.0.17.jar','lib/slf4j-nop-2.0.17.jar')
foreach ($driver in $drivers) { if (-not (Test-Path -LiteralPath $driver)) { throw "Missing $driver" } }
Set-Content -LiteralPath build/manifest.mf -Value "Class-Path: $($drivers -join ' ')" -Encoding ascii
# Keep legacy sheets in the source tree, but do not ship duplicate artwork.
$oldSheets = @('dusk','ruins','fighters','foes','jobs','skills','stances','travelers','reactions','voyagers25','portraits25','frontispiece25','adversaries25','recoil25','bellking','sovereigns')
$images = foreach($file in Get-ChildItem src/art -Filter '*.png') {
    if ($file.BaseName -notin $oldSheets) { '-C'; 'src'; ('art/' + $file.Name) }
}
& (Join-Path $jdk 'jar.exe') --create --file EmberDuel-3.3.2.jar --main-class App --manifest build/manifest.mf -C build/classes332 . -C src db @images
if ($LASTEXITCODE -ne 0) { throw 'Packaging failed.' }
Write-Output 'EmberDuel-3.3.2.jar ready.'

