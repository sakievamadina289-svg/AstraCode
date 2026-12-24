$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
if (-not (Get-Command jpackage.exe -ErrorAction SilentlyContinue)) {
    $jdkHome = (& java -XshowSettings:properties -version 2>&1 | Select-String 'java.home = ' | Select-Object -First 1).ToString().Split('=',2)[1].Trim()
    $env:Path = "$jdkHome\bin;$env:Path"
}
& .\mvnw.cmd -q package dependency:copy-dependencies '-DincludeScope=runtime' '-DoutputDirectory=target/learn217-libs'
if ($LASTEXITCODE) { throw 'Build failed' }
& java tools/Icon.java
if ($LASTEXITCODE) { throw 'Icon generation failed' }
Copy-Item -LiteralPath target\astracode-2.17.0.jar -Destination target\learn217-libs
$destination = 'dist\Learn217'
if (Test-Path dist\Learn217\AstraCode) { $destination = "dist\build-$(Get-Date -Format yyyyMMddHHmmss)" }
& jpackage --type app-image --name AstraCode --input target\learn217-libs --main-jar astracode-2.17.0.jar --main-class kg.ecla.astra.Launcher --app-version 2.17.0 --icon target\astracode.ico --dest $destination --java-options '--enable-native-access=ALL-UNNAMED' --add-modules java.base,java.desktop,java.naming,java.security.sasl,java.management,java.datatransfer,java.net.http,java.xml.crypto,java.sql,java.xml,java.logging,java.scripting,jdk.unsupported,jdk.charsets,jdk.localedata,jdk.crypto.ec,jdk.zipfs
if ($LASTEXITCODE) { throw 'Application image failed' }
& jpackage --type exe --app-image "$destination\AstraCode" --name AstraCode --dest $destination --app-version 2.17.0 --win-menu --win-shortcut --win-dir-chooser --win-per-user-install --win-upgrade-uuid 7b3b9f72-3372-4d51-9813-6940f1650ebb
if ($LASTEXITCODE) { throw 'Installer failed. Check WiX Toolset on PATH.' }
Write-Output "$destination\AstraCode-2.17.0.exe"
