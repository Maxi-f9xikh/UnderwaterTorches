# Bremse fuer alle Helfer zusammen: hoechstens zwei schwere Laeufe (Gradle oder Spiel) gleichzeitig, damit Maxis PC benutzbar bleibt.
# Wird ein Lauf abgebrochen, gibt Windows seinen Platz von selbst wieder frei.
function Enter-Platz {
    $script:plaetze = @('UamPlatz1', 'UamPlatz2' | ForEach-Object { New-Object System.Threading.Mutex($false, $_) })
    try { $i = [System.Threading.WaitHandle]::WaitAny([System.Threading.WaitHandle[]]$script:plaetze) }
    catch {
        $e = $_.Exception; while ($e -and $e -isnot [System.Threading.AbandonedMutexException]) { $e = $e.InnerException }
        if (-not $e) { throw }
        $i = $e.MutexIndex
    }
    $script:platz = $script:plaetze[$i]
}
function Exit-Platz { if ($script:platz) { $script:platz.ReleaseMutex(); $script:platz = $null } }
