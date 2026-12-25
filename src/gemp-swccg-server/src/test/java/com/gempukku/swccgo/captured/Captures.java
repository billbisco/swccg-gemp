package com.gempukku.swccgo.captured;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.capture.CapturedGame;
import com.gempukku.swccgo.game.capture.GameCapture;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Games captured on a server, in src/test/resources/captured (docs/errors.md). */
public final class Captures {
    private Captures() {
    }

    public static CapturedGame start(String name) throws IOException {
        try (InputStream file = Captures.class.getResourceAsStream("/captured/" + name + ".json")) {
            if (file == null)
                throw new IOException("No capture " + name);
            return CapturedGame.start(GameCapture.fromJson(new String(file.readAllBytes(), StandardCharsets.UTF_8)),
                    VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary);
        }
    }
}
