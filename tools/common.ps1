# Gemeinsame Hilfsfunktionen für build-all.ps1 und test-all.ps1

$script:Root = Split-Path -Parent $PSScriptRoot

# "a,b" und @('a','b') gleich behandeln (powershell -File übergibt Kommalisten als einen Text)
function Split-List {
    param([string[]]$Values)
    return @($Values | ForEach-Object { $_ -split ',' } | ForEach-Object { $_.Trim() } | Where-Object { $_ })
}

# Alle Versionsordner (forge-*, neoforge-*, fabric-*) mit Gradle-Wrapper, optional gefiltert
function Get-VersionFolders {
    param([string[]]$Only)
    $Only = Split-List $Only
    $folders = Get-ChildItem -Path $script:Root -Directory |
        Where-Object { $_.Name -match '^(forge|neoforge|fabric)-' -and (Test-Path (Join-Path $_.FullName 'gradlew.bat')) } |
        Sort-Object Name
    if ($Only) {
        $unknown = $Only | Where-Object { $folders.Name -notcontains $_ }
        if ($unknown) { throw "Unbekannter Ordner: $($unknown -join ', ')" }
        $folders = $folders | Where-Object { $Only -contains $_.Name }
    }
    return @($folders)
}

function Read-GradleProperties {
    param([string]$Folder)
    $props = @{}
    foreach ($line in Get-Content (Join-Path $Folder 'gradle.properties')) {
        $line = $line.Trim()
        if ($line -eq '' -or $line.StartsWith('#')) { continue }
        $i = $line.IndexOf('=')
        if ($i -gt 0) { $props[$line.Substring(0, $i).Trim()] = $line.Substring($i + 1).Trim() }
    }
    return $props
}

# Sucht ein installiertes JDK mit der gewünschten Hauptversion (8, 17, 21, ...)
function Find-Jdk {
    param([int]$Major)
    $searchDirs = @(
        (Join-Path $env:USERPROFILE '.jdks'),
        (Join-Path $env:USERPROFILE '.gradle\jdks'),
        'C:\Program Files\Java',
        'C:\Program Files\Eclipse Adoptium',
        'C:\Program Files\Microsoft',
        'C:\Program Files\Zulu',
        'C:\Program Files\BellSoft',
        'C:\Program Files\Amazon Corretto'
    )
    foreach ($dir in $searchDirs) {
        if (-not (Test-Path $dir)) { continue }
        foreach ($jdk in Get-ChildItem $dir -Directory | Sort-Object Name -Descending) {
            $release = Join-Path $jdk.FullName 'release'
            if (-not (Test-Path $release) -or -not (Test-Path (Join-Path $jdk.FullName 'bin\javac.exe'))) { continue }
            $match = Select-String -Path $release -Pattern '^JAVA_VERSION="([^"]+)"' | Select-Object -First 1
            if (-not $match) { continue }
            $version = $match.Matches[0].Groups[1].Value
            $found = if ($version.StartsWith('1.')) { [int]$version.Split('.')[1] } else { [int]$version.Split('.')[0] }
            if ($found -eq $Major) { return $jdk.FullName }
        }
    }
    throw "Kein JDK $Major gefunden. Bitte z. B. Temurin $Major installieren (IntelliJ: File > Project Structure > SDKs > Download JDK)."
}

# JDK, mit dem Gradle selbst läuft: gradle_java_version, falls gesetzt (z. B. 17 bei Java-8-Projekten),
# sonst java_version. Kompiliert und getestet wird über die Toolchain mit java_version.
function Get-GradleJdk {
    param([hashtable]$Props)
    $version = if ($Props['gradle_java_version']) { $Props['gradle_java_version'] } else { $Props['java_version'] }
    return Find-Jdk ([int]$version)
}

# Nummer des Bildschirms für die Minecraft-Fenster (wie in den Windows-Anzeigeeinstellungen), 0 = Windows entscheidet
$script:GameScreen = 0
$script:SeenWindows = @{}
$script:FocusReturned = [datetime]::MinValue

function Set-GameScreen {
    param([int]$Number)
    if (-not $Number) { return }
    Add-Type -AssemblyName System.Windows.Forms
    if (-not ('GameWindows' -as [type])) {
        Add-Type @'
using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;
public static class GameWindows {
    private delegate bool Callback(IntPtr window, IntPtr arg);
    [DllImport("user32.dll")] private static extern bool EnumWindows(Callback callback, IntPtr arg);
    [DllImport("user32.dll")] private static extern bool IsWindowVisible(IntPtr window);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)] private static extern int GetClassName(IntPtr window, StringBuilder name, int max);
    [DllImport("user32.dll")] private static extern uint GetWindowThreadProcessId(IntPtr window, out uint process);
    [DllImport("user32.dll")] private static extern bool SetWindowPos(IntPtr window, IntPtr after, int x, int y, int w, int h, uint flags);

    // Sichtbare Spielfenster: GLFW30 ab Minecraft 1.13, LWJGL davor
    public static List<IntPtr> Find() {
        var found = new List<IntPtr>();
        EnumWindows((window, arg) => {
            var name = new StringBuilder(64);
            GetClassName(window, name, name.Capacity);
            string c = name.ToString();
            if ((c == "GLFW30" || c == "LWJGL") && IsWindowVisible(window)) found.Add(window);
            return true;
        }, IntPtr.Zero);
        return found;
    }

    [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Unicode)]
    private struct ProcessEntry {
        public uint Size, Usage, Id;
        public IntPtr Heap;
        public uint Module, Threads, Parent;
        public int Priority;
        public uint Flags;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 260)] public string Name;
    }
    [DllImport("kernel32.dll")] private static extern IntPtr CreateToolhelp32Snapshot(uint flags, uint process);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode)] private static extern bool Process32FirstW(IntPtr snapshot, ref ProcessEntry entry);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode)] private static extern bool Process32NextW(IntPtr snapshot, ref ProcessEntry entry);
    [DllImport("kernel32.dll")] private static extern bool CloseHandle(IntPtr handle);

    // Gehört das Fenster zu einem Programm, das (auch über Zwischenschritte) von root gestartet wurde?
    public static bool StartedBy(IntPtr window, int root) {
        var parents = new Dictionary<uint, uint>();
        IntPtr snapshot = CreateToolhelp32Snapshot(2, 0);
        var entry = new ProcessEntry();
        entry.Size = (uint) Marshal.SizeOf(typeof(ProcessEntry));
        for (bool ok = Process32FirstW(snapshot, ref entry); ok; ok = Process32NextW(snapshot, ref entry)) {
            parents[entry.Id] = entry.Parent;
        }
        CloseHandle(snapshot);
        uint process;
        GetWindowThreadProcessId(window, out process);
        for (int i = 0; i < 10; i++) {
            if (process == (uint) root) return true;
            if (!parents.TryGetValue(process, out process)) return false;
        }
        return false;
    }

    // Größe, Reihenfolge und aktives Fenster bleiben unverändert; nicht auf das noch ladende Spiel warten
    public static void Move(IntPtr window, int x, int y) {
        SetWindowPos(window, IntPtr.Zero, x, y, 0, 0, 0x0001 | 0x0004 | 0x0010 | 0x4000);
    }

    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] private static extern bool ShowWindowAsync(IntPtr window, int command);

    // Kurz minimieren (dann wird das vorherige Fenster wieder aktiv) und ohne Fokus zurückholen. Direkt umschalten
    // erlaubt Windows nur dem Programm, das gerade den Fokus hat.
    public static void ReturnFocus(IntPtr window) {
        ShowWindowAsync(window, 6);
        ShowWindowAsync(window, 4);
    }
}
'@
    }
    $screen = [System.Windows.Forms.Screen]::AllScreens | Where-Object { $_.DeviceName -match "DISPLAY$Number$" }
    if (-not $screen) { throw "Bildschirm $Number gibt es nicht." }
    $script:GameScreen = $Number
    $script:GameArea = $screen.WorkingArea
}

# Schiebt neue Spielfenster auf den gewählten Bildschirm, aber nur die aus diesem Testlauf. Beim Öffnen nimmt sich
# das Spiel den Fokus; in den ersten Sekunden bekommt ihn das vorherige Programm zurück.
function Move-GameWindows {
    param([int]$RootProcess)
    $focus = [GameWindows]::GetForegroundWindow()
    foreach ($window in [GameWindows]::Find()) {
        $new = -not $script:SeenWindows.ContainsKey($window)
        if ($new) {
            $own = [GameWindows]::StartedBy($window, $RootProcess)
            $script:SeenWindows[$window] = if ($own) { (Get-Date).AddSeconds(15) } else { [datetime]::MinValue }
        }
        if ($window -eq $focus -and (Get-Date) -lt $script:SeenWindows[$window] -and
            ((Get-Date) - $script:FocusReturned).TotalSeconds -gt 4) {
            [GameWindows]::ReturnFocus($window)
            $script:FocusReturned = Get-Date
        }
        if ($new -and $own) {
            [GameWindows]::Move($window, $script:GameArea.X + 60, $script:GameArea.Y + 60)
        }
    }
}

# Führt gradlew.bat im Ordner aus. Ergebnis: 'OK', 'FAILED', 'TIMEOUT' oder 'CRASH'.
# Mit -CrashDir wird abgebrochen, sobald dort ein neuer Crash-Report erscheint (das Spiel bleibt nach
# einem Ladefehler sonst am Fehlerbildschirm hängen).
function Invoke-Gradle {
    param(
        [string]$Folder,
        [string[]]$Arguments,
        [string]$Jdk,
        [string]$LogFile,
        [int]$TimeoutMinutes = 30,
        [string]$CrashDir
    )
    $started = Get-Date
    $env:JAVA_HOME = $Jdk
    $argLine = ($Arguments | ForEach-Object { if ($_ -match '\s') { "`"$_`"" } else { $_ } }) -join ' '
    # voller Pfad: cmd sucht je nach Einstellung (NoDefaultCurrentDirectoryInExePath) nicht im aktuellen Ordner
    $gradlew = Join-Path $Folder 'gradlew.bat'
    $process = Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', "`"`"$gradlew`" --no-daemon $argLine > `"$LogFile`" 2>&1`"" `
        -WorkingDirectory $Folder -WindowStyle Hidden -PassThru
    $null = $process.Handle # nötig, damit ExitCode später gelesen werden kann
    try { $process.PriorityClass = 'BelowNormal' } catch { } # gilt auch für Gradle und Minecraft, der PC bleibt benutzbar
    $deadline = $started.AddMinutes($TimeoutMinutes)
    $lastCheck = Get-Date
    while (-not $process.WaitForExit($(if ($script:GameScreen) { 100 } else { 5000 }))) {
        if ($script:GameScreen) {
            Move-GameWindows $process.Id
            if (((Get-Date) - $lastCheck).TotalSeconds -lt 5) { continue }
            $lastCheck = Get-Date
        }
        $crash = $null
        if ($CrashDir -and (Test-Path $CrashDir)) {
            $crash = Get-ChildItem $CrashDir -Filter '*.txt' | Where-Object { $_.LastWriteTime -gt $started } | Select-Object -First 1
        }
        if ($crash -or (Get-Date) -gt $deadline) {
            if ($crash) { Start-Sleep -Seconds 5 } # Log fertig schreiben lassen
            & taskkill.exe /T /F /PID $process.Id | Out-Null
            if ($crash) { return 'CRASH' }
            return 'TIMEOUT'
        }
    }
    # Ein Server beendet sich nach einem Absturz selbst; auch dann als Absturz melden
    if ($CrashDir -and (Test-Path $CrashDir) -and
        (Get-ChildItem $CrashDir -Filter '*.txt' | Where-Object { $_.LastWriteTime -gt $started })) {
        return 'CRASH'
    }
    if ($process.ExitCode -eq 0) { return 'OK' }
    return 'FAILED'
}

# Neuestes fertiges Jar eines Ordners, Name: underwatertorches-<loader>-<modversion>-<minecraft>.jar
function Get-BuiltJar {
    param([string]$Folder, [string]$ModVersion)
    return Get-ChildItem (Join-Path $Folder 'build\libs') -Filter "underwatertorches-*-$ModVersion-*.jar" -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notmatch '-(dev|sources|javadoc)\.jar$' } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
}

function Write-Utf8File {
    param([string]$Path, [string]$Text)
    [System.IO.File]::WriteAllText($Path, $Text, (New-Object System.Text.UTF8Encoding $false))
}
