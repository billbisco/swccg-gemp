package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.conditions.DuringBattleAtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayDeployOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: TIE Vanguard
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[TIE Vanguard]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed cards may be deployed as a 'react' only to a battle at same system, not at a sector (or to a Force drain).
 */
public class Card2_154o extends Card2_154 {
    public Card2_154o() {
        super();
        setGameText("Permanent pilot aboard provides ability of 1. If opponent just initiated a battle at same system, you may 'react' by deploying cards (at normal use of the Force) to that system.");
        setTextState(new TextState("2_154", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployOtherCardsAsReactToLocationModifier(self, "Deploy a card as a 'react'",
                new DuringBattleAtCondition(Filters.sameSystem(self)), self.getOwner(), Filters.any, Filters.sameSystem(self)));
        return modifiers;
    }
}
