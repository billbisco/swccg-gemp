package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.conditions.AloneCondition;
import com.gempukku.swccgo.cards.conditions.PilotingCondition;
import com.gempukku.swccgo.cards.conditions.WithCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.OrCondition;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDrawMoreThanBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Dash Rendar (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Works against any of opponent's combat vehicles.
 */
public class Card1107_002o extends Card1107_002 {
    public Card1107_002o() {
        super();
        setGameText("[Pilot] 3. Considered \"matching pilot\" for any unique (•) Rogue speeder. While piloting alone (or at same location as opponent's combat vehicle or Imperial), draws one battle destiny if unable to otherwise and opponent draws no more than one battle destiny here.");
        setTextState(new TextState("1107_2", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition condition = new AndCondition(new PilotingCondition(self),
                new OrCondition(new AloneCondition(self),new WithCondition(self, Filters.and(Filters.opponents(self), Filters.or(Filters.Imperial, Filters.combat_vehicle)))));

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, condition, 1));
        modifiers.add(new MayNotDrawMoreThanBattleDestinyModifier(self, Filters.here(self), condition, 1, game.getOpponent(self.getOwner())));
        return modifiers;
    }
}
