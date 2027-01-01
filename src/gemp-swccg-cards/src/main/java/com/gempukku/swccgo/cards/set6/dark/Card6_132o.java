package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Jabba's Palace
 * Title: Weequay Marksman
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, Weequay Marksman may 'assassinate' any character 'hit' by him, not only one just 'hit': the 2 Force may be used
 * later, while the character is still 'hit'.
 */
public class Card6_132o extends Card6_132 {
    public Card6_132o() {
        super();
        setLore("Patient and quiet. Jabba uses many of his Weequay henchmen as assassins. Use womp rats for target practice during religious ceremonies.");
        setGameText("Deploys only on Tatooine. May fire one weapon during your control phase (at double use of the Force). May use 2 Force to 'assassinate' any character 'hit' by Weequay Marksman (victim is immediately lost).");
        setTextState(new TextState("6_132", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        List<TopLevelGameTextAction> fireActions = super.getGameTextTopLevelActions(playerId, game, self, gameTextSourceCardId);
        if (fireActions != null) {
            actions.addAll(fireActions);
        }

        // Check condition(s): as printed, any character still 'hit' by Weequay Marksman
        final TargetingReason targetingReason = TargetingReason.TO_BE_LOST;
        Filter victimFilter = Filters.and(Filters.character, Filters.hit, Filters.hitBy(Filters.sameCardId(self)));
        if (GameConditions.canUseForce(game, playerId, 2)
                && GameConditions.canTarget(game, self, targetingReason, victimFilter)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setText("'Assassinate' a character 'hit' by Weequay Marksman");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose character", targetingReason, victimFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard cardTargeted) {
                            action.addAnimationGroup(cardTargeted);
                            // Pay cost(s)
                            action.appendCost(
                                    new UseForceEffect(action, playerId, 2));
                            // Allow response(s)
                            action.allowResponses("'Assassinate' " + GameUtils.getCardLink(cardTargeted),
                                    new RespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Get the targeted card(s) from the action using the targetGroupId.
                                            // This needs to be done in case the target(s) were changed during the responses.
                                            PhysicalCard victim = targetingAction.getPrimaryTargetCard(targetGroupId);

                                            // Perform result(s)
                                            action.appendEffect(
                                                    new LoseCardFromTableEffect(action, victim));
                                        }
                                    }
                            );
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }
}
