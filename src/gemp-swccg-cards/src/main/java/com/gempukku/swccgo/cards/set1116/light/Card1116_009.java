package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.AbstractRepublic;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.conditions.WithCondition;
import com.gempukku.swccgo.cards.evaluators.ConditionEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Character
 * Subtype: Republic
 * Title: Clone Trooper
 */
public class Card1116_009 extends AbstractRepublic {
    public Card1116_009() {
        super(Side.LIGHT, 3, 2, 2, 2, 3, "Clone Trooper", Uniqueness.UNRESTRICTED, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setArmor(4);
        setGameText("Heroic. Power and forfeit +1 on Coruscant (+2 if also at same site as a Jedi or leader). While [Virtual Set 16] They Will Be Lost And Confused on table, Palpatine is immune to attrition and your Force drains at this Clone Trooper's site are +1.");
        addIcons(Icon.A_NEW_HOPE, Icon.EPISODE_I, Icon.WARRIOR);
        addKeywords(Keyword.HEROIC, Keyword.CLONE_TROOPER);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        Condition onCoruscant = new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return Filters.On_Coruscant.accepts(gameState, modifiersQuerying, self);
            }
        };
        Condition withJediOrLeader = new WithCondition(self, Filters.or(Filters.Jedi, Filters.leader));
        Evaluator oneOrTwo = new ConditionEvaluator(1, 2, withJediOrLeader);
        Filter objective = Filters.and(Filters.Objective, Filters.title("They Will Be Lost And Confused"), new Filter() {
            @Override
            public boolean accepts(com.gempukku.swccgo.game.state.GameState gameState, com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_16;
            }
        });
        Condition objectiveOnTable = new OnTableCondition(self, objective);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, onCoruscant, oneOrTwo));
        modifiers.add(new ForfeitModifier(self, onCoruscant, oneOrTwo));
        modifiers.add(new ImmuneToAttritionModifier(self, Filters.Palpatine, objectiveOnTable));
        modifiers.add(new ForceDrainModifier(self, Filters.sameSite(self), objectiveOnTable, 1, self.getOwner()));
        return modifiers;
    }
}
