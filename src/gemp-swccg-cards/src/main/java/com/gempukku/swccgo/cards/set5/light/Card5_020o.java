package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Force;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Civil Disorder
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed opponent "must choose to deploy a card with ability or lose 2 Force" during their deploy phase, so
 * opponent may lose the 2 Force at any time during the phase; it is lost at the end of the phase if they have done
 * neither. On the current card (Card5_020) it is lost only at the end of the phase.
 */
public class Card5_020o extends Card5_020 {
    public Card5_020o() {
        super();
        setGameText("Deploy on opponent's side of table. During opponent's deploy phase, opponent must choose to deploy a card with ability or lose 2 Force. Effect lost if opponent has more cards with ability on table than you. (Immune to Alter.)");
        setTextState(new TextState("5_20", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<TopLevelGameTextAction> getOpponentsCardGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        // While in play data is set when opponent has deployed a card with ability or lost the Force during this phase
        if (GameConditions.isDuringYourPhase(game, playerId, Phase.DEPLOY)
                && !GameConditions.cardHasWhileInPlayDataSet(self)) {

            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId);
            action.setText("Lose 2 Force");
            action.setActionMsg("Lose 2 Force instead of deploying a card with ability");
            // Perform result(s)
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            self.setWhileInPlayData(new WhileInPlayData());
                        }
                    });
            action.appendEffect(
                    new LoseForceEffect(action, playerId, 2));
            return Collections.singletonList(action);
        }
        return null;
    }
}
