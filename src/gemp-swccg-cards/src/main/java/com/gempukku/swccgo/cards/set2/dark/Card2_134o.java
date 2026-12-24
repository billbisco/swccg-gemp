package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.MoveAsReactEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Informant
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Informant]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it is not limited to battles: your characters adjacent to your Undercover spy may also 'react' to that spy's
 * site when the opponent just initiated a Force drain there.
 */
public class Card2_134o extends Card2_134 {
    public Card2_134o() {
        super();
        setGameText("Any of your characters at sites adjacent to one of your Undercover spies may move as a 'react' to that spy's site for free. OR Cancel Sabotage.");
        setTextState(new TextState("2_134", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        // Check condition(s)
        if (TriggerConditions.forceDrainInitiatedBy(game, effectResult, game.getOpponent(playerId), Filters.and(Filters.site, Filters.canBeTargetedBy(self)))) {
            final PhysicalCard site = game.getGameState().getForceDrainLocation();
            if (site != null && !Filters.filterAllOnTable(game, Filters.and(Filters.your(self), Filters.undercover_spy, Filters.at(site))).isEmpty()) {
                Filter characterFilter = getMoverFilter(self, site);
                if (GameConditions.canTarget(game, self, characterFilter)) {

                    final PlayInterruptAction action = new PlayInterruptAction(game, self);
                    action.setText("Move characters as 'react'");
                    // Choose target(s)
                    action.appendTargeting(
                            new TargetCardOnTableEffect(action, playerId, "Choose character to move as a 'react'", characterFilter) {
                                @Override
                                protected void cardTargeted(final int targetGroupId, final PhysicalCard targetedCharacter) {
                                    action.addAnimationGroup(targetedCharacter);
                                    // Allow response(s)
                                    action.allowResponses("Move " + GameUtils.getCardLink(targetedCharacter) + " as a 'react'",
                                            new RespondablePlayCardEffect(action) {
                                                @Override
                                                protected void performActionResults(Action targetingAction) {
                                                    // Perform result(s)
                                                    action.appendEffect(
                                                            new MoveAsReactEffect(action, action.getPrimaryTargetCard(targetGroupId), true));
                                                    moveMoreCharacters(action, playerId, self, site);
                                                }
                                            }
                                    );
                                }
                            }
                    );
                    return Collections.singletonList(action);
                }
            }
        }
        return super.getGameTextOptionalAfterActions(playerId, game, effectResult, self);
    }

    private Filter getMoverFilter(PhysicalCard self, PhysicalCard site) {
        return Filters.and(Filters.your(self), Filters.character, Filters.at(Filters.adjacentSite(site)),
                Filters.canMoveAsReactAsActionFromOtherCard(self, true, 0, false));
    }

    private void moveMoreCharacters(final PlayInterruptAction action, final String playerId, final PhysicalCard self, final PhysicalCard site) {
        action.appendEffect(
                new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        Filter remaining = getMoverFilter(self, site);
                        if (game.getGameState().getForceDrainLocation() != null && GameConditions.canTarget(game, self, remaining)) {
                            action.appendEffect(
                                    new ChooseCardOnTableEffect(action, playerId, "Choose another character to move as a 'react'", remaining, 0) {
                                        @Override
                                        protected void cardSelected(PhysicalCard selectedCard) {
                                            action.appendEffect(
                                                    new MoveAsReactEffect(action, selectedCard, true));
                                            moveMoreCharacters(action, playerId, self, site);
                                        }
                                    });
                        }
                    }
                });
    }
}
