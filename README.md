# UnderwaterTorches

Minecraft-Mod: Alle Fackeln lassen sich unter Wasser setzen und leuchten dort weiter (Fackel, Seelen-,
Redstone- und ab 1.21.9 Kupferfackel, jeweils am Boden und an der Wand). Wasser spült sie nicht mehr weg.

**Multiplayer:** Die Mod muss auf dem Server **und** bei jedem Spieler installiert sein, weil sie die Blöcke selbst
ändert. Bei Fabric warnt das Spiel nicht, wenn sie auf einer Seite fehlt: Dann sehen Spieler falsche Blöcke.
Ausnahme 1.12.2: Dort reicht der Server.

**Besonderheit 1.12.2:** Blöcke mit Wasser darin („waterlogged“) gibt es in Minecraft erst seit 1.13. In 1.12.2
bleiben die Fackeln unter Wasser stehen und leuchten, aber um jede Fackel ist eine kleine Luftblase – so wie dort
auch bei Schildern und Leitern. Das lässt sich in 1.12.2 nicht ändern.

## Versionen

Jeder Ordner ist ein eigenständiges Mod-Projekt (in IntelliJ einzeln öffnen). Ein Jar gilt für eine
Gruppe von Minecraft-Versionen; jede Version der Gruppe wird im Spiel getestet.

| Mod-Version | Ordner | Loader | Minecraft (Gruppe) | Java |
|---|---|---|---|---|
| 1.1.0 | `forge-1.12.2` | Forge | 1.12.2 | 8 (Gradle läuft mit 25) |
| 1.1.1 | `forge-1.16.5` | Forge | 1.16.5 | 8 (Gradle läuft mit 17) |
| 1.1.2 | `fabric-1.16.5` | Fabric | 1.16.4 – 1.16.5 | 8 (Gradle läuft mit 21) |
| 1.1.3 | `forge-1.18.2` | Forge | 1.18.2 | 17 |
| 1.1.4 | `fabric-1.18.2` | Fabric | 1.18.2 | 17 (Gradle läuft mit 21) |
| 1.1.5 | `forge-1.19.2` | Forge | 1.19.2 – 1.19.4 | 17 |
| 1.1.6 | `fabric-1.19.2` | Fabric | 1.19.2 – 1.19.4 | 17 (Gradle läuft mit 21) |
| 1.1.7 | `forge-1.20.1` | Forge | 1.20.1 – 1.20.2 | 17 |
| 1.1.8 | `fabric-1.20.1` | Fabric | 1.20 – 1.20.2 | 17 (Gradle läuft mit 21) |
| 1.1.9 | `forge-1.20.4` | Forge | 1.20.3 – 1.20.4 | 17 |
| 1.1.10 | `fabric-1.20.4` | Fabric | 1.20.3 – 1.20.4 | 17 (Gradle läuft mit 21) |
| 1.1.11 | `neoforge-1.20.4` | NeoForge | 1.20.4 | 17 |
| 1.1.12 | `fabric-1.21.1` | Fabric | 1.21 – 1.21.1 | 21 |
| 1.1.13 | `neoforge-1.21.1` | NeoForge | 1.21 – 1.21.1 | 21 |
| 1.1.14 | `fabric-1.21.4` | Fabric | 1.21.2 – 1.21.4 | 21 |
| 1.1.15 | `neoforge-1.21.4` | NeoForge | 1.21.3 – 1.21.4 | 21 |
| 1.1.16 | `fabric-1.21.5` | Fabric | 1.21.5 | 21 |
| 1.1.17 | `neoforge-1.21.5` | NeoForge | 1.21.5 | 21 |
| 1.1.18 | `fabric-1.21.8` | Fabric | 1.21.6 – 1.21.8 | 21 |
| 1.1.19 | `neoforge-1.21.8` | NeoForge | 1.21.8 | 21 |
| 1.1.20 | `fabric-1.21.10` | Fabric | 1.21.9 – 1.21.10 | 21 |
| 1.1.21 | `neoforge-1.21.10` | NeoForge | 1.21.10 | 21 |
| 1.1.22 | `fabric-1.21.11` | Fabric | 1.21.11 | 21 |
| 1.1.23 | `neoforge-1.21.11` | NeoForge | 1.21.11 | 21 |
| 1.1.24 | `fabric-26.1` | Fabric | 26.1 – 26.1.2 | 25 (Gradle läuft mit 21) |
| 1.1.25 | `neoforge-26.1.2` | NeoForge | 26.1.2 | 25 (Gradle läuft mit 21) |
| 1.1.26 | `fabric-26.2` | Fabric | 26.2 | 25 (Gradle läuft mit 21) |
| 1.1.27 | `neoforge-26.2` | NeoForge | 26.2 | 25 (Gradle läuft mit 21) |
| 1.1.28 | `fabric-26.3` | Fabric | 26.3 | 25 (Gradle läuft mit 21) |
| 1.1.29 | `neoforge-26.3` | NeoForge | 26.3 | 25 (Gradle läuft mit 21) |
| 1.1.32 | `forge-26.4.1` | Forge | 26.4.1 | 25 |
| 1.1.33 | `fabric-26.4` | Fabric | 26.4 – 26.4.1 | 25 |
| 1.1.34 | `neoforge-26.4` | NeoForge (Beta) | 26.4 – 26.4.1 | 25 (Gradle läuft mit 21) |

Fabric-Versionen brauchen die Fabric API. Ohne NeoForge-Jar sind: 1.20.2 (dafür gibt es kein
ModDevGradle) sowie 1.21.2, 1.21.6, 1.21.7, 1.21.9, 26.1 und 26.1.1 (dafür gibt es nur NeoForge-Betas).
Für diese Versionen gibt es aber jeweils das Fabric-Jar. NeoForge 26.4 ist mit einer Beta gebaut und getestet;
sobald es eine stabile Version gibt, `neo_version` anheben und neu testen.

## Bauen

```powershell
.\build-all.ps1                    # alle Versionen -> releases\
.\build-all.ps1 -Only forge-1.20.1 # nur eine
```

Die fertigen Jars liegen danach in `releases\`, z. B. `underwatertorches-forge-1.1.7-1.20.1-1.20.2.jar`.

## Testen

```powershell
.\test-all.ps1                     # alle Versionen, alle Stufen
.\test-all.ps1 -Only forge-1.20.1  # nur ein Ordner
.\test-all.ps1 -Only forge-1.20.1 -Stufen client,server -Versions 1.20.2 -Bildschirm 3
```

Getestet wird immer das fertige Jar, nicht der Quellcode:

- **Client:** Das Spiel startet, erstellt eine Welt und stellt den Spieler in ein Wasserbecken. Dort setzt er jede
  Fackel per Rechtsklick auf den Boden und an die Wand. Alle müssen stehen bleiben, im Wasser sein und leuchten, und
  Client und Server müssen denselben Block sehen. Eine Redstone-Fackel auf einem Redstone-Block muss ausgehen, aber
  stehen bleiben. Auf eine Fackel an Land fließt Wasser; auch sie muss bleiben und darf kein Wasser aufnehmen.
- **Kontrolle:** dasselbe ohne die Mod. Jetzt müssen alle Fackeln weggespült werden, sonst sagt der Test nichts aus.
- **Server:** ein eigener Server startet mit der Mod und prüft dasselbe Becken.

Unsichtbar testen (eigener Windows-Desktop, nimmt weder Maus noch Fokus weg):
`.\tools\versteckt.ps1 -Skript "$PWD\test-all.ps1" -Argumente '-Only forge-26.4.1'`. Ohne das öffnen sich kurz
Spielfenster; `-Bildschirm` schiebt sie auf den Bildschirm mit dieser Nummer.
Logs und Bildschirmfotos liegen in `logs\<Ordner>\`. Die Test-Mod liegt in `src/selftest` und kommt nie ins
veröffentlichte Jar. Testwelten landen in `run-selftest\`. Ein `-` in der Tabelle heißt: nicht getestet.

Zusätzlich lief das fertige Jar am 2026-12-16 in echten Installationen (nur Client), so wie Spieler es benutzen:
Forge 1.16.5, 1.18.2, 1.19.2, 1.19.3, 1.19.4, 1.20.1, 1.20.2, 1.20.3 und 1.20.4 sowie Fabric 1.16.5 und 1.18.2.
Alle haben bestanden. Diese Läufe waren von Hand und gehören nicht zu `test-all.ps1`.

Nicht getestet ist das Zusammenspiel mit anderen Mods, zum Beispiel mit deren eigenen Fackeln.

## Aufbau

Die Arbeit machen vier Mixins in `src/main/java/.../mixin`: je eins für stehende Fackeln, Redstone-Fackeln und
Wandfackeln und eins, das das Wasser nach Änderungen am Nachbarblock weiterfließen lässt. Forge 1.12.2 hat keine Mixins;
dort ändert `core/TorchTransformer` eine einzige Methode des Wassers.

## Versionsnummern

Jede Jar hat ihre eigene Nummer (`mod_version` in `gradle.properties`), fortlaufend ab 1.1.0:
aufsteigend nach Minecraft-Version, pro Version erst Forge, dann Fabric, dann NeoForge (Tabelle
oben). Die Nummer sagt also nichts darüber, welcher Code neuer ist. Jede neue oder geänderte Jar
bekommt die nächste freie Nummer nach der höchsten bisher vergebenen.

Die höchste vergebene Nummer ist **1.1.34**; die nächste neue oder geänderte Jar bekommt 1.1.35.

1.1.0 bis 1.1.31 wurden am 2026-12-16, 1.1.32 bis 1.1.34 am 2026-12-22 auf Modrinth (`underwater-torch`) und CurseForge (Projekt 1539858) hochgeladen.
Die Texte der beiden Projektseiten liegen in `docs\`. Die alten 1.0.x-Einträge sind dort unverändert geblieben.

## Testergebnisse

<!-- TESTS:START -->
Stand: 2026-12-22 23:49

| Ordner | Minecraft | Build | Client | Kontrolle | Server | Hinweis |
|---|---|---|---|---|---|---|
| fabric-1.16.5 | 1.16.4 | OK | PASS | PASS | PASS |  |
| fabric-1.16.5 | 1.16.5 | OK | PASS | PASS | PASS |  |
| fabric-1.18.2 | 1.18.2 | OK | PASS | PASS | PASS |  |
| fabric-1.19.2 | 1.19.2 | OK | PASS | PASS | PASS |  |
| fabric-1.19.2 | 1.19.3 | OK | PASS | PASS | PASS |  |
| fabric-1.19.2 | 1.19.4 | OK | PASS | PASS | PASS |  |
| fabric-1.20.1 | 1.20 | OK | PASS | PASS | PASS |  |
| fabric-1.20.1 | 1.20.1 | OK | PASS | PASS | PASS |  |
| fabric-1.20.1 | 1.20.2 | OK | PASS | PASS | PASS |  |
| fabric-1.20.4 | 1.20.3 | OK | PASS | PASS | PASS |  |
| fabric-1.20.4 | 1.20.4 | OK | PASS | PASS | PASS |  |
| fabric-1.21.1 | 1.21 | OK | PASS | PASS | PASS |  |
| fabric-1.21.1 | 1.21.1 | OK | PASS | PASS | PASS |  |
| fabric-1.21.4 | 1.21.2 | OK | PASS | PASS | PASS |  |
| fabric-1.21.4 | 1.21.3 | OK | PASS | PASS | PASS |  |
| fabric-1.21.4 | 1.21.4 | OK | PASS | PASS | PASS |  |
| fabric-1.21.5 | 1.21.5 | OK | PASS | PASS | PASS |  |
| fabric-1.21.8 | 1.21.6 | OK | PASS | PASS | PASS |  |
| fabric-1.21.8 | 1.21.7 | OK | PASS | PASS | PASS |  |
| fabric-1.21.8 | 1.21.8 | OK | PASS | PASS | PASS |  |
| fabric-1.21.10 | 1.21.9 | OK | PASS | PASS | PASS |  |
| fabric-1.21.10 | 1.21.10 | OK | PASS | PASS | PASS |  |
| fabric-1.21.11 | 1.21.11 | OK | PASS | PASS | PASS |  |
| fabric-26.1 | 26.1 | OK | PASS | PASS | PASS |  |
| fabric-26.1 | 26.1.1 | OK | PASS | PASS | PASS |  |
| fabric-26.1 | 26.1.2 | OK | PASS | PASS | PASS |  |
| fabric-26.2 | 26.2 | OK | PASS | PASS | PASS |  |
| fabric-26.3 | 26.3 | OK | PASS | PASS | PASS |  |
| fabric-26.4 | 26.4 | OK | PASS | PASS | PASS |  |
| fabric-26.4 | 26.4.1 | OK | PASS | PASS | PASS |  |
| forge-1.12.2 | 1.12.2 | OK | PASS | PASS | PASS |  |
| forge-1.16.5 | 1.16.5 | OK | PASS | PASS | PASS |  |
| forge-1.18.2 | 1.18.2 | OK | PASS | PASS | PASS |  |
| forge-1.19.2 | 1.19.2 | OK | PASS | PASS | PASS |  |
| forge-1.19.2 | 1.19.3 | OK | PASS | PASS | PASS |  |
| forge-1.19.2 | 1.19.4 | OK | PASS | PASS | PASS |  |
| forge-1.20.1 | 1.20.1 | OK | PASS | PASS | PASS |  |
| forge-1.20.1 | 1.20.2 | OK | PASS | PASS | PASS |  |
| forge-1.20.4 | 1.20.3 | OK | PASS | PASS | PASS |  |
| forge-1.20.4 | 1.20.4 | OK | PASS | PASS | PASS |  |
| forge-26.4.1 | 26.4.1 | OK | PASS | PASS | PASS |  |
| neoforge-1.20.4 | 1.20.4 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.1 | 1.21 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.1 | 1.21.1 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.4 | 1.21.3 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.4 | 1.21.4 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.5 | 1.21.5 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.8 | 1.21.8 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.10 | 1.21.10 | OK | PASS | PASS | PASS |  |
| neoforge-1.21.11 | 1.21.11 | OK | PASS | PASS | PASS |  |
| neoforge-26.1.2 | 26.1.2 | OK | PASS | PASS | PASS |  |
| neoforge-26.2 | 26.2 | OK | PASS | PASS | PASS |  |
| neoforge-26.3 | 26.3 | OK | PASS | PASS | PASS |  |
| neoforge-26.4 | 26.4 | OK | PASS | PASS | PASS |  |
| neoforge-26.4 | 26.4.1 | OK | PASS | PASS | PASS |  |
<!-- TESTS:END -->
