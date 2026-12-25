package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.cards.conditions.HasPilotingCondition;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.EachAsteroidDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Mist Hunter (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The destiny draws are -3, and the immunity needs Zuckuss piloting.
 */
public class Card1105_044o extends Card1105_044 {
    public Card1105_044o() {
        super();
        setGameText("May add 2 alien pilots and 3 passengers. Zuckuss deploys free aboard. While Zuckuss piloting, immune to attrition < 3, and opponent's weapon, battle, and asteroid destiny draws here are -3. [Ship-docking]");
        addKeywords(Keyword.SHIP_DOCKING_CAPABILITY);
        setTextState(new TextState("1105_44", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String opponent = game.getOpponent(self.getOwner());
        HasPilotingCondition zuckussPiloting = new HasPilotingCondition(self, Filters.Zuckuss);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.and(Filters.opponents(self), Filters.weapon, Filters.here(self)), zuckussPiloting, -3));
        modifiers.add(new EachBattleDestinyModifier(self, Filters.here(self), zuckussPiloting, -3, opponent));
        modifiers.add(new EachAsteroidDestinyModifier(self, zuckussPiloting, -3, Filters.here(self)));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, zuckussPiloting, 3));
        return modifiers;
    }
}
