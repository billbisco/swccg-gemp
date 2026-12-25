package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 13
 * Type: Character
 * Subtype: Jedi Master
 * Title: Yoda, Master Of The Force (V)
 * Text state: o, as first published (9 November 2020; same words on the image of 17 December 2020) (docs/legacy-versions.md "Text states")
 * <p>
 * May relocate to any battleground site, not only an [Episode I] one.
 */
public class Card213_044o extends Card213_044 {
    public Card213_044o() {
        super();
        setGameText("Power +3 while defending a battle (or while exactly two Jedi on table). Once per game, during your move phase, may relocate to a battleground site as a regular move. Immune to attrition.");
        setTextState(new TextState("213_44", "Printed",
                "PC card image, 9 November 2020 (Virtual Set 13)",
                LocalDate.of(2020, 11, 9), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.YODA_MASTER_OF_THE_FORCE_V__RELOCATE;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.isDuringYourPhase(game, self, Phase.MOVE)
                && !GameConditions.mayNotMove(game, self)
                && GameConditions.canSpot(game, self, Filters.and(Filters.battleground_site, Filters.otherLocation(self)))
                && Filters.hasNotPerformedRegularMove.accepts(game, self)
        ) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Relocate to a battleground site");
            action.setActionMsg("Relocate to a battleground site");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendTargeting(
                    new ChooseCardOnTableEffect(action, playerId, "Choose site to relocate to", Filters.and(Filters.battleground_site, Filters.otherLocation(self))) {
                        @Override
                        protected void cardSelected(final PhysicalCard siteSelected) {
                            action.addAnimationGroup(self);
                            action.addAnimationGroup(siteSelected);
                            // Allow response(s)
                            action.allowResponses("Relocate " + GameUtils.getCardLink(self) + " to " + GameUtils.getCardLink(siteSelected),
                                    new UnrespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new RelocateBetweenLocationsEffect(action, self, siteSelected, true));
                                        }
                                    });
                        }
                    });

            return Collections.singletonList(action);
        }
        return null;
    }
}
