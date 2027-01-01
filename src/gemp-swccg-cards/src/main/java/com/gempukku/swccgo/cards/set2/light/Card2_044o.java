package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelBattleEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Alternatives To Fighting
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Alternatives To Fighting]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it cancels "any starship battle" (a battle at a system or sector), so it may also be played later in the battle
 * (weapons segment), not only when the battle was just initiated.
 */
public class Card2_044o extends Card2_044 {
    public Card2_044o() {
        super();
        setGameText("Use 3 Force to cancel any starship battle. OR Cancel Besieged. OR Release (move for free) all your characters from a captured starship to your side of any docking bay site.");
        setTextState(new TextState("2_44", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>(super.getGameTextTopLevelActions(playerId, game, self));

        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, Filters.system_or_sector)
                && !game.getGameState().getBattleState().isReachedPowerSegment()
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 3)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Cancel battle");
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 3));
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new CancelBattleEffect(action));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }
}
