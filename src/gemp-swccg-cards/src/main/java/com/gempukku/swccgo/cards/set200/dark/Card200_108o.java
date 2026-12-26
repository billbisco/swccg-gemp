package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.UseOpponentsForceIconsWhenActivatingModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 0
 * Type: Effect
 * Title: Imperial Decree (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * May lose 1 Force at start of your turn to activate with the Light Side icons, as the Virtual Block 2 card (1220_38), and
 * has no battle destiny. The errata of 3 October 2015 took the first away and added the second.
 */
public class Card200_108o extends Card200_108 {
    public Card200_108o() {
        super();
        setGameText("Deploy on table. At start of your turn, may lose 1 Force to activate this turn using [Light Side Force] instead of [Dark Side Force]. Whenever you lose Force (except from Force drains, battle damage, or your card), may reduce loss (to a minimum of 1) by the number of battlegrounds you occupy. (Immune to Alter.)");
        setTextState(new TextState("200_108", "Printed",
                "Players Committee Virtual Set 0 card list, 2014 (Scribd copy of the release sheet), p. 4",
                LocalDate.of(2014, 9, 24), LocalDate.of(2015, 10, 3)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__IMPERIAL_DECREE_V__ACTIVATE_USING_LIGHT_ICONS;

        // Check condition(s)
        if (TriggerConditions.isStartOfYourTurn(game, effectResult, playerId)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Activate using Light Side icons");
            action.setActionMsg("Lose 1 Force to activate this turn using opponent's Force icons");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new LoseForceEffect(action, playerId, 1, true));
            // Perform result(s)
            action.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action,
                            new UseOpponentsForceIconsWhenActivatingModifier(self, playerId),
                            "uses opponent's Force icons when activating Force"));
            return Collections.singletonList(action);
        }
        return super.getGameTextOptionalAfterTriggers(playerId, game, effectResult, self, gameTextSourceCardId);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
