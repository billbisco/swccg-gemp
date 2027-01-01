package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ChooseArbitraryCardsEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Set: A New Hope
 * Title: Dannik Jerriko
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Dannik Jerriko]]; the Decipher Glossary Version 2.0 (November 1998) still prints
 * these words.
 * As printed the victim need not be "just" lost: he may wait and eat the soup of any opposing non-droid character lost or
 * forfeited at same site earlier in that battle, whenever another one is lost there or when the battle ends.
 * The errata: Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card2_084o extends Card2_084 {
    public Card2_084o() {
        super();
        setGameText("Once per battle, may use 1 Force to 'eat the soup' of (place out of play) one opposing non-droid character lost or forfeited at same site. * Power = 1 + total ability of all victims whose soup was eaten.");
        setTextState(new TextState("2_84", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2007, 7, 6)));
    }

    /** Remembers the characters lost at same site during the battle. */
    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.battleInitiated(game, effectResult) || TriggerConditions.battleEnded(game, effectResult)) {
            self.setWhileInPlayData(null);
        }
        else if (GameConditions.isDuringBattle(game)
                && TriggerConditions.justLostFromLocation(game, effectResult, Filters.and(Filters.opponents(self), Filters.non_droid_character), Filters.sameSite(self))) {
            Set<String> victims = new HashSet<String>(getVictimIds(self));
            victims.add(String.valueOf(((LostFromTableResult) effectResult).getCard().getPermanentCardId()));
            self.setWhileInPlayData(new WhileInPlayData(victims));
        }
        return null;
    }

    private Set<String> getVictimIds(PhysicalCard self) {
        return self.getWhileInPlayData() != null && self.getWhileInPlayData().getTextValues() != null
                ? self.getWhileInPlayData().getTextValues() : Collections.<String>emptySet();
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        boolean justLost = TriggerConditions.justLostFromLocation(game, effectResult, Filters.and(Filters.opponents(self), Filters.non_droid_character), Filters.sameSite(self));

        // Check condition(s)
        if ((justLost || TriggerConditions.battleEnding(game, effectResult))
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId)
                && GameConditions.canUseForce(game, playerId, 1)) {
            Set<PhysicalCard> victims = new LinkedHashSet<PhysicalCard>();
            if (justLost) {
                victims.add(((LostFromTableResult) effectResult).getCard());
            }
            for (String victimId : getVictimIds(self)) {
                victims.add(game.findCardByPermanentId(Integer.valueOf(victimId)));
            }
            List<PhysicalCard> validVictims = new LinkedList<PhysicalCard>();
            for (PhysicalCard victim : victims) {
                if (victim != null && (victim.getZone() == Zone.LOST_PILE || victim.getZone() == Zone.TOP_OF_LOST_PILE)
                        && Filters.canBeTargetedBy(self, TargetingReason.TO_BE_PLACED_OUT_OF_PLAY).accepts(game, victim)) {
                    validVictims.add(victim);
                }
            }
            if (!validVictims.isEmpty()) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText(validVictims.size() == 1 ? "'Eat the soup' of " + GameUtils.getFullName(validVictims.get(0)) : "'Eat the soup' of a character lost here this battle");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerBattleEffect(action));
                if (validVictims.size() == 1) {
                    eatSoup(action, game, playerId, self, validVictims.get(0));
                }
                else {
                    action.appendCost(
                            new ChooseArbitraryCardsEffect(action, playerId, "Choose character whose soup to eat", validVictims, 1, 1) {
                                @Override
                                protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                                    if (!selectedCards.isEmpty()) {
                                        eatSoup(action, game, playerId, self, selectedCards.iterator().next());
                                    }
                                }
                            });
                }
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    private void eatSoup(final OptionalGameTextTriggerAction action, final SwccgGame game, final String playerId, final PhysicalCard self, final PhysicalCard victim) {
        action.setActionMsg("'Eat the soup' of " + GameUtils.getCardLink(victim));
        // Pay cost(s)
        action.appendCost(
                new UseForceEffect(action, playerId, 1));
        // Perform result(s)
        action.appendEffect(
                new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final float ability = game.getModifiersQuerying().getAbility(game.getGameState(), victim);
                        action.appendEffect(
                                new PlaceCardOutOfPlayFromOffTableEffect(action, victim, true) {
                                    @Override
                                    protected void cardPlacedOutOfPlay(PhysicalCard card) {
                                        victim.setSoupEaten(ability);
                                        AchievementListener listener = game.getAchievementListener();
                                        if (listener != null)
                                            listener.onCardFact(game, playerId, "head-hunter-victim", self);
                                    }
                                });
                    }
                });
    }
}
