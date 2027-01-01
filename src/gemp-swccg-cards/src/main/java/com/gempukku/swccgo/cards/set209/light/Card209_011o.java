package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 9
 * Type: Character
 * Subtype: Resistance
 * Title: Rose Tico
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed Rose retrieves 1 Force during your control phase; she may not be 'hit' in place of a card here
 * (PC-E2, 12 December 2022). PC-E1 (10 July 2022) prints the same words without 'your' before 'Used Pile'.
 */
public class Card209_011o extends Card209_011 {
    public Card209_011o() {
        super();
        setGameText("If Finn is about to be lost from same site, may place him in your Used Pile instead. During your control phase, if present at a battleground site, and another Resistance character on table (or Paige out of play), may retrieve 1 Force.");
        setTextState(new TextState("209_11", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018); PC-E1, 10 July 2022, plays the same",
                LocalDate.of(2018, 7, 6), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Only the Finn part of the current card is printed
        if (effectResult.getType() == EffectResult.Type.ABOUT_TO_BE_HIT) {
            return null;
        }
        return super.getGameTextOptionalAfterTriggers(playerId, game, effectResult, self, gameTextSourceCardId);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL)
                && GameConditions.isPresentAt(game, self, Filters.battleground_site)
                && GameConditions.hasLostPile(game, playerId)
                && (GameConditions.isOutOfPlay(game, Filters.Paige) || GameConditions.canSpot(game, self, Filters.and(Filters.other(self), Filters.Resistance_character)))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Retrieve 1 Force");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new RetrieveForceEffect(action, playerId, 1));
            return Collections.singletonList(action);
        }
        return null;
    }
}
