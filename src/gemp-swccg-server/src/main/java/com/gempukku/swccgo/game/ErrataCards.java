package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.TextState;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The cards with errata (errata.txt, written by tools/errata-list), for the deck builder's Errata filter.
 * <p>
 * The card's own id has the current text. An older text is a card of its own (docs/legacy-versions.md): a text state
 * (2_45o, 2_45d) or an older Legacy version (2261_33). The Reflections Gold playtest texts (15_2o) are older texts
 * too, but their remaster is another edition, not errata, so those cards are not on the list.
 */
class ErrataCards {
    /** Current card id, as the library loads it -> issuers: "D" (Decipher), "P" (Players Committee) or "DP". */
    private static final Map<String, String> ISSUERS = readIssuers();

    static boolean accepts(String filter, String blueprintId, SwccgCardBlueprintLibrary library) {
        boolean older = TextState.isTextStateBlueprint(blueprintId) || LegacyVersion.isVersionBlueprint(blueprintId);
        String issuers = getIssuers(blueprintId, library);
        return switch (filter) {
            case "HAS_ERRATA" -> !older && !issuers.isEmpty();
            case "DECIPHER" -> !older && issuers.contains("D");
            case "PLAYERS_COMMITTEE" -> !older && issuers.contains("P");
            case "OLD_AND_NEW" -> !issuers.isEmpty();
            case "OLD" -> older;
            case "NO_ERRATA" -> !older && issuers.isEmpty();
            default -> false;
        };
    }

    /** Who issued errata for the card this id is a text of; empty if the card has none. */
    static String getIssuers(String blueprintId, SwccgCardBlueprintLibrary library) {
        String currentId = library.stripBlueprintModifiers(blueprintId);
        if (TextState.isTextStateBlueprint(currentId))
            currentId = TextState.currentIdOf(currentId);
        else if (LegacyVersion.isVersionBlueprint(currentId))
            currentId = LegacyVersion.currentPrintingIdOf(currentId);
        return ISSUERS.getOrDefault(library.getBaseBlueprintId(currentId), "");
    }

    private static Map<String, String> readIssuers() {
        Map<String, String> result = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                ErrataCards.class.getResourceAsStream("/errata.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null; ) {
                if (!line.startsWith("#") && !line.isBlank()) {
                    String[] parts = line.trim().split(",");
                    result.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("errata.txt can't be read", e);
        }
        return result;
    }
}
