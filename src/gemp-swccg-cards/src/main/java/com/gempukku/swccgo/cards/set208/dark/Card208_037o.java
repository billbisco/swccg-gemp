package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostAboardModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 8
 * Type: Character
 * Title: Captain Peavey
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * First published as Vice Admiral Resdox: an admiral (so Imperial Command works with him anyway), not a captain. The
 * errata of 24 December 2017 renamed the card and let Imperial Command target Captain Peavey as an admiral. It is one
 * card: the title for the rules is Captain Peavey, the face shows the first name.
 */
public class Card208_037o extends Card208_037 {
    public Card208_037o() {
        super();
        setGameText("[Pilot] 3. Deploys -1 to Finalizer. While piloting Finalizer, it is immune to attrition < 8 (< 10 while with a Resistance character or [Resistance] starship).");
        setDisplayTitle("Vice Admiral Resdox");
        removeKeyword(Keyword.CAPTAIN);
        addKeywords(Keyword.ADMIRAL);
        setTextState(new TextState("208_37", "Printed",
                "Players Committee, Set 8 full spoiler, 22 November 2017 (forum post 1158979)",
                LocalDate.of(2017, 11, 30), LocalDate.of(2017, 12, 24)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostAboardModifier(self, -1, Filters.Finalizer));
        return modifiers;
    }
}
