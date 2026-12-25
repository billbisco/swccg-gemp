package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.UtinniEffectStatus;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.AttachCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardAndAttachFromTableEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardToLocationEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Send A Detachment Down (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Retrieves Force equal to the destiny number of the stolen card.
 */
public class Card1102_044o extends Card1102_044 {
    public Card1102_044o() {
        super();
        setGameText("Deploy on opponent's droid, weapon or device. Target your trooper at a different location. When trooper reaches target, this card goes on trooper; trooper is power + 2, target is \"stolen\", and you retrieve Force = destiny number of target.");
        setTextState(new TextState("1102_44", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        final GameState gameState = game.getGameState();
        final PhysicalCard target = self.getTargetedCard(gameState, TargetId.UTINNI_EFFECT_TARGET_1);
        final PhysicalCard host = self.getAttachedTo();

        if (!GameConditions.isUtinniEffectReached(game, self)
                && TriggerConditions.isTableChanged(game, effectResult)
                && target != null
                && GameConditions.isAtLocation(game, self, Filters.sameLocation(target))) {

            final String playerId = self.getOwner();
            final int retrieve = host != null && host.getBlueprint().getDestiny() != null ? host.getBlueprint().getDestiny().intValue() : 0;
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setPerformingPlayer(playerId);
            action.setText("Relocate to " + GameUtils.getCardLink(target));
            action.setActionMsg("Place " + GameUtils.getCardLink(self) + " on " + GameUtils.getCardLink(target) + " and steal " + GameUtils.getCardLink(host));
            action.appendUsage(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            self.setUtinniEffectStatus(UtinniEffectStatus.REACHED);
                        }
                    }
            );
            action.appendEffect(
                    new AttachCardFromTableEffect(action, self, target));
            if (host != null && !host.equals(target)) {
                // A stolen droid goes to your side of the location; a device or weapon goes on the trooper
                action.appendEffect(Filters.droid.accepts(game, host)
                        ? new StealCardToLocationEffect(action, host)
                        : new StealCardAndAttachFromTableEffect(action, host, target));
            }
            action.appendEffect(
                    new PlayoutDecisionEffect(action, playerId,
                            new YesNoDecision("Retrieve " + retrieve + " Force?") {
                                @Override
                                protected void yes() {
                                    action.appendEffect(
                                            new RetrieveForceEffect(action, playerId, retrieve));
                                }
                            }));
            return Collections.singletonList(action);
        }
        return null;
    }
}
