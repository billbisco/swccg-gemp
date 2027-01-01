package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.ModifyDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlaceAtLocationFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 21
 * Type: Effect
 * Title: I Can't Believe He's Gone (V)
 * Text state: o (as released with Virtual Set 21; docs/legacy-versions.md "Text states")
 * <p>
 * The battle part needs no Rebel in the battle, and instead of taking Old Ben into hand it revives a Rebel itself.
 */
public class Card221_005o extends Card221_005 {
    public Card221_005o() {
        super();
        setGameText("If Obi-Wan 'communing,' deploy on table. Once per battle, may activate 1 Force or add 1 to a just drawn battle destiny. Once per game, if a battle at a Tatooine site just ended, may 'revive' (return to that site from Lost Pile) a Rebel forfeited from that site this turn. [Immune to Alter.]");
        setTextState(new TextState("221_5", "Printed",
                "PC card image, 31 May 2023 (Virtual Set 21 release, 18 June 2023)",
                LocalDate.of(2023, 5, 31), LocalDate.of(2023, 12, 21)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canActivateForce(game, playerId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Activate 1 Force");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ActivateForceEffect(action, playerId, 1));
            return Collections.singletonList(action);
        }
        return null;
    }

    /** The destiny draws that 1 may be added to: battle destiny. */
    protected boolean isDestinyThatMayBeAddedTo(SwccgGame game, EffectResult effectResult) {
        return TriggerConditions.isBattleDestinyJustDrawn(game, effectResult);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new ArrayList<>();

        // Shared with "activate 1 Force": one of the two per battle
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (isDestinyThatMayBeAddedTo(game, effectResult)
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Add 1 to destiny");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ModifyDestinyEffect(action, 1));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.I_CANT_BELIEVE_HES_GONE__REVIVE_REBEL;

        // Check condition(s)
        if (TriggerConditions.battleEndedAt(game, effectResult, Filters.Tatooine_site)
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canReviveCharacters(game)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)) {
            final PhysicalCard site = ((BattleEndedResult) effectResult).getLocation();
            final Filter forfeitedRebel = Filters.and(Filters.your(self), Filters.Rebel, Filters.forfeitedFromLocationThisTurn(Filters.sameCardId(site)));

            if (Filters.canSpot(game.getGameState().getLostPile(playerId), game, forfeitedRebel)) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("'Revive' a forfeited Rebel");
                action.setActionMsg("'Revive' a Rebel forfeited from " + GameUtils.getCardLink(site) + " this turn");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerGameEffect(action));
                // Perform result(s)
                action.appendEffect(
                        new PlaceAtLocationFromLostPileEffect(action, playerId, forfeitedRebel, site, false, false));
                actions.add(action);
            }
        }
        return actions;
    }
}
