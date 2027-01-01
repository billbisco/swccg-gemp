package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.cards.AbstractUsedOrLostInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelWeaponTargetingEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandOrOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.MoveCardsAwayEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;

import java.util.Collections;
import java.util.List;

/**
 * Set: Block 7
 * Type: Interrupt
 * Subtype: Lost
 * Title: Run Luke, Run! (V)
 */
public class Card601_057 extends AbstractUsedOrLostInterrupt {
    public Card601_057() {
        super(Side.LIGHT, 6, Title.Run_Luke_Run, Uniqueness.UNIQUE, ExpansionSet.LEGACY, Rarity.V);
        setLore("After seeing Vader strike down Obi-Wan, Luke attacked recklessly until he heard the old Jedi Master's voice warn, 'Run Luke, Run!'");
        setGameText("USED: During battle, if Obi-Wan out of play, cancel an attempt to target a Rebel with a weapon. \n" +
                "LOST: During battle at a site, place non-[Episode I] Obi-Wan out of play (even from hand); Your other characters there may move away for free.");
        setVirtualSuffix(true);
        setAsLegacy(true);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        final Filter obiWan = Filters.and(Filters.your(self), Filters.ObiWan, Filters.not(Icon.EPISODE_I));

        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, Filters.site)
                && (GameConditions.isDuringBattleWithParticipant(game, obiWan)
                || GameConditions.hasInHand(game, playerId, obiWan))) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
            action.setText("Place Obi-Wan out of play");
            // Allow response(s)
            action.allowResponses("Place Obi-Wan out of play to let other characters move away for free",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new ChooseCardFromHandOrOnTableEffect(action, playerId, Filters.and(obiWan, Filters.or(Filters.inHand(playerId), Filters.participatingInBattle))) {
                                        @Override
                                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                                            if (Filters.inHand(playerId).accepts(game, selectedCard)) {
                                                action.appendEffect(
                                                        new PlaceCardOutOfPlayFromOffTableEffect(action, selectedCard));
                                            }
                                            else {
                                                action.appendEffect(
                                                        new PlaceCardOutOfPlayFromTableEffect(action, selectedCard));
                                            }
                                            action.appendEffect(
                                                    new MoveCardsAwayEffect(action, playerId,
                                                            Filters.and(Filters.your(self), Filters.character, Filters.participatingInBattle),
                                                            Filters.any, false, true, false));
                                        }

                                        @Override
                                        public String getChoiceText(int numCardsToChoose) {
                                            return "Choose Obi-Wan to place out of play";
                                        }
                                    });
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(String playerId, SwccgGame game, Effect effect, PhysicalCard self) {
        // Check condition(s)
        if (TriggerConditions.isTargetedByWeapon(game, effect, Filters.Rebel, Filters.weapon)
            && GameConditions.isOutOfPlay(game, Filters.ObiWan)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
            action.setText("Cancel weapon targeting");
            action.allowResponses(new RespondablePlayCardEffect(action) {
                @Override
                protected void performActionResults(Action targetingAction) {
                    action.appendEffect(
                            new CancelWeaponTargetingEffect(action));
                }
            });
            return Collections.singletonList(action);
        }
        return null;
    }
}
