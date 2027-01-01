package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The deck builder's layouts, and the sums of the test hand and the numbers. */
public class DeckWorkbenchTests {
    @Test
    public void LayoutsOddsAndSums() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "deckWorkbenchTests.js").toString(),
                Paths.get("src", "main", "web", "js", "gemp-016", "deckWorkbench.js").toAbsolutePath().toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("deck workbench ok"), out);
    }

    @Test
    public void ClassicComesFirstAndTheJoinEditorGoesWithoutOnAComputer() throws IOException {
        String workbench = Files.readString(Paths.get("src", "main", "web", "js", "gemp-016", "deckWorkbench.js"));
        assertTrue(workbench.indexOf("{id: \"classic\"") < workbench.indexOf("{id: \"pictures\""));
        String ui = Files.readString(Paths.get("src", "main", "web", "js", "gemp-016", "deckBuildingUi.js"));
        assertTrue(ui.replace("\r", "").contains("if (this._joinFix == null || window.deckPhone || window.deckTablet)\n            this.workbench = new DeckWorkbench(this);"));
    }

    private static boolean nodeAvailable() {
        try {
            Process p = new ProcessBuilder("node", "--version").redirectErrorStream(true).start();
            return p.waitFor(10, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
