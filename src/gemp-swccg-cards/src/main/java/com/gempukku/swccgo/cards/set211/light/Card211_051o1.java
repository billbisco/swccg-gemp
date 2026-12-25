package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.ResetDefenseValueModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 11
 * Type: Interrupt
 * Subtype: Used or Lost
 * Title: Force Projection
 * Text state: o1, Playtest (Players Committee image of 1 August 2019, the day before release) (docs/legacy-versions.md "Text states")
 * <p>
 * The USED part targets a site, not the characters: your characters there are defense value = 5 for the turn, whoever they are.
 */
public class Card211_051o1 extends Card211_051 {
    public Card211_051o1() {
        super();
        setGameText("USED: If [Episode VII] Luke at a site, target another site. Your characters there are defense value = 5 this turn. LOST: Once per game, if opponent just drew battle destiny (and Luke is out of play), draw destiny and subtract that amount from opponent's total battle destiny.");
        setTextState(new TextState("211_51", "Playtest",
                "PC pre-release card image, 1 August 2019",
                LocalDate.of(2019, 8, 1), LocalDate.of(2019, 8, 2)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        // USED: If [Episode VII] Luke at a site, target another site. Your characters there are defense value = 5 this turn.
        Filter ep7LukeAtSite = Filters.and(Filters.Luke, Icon.EPISODE_VII, Filters.at(Filters.site));
        Filter otherSites = Filters.and(Filters.site, Filters.not(Filters.sameSiteAs(self, ep7LukeAtSite)));

        // Check condition(s)
        if (GameConditions.canSpot(game, self, ep7LukeAtSite)
                && GameConditions.canTarget(game, self, otherSites)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, GameTextActionId.OTHER_CARD_ACTION_1, CardSubtype.USED);
            action.setText("Make characters defense value = 5");
            action.setActionMsg("Make your characters at another site defense value = 5");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose other site", otherSites) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedSite) {
                            action.addAnimationGroup(targetedSite);
                            // Allow response(s)
                            action.allowResponses("Make your characters at " + GameUtils.getCardLink(targetedSite) + " defense value = 5",
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            PhysicalCard finalSite = action.getPrimaryTargetCard(targetGroupId);
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new AddUntilEndOfTurnModifierEffect(action,
                                                            new ResetDefenseValueModifier(self, Filters.and(Filters.your(self), Filters.character, Filters.atSameSite(finalSite)), 5),
                                                            "Makes your characters at " + GameUtils.getCardLink(finalSite) + " defense value = 5"));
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
