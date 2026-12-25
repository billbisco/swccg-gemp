package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.cards.conditions.HasPilotingCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Hound's Tooth (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * While Bossk is piloting, power +X and immune to attrition < X, X being the sites you occupy. Carries no vehicle.
 */
public class Card1105_039o extends Card1105_039 {
    public Card1105_039o() {
        super();
        setGameText("May add 1 alien pilot and 6 passengers. While Bossk piloting, adds one battle destiny, Power +X and immune to attrition < X, where X = number of sites you occupy. Deploys (even with Combat Response) and moves like a starfighter. [Ship-docking]");
        setVehicleCapacity(0);
        setTextState(new TextState("1105_39", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition bosskPiloting = new HasPilotingCondition(self, Filters.Bossk);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsBattleDestinyModifier(self, bosskPiloting, 1));
        Evaluator sitesOccupied = new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                return Filters.countTopLocationsOnTable(gameState.getGame(), Filters.and(Filters.site, Filters.occupies(self.getOwner())));
            }
        };
        modifiers.add(new PowerModifier(self, bosskPiloting, sitesOccupied));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, bosskPiloting, sitesOccupied));
        return modifiers;
    }
}
