package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.conditions.InBattleAtCondition;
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
 * Title: Rectenna
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Rectenna]] and its image (ANH-L-rectenna-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the 'react' is only to a battle opponent just initiated at the same system (sectors came later; the errata added them). "Any starship" is your own, as for the printed weapons (docs/legacy-versions.md).
 * Otherwise this state plays as the bare card (Card2_027).
 */
public class Card2_027o extends Card2_027 {
    public Card2_027o() {
        super();
        setGameText("Use 1 Force to deploy on any starship. If opponent just initiated a battle at same system, you may 'react' by deploying cards (at normal use of the Force) to that system.");
        setTextState(new TextState("2_27", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployOtherCardsAsReactToLocationModifier(self, "Deploy card as a 'react'",
                new InBattleAtCondition(self, Filters.system), self.getOwner(), Filters.your(self), Filters.sameSystem(self)));
        return modifiers;
    }
}
