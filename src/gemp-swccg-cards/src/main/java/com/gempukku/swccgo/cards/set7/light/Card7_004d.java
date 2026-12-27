package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceAtLocationFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Special Edition
 * Title: Ben Kenobi
 * Text state: d (Decipher Glossary Supplement, 29 January 2002; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher's errata: "your character" (printed: "one character"), but still after any battle just ended, not only one here
 * (the current card says "just ended here").
 */
public class Card7_004d extends Card7_004 {
    public Card7_004d() {
        super();
        setGameText("Deploys only on Tatooine. When in a duel, adds 2 to your total. Once per turn, if a battle just ended, may 'revive' (place here from Lost Pile) your character forfeited from same site this turn. Immune to attrition < 5.");
        setTextState(new TextState("7_4", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.BEN_KENOBI__REVIVE_CHARACTER;

        // Check condition(s): any battle just ended (not only one here)
        if (TriggerConditions.battleEnded(game, effectResult)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)
                && GameConditions.canReviveCharacters(game)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("'Revive' a forfeited character");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            // Achievements (report only): remember the Lost Pile before the revive, to name the character it brings back.
            final List<PhysicalCard> lostPileBefore = new LinkedList<>();
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            lostPileBefore.clear();
                            lostPileBefore.addAll(game.getGameState().getLostPile(playerId));
                        }
                    });
            action.appendEffect(
                    new PlaceAtLocationFromLostPileEffect(action, playerId, Filters.and(Filters.your(self), Filters.character,
                            Filters.forfeitedFromLocationThisTurn(Filters.sameSite(self))), Filters.sameSite(self), false, false));
            action.appendEffect(reportRevive(action, playerId, lostPileBefore));
            return Collections.singletonList(action);
        }
        return null;
    }
}
