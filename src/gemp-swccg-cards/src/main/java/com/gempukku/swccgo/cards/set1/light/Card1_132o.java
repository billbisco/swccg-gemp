package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tatooine: Lars' Moisture Farm
 * Text state: o (Premiere Limited (Decipher, December 1995); docs/legacy-versions.md "Text states")
 * <p>
 * Owen Lars also deploys -1 here; Premiere Unlimited (April 1996) and the 1998 Glossary dropped him.
 */
public class Card1_132o extends Card1_132 {
    public Card1_132o() {
        super();
        setLocationLightSideGameText("Owen Lars, Beru Lars and Luke deploy -1 here.");
        setTextState(new TextState("1_132", "Printed",
                "Premiere Limited (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1996, 4, 1)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.or(Filters.Owen, Filters.Beru, Filters.Luke), -1, self));
        return modifiers;
    }
}
