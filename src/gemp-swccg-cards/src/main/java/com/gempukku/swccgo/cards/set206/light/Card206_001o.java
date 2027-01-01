package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.DeploymentRestrictionsOption;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.StackActionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Force;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 6: Bodhi Rook
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card206_001o extends Card206_001 {
    public Card206_001o() {
        super();
        setGameText("[Pilot] 2, 3: Rogue One or a stolen starship. May be deployed simultaneously with a piloted starship from hand to a system even without presence or Force icons. If about to be lost, your Rebel or Rebel starship at a related location may make a regular move.");
        setTextState(new TextState("206_1", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2024, 12, 30)));
    }

    /** Your starships in hand that can deploy with Bodhi aboard to a system without presence or Force icons. */
    private Filter validStarship(PhysicalCard self) {
        return Filters.and(Filters.starship, Filters.deployableSimultaneouslyWith(self, self, false, 0, false, 0, null, DeploymentRestrictionsOption.evenWithoutPresenceOrForceIcons()));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelInHandActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isDuringYourPhase(game, playerId, Phase.DEPLOY)
                && Filters.canSpot(game.getGameState().getHand(playerId), game, validStarship(self))) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy with a starship to a system");
            action.setActionMsg("Deploy simultaneously with a starship to a system");
            action.appendTargeting(
                    new ChooseCardFromHandEffect(action, playerId, validStarship(self)) {
                        @Override
                        public String getChoiceText(int numCardsToChoose) {
                            return "Choose starship to deploy with Bodhi Rook";
                        }
                        @Override
                        protected void cardSelected(SwccgGame game, final PhysicalCard starship) {
                            action.appendEffect(
                                    new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            PlayCardAction deployAction = starship.getBlueprint().getPlayCardAction(playerId, game, starship, self, false, 0, null,
                                                    DeploymentRestrictionsOption.evenWithoutPresenceOrForceIcons(), null, null, self, false, 0, Filters.locationAndCardsAtLocation(Filters.system), null);
                                            if (deployAction != null) {
                                                action.appendEffect(
                                                        new StackActionEffect(action, deployAction));
                                            }
                                        }
                                    });
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
