package com.gempukku.swccgo.async.handler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The address of a card's picture, from the list that the browser has (js/gemp-016/cards/CardImages.js), so there is only one list. It is read once, and again
 * when the file has changed.
 */
class CardPictures {
    private static final Pattern LINE = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:\\s*\"(https://[^\"\\s]+)\"");
    private final Path _file;
    private Map<String, String> _pictures = Map.of();
    private long _modified = -1;

    CardPictures(Path file) {
        _file = file;
    }

    /** @return an address that anybody can load, or {@code null} */
    synchronized String of(String cardId) {
        try {
            long modified = Files.getLastModifiedTime(_file).toMillis();
            if (modified != _modified) {
                Map<String, String> pictures = new HashMap<>();
                for (String line : Files.readAllLines(_file, StandardCharsets.UTF_8)) {
                    Matcher found = LINE.matcher(line);
                    if (found.find())
                        pictures.put(found.group(1), found.group(2));
                }
                _pictures = pictures;
                _modified = modified;
            }
        } catch (IOException exp) {
            return null;
        }
        String picture = _pictures.get(cardId);
        // The hosts that the browser is sent to in the end (Card.resUrl, and where the wiki has moved)
        return picture == null ? null : picture.replace("https://res.starwarsccg.org/", "https://swccg.com/").replace("https://wiki.swccg.com/images/", "https://swccg.com/wiki/images/");
    }
}
