package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.conditions.DuringForceDrainAtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Mosep
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Mosep]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed the lost Force comes "from Reserve Deck only": once the opponent's Reserve Deck is empty no more Force is lost
 * from that Force drain (the errata: "if possible", so the rest is lost from elsewhere).
 */
public class Card2_097o extends Card2_097 {
    public Card2_097o() {
        super();
        setGameText("When opponent is losing Force from Force drains at the same or an adjacent site, lost Force must come from Reserve Deck only.");
        setTextState(new TextState("2_97", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new SpecialFlagModifier(self, new DuringForceDrainAtCondition(Filters.sameOrAdjacentSite(self)),
                ModifierFlag.FORCE_DRAIN_LOST_FROM_RESERVE_DECK_ONLY, game.getOpponent(self.getOwner())));
        return modifiers;
    }
}
