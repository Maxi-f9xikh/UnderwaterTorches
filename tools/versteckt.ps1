# Startet ein Skript auf einem eigenen, unsichtbaren Windows-Desktop: Seine Fenster erscheinen nirgends
# und koennen weder Maus noch Tastatur wegnehmen. Beispiel:
#   .\tools\versteckt.ps1 -Skript .\test-all.ps1 -Argumente "-Only forge-26.4.1"
# Ausgabe: logs\versteckt.txt
param([string]$Skript, [string]$Argumente = '', [string]$Ausgabe = (Join-Path (Split-Path -Parent $PSScriptRoot) "logs\versteckt.txt"))
Add-Type @'
using System;
using System.Runtime.InteropServices;
public static class HiddenDesktop {
    [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Unicode)]
    private struct StartupInfo {
        public int Size; public string Reserved, Desktop, Title;
        public int X, Y, XSize, YSize, XChars, YChars, Fill, Flags;
        public short Show, Reserved2; public IntPtr Reserved3, In, Out, Err;
    }
    [StructLayout(LayoutKind.Sequential)] private struct ProcessInfo { public IntPtr Process, Thread; public int ProcessId, ThreadId; }
    [DllImport("user32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern IntPtr CreateDesktop(string name, IntPtr device, IntPtr mode, int flags, uint access, IntPtr security);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern bool CreateProcess(string app, string command, IntPtr a, IntPtr b, bool inherit, uint flags, IntPtr env,
        string folder, ref StartupInfo info, out ProcessInfo process);

    private static IntPtr desktop; // offen halten, solange der Test laeuft

    public static int Start(string name, string command, string folder) {
        desktop = CreateDesktop(name, IntPtr.Zero, IntPtr.Zero, 0, 0x10000000, IntPtr.Zero);
        if (desktop == IntPtr.Zero) throw new System.ComponentModel.Win32Exception();
        var info = new StartupInfo(); info.Size = Marshal.SizeOf(typeof(StartupInfo)); info.Desktop = name;
        ProcessInfo process;
        if (!CreateProcess(null, command, IntPtr.Zero, IntPtr.Zero, false, 0x08000000 | 0x4000, IntPtr.Zero, folder, ref info, out process))
            throw new System.ComponentModel.Win32Exception();
        return process.ProcessId;
    }
}
'@
Remove-Item $Ausgabe -ErrorAction SilentlyContinue
$innen = "& '$Skript' $Argumente *>&1 | Out-File -FilePath '$Ausgabe' -Encoding utf8 -Width 300"
New-Item -ItemType Directory -Force (Split-Path -Parent $Ausgabe) | Out-Null
$datei = Join-Path (Split-Path -Parent $Ausgabe) "$([IO.Path]::GetFileNameWithoutExtension($Ausgabe))-innen.ps1"
[IO.File]::WriteAllText($datei, $innen, (New-Object Text.UTF8Encoding $true))
$id = [HiddenDesktop]::Start("torchtest-$PID", "powershell.exe -NoProfile -ExecutionPolicy Bypass -File `"$datei`"", $PSScriptRoot)
try { Wait-Process -Id $id -ErrorAction SilentlyContinue } finally { if (Get-Process -Id $id -ErrorAction SilentlyContinue) { & taskkill.exe /T /F /PID $id | Out-Null } }
if (Test-Path $Ausgabe) { Get-Content $Ausgabe -Encoding UTF8 }
