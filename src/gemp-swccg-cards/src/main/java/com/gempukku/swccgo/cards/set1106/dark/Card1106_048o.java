package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeExcludedFromBattle;
import com.gempukku.swccgo.logic.modifiers.MayNotBeForfeitedInBattleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotTargetToBeLostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 6: City In The Clouds
 * Title: Vader's Bounty (V)
 * Text state: o (first slip, by 12 January 2004; docs/legacy-versions.md "Text states")
 * <p>
 * The first slip protects a Boba Fett of destiny < 3 and Vader "until the battle is over", so neither may be forfeited.
 * The 2006 card names non-[Reflections 3] Boba Fett and ends the protection at the damage segment.
 */
public class Card1106_048o extends Card1106_048 {
    public Card1106_048o() {
        super();
        setGameText("Deploy on table. If Boba Fett with destiny < 3 and Vader are in a battle together, neither may be excluded or lost until the battle is over. Slave I is destiny +2 when drawn for weapon or battle destiny. Lose this card to add 3 to Fett's weapon destiny total.");
        setTextState(new TextState("1106_48", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter boba = Filters.and(Filters.Boba_Fett, Filters.destinyLessThan(3), Filters.participatingInBattle);
        Filter vader = Filters.and(Filters.Vader, Filters.participatingInBattle);
        Filter together = Filters.or(Filters.and(boba, Filters.with(self, vader)), Filters.and(vader, Filters.with(self, boba)));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DestinyWhenDrawnForWeaponDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.add(new DestinyWhenDrawnForBattleDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.add(new MayNotBeExcludedFromBattle(self, together));
        modifiers.add(new MayNotTargetToBeLostModifier(self, together));
        modifiers.add(new MayNotBeForfeitedInBattleModifier(self, together));
        return modifiers;
    }
}
