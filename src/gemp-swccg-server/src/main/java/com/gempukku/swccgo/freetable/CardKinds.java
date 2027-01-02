package com.gempukku.swccgo.freetable;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The little that the free table has to know of a card (#2017): its name, its back, how it lies and its destiny. */
public interface CardKinds {
    /**
     * @param dark     which back it has
     * @param wide     it is read sideways, as sites are
     * @param twoSided it has a second front instead of a back
     * @param destiny  as it is said: "5", or "2 or 5"
     */
    record Kind(String title, boolean dark, boolean wide, boolean location, boolean objective, boolean twoSided, String destiny) {
    }

    /** Never null: a card that is not known any more is still a card. */
    Kind of(String blueprintId);

    static CardKinds from(SwccgCardBlueprintLibrary library) {
        Map<String, Kind> known = new ConcurrentHashMap<>();
        return id -> known.computeIfAbsent(id, each -> read(library, each));
    }

    private static Kind read(SwccgCardBlueprintLibrary library, String id) {
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
        if (card == null)
            return new Kind("a card", false, false, false, false, false, "0");
        CardCategory category = card.getCardCategory();
        String destiny = number(card.getDestiny());
        if (card.getAlternateDestiny() != null && !card.getAlternateDestiny().equals(card.getDestiny()))
            destiny += " or " + number(card.getAlternateDestiny());
        return new Kind(card.getTitle() == null ? "a card" : card.getTitle(), card.getSide() == Side.DARK, card.isHorizontal(), category == CardCategory.LOCATION,
                category == CardCategory.OBJECTIVE, library.getSwccgoCardBlueprintBack(id) != null, destiny);
    }

    private static String number(Float value) {
        return value == null ? "0" : value == Math.rint(value) ? String.valueOf(value.intValue()) : String.valueOf(value);
    }
}
