package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * The weapon function is printed "deploy a matching character weapon from Reserve Deck; reshuffle": from Reserve Deck
 * only, for its normal cost, and with no need for a unique weapon or a participating character. The remastered card
 * restores the Armed And Dangerous wording (hand or Reserve Deck, for free, unique weapon, participating character).
 * Source: the scan RG-C1-Armed-And-Dangerous-Ambush.jpg on wiki.swccg.com.
 */
public class Card15_062o extends Card15_062 {
    public Card15_062o() {
        setGameText("During your turn, target a site where your total power is more than double opponent's total power. Unless opponent has a Dark Jedi or character weapon there, place each opponent character, vehicle and starship there (and cards on them) in owner's Used Pile. OR If a battle or duel was just initiated at a site, deploy a matching character weapon from Reserve Deck; reshuffle.");
        setTextState(new TextState("15_62", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.ARMED_AND_DANGEROUS__DOWNLOAD_WEAPON_FROM_RESERVE_DECK;
        Filter yourCharacter = Filters.and(Filters.your(self), Filters.character);

        // Check condition(s)
        if ((TriggerConditions.battleInitiatedAt(game, effectResult, Filters.site) || TriggerConditions.duelInitiatedAt(game, effectResult, Filters.site))
                && GameConditions.canSpot(game, self, yourCharacter)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, true, false)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId);
            action.setText("Deploy matching character weapon from Reserve Deck");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose character for matching weapon", yourCharacter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard character) {
                            // Allow response(s)
                            action.allowResponses(
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Perform result(s)
                                            PhysicalCard finalCharacter = action.getPrimaryTargetCard(targetGroupId);
                                            action.appendEffect(
                                                    new DeployCardToTargetFromReserveDeckEffect(action,
                                                            Filters.and(Filters.character_weapon, Filters.matchingWeaponForCharacter(finalCharacter)),
                                                            Filters.sameCardId(finalCharacter), true));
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
