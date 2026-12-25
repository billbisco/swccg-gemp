package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.DeployCardsSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.ModifyDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardCombinationFromHandAndOrReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Beldon's Eye (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The two cards deploy for free, also with Independent Operation up, and an alien pilot subtracts his ability from starship weapon destinies against your independent starfighter.
 */
public class Card1106_003o extends Card1106_003 {
    public Card1106_003o() {
        super();
        setGameText("Deploy on table. If Quiet Mining Colony or Independent Operation on table: Once per game you may simultaneously deploy a unique (•) Independent starfighter and/or unique (•) matching pilot from your hand and/or Reserve Deck for free. Whenever your Independent starfighter piloted by an alien is targeted by a starship weapon, subtract the ability of the alien from each weapon destiny. [Immune to Alter]");
        setTextState(new TextState("1106_3", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.BELDONS_EYE__DEPLOY_STARFIGHTER_AND_MATCHING_PILOT;

        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY)
                && GameConditions.canSpot(game, self, Filters.or(Filters.Quiet_Mining_Colony, Filters.Independent_Operation))) {
            boolean canDeployCardFromReserveDeck = GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId);
            final List<PhysicalCard> cardsInHand = game.getGameState().getHand(playerId);
            final List<PhysicalCard> validStarfighters = new ArrayList<PhysicalCard>();
            Collection<PhysicalCard> starfighters = Filters.filter(cardsInHand, game, Filters.and(Filters.unique, Filters.starfighter, Icon.INDEPENDENT));
            for (PhysicalCard starfighter : starfighters) {
                if (Filters.canSpot(cardsInHand, game, Filters.and(Filters.unique, Filters.matchingPilot(starfighter), Filters.deployableSimultaneouslyWith(self, starfighter, true, 0, true, 0)))) {
                    validStarfighters.add(starfighter);
                }
            }

            if (!validStarfighters.isEmpty() || canDeployCardFromReserveDeck) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Deploy starfighter and pilot");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerGameEffect(action));
                if (!validStarfighters.isEmpty() && canDeployCardFromReserveDeck) {
                    action.appendTargeting(
                            new PlayoutDecisionEffect(action, playerId,
                                    new YesNoDecision("You have valid starfighter and pilot combinations in hand. Do you want to search Reserve Deck as well?") {
                                        @Override
                                        protected void yes() {
                                            action.setActionMsg("Deploy a unique [Independent] starfighter and matching pilot from hand and/or Reserve Deck");
                                            // Perform result(s)
                                            action.appendEffect(getChooseCardsEffect(action));
                                        }
                                        @Override
                                        protected void no() {
                                            action.setActionMsg("Deploy a unique [Independent] starfighter and matching pilot from hand");
                                            action.appendTargeting(
                                                    new ChooseCardFromHandEffect(action, playerId, Filters.in(validStarfighters)) {
                                                        @Override
                                                        public String getChoiceText(int numCardsToChoose) {
                                                            return "Choose unique [Independent] starfighter";
                                                        }
                                                        @Override
                                                        protected void cardSelected(SwccgGame game, final PhysicalCard starfighter) {
                                                            Collection<PhysicalCard> pilots = Filters.filter(cardsInHand, game, Filters.and(Filters.unique, Filters.matchingPilot(starfighter),
                                                                    Filters.deployableSimultaneouslyWith(self, starfighter, true, 0, true, 0)));
                                                            action.appendTargeting(
                                                                    new ChooseCardFromHandEffect(action, playerId, Filters.in(pilots)) {
                                                                        @Override
                                                                        public String getChoiceText(int numCardsToChoose) {
                                                                            return "Choose matching pilot";
                                                                        }
                                                                        @Override
                                                                        protected void cardSelected(SwccgGame game, PhysicalCard pilot) {
                                                                            // Perform result(s)
                                                                            action.appendEffect(
                                                                                    new DeployCardsSimultaneouslyEffect(action, starfighter, true, 0, pilot, true, 0));
                                                                        }
                                                                    }
                                                            );
                                                        }
                                                    }
                                            );
                                        }
                                    }
                            )
                    );
                }
                else {
                    action.setActionMsg("Deploy a unique [Independent] starfighter and matching pilot from hand and/or Reserve Deck");
                    // Perform result(s)
                    action.appendEffect(getChooseCardsEffect(action));
                }
                actions.add(action);
            }

            // "and/or": the starfighter alone, or alone a unique matching pilot of your unique Independent starfighter on table
            Filter starfighter = Filters.and(Filters.unique, Filters.starfighter, Icon.INDEPENDENT);
            Filter pilot = Filters.none;
            for (PhysicalCard onTable : Filters.filterActive(game, self, Filters.and(Filters.your(self), starfighter)))
                pilot = Filters.or(pilot, Filters.matchingPilot(onTable));
            addDeployOne(actions, playerId, game, self, gameTextSourceCardId, gameTextActionId, "Independent starfighter", starfighter);
            addDeployOne(actions, playerId, game, self, gameTextSourceCardId, gameTextActionId, "matching pilot", Filters.and(Filters.unique, Filters.character, pilot));
        }
        return actions;
    }

    /** Deploys one of the two cards for free, from hand or from Reserve Deck; shares the once per game with the pair. */
    private static void addDeployOne(List<TopLevelGameTextAction> actions, String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId, GameTextActionId gameTextActionId, String what, Filter filter) {
        if (GameConditions.hasInHand(game, playerId, Filters.and(filter, Filters.deployable(self, null, true, 0)))) {
            TopLevelGameTextAction fromHand = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            fromHand.setText("Deploy " + what + " from hand");
            fromHand.setActionMsg("Deploy a unique " + what + " for free from hand");
            fromHand.appendUsage(
                    new OncePerGameEffect(fromHand));
            fromHand.appendEffect(
                    new DeployCardFromHandEffect(fromHand, playerId, filter, true));
            actions.add(fromHand);
        }
        if (GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            TopLevelGameTextAction fromReserveDeck = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            fromReserveDeck.setText("Deploy " + what + " from Reserve Deck");
            fromReserveDeck.setActionMsg("Deploy a unique " + what + " for free from Reserve Deck");
            fromReserveDeck.appendUsage(
                    new OncePerGameEffect(fromReserveDeck));
            fromReserveDeck.appendEffect(
                    new DeployCardFromReserveDeckEffect(fromReserveDeck, filter, true, true));
            actions.add(fromReserveDeck);
        }
    }

    private StandardEffect getChooseCardsEffect(final TopLevelGameTextAction action) {
        return new ChooseCardCombinationFromHandAndOrReserveDeckEffect(action) {
            @Override
            public String getChoiceText(SwccgGame game, Collection<PhysicalCard> cardsSelected) {
                return "Choose a unique [Independent] starfighter and matching pilot from hand and/or Reserve Deck";
            }

            @Override
            public Filter getValidToSelectFilter(SwccgGame game, Collection<PhysicalCard> cardsSelected) {
                String playerId = action.getPerformingPlayer();
                GameState gameState = game.getGameState();
                Collection<PhysicalCard> cardsToChooseFrom = new LinkedList<PhysicalCard>(gameState.getHand(playerId));
                cardsToChooseFrom.addAll(gameState.getCardPile(playerId, Zone.RESERVE_DECK));

                if (cardsSelected.isEmpty()) {
                    final List<PhysicalCard> validStarfighters = new ArrayList<PhysicalCard>();
                    Collection<PhysicalCard> starfighters = Filters.filter(cardsToChooseFrom, game, Filters.and(Filters.unique, Filters.starfighter, Icon.INDEPENDENT));
                    for (PhysicalCard starfighter : starfighters) {
                        if (Filters.canSpot(cardsToChooseFrom, game, Filters.and(Filters.unique, Filters.matchingPilot(starfighter), Filters.deployableSimultaneouslyWith(action.getActionSource(), starfighter, true, 0, true, 0)))) {
                            validStarfighters.add(starfighter);
                        }
                    }
                    return Filters.in(validStarfighters);
                } else if (cardsSelected.size() == 1) {
                    PhysicalCard starfighter = cardsSelected.iterator().next();
                    return Filters.and(Filters.unique, Filters.matchingPilot(starfighter), Filters.deployableSimultaneouslyWith(action.getActionSource(), starfighter, true, 0, true, 0));
                }
                return Filters.none;
            }

            @Override
            public boolean isSelectionValid(SwccgGame game, Collection<PhysicalCard> cardsSelected) {
                return (cardsSelected.size() == 2);
            }

            @Override
            protected void cardsChosen(List<PhysicalCard> cardsChosen) {
                PhysicalCard starfighter = cardsChosen.get(0);
                PhysicalCard pilot = cardsChosen.get(1);

                // Perform result(s)
                action.appendEffect(
                        new DeployCardsSimultaneouslyEffect(action, starfighter, true, 0, pilot, true, 0));
            }
        };
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        Filter alienPilotedStarfighter = Filters.and(Filters.your(self), Icon.INDEPENDENT, Filters.starfighter, Filters.hasPiloting(self, Filters.alien));
        // Check condition(s)
        if (GameConditions.canSpot(game, self, Filters.or(Filters.Quiet_Mining_Colony, Filters.Independent_Operation))
                && TriggerConditions.isWeaponDestinyJustDrawnTargeting(game, effectResult, Filters.starship_weapon, alienPilotedStarfighter)
                && game.getGameState().getWeaponFiringState() != null) {
            float ability = 0;
            for (PhysicalCard target : game.getGameState().getWeaponFiringState().getTargets()) {
                for (PhysicalCard pilot : Filters.filterActive(game, self, Filters.and(Filters.alien, Filters.piloting(target))))
                    ability = Math.max(ability, game.getModifiersQuerying().getAbility(game.getGameState(), pilot));
            }
            if (ability > 0) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Subtract " + GuiUtils.formatAsString(ability) + " from weapon destiny");
                action.appendEffect(
                        new ModifyDestinyEffect(action, -ability));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
