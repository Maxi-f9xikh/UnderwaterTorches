<#
.SYNOPSIS
  Baut alle (oder ausgewählte) Versionsordner und legt die fertigen Jars in releases\.
.EXAMPLE
  .\build-all.ps1
  .\build-all.ps1 -Only forge-1.20.1,fabric-1.21.1
#>
param([string[]]$Only)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'tools\common.ps1')

$releases = Join-Path $PSScriptRoot 'releases'
$logs = Join-Path $PSScriptRoot 'logs'
New-Item -ItemType Directory -Force $releases, $logs | Out-Null
# Bei einem vollen Lauf enthält releases\ danach genau die aktuellen Jars
if (-not $Only) { Get-ChildItem $releases -Filter '*.jar' | Remove-Item -Force }

$failed = @()
foreach ($folder in Get-VersionFolders -Only $Only) {
    $props = Read-GradleProperties $folder.FullName
    $jdk = Get-GradleJdk $props
    $log = Join-Path $logs "build-$($folder.Name).log"
    Write-Host "[$($folder.Name)] Build ..."
    if ((Invoke-Gradle $folder.FullName @('build') $jdk $log 30) -ne 'OK') {
        $failed += $folder.Name
        Write-Host "  FEHLGESCHLAGEN, siehe $log" -ForegroundColor Red
        continue
    }
    $jarFile = Get-BuiltJar $folder.FullName $props['mod_version']
    Copy-Item $jarFile.FullName $releases -Force
    Write-Host "  -> releases\$($jarFile.Name)"
}

if ($failed) {
    Write-Host "Fehlgeschlagen: $($failed -join ', ')" -ForegroundColor Red
    exit 1
}
Write-Host "Fertig. Alle Jars liegen in $releases" -ForegroundColor Green
