package com.gempukku.swccgo.game;

import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.collection.TextStateCardPool;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.TextState;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Which cards have errata, for the deck builder's Errata filter.
 * <p>
 * The card's own id has the current text. An older text is a card of its own (docs/legacy-versions.md): a text state
 * (2_45o, 2_45d) or an older Legacy version (2261_33). A card has errata when it has such an older text, or when
 * errata.txt lists it (written by tools/errata-list for errata whose older text is not a card yet).
 * <p>
 * Not errata: a preview or playtest text, which was changed before the card came out, and the Reflections Gold
 * playtest cards (15_2o), whose remaster is another edition. They are older texts all the same.
 */
class ErrataCards {
    private static final String DECIPHER = "D";
    private static final String PLAYERS_COMMITTEE = "P";
    /** Decipher's last errata: Glossary Supplement, 29 January 2002. The Players Committee's first: Rules Supplement, 27 January 2003. */
    private static final LocalDate LAST_DECIPHER_ERRATA = LocalDate.of(2002, 12, 31);

    private static final Map<SwccgCardBlueprintLibrary, ErrataCards> LOADED = new WeakHashMap<>();

    /** Current card id, as the library loads it -> issuers: "D" (Decipher), "P" (Players Committee) or both. */
    private final Map<String, String> _issuers = new HashMap<>();

    static ErrataCards of(SwccgCardBlueprintLibrary library) {
        synchronized (LOADED) {
            return LOADED.computeIfAbsent(library, ErrataCards::new);
        }
    }

    private ErrataCards(SwccgCardBlueprintLibrary library) {
        readList(library);
        for (List<String> ids : List.of(TextStateCardPool.implementedIds(library), LegacyCardPool.implementedVersionIds(library))) {
            for (String id : ids)
                add(library, getCurrentId(id, library), getIssuer(library.getSwccgoCardBlueprint(id)));
        }
    }

    static boolean isOlderText(String blueprintId) {
        return TextState.isTextStateBlueprint(blueprintId) || LegacyVersion.isVersionBlueprint(blueprintId);
    }

    boolean accepts(String filter, String blueprintId, SwccgCardBlueprintLibrary library) {
        boolean older = isOlderText(blueprintId);
        String issuers = getIssuers(blueprintId, library);
        return switch (filter) {
            case "HAS_ERRATA" -> !older && !issuers.isEmpty();
            case "DECIPHER" -> !older && issuers.contains(DECIPHER);
            case "PLAYERS_COMMITTEE" -> !older && issuers.contains(PLAYERS_COMMITTEE);
            case "OLD_AND_NEW" -> !issuers.isEmpty();
            case "OLD" -> older;
            case "NO_ERRATA" -> !older && issuers.isEmpty();
            default -> false;
        };
    }

    /** Who issued errata for the card this id is a text of; empty if the card has none. */
    String getIssuers(String blueprintId, SwccgCardBlueprintLibrary library) {
        return _issuers.getOrDefault(library.getBaseBlueprintId(getCurrentId(blueprintId, library)), "");
    }

    static String getCurrentId(String blueprintId, SwccgCardBlueprintLibrary library) {
        String id = library.stripBlueprintModifiers(blueprintId);
        if (TextState.isTextStateBlueprint(id))
            return TextState.currentIdOf(id);
        return LegacyVersion.isVersionBlueprint(id) ? LegacyVersion.currentPrintingIdOf(id) : id;
    }

    /** Who replaced this older text, or null if that was no errata. */
    private static String getIssuer(SwccgCardBlueprint olderText) {
        LegacyVersion version = olderText.getLegacyVersion();
        if (version != null)
            return isUnreleased(version.label()) ? null : PLAYERS_COMMITTEE;

        TextState state = olderText.getTextState();
        if (state == null || isUnreleased(state.label()) || state.currentId().startsWith("15_"))
            return null;
        if (state.label().startsWith("D-E"))
            return DECIPHER;
        // A white-border reprint that no later text replaced (52_17): Decipher changed the words itself
        if (state.label().equals("Revised") && state.supersededOn() == null)
            return DECIPHER;
        return state.supersededOn() != null && !state.supersededOn().isAfter(LAST_DECIPHER_ERRATA) ? DECIPHER : PLAYERS_COMMITTEE;
    }

    private static boolean isUnreleased(String label) {
        return label.startsWith("Preview") || label.startsWith("Playtest");
    }

    private void add(SwccgCardBlueprintLibrary library, String currentId, String issuer) {
        if (issuer != null)
            _issuers.merge(library.getBaseBlueprintId(currentId), issuer, (old, added) -> old.contains(added) ? old : old + added);
    }

    private void readList(SwccgCardBlueprintLibrary library) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                ErrataCards.class.getResourceAsStream("/errata.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null; ) {
                if (line.startsWith("#") || line.isBlank())
                    continue;
                String[] parts = line.trim().split(",");
                for (String issuer : parts[1].split(""))
                    add(library, parts[0], issuer);
            }
        } catch (IOException e) {
            throw new IllegalStateException("errata.txt can't be read", e);
        }
    }
}
