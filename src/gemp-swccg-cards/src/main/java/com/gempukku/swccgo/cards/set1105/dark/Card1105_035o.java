package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Desilijic Tattoo (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Only your unique independent starships get the bonuses.
 */
public class Card1105_035o extends Card1105_035 {
    public Card1105_035o() {
        super();
        setGameText("Deploy on table. Bounty Hunters and your unique (•) Independent starships are defense value +1 and forfeit +2. Once per turn, when a bounty hunter hits a character with a non-permanent weapon, target is forfeit -2 and opponent loses top card of Reserve Deck (may not be reduced). [Immune to Alter]");
        setTextState(new TextState("1105_35", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter affected = Filters.or(Filters.bounty_hunter, Filters.and(Filters.your(self), Filters.unique, Filters.starship, Icon.INDEPENDENT));
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DefenseValueModifier(self, affected, 1));
        modifiers.add(new ForfeitModifier(self, affected, 2));
        return modifiers;
    }
}
