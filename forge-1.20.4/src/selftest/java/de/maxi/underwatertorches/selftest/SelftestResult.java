package de.maxi.underwatertorches.selftest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Schreibt das Testergebnis ins Arbeitsverzeichnis, wo test-all.ps1 es liest. */
final class SelftestResult {
    private SelftestResult() {
    }

    /** Mit Mod müssen die Fackeln bleiben, beim Kontrolllauf ohne Mod müssen sie verschwinden. */
    static boolean expectMod() {
        return "mit-mod".equals(System.getProperty("underwatertorches.selftest"));
    }

    static void write(String fileName, boolean modLoaded, List<String> problems, List<String> details) {
        List<String> all = new ArrayList<>(problems);
        if (modLoaded != expectMod()) all.add(0, modLoaded ? "Mod ist beim Kontrolllauf geladen" : "Mod wurde nicht geladen");
        List<String> lines = new ArrayList<>();
        lines.add("RESULT=" + (all.isEmpty() ? "PASS" : "FAIL"));
        lines.add("modGeladen=" + modLoaded);
        lines.add("message=" + (all.isEmpty() ? "OK" : String.join("; ", all)));
        lines.addAll(details);
        try {
            Files.write(Paths.get(fileName), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Testergebnis konnte nicht geschrieben werden", e);
        }
    }
}
