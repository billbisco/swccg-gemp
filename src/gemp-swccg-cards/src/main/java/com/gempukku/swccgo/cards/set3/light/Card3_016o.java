package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.conditions.DuringBattleWithParticipantCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayMoveAsReactToLocationForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: Rebel Scout
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Rebel Scout]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it may 'react' only to a battle at an adjacent site, not to any site it can reach.
 */
public class Card3_016o extends Card3_016 {
    public Card3_016o() {
        super();
        setGameText("May 'react' (for free) to a battle at an adjacent site where you have a Rebel with ability > 2 or a leader.");
        setTextState(new TextState("3_16", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayMoveAsReactToLocationForFreeModifier(self, new DuringBattleWithParticipantCondition(Filters.and(Filters.your(self),
                Filters.or(Filters.and(Filters.Rebel, Filters.abilityMoreThan(2)), Filters.leader))),
                Filters.and(Filters.battleLocation, Filters.adjacentSite(self))));
        return modifiers;
    }
}
