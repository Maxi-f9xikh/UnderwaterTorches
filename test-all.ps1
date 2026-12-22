<#
.SYNOPSIS
  Baut und testet UnderwaterTorches für alle (oder ausgewählte) Versionsordner, immer mit dem fertigen Jar.
  Stufen: build, client (echtes Spiel, Spieler setzt die Fackeln), kontrolle (dasselbe ohne Mod: Fackeln müssen
  weggespült werden), server (dedizierter Server mit Mod).
.EXAMPLE
  .\test-all.ps1
  .\test-all.ps1 -Only forge-1.20.1
  .\test-all.ps1 -Only forge-1.20.1 -Stufen client,server -Versions 1.20.2 -Bildschirm 3
#>
param(
    [string[]]$Only,
    [string[]]$Stufen = @('build', 'client', 'kontrolle', 'server'),
    [string[]]$Versions,
    [int]$Bildschirm # Nummer des Bildschirms für die Minecraft-Fenster, ohne Angabe entscheidet Windows
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'tools\common.ps1')
. (Join-Path $PSScriptRoot 'tools\platz.ps1')

# Bau und Spiel laufen nur mit einem freien Platz (höchstens zwei gleichzeitig, siehe tools\platz.ps1)
function Invoke-GradleMitPlatz {
    Enter-Platz
    try { return Invoke-Gradle @args } finally { Exit-Platz }
}

$Only = Split-List $Only
$Stufen = Split-List $Stufen
$Versions = Split-List $Versions
Set-GameScreen $Bildschirm
$columns = @('Build', 'Client', 'Kontrolle', 'Server')
$readme = Join-Path $PSScriptRoot 'README.md'
$loaderKeys = @{ forge = 'forge_version'; neoforge = 'neo_version'; fabric = 'fabric_api_version' }

function Read-Result {
    param([string]$File)
    $result = @{ Result = 'FEHLT'; Message = 'keine Ergebnisdatei, siehe Log' }
    if (Test-Path -LiteralPath $File) {
        foreach ($line in Get-Content -LiteralPath $File -Encoding UTF8) {
            if ($line -like 'RESULT=*') { $result.Result = $line.Substring(7) }
            elseif ($line -like 'message=*') { $result.Message = $line.Substring(8) }
        }
    }
    return $result
}

# Testordner leeren, damit kein altes Ergebnis als neues gilt
function Initialize-RunDir {
    param([string]$RunDir, [int]$Port, [switch]$Server)
    New-Item -ItemType Directory -Force $RunDir | Out-Null
    foreach ($old in 'selftest-client.txt', 'selftest-server.txt', 'screenshots', 'world', 'mods') {
        Remove-Item -Recurse -Force -ErrorAction SilentlyContinue (Join-Path $RunDir $old)
    }
    Get-ChildItem (Join-Path $RunDir 'saves') -Directory -Filter 'selftest-*' -ErrorAction SilentlyContinue |
        Remove-Item -Recurse -Force
    # Testspiele ohne Ton
    $options = Join-Path $RunDir 'options.txt'
    $lines = @()
    if (Test-Path $options) { $lines = @(Get-Content $options | Where-Object { $_ -notlike 'soundCategory_master:*' }) }
    Write-Utf8File $options ((@($lines) + 'soundCategory_master:0.0') -join "`r`n")
    if ($Server) {
        # Minecraft-EULA für den lokalen Test-Server (vom Nutzer erlaubt)
        Write-Utf8File (Join-Path $RunDir 'eula.txt') "eula=true`r`n"
        Write-Utf8File (Join-Path $RunDir 'server.properties') ("level-type=minecraft\:flat`r`nonline-mode=false`r`n" +
            "server-port=$Port`r`nserver-ip=127.0.0.1`r`npause-when-empty-seconds=0`r`n")
    }
}

# Eine Zeile der Ergebnistabelle in der README ersetzen. Nicht getestete Stufen behalten ihr altes Ergebnis.
# Der Mutex erlaubt zwei gleichzeitige Testläufe mit verschiedenen Ordnern.
function Update-Readme {
    param([string]$Folder, [string]$Minecraft, [hashtable]$New, [string]$Note)
    $mutex = New-Object System.Threading.Mutex($false, 'UnderwaterTorchesReadme')
    $null = $mutex.WaitOne()
    try {
        $text = [System.IO.File]::ReadAllText($readme)
        $startMarker = '<!-- TESTS:START -->'
        $i = $text.IndexOf($startMarker) + $startMarker.Length
        $j = $text.IndexOf('<!-- TESTS:END -->')
        if ($j -lt $i) { throw 'README.md: Markierungen für die Testtabelle fehlen.' }
        $rows = @{}
        foreach ($line in $text.Substring($i, $j - $i) -split "`r?`n") {
            if ($line -match '^\| (?:fabric|forge|neoforge)-') {
                $cells = @($line.Trim('|').Split('|') | ForEach-Object { $_.Trim() })
                $rows["$($cells[0]) $($cells[1])"] = [pscustomobject]@{ Folder = $cells[0]; Minecraft = $cells[1]; Cells = $cells }
            }
        }
        $key = "$Folder $Minecraft"
        $cells = if ($rows[$key]) { $rows[$key].Cells } else { @($Folder, $Minecraft, '-', '-', '-', '-', '') }
        for ($c = 0; $c -lt $columns.Count; $c++) {
            if ($New.ContainsKey($columns[$c])) { $cells[$c + 2] = $New[$columns[$c]] }
        }
        $cells[6] = $Note -replace '\|', '/'
        $rows[$key] = [pscustomobject]@{ Folder = $Folder; Minecraft = $Minecraft; Cells = $cells }
        $sorted = $rows.Values | Sort-Object { $_.Folder.Split('-')[0] }, { [version]($_.Folder.Split('-')[1] + '.0') },
            { [version]($_.Minecraft + '.0') }
        $lines = @('', "Stand: $(Get-Date -Format 'yyyy-MM-dd HH:mm')", '',
            '| Ordner | Minecraft | Build | Client | Kontrolle | Server | Hinweis |', '|---|---|---|---|---|---|---|')
        $lines += $sorted | ForEach-Object { '| ' + ($_.Cells -join ' | ') + ' |' }
        Write-Utf8File $readme ($text.Substring(0, $i) + (($lines + '') -join "`r`n") + $text.Substring($j))
    } finally {
        $mutex.ReleaseMutex()
    }
}

$allFolders = @((Get-VersionFolders).Name)
$failed = $false
foreach ($folder in Get-VersionFolders -Only $Only) {
    $name = $folder.Name
    $props = Read-GradleProperties $folder.FullName
    $jdk = Get-GradleJdk $props
    $port = 25610 + [array]::IndexOf($allFolders, $name) # eigener Port je Ordner, falls mehrere Tests laufen
    $logs = Join-Path $PSScriptRoot "logs\$name"
    New-Item -ItemType Directory -Force $logs | Out-Null
    $groupVersions = Split-List $props['group_versions']
    $mcVersions = if ($Versions) { $Versions } else { $groupVersions }

    $build = $null
    if ($Stufen -contains 'build') {
        Write-Host "[$name] Build ..."
        $build = Invoke-GradleMitPlatz $folder.FullName @('build') $jdk (Join-Path $logs 'build.log') 30
    }
    $jar = Get-BuiltJar $folder.FullName $props['mod_version']
    if (($build -and $build -ne 'OK') -or -not $jar) {
        $failed = $true
        Write-Host "[$name] Build FEHLGESCHLAGEN, siehe logs\$name\build.log"
        foreach ($mc in $mcVersions) { Update-Readme $name $mc @{ Build = 'FEHLER' } 'Build fehlgeschlagen' }
        continue
    }

    foreach ($mc in $mcVersions) {
        $new = @{}
        if ($build) { $new.Build = $build }
        $notes = @()
        $gradleArgs = @('-Pselftest')
        if ($mc -ne $props['minecraft_version']) {
            $loader = $props["test_loader_$mc"]
            if (-not $loader) { throw "test_loader_$mc fehlt in $name\gradle.properties" }
            $gradleArgs += @("-PtestMc=$mc", "-PtestLoader=$loader")
        }
        foreach ($stage in @('client', 'kontrolle', 'server') | Where-Object { $Stufen -contains $_ }) {
            $isServer = $stage -eq 'server'
            $runDir = Join-Path $folder.FullName ("run-selftest\$mc" + $(if ($stage -eq 'kontrolle') { '-ohne-mod' }))
            Initialize-RunDir $runDir $port -Server:$isServer
            $modArg = if ($stage -eq 'kontrolle') { '-PohneMod' } else { "-PcompatJar=$($jar.FullName)" }
            $task = if ($isServer) { 'runServer' } else { 'runClient' }
            $ownTask = $props[$(if ($isServer) { 'test_server_task' } else { 'test_client_task' })]
            if ($ownTask) { $task = $ownTask }
            $kind = if ($isServer) { 'server' } else { 'client' }
            $run = Invoke-GradleMitPlatz $folder.FullName ($gradleArgs + $modArg + $task) $jdk (Join-Path $logs "$stage-$mc.log") 20 (Join-Path $runDir 'crash-reports')
            $result = Read-Result (Join-Path $runDir "selftest-$kind.txt")
            $column = $stage.Substring(0, 1).ToUpper() + $stage.Substring(1)
            $new[$column] = if ($run -eq 'OK') { $result.Result } else { $run }
            if ($new[$column] -ne 'PASS') { $failed = $true; $notes += "${column}: $($result.Message)" }
            Write-Host "[$name / $mc] ${column}: $($new[$column]) $(if ($new[$column] -ne 'PASS') { $result.Message })"
            $shot = Join-Path $runDir 'screenshots\selftest.png'
            if (Test-Path $shot) { Copy-Item $shot (Join-Path $logs "bild-$stage-$mc.png") -Force }
        }
        Update-Readme $name $mc $new ($notes -join ' / ')
    }
}
if ($failed) { Write-Host 'Es gab Fehler, siehe README.md und logs\.' -ForegroundColor Red; exit 1 }
Write-Host 'Alles bestanden.' -ForegroundColor Green
