package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_11o (docs/legacy-versions.md "Text states")
 * <p>
 * R2-D2 & C-3PO as first published. No copy of the first printing has been found: this is the text of the 20 April 2016
 * errata without "A Gift, Firepower,", the two immunities that errata says it added.
 */
public class Card203_011o extends Card203_011o1 {
    public Card203_011o() {
        setGameText("If about to leave table (even from Overwhelmed) from Tatooine system and Stolen Data Tapes deployed on this character, may instead be relocated to Dune Sea. Immune to devices and opponent's Interrupts.");
        setTextState(new TextState("203_11", "Printed",
                "Virtual Set 3, 4 December 2015; wording from the errata notice of 20 April 2016, which added immunity to A Gift and Firepower",
                LocalDate.of(2015, 12, 4), LocalDate.of(2016, 4, 20)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotBeTargetedByModifier(self, Filters.device));
        modifiers.add(new MayNotBeTargetedByModifier(self, Filters.and(Filters.opponents(self), Filters.Interrupt)));
        return modifiers;
    }
}
