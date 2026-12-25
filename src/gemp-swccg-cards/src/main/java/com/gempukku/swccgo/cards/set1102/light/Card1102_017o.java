package com.gempukku.swccgo.cards.set1102.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckSimultaneouslyWithCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Panic (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The starship may be a capital starship.
 */
public class Card1102_017o extends Card1102_017 {
    public Card1102_017o() {
        super();
        setGameText("You may 'react' to a system or sector by [download] an unpiloted Rebel starship and pilot of ability < 3 (together). OR [upload] a device or non-lightsaber weapon. [Immune to Sense]");
        setTextState(new TextState("1102_17", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__PANIC_V__DEPLOY_STARFIGHTER_AND_PILOT;

        if ((TriggerConditions.mayReactToBattleAt(game, effectResult, playerId, Filters.system_or_sector)
                || TriggerConditions.forceDrainInitiatedBy(game, effectResult, opponent, Filters.system_or_sector))
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, true)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId);
            action.setText("Deploy Rebel starfighter and pilot as 'react'");
            action.setImmuneTo(Title.Sense);
            action.allowResponses("Deploy an unpiloted Rebel starfighter and a pilot of ability < 3 as a 'react' from Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new ChooseCardFromReserveDeckEffect(action, playerId, Filters.and(Filters.pilot, Filters.abilityLessThan(3))) {
                                        @Override
                                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                                            action.appendEffect(
                                                    new DeployCardFromReserveDeckSimultaneouslyWithCardEffect(action, selectedCard,
                                                            Filters.and(Filters.Rebel_starship, Filters.unpiloted), true, true));
                                        }
                                    }
                            );
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
