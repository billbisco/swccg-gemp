package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The pages move from the jQuery of 2011 to the hall's one by one (swccg-guild/work#1481). */
public class JQueryVersionTests {
    private static final Path WEB = Paths.get("src", "main", "web");
    /** Still to move. Take a page out when it has moved; a new page never goes in. */
    private static final List<String> OLD = List.of("campaign.html", "deckBuild.html", "draft.html", "game.html", "guest.html", "index.html",
            "js.inc", "lightsaber.html", "merchant.html", "podrace.html", "sabacc.html", "senate.html", "soloDraft.html");

    @Test
    public void NoOtherPageLoadsTheOldOne() throws IOException {
        try (Stream<Path> files = Files.walk(WEB)) {
            List<String> old = files.filter(file -> file.toString().matches(".*\\.(html|inc)") && !file.startsWith(WEB.resolve("epic-duel")))
                    .filter(file -> read(file).contains("jquery-1.6.2"))
                    .map(file -> WEB.relativize(file).toString().replace('\\', '/')).sorted().toList();
            assertEquals(OLD, old);
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
