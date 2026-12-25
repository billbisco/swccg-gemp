package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Bantha Herd (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Force drains +2 on Tatooine where all your ability is Tuskens and Banthas.
 */
public class Card1108_027o extends Card1108_027 {
    public Card1108_027o() {
        super();
        setGameText("Deploy on a Tatooine site. Your Force drains on Tatooine are +2 where all your ability is provided by Tuskens and/or Banthas. Once per turn, you may place up to 3 cards from hand face down here. You may 'react' to battles initiated against your lone Tusken by deploying (for free) any Tusken(s) or Bantha(s) here. [Immune to Alter]");
        setTextState(new TextState("1108_27", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter tuskens = Filters.or(Filters.Tusken_Raider, Filters.bantha);
        modifiers.add(new ForceDrainModifier(self, Filters.and(Filters.Tatooine_location, Filters.sameLocationAs(self, Filters.and(Filters.your(self), tuskens)),
                Filters.not(Filters.sameLocationAs(self, Filters.and(Filters.your(self), Filters.hasAbilityOrHasPermanentPilotWithAbility, Filters.not(tuskens))))), 2, playerId));
        return modifiers;
    }
}
