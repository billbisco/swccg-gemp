package com.gempukku.swccgo.logic.timing.rules;

import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.AttackState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.FerocityModifier;
import com.gempukku.swccgo.logic.modifiers.ResetFerocityModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersEnvironment;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A pack in an attack (Advanced Rulebook 1.7.1 and 2.0, "Creatures - Packhunters"): the lead creature is ferocity +X and
 * every other creature has no ferocity and is defense value +X, where X is the number of creatures in the pack. The attack
 * itself knows whether a side of it is a pack: see {@link AttackState#isPackLead}.
 */
public class PackRule implements Rule {
    private final ModifiersEnvironment _modifiersEnvironment;

    public PackRule(ModifiersEnvironment modifiersEnvironment) {
        _modifiersEnvironment = modifiersEnvironment;
    }

    public void applyRule() {
        Evaluator packSize = new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
                AttackState attackState = gameState.getAttackState();
                return attackState == null ? 0 : attackState.getPackSize(self);
            }
        };
        Filter lead = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                AttackState attackState = gameState.getAttackState();
                return attackState != null && attackState.isPackLead(physicalCard);
            }
        };
        Filter follower = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                AttackState attackState = gameState.getAttackState();
                return attackState != null && attackState.isPackFollower(physicalCard);
            }
        };
        _modifiersEnvironment.addAlwaysOnModifier(new FerocityModifier(null, lead, null, packSize, false));
        _modifiersEnvironment.addAlwaysOnModifier(new ResetFerocityModifier(null, follower, 0));
        _modifiersEnvironment.addAlwaysOnModifier(new DefenseValueModifier(null, follower, packSize));
    }
}
