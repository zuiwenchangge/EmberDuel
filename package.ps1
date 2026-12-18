param(
    [string]$OpenJdk = $env:JAVA_HOME,
    [string]$Destination = 'release-3.3.2'
)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
# PowerShell's current location may differ from the process directory used by ZipFile.
$Destination = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Destination)
if (-not $OpenJdk) {
    $linker = Get-Command jlink.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($linker) { $OpenJdk = Split-Path (Split-Path $linker.Source) }
}
if (-not $OpenJdk -or !(Test-Path -LiteralPath "$OpenJdk\bin\jlink.exe") -or
    !(Test-Path -LiteralPath "$OpenJdk\bin\jpackage.exe") -or !(Test-Path -LiteralPath "$OpenJdk\jmods")) {
    throw 'Set -OpenJdk or JAVA_HOME to a full JDK containing jlink, jpackage and jmods.'
}
# Earlier jlink releases accept numeric compression levels only.
$jdkRelease = Get-Content -LiteralPath (Join-Path $OpenJdk 'release') -Raw
if ($jdkRelease -notmatch '(?m)^JAVA_VERSION="(\d+)' -or [int]$Matches[1] -lt 17) {
    throw 'Packaging requires a JDK 17 or newer.'
}
$compression = if ([int]$Matches[1] -ge 21) { '--compress=zip-6' } else { '--compress=2' }
$name = -join [char[]](0x4F59,0x70EC,0x4E4B,0x5883)
$readme = (-join [char[]](0x5F00,0x59CB,0x6E38,0x620F)) + '.txt'
$stage = Join-Path 'build' ('dist-' + [guid]::NewGuid().ToString('N'))
$inputDir = Join-Path $stage 'input'
$libs = Join-Path $inputDir 'lib'
$runtime = Join-Path $stage 'runtime'
$jar='EmberDuel-3.3.2.jar'
$target = Join-Path $Destination $name
$archive = Join-Path $Destination "$name-3.3.2-Windows-x64.zip"
if ((Test-Path -LiteralPath $target) -or (Test-Path -LiteralPath $archive)) { throw 'Choose a new -Destination to avoid overwriting a release.' }
New-Item -ItemType Directory -Path $libs -Force | Out-Null
New-Item -ItemType Directory -Path $Destination -Force | Out-Null
Copy-Item -LiteralPath $jar -Destination $inputDir
foreach($lib in @('mysql-connector-j-8.0.33.jar','sqlite-jdbc-3.50.3.0.jar','slf4j-api-2.0.17.jar','slf4j-nop-2.0.17.jar')){
    Copy-Item -LiteralPath (Join-Path lib $lib) -Destination $libs
}
$modules='java.base,java.desktop,java.sql,java.logging,java.naming,java.management,java.security.jgss,java.security.sasl,java.xml,jdk.crypto.ec,jdk.crypto.mscapi,jdk.unsupported,jdk.localedata,jdk.charsets,jdk.accessibility'
& (Join-Path $OpenJdk 'bin\jlink.exe') --module-path (Join-Path $OpenJdk 'jmods') --add-modules $modules --include-locales=en,zh --strip-debug --no-header-files --no-man-pages $compression --output $runtime
if($LASTEXITCODE -ne 0){throw 'Failed to link OpenJDK.'}
& (Join-Path $OpenJdk 'bin\jpackage.exe') --type app-image --dest $Destination --name $name --app-version 3.3.2 --icon packaging/ember.ico --input $inputDir --main-jar $jar --main-class App --runtime-image $runtime --java-options '-Dember.packaged=true' --java-options '--enable-native-access=ALL-UNNAMED'
if($LASTEXITCODE -ne 0){throw 'Failed to make app image.'}
$helpFile = Join-Path packaging $readme
[IO.File]::WriteAllText((Join-Path (Resolve-Path $target).Path $readme),[IO.File]::ReadAllText((Resolve-Path $helpFile).Path),[Text.UTF8Encoding]::new($true))
if (!(Test-Path -LiteralPath (Join-Path $target "$name.exe"))) {throw 'Missing executable.'}
$private=Get-ChildItem -LiteralPath $target -Recurse -Force | Where-Object {$_.Name -match '^(mysql\.properties|storage\.txt|\.local)$|\.(sqlite|db)(-.+)?$'}
if($private){throw 'Unexpected local data in app image.'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
[IO.Compression.ZipFile]::CreateFromDirectory((Resolve-Path $target).Path,$archive,[IO.Compression.CompressionLevel]::Optimal,$true)
Get-Item -LiteralPath $archive | Select-Object FullName,Length
