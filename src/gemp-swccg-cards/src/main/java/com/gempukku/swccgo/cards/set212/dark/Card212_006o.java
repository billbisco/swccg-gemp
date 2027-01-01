package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.GameTextModificationCondition;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.conditions.WithCondition;
import com.gempukku.swccgo.cards.evaluators.HereEvaluator;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.AttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 12: Allegiant General Pryde
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card212_006o extends Card212_006 {
    public Card212_006o() {
        super();
        setGameText("[Pilot] 2. Hux is lost. While with a Resistance character, adds one battle destiny. While Emperor on table, attrition against opponent here is +1 for each First Order character here.");
        setTextState(new TextState("212_6", "Printed",
                "PC card image, 12 May 2020",
                LocalDate.of(2020, 5, 12), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new AddsBattleDestinyModifier(self, new WithCondition(self, Filters.Resistance_character), 1));
        // No limit
        modifiers.add(new AttritionModifier(self, Filters.here(self), new AndCondition(new OnTableCondition(self, Filters.Emperor),
                new NotCondition(new AndCondition(new GameTextModificationCondition(self, ModifyGameTextType.PRYDE__DOES_NOT_ADD_ATTRITION_AT_JAKKU_SYSTEM), new AtCondition(self, Filters.Jakku_system)))),
                new HereEvaluator(self, Filters.First_Order_character), game.getOpponent(self.getOwner())));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Hux is lost.
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            PhysicalCard hux = Filters.findFirstActive(game, self, SpotOverride.INCLUDE_ALL, Filters.Hux);
            if (hux != null) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setSingletonTrigger(true);
                action.setText("Make Hux lost");
                action.setActionMsg("Make " + GameUtils.getCardLink(hux) + " lost");
                action.appendEffect(
                        new LoseCardFromTableEffect(action, hux));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
