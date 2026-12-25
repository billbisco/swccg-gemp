package com.gempukku.swccgo.cards.set1240.light;

import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CreatureAttacksEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.filters.LegacyCreatureFilters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.game.state.AttackState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.FerocityModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 4
 * Type: Interrupt
 * Subtype: Used
 * Title: Skull (V)
 */
public class Card1240_097 extends AbstractUsedInterrupt {
    public Card1240_097() {
        this(ExpansionSet.VIRTUAL_BLOCK_4);
    }

    /** The same card in another set (the Original Virtual printing 1115_28). */
    protected Card1240_097(ExpansionSet expansionSet) {
        super(Side.LIGHT, 4, "Skull", Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Bidlo Kwerve was involved in both the procurement and (posthumously) the loss of the rancor.");
        setGameText("During opponent's control phase, your pack attacks. Weapons may only target the lead creature. Pack may then move to an adjacent site. OR If a card was just 'eaten,' card's owner loses 2 Force. OR Use 3 Force to retrieve a creature.");
        addIcons(Icon.JABBAS_PALACE);
    }

    /**
     * Your pack at the same site as this packhunter (selective creature with landspeed > 1, not a parasite). A single
     * packhunter is a pack too (Advanced Rulebook, "Creatures - Packhunters").
     */
    private static Filter packWith(String playerId, PhysicalCard packhunter) {
        return Filters.and(Filters.your(playerId), LegacyCreatureFilters.packhunter, Filters.atSameSite(packhunter));
    }

    /** The creature with the highest ferocity is the lead creature; if several have it, you pick one. */
    private static boolean mayLead(SwccgGame game, PhysicalCard self, String playerId, PhysicalCard packhunter) {
        float ferocity = game.getModifiersQuerying().getFerocity(game.getGameState(), packhunter, null);
        for (PhysicalCard other : Filters.filterActive(game, self, packWith(playerId, packhunter))) {
            if (game.getModifiersQuerying().getFerocity(game.getGameState(), other, null) > ferocity) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();

        if (GameConditions.isDuringOpponentsPhase(game, playerId, Phase.CONTROL)
                && !GameConditions.isDuringAttack(game)
                && !GameConditions.isDuringBattle(game)) {
            Collection<PhysicalCard> leads = new LinkedList<PhysicalCard>();
            for (PhysicalCard creature : Filters.filterActive(game, self, Filters.and(Filters.your(playerId), LegacyCreatureFilters.packhunter, Filters.at(Filters.site)))) {
                if (mayLead(game, self, playerId, creature)
                        && Filters.canSpot(game, creature, SpotOverride.INCLUDE_ALL, Filters.nonCreatureCanBeAttackedByCreature(creature, false))) {
                    leads.add(creature);
                }
            }
            if (!leads.isEmpty()) {
                final PlayInterruptAction action = new PlayInterruptAction(game, self);
                action.setText("Your pack attacks");
                action.appendTargeting(new TargetCardOnTableEffect(action, playerId, "Choose lead creature", Filters.in(leads)) {
                    @Override
                    protected void cardTargeted(final int leadGroupId, final PhysicalCard lead) {
                        action.allowResponses("Have " + GameUtils.getCardLink(lead) + " attack",
                                new RespondablePlayCardEffect(action) {
                                    @Override
                                    protected void performActionResults(Action targetingAction) {
                                        final PhysicalCard finalLead = action.getPrimaryTargetCard(leadGroupId);
                                        final Collection<PhysicalCard> packMembers = Filters.filterActive(game, self, packWith(playerId, finalLead));
                                        final Filter pack = Filters.in(packMembers);
                                        // Weapons may only target the lead creature.
                                        final int leadCardId = finalLead.getCardId();
                                        Condition duringThisPacksAttack = new Condition() {
                                            @Override
                                            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                                                AttackState attackState = gameState.getAttackState();
                                                if (attackState == null) {
                                                    return false;
                                                }
                                                for (PhysicalCard attacker : attackState.getCardsAttacking()) {
                                                    if (attacker.getCardId() == leadCardId) {
                                                        return true;
                                                    }
                                                }
                                                return false;
                                            }
                                        };
                                        action.appendEffect(
                                                new AddUntilEndOfTurnModifierEffect(action,
                                                        new MayNotBeTargetedByWeaponsModifier(self, Filters.and(pack, Filters.not(finalLead)), duringThisPacksAttack),
                                                        "Weapons may only target " + GameUtils.getCardLink(finalLead)));
                                        // The lead creature is ferocity +X and each other creature is defense value +X, where X = creatures in the pack
                                        action.appendEffect(
                                                new AddUntilEndOfTurnModifierEffect(action,
                                                        new FerocityModifier(self, finalLead, duringThisPacksAttack, packMembers.size()),
                                                        "Makes " + GameUtils.getCardLink(finalLead) + " ferocity +" + packMembers.size()));
                                        action.appendEffect(
                                                new AddUntilEndOfTurnModifierEffect(action,
                                                        new DefenseValueModifier(self, Filters.and(pack, Filters.not(finalLead)), duringThisPacksAttack, packMembers.size()),
                                                        null));
                                        action.appendEffect(new CreatureAttacksEffect(action, finalLead));
                                        // Pack may then move to an adjacent site.
                                        action.appendEffect(
                                                new PassthruEffect(action) {
                                                    @Override
                                                    protected void doPlayEffect(final SwccgGame game) {
                                                        final Collection<PhysicalCard> packCards = Filters.filterActive(game, self, pack);
                                                        if (packCards.isEmpty()) {
                                                            return;
                                                        }
                                                        Filter destinations = Filters.and(Filters.site, Filters.adjacentSite(packCards.iterator().next()));
                                                        for (PhysicalCard creature : packCards) {
                                                            destinations = Filters.and(destinations, creature.getBlueprint().getHabitatFilter(game, creature));
                                                        }
                                                        if (!Filters.canSpotFromTopLocationsOnTable(game, destinations)) {
                                                            return;
                                                        }
                                                        action.appendEffect(
                                                                new ChooseCardOnTableEffect(action, playerId, "Choose adjacent site to move pack to (or pass)", destinations, 0) {
                                                                    @Override
                                                                    protected void cardSelected(PhysicalCard site) {
                                                                        Collection<PhysicalCard> stillThere = Filters.filterActive(game, self, pack);
                                                                        if (!stillThere.isEmpty()) {
                                                                            action.appendEffect(
                                                                                    new RelocateBetweenLocationsEffect(action, stillThere, site, true));
                                                                        }
                                                                    }
                                                                });
                                                    }
                                                });
                                    }
                                });
                    }
                });
                actions.add(action);
            }
        }

        if (GameConditions.hasLostPile(game, playerId)
                && GameConditions.canUseForce(game, playerId, 3)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Use 3 Force to retrieve a creature");
            action.appendCost(new UseForceEffect(action, playerId, 3));
            action.allowResponses("Retrieve a creature",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(new RetrieveCardEffect(action, playerId, Filters.creature));
                        }
                    });
            actions.add(action);
        }
        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        if (TriggerConditions.justEatenBy(game, effectResult, Filters.any, Filters.any)) {
            final PhysicalCard eaten = ((EatenResult) effectResult).getCardEaten();
            final String owner = eaten.getOwner();
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Owner of eaten card loses 2 Force");
            action.allowResponses(GameUtils.getFullName(eaten) + "'s owner loses 2 Force",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(new LoseForceEffect(action, owner, 2));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
