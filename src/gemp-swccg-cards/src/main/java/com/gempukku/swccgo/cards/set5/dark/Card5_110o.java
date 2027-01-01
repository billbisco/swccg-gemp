package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SetWhileInPlayDataEffect;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Ability, Ability, Ability
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, opponent chooses during the deploy phase: deploy a card with ability or lose 2 Force. So opponent may take
 * the 2 Force loss at any point of the deploy phase (and is then done with the choice for that turn); if opponent has
 * done neither when the phase ends, the 2 Force are lost then, as on the current card.
 */
public class Card5_110o extends Card5_110 {
    public Card5_110o() {
        super();
        setGameText("Deploy on opponent's side of table. During opponent's deploy phase, opponent must choose to deploy a card with ability or lose 2 Force. Effect lost if opponent has more cards with ability on table than you. (Immune to Alter.)");
        setTextState(new TextState("5_110", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<TopLevelGameTextAction> getOpponentsCardGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (GameConditions.isDuringYourPhase(game, playerId, Phase.DEPLOY)
                && !GameConditions.cardHasWhileInPlayDataSet(self)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId);
            action.setText("Lose 2 Force now");
            action.setActionMsg("Choose to lose 2 Force instead of having to deploy a card with ability");
            // The choice is made for this deploy phase
            action.appendEffect(
                    new SetWhileInPlayDataEffect(action, self, new WhileInPlayData()));
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, playerId, 2));
            return Collections.singletonList(action);
        }
        return null;
    }
}
