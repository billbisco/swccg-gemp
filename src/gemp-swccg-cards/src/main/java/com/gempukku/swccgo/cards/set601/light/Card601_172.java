package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.cards.AbstractUsedOrLostInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Block 6
 * Type: Interrupt
 * Subtype: Used or Lost
 * Title: Ascension Guns (V)
 */
public class Card601_172 extends AbstractUsedOrLostInterrupt {
    public Card601_172() {
        super(Side.LIGHT, 5, Title.Ascension_Guns, Uniqueness.UNIQUE, ExpansionSet.LEGACY, Rarity.V);
        setVirtualSuffix(true);
        setLore("Modified S-5 security blasters can be used for a wide array of purposes.");
        setGameText("USED: If opponent occupies your site, peek at the top two cards of Reserve Deck and take one into hand. \n" +
                "LOST: During any move phase, lose 2 Force to relocate up to 3 of your characters from an interior Theed Palace site to any related Throne Room (or vice versa).");
        addIcons(Icon.THEED_PALACE, Icon.EPISODE_I, Icon.LEGACY_BLOCK_6);
        setAsLegacy(true);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
        String opponent = game.getOpponent(playerId);

        // Check condition(s)
        if (GameConditions.isDuringEitherPlayersPhase(game, Phase.MOVE)) {
            final Collection<PhysicalCard> fromSites = new LinkedList<PhysicalCard>();
            for (PhysicalCard site : Filters.filterTopLocationsOnTable(game, Filters.interior_Theed_Palace_site)) {
                if (!Filters.filterTopLocationsOnTable(game, destinationFrom(game, self, site)).isEmpty())
                    fromSites.add(site);
            }
            if (!fromSites.isEmpty()) {
                final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
                action.setText("Relocate characters");
                // Choose target(s)
                action.appendTargeting(
                        new ChooseCardOnTableEffect(action, playerId, "Choose site to relocate from", Filters.in(fromSites)) {
                            @Override
                            protected void cardSelected(final PhysicalCard fromSite) {
                                action.appendTargeting(
                                        new ChooseCardOnTableEffect(action, playerId, "Choose site to relocate to", destinationFrom(game, self, fromSite)) {
                                            @Override
                                            protected void cardSelected(final PhysicalCard toSite) {
                                                chooseCharactersToRelocate(action, playerId, self, fromSite, toSite);
                                            }
                                        }
                                );
                            }
                        }
                );
                actions.add(action);
            }
        }

        // Check condition(s)
        if (GameConditions.canSpotLocation(game, Filters.and(Filters.your(self), Filters.site, Filters.occupies(opponent)))
                && GameConditions.hasReserveDeck(game, playerId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
            action.setText("Peek at top two cards of Reserve Deck");
            // Allow response(s)
            action.allowResponses("Peek at top two cards of Reserve Deck and take one into hand",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect(action, playerId, 2, 1, 1));
                        }
                    }
            );
            actions.add(action);
        }

        return actions;
    }

    /** Your characters at a site that can be relocated to another site. */
    private Filter relocatable(PhysicalCard self, PhysicalCard fromSite, PhysicalCard toSite) {
        return Filters.and(Filters.your(self), Filters.character, Filters.at(fromSite), Filters.canBeRelocatedToLocation(toSite, true, 0));
    }

    /** "from an interior Theed Palace site to any related Throne Room (or vice versa)": one of the two sites is the Throne Room. */
    private Filter destinationFrom(final SwccgGame game, final PhysicalCard self, final PhysicalCard fromSite) {
        Filter otherEnd = Filters.Theed_Palace_Throne_Room.accepts(game, fromSite)
                ? Filters.and(Filters.interior_Theed_Palace_site, Filters.not(Filters.Theed_Palace_Throne_Room))
                : Filters.Theed_Palace_Throne_Room;
        return Filters.and(otherEnd, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard toSite) {
                return Filters.canSpot(game, self, relocatable(self, fromSite, toSite));
            }
        });
    }

    private void chooseCharactersToRelocate(final PlayInterruptAction action, final String playerId, PhysicalCard self, PhysicalCard fromSite, final PhysicalCard toSite) {
        action.appendTargeting(
                new TargetCardsOnTableEffect(action, playerId, "Choose characters to relocate", 1, 3, relocatable(self, fromSite, toSite)) {
                    @Override
                    protected void cardsTargeted(final int targetGroupId, final Collection<PhysicalCard> cardsToRelocate) {
                        action.addAnimationGroup(cardsToRelocate);
                        action.addAnimationGroup(toSite);
                        // Pay cost(s)
                        action.appendCost(
                                new LoseForceEffect(action, playerId, 2, true));
                        // Allow response(s)
                        action.allowResponses("Relocate " + GameUtils.getAppendedNames(cardsToRelocate) + " to " + GameUtils.getCardLink(toSite),
                                new RespondablePlayCardEffect(action) {
                                    @Override
                                    protected void performActionResults(Action targetingAction) {
                                        // Get the targeted card(s) from the action using the targetGroupId.
                                        // This needs to be done in case the target(s) were changed during the responses.
                                        final Collection<PhysicalCard> finalCharacters = action.getPrimaryTargetCards(targetGroupId);
                                        // Perform result(s)
                                        action.appendEffect(
                                                new RelocateBetweenLocationsEffect(action, finalCharacters, toSite));
                                    }
                                }
                        );
                    }
                }
        );
    }
}
