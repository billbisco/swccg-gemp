package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.MoveCardAsRegularMoveEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Premiere
 * Title: Dantooine
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Dantooine]] and its image (Premiere-D-dantooinedark-decipher-archive.gif); superseded
 * by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older). As printed,
 * your starships may move here at any time during the opponent's turn (if within range), not only when a battle or
 * Force drain is initiated here. Otherwise this state plays as the bare card (Card1_282).
 */
public class Card1_282o extends Card1_282 {
    public Card1_282o() {
        super();
        setLocationDarkSideGameText("Your starships may move here as a 'react' (if within range) at any time during the opponent's turn.");
        setTextState(new TextState("1_282", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2007, 7, 6)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(final String playerOnDarkSideOfLocation, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        final Filter toHere = Filters.sameCardId(self);
        Filter starshipFilter = Filters.and(Filters.your(playerOnDarkSideOfLocation), Filters.starship, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getMoveUsingHyperspeedAction(playerOnDarkSideOfLocation, gameState.getGame(), physicalCard, false, false, false, true, false, toHere) != null;
            }
        });

        // Check condition(s)
        if (GameConditions.isOpponentsTurn(game, playerOnDarkSideOfLocation)
                && !GameConditions.isDuringBattle(game)
                && GameConditions.canSpot(game, self, starshipFilter)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerOnDarkSideOfLocation, gameTextSourceCardId);
            action.setText("Move a starship here");
            action.setAskHint(AskHint.MOMENT);
            // Choose target(s)
            action.appendTargeting(
                    new ChooseCardOnTableEffect(action, playerOnDarkSideOfLocation, "Choose starship to move here", starshipFilter) {
                        @Override
                        protected void cardSelected(PhysicalCard starship) {
                            action.setActionMsg("Move " + GameUtils.getCardLink(starship) + " to " + GameUtils.getCardLink(self));
                            // Perform result(s)
                            action.appendEffect(
                                    new MoveCardAsRegularMoveEffect(action, playerOnDarkSideOfLocation, starship, false, false, toHere));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
