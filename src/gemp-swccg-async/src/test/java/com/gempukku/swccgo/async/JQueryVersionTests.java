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

/** Every page has the hall's jQuery; the versions of 2011 are gone (swccg-guild/work#1481). */
public class JQueryVersionTests {
    private static final Path WEB = Paths.get("src", "main", "web");
    @Test
    public void NoPageLoadsAnOldOne() throws IOException {
        try (Stream<Path> files = Files.walk(WEB)) {
            List<String> old = files.filter(file -> file.toString().matches(".*\\.(html|inc)") && !file.startsWith(WEB.resolve("epic-duel")))
                    .filter(file -> read(file).matches("(?s).*jquery(-ui)?-1\\.[0-8]\\..*"))
                    .map(file -> WEB.relativize(file).toString().replace('\\', '/')).sorted().toList();
            assertEquals(List.of(), old);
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
