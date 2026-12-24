package com.gempukku.swccgo.cards.set2210.dark;

import java.time.LocalDate;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceCardOutOfPlayFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 1
 * Type: Effect
 * Title: A Disturbance In The Force
 * Original version of 1210_30 (Virtual Block 1 release sheet, Dec 2009): spelled "Whenever" (GEMP's text had "Whever"); same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2210_030 extends AbstractNormalEffect {
    public Card2210_030() {
        super(Side.DARK, 3, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, "A Disturbance In The Force", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_1, Rarity.V);
        setVirtualSuffix(true);
        setLore("The destruction of Alderaan caused a great disturbance in the Force, '. . . as if millions of voices suddenly cried out in terror and were suddenly silenced.'");
        setGameText("Deploy on table. Whenever you verify opponent's Reserve Deck, may place a card there with 'podracer' in game text out of play or retrieve 1 Force.");
        setLegacyVersion(new LegacyVersion("1210_30", "",
                "Virtual Block 1 release sheet (2009-12-07), card #30; superseded by the PC card list text (by 2012-07-21)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        final String opponent = game.getOpponent(playerId);

        if (TriggerConditions.justVerifiedOpponentsReserveDeck(game, effectResult, playerId)) {
            // "place ... out of play or retrieve 1 Force": both share one action id, so only one of them per verification
            GameTextActionId gameTextActionId = GameTextActionId.LEGACY__A_DISTURBANCE_IN_THE_FORCE_V__PLACE_PODRACER_OUT_OF_PLAY;
            if (GameConditions.canSearchOpponentsReserveDeck(game, playerId, self, gameTextActionId)) {
                final OptionalGameTextTriggerAction placeAction = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
                placeAction.setText("Place podracer card out of play");
                placeAction.appendEffect(
                        new PlaceCardOutOfPlayFromReserveDeckEffect(placeAction, playerId, opponent,
                                Filters.or(Filters.gameTextContains("podracer"), Filters.gameTextContains("podracers")), false));
                actions.add(placeAction);
            }

            final OptionalGameTextTriggerAction retrieveAction = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            retrieveAction.setText("Retrieve 1 Force");
            retrieveAction.appendEffect(
                    new RetrieveForceEffect(retrieveAction, playerId, 1));
            actions.add(retrieveAction);
        }
        return actions.isEmpty() ? null : actions;
    }
}
