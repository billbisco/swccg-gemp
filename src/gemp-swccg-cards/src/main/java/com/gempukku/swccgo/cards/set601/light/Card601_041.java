package com.gempukku.swccgo.cards.set601.light;

import java.util.stream.Collectors;
import java.util.ArrayList;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.cards.AbstractEpicEventDeployable;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PeekAtTopCardOfCardPilesAndReturnOneCardToEachEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.cards.evaluators.StackedEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.EpicEventState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.actions.PlayEpicEventAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DeploySingleCardEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardsFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.StackCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.StackOneCardFromLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.StackOneCardFromOutOfPlayEffect;
import com.gempukku.swccgo.logic.modifiers.CommuningModifier;
import com.gempukku.swccgo.logic.modifiers.ConsideredOutOfPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalForceGenerationModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Block 7
 * Type: Epic Event
 * Title: Communing
 */
public class Card601_041 extends AbstractEpicEventDeployable {
    public Card601_041() {
        super(Side.LIGHT, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Communing, Uniqueness.UNIQUE, ExpansionSet.LEGACY, Rarity.V);
        setGameText("If your starting location has exactly 2 [Light Side Force], play instead of a starting interrupt. deploy from Reserve Deck two always [Immune to Alter] Effects; reshuffle. Deploy on table; take into hand and stack a Jedi here from Reserve Deck (that Jedi is 'communing'); reshuffle. \n" +
                "Luminous Beings: Whenever a Jedi is lost (or placed out of play) from table, may stack it here. Jedi stacked here are considered out of play. You generate +1 Force for each card stacked here. I Can't Believe He's Gone Is canceled. Once per turn, if two cards here, may use 1 Force to look at top card of Reserve Deck, Force Pile, and/or Used Pile; return one card to each deck or pile.");
        addIcons(Icon.SPECIAL_EDITION, Icon.LEGACY_BLOCK_7);
        setAsLegacy(true);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new TotalForceGenerationModifier(self, new StackedEvaluator(self, self), self.getOwner()));
        modifiers.add(new CommuningModifier(self, Filters.and(Filters.stackedOn(self), Filters.Jedi)));
        modifiers.add(new ConsideredOutOfPlayModifier(self, Filters.stackedOn(self)));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.hasStackedCards(game, self, 2)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canUseForce(game, playerId, 1)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Look at top cards and replace");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Perform result(s)
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            choosePilesToLookAt(game, action, playerId);
                        }
                    });
            actions.add(action);
        }

        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<>();
        final boolean justLost = TriggerConditions.justLost(game, effectResult, Filters.Jedi);

        // Check condition(s)
        if (justLost
                || TriggerConditions.justPlacedOutOfPlayFromTableOrWhileJustLostFromTable(game, effectResult, Filters.Jedi)) {
            final PhysicalCard jedi;
            if (justLost)
                jedi = ((LostFromTableResult) effectResult).getCard();
            else if (effectResult instanceof PlacedCardOutOfPlayFromTableResult)
                jedi = ((PlacedCardOutOfPlayFromTableResult) effectResult).getCard();
            else
                jedi = ((PlacedCardOutOfPlayFromOffTableResult) effectResult).getCard();

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Stack " + GameUtils.getFullName(jedi) + " here");
            action.setActionMsg("Stack " + GameUtils.getCardLink(jedi) + " on " + GameUtils.getCardLink(self));
            // Perform result(s)
            if (justLost)
                action.appendEffect(new StackOneCardFromLostPileEffect(action, jedi, self, false, false, true));
            else
                action.appendEffect(new StackOneCardFromOutOfPlayEffect(action, jedi, self));
            actions.add(action);
        }
        return actions;
    }

    /** "Reserve Deck, Force Pile, and/or Used Pile": the player chooses one, two or three of the piles that have a card. */
    private void choosePilesToLookAt(SwccgGame game, final TopLevelGameTextAction action, final String playerId) {
        final List<Zone> piles = new ArrayList<>();
        for (Zone pile : new Zone[]{Zone.FORCE_PILE, Zone.RESERVE_DECK, Zone.USED_PILE}) {
            if (game.getGameState().getTopOfCardPile(playerId, pile) != null) {
                piles.add(pile);
            }
        }
        final List<List<Zone>> options = new ArrayList<>();
        for (int numPiles = piles.size(); numPiles > 0; --numPiles) {
            for (int choice = (1 << piles.size()) - 1; choice > 0; --choice) {
                if (Integer.bitCount(choice) == numPiles) {
                    List<Zone> option = new ArrayList<>();
                    for (int i = 0; i < piles.size(); ++i) {
                        if ((choice & (1 << i)) != 0) {
                            option.add(piles.get(i));
                        }
                    }
                    options.add(option);
                }
            }
        }
        if (options.size() == 1) {
            action.appendEffect(
                    new PeekAtTopCardOfCardPilesAndReturnOneCardToEachEffect(action, playerId, options.get(0)));
            return;
        }
        String[] optionTexts = options.stream()
                .map(option -> option.stream().map(Zone::getHumanReadable).collect(Collectors.joining(option.size() > 2 ? ", " : " and ")).replace(", " + Zone.USED_PILE.getHumanReadable(), " and " + Zone.USED_PILE.getHumanReadable()))
                .toArray(String[]::new);
        action.appendEffect(
                new PlayoutDecisionEffect(action, playerId,
                        new MultipleChoiceAwaitingDecision("Choose where to look at the top card", optionTexts) {
                            @Override
                            protected void validDecisionMade(int index, String result) {
                                action.appendEffect(
                                        new PeekAtTopCardOfCardPilesAndReturnOneCardToEachEffect(action, playerId, options.get(index)));
                            }
                        }));
    }

    /** "I Can't Believe He's Gone is canceled" (the first printing does not say it). */
    protected boolean cancelsICantBelieveHesGone() {
        return true;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        // Check condition(s)
        if (cancelsICantBelieveHesGone()
                && TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canTargetToCancel(game, self, Filters.title("I Can't Believe He's Gone"))) {


            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.title("I Can't Believe He's Gone"), "I Can't Believe He's Gone");
            return Collections.singletonList(action);
        }
        return null;
    }


    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(final SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (cancelsICantBelieveHesGone()
                && TriggerConditions.isPlayingCard(game, effect, Filters.title("I Can't Believe He's Gone"))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }


    @Override
    public boolean playableAsStartingInterrupt(SwccgGame game, PhysicalCard self) {
        return true;
    }

    @Override
    public PlayCardAction getStartingInterruptAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        // Check condition(s)
        final PhysicalCard startingLocation = game.getModifiersQuerying().getStartingLocation(playerId);
        if (startingLocation != null && Filters.forceIconCount(self, Icon.LIGHT_FORCE, 2).accepts(game, startingLocation)) {
            final PlayEpicEventAction action = new PlayEpicEventAction(self);
            action.setEpicEventState(new EpicEventState(self, EpicEventState.Type.PLAY_INSTEAD_OF_STARTING_INTERRUPT) {
                @Override
                public PhysicalCard getEpicEvent() {
                    return super.getEpicEvent();
                }
            });

            action.setText("Deploy Effects from Reserve Deck");
            // Allow response(s)
            action.allowResponses("Deploy up to two Effects from Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new DeployCardsFromReserveDeckEffect(action, Filters.and(Filters.Effect, Filters.always_immune_to_Alter), 1, 2, true, false));
                            action.appendEffect(new DeploySingleCardEffect(action, self, Zone.SIDE_OF_TABLE, false, null, false));
                            action.appendEffect(
                                    new StackCardFromReserveDeckEffect(action, self, Filters.Jedi, true));

                        }
                    }
            );
            return action;

        }

        return null;
    }
}
