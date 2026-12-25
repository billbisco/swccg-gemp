package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;

import java.util.List;

/**
 * The oversized cards players can put in a deck: the two box-topper Objectives of Reflections, as large and as foil
 * large cards. The large marker itself ({@link BlueprintModifiers#LARGE}) works for any card.
 */
public final class LargeCardPool {
    private static final List<String> IDS = List.of("7_138~", "7_138*~", "7_297~", "7_297*~");

    private LargeCardPool() {
    }

    public static List<String> ids() {
        return IDS;
    }

    public static boolean contains(String blueprintId) {
        return IDS.contains(BlueprintModifiers.normalize(blueprintId));
    }

    public static void addCards(SwccgCardBlueprintLibrary library, DefaultCardCollection collection) {
        for (String id : IDS) {
            if (library.getSwccgoCardBlueprint(id) != null)
                collection.addItem(id, 60);
        }
    }
}
