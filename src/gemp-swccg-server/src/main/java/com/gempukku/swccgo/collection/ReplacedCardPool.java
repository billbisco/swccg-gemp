package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;

import java.util.List;

/**
 * Withdrawn Virtual cards (sets 701 Virtual Modern replaced and 702 Virtual Modern blanked) in the card pool. Their card
 * numbers come from the former PC ids, so they are listed here instead of being counted up from 1.
 */
public final class ReplacedCardPool {
    private static final List<String> IDS = List.of(
            "701_16",
            "701_39",
            "701_63",
            "701_90",
            "701_109",
            "701_201030",
            "702_200025",
            "702_200027",
            "702_200030",
            "702_200031",
            "702_200037",
            "702_200068",
            "702_200093",
            "702_200094",
            "702_200096",
            "702_200097",
            "702_200098",
            "702_200102",
            "702_203016",
            "702_203030",
            "702_204048",
            "702_208012",
            "702_210037",
            "702_210042",
            "702_213045",
            "702_213048",
            "702_213052",
            "702_217043",
            "702_217044",
            "702_218014",
            "702_225004");

    private ReplacedCardPool() {
    }

    /** The ids of the withdrawn Virtual cards (front sides; no text states). */
    public static List<String> ids() {
        return IDS;
    }

    public static void addCards(SwccgCardBlueprintLibrary library, DefaultCardCollection collection) {
        for (String id : IDS) {
            if (library.getSwccgoCardBlueprint(id) != null)
                collection.addItem(id, 60);
        }
    }

    public static void appendValidBlueprints(SwccgCardBlueprintLibrary library, SwccgFormat format,
                                             List<SwccgCardBlueprint> blueprints) {
        for (String id : IDS) {
            try {
                format.validateCard(id, true);
                blueprints.add(library.getSwccgoCardBlueprint(id));
            } catch (DeckInvalidException excludedFromFormat) {
                // Only formats that list sets 701 and 702 (Anything Goes) have these cards
            }
        }
    }
}
