package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Son Of Skywalker
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed he adds to power only of a starship he pilots ("any starship he pilots"; the errata says "anything"),
 * and the lightsaber may deploy "here", which is at his location (on him or on another of your characters there),
 * not only on Luke. Decipher Glossary 2.0 (November 1998) made both changes (the current card, Card4_001). A card
 * deploys during your deploy phase unless a card says otherwise, so the errata's "during your deploy phase" is how
 * the printed card plays too.
 */
public class Card4_001o extends Card4_001 {
    public Card4_001o() {
        super();
        setGameText("Deploys only on Dagobah or Cloud City, but may move elsewhere. Adds 2 to power of any starship he pilots. Once per game, a lightsaber may deploy here (for free) directly from Reserve Deck. Shuffle, cut and replace. Immune to attrition < 4.");
        setTextState(new TextState("4_1", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Modifier getPilotBonusModifier(PhysicalCard self) {
        return new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship);
    }

    @Override
    protected Filter getLightsaberTargetFilter(PhysicalCard self) {
        return Filters.locationAndCardsAtLocation(Filters.sameLocation(self));
    }

    @Override
    protected String getLightsaberActionMsg(PhysicalCard self) {
        return "Deploy a lightsaber at same location as " + GameUtils.getCardLink(self) + " from Reserve Deck";
    }
}
