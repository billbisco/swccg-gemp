package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import java.util.function.Function;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertTrue;

/**
 * A real game for more than two players without hall or page. Players are p1, p2, ... in turn order. The players' answers
 * come from bots, or are the simplest legal ones (pass) while a test sets the table up by hand.
 */
class SeatsTable {
    static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);

    final DefaultUserFeedback feedback = new DefaultUserFeedback();
    final DefaultSwccgGame game;
    final SeatPlan plan;
    final Map<String, SwccgAiController> bots = new LinkedHashMap<>();
    final List<String> trouble = new ArrayList<>();
    int decisions;
    /** Every answer that was carried out, as player and answer. */
    final List<String[]> moves = new ArrayList<>();

    /** Decks of the 1996 world championship, or the 40-card beginner decks. */
    static SeatsTable withStockDecks(SeatPlan.Mode mode, String pack, Side... sides) {
        return withCards(mode, pack, Collections.emptyMap(), sides);
    }

    /** @param extraCards blueprint ids added to the deck of a player, separated by commas */
    static SeatsTable withCards(SeatPlan.Mode mode, String pack, Map<String, String> extraCards, Side... sides) {
        List<String> decks = new ArrayList<>();
        for (Side side : sides) {
            boolean dark = side == Side.DARK;
            decks.add(pack.equals("wc96")
                    ? (dark ? HeadlessBotVsBotRunner.WC96_ANH_DARK : HeadlessBotVsBotRunner.WC96_ANH_LIGHT)
                    : (dark ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT));
        }
        for (Map.Entry<String, String> extra : extraCards.entrySet()) {
            int seat = Integer.parseInt(extra.getKey().substring(1)) - 1;
            decks.set(seat, extra.getValue() + "," + decks.get(seat));
        }
        return new SeatsTable(mode, decks, pack.equals("wc96") ? "premiere_anh" : "open", sides);
    }

    SeatsTable(SeatPlan.Mode mode, List<String> deckContents, String format, Side... sides) {
        List<String> players = new ArrayList<>();
        Map<String, SwccgDeck> decks = new HashMap<>();
        Map<String, Integer> clocks = new HashMap<>();
        for (int i = 1; i <= mode.getSeats(); i++) {
            String player = "p" + i;
            players.add(player);
            decks.put(player, DeckSerialization.buildDeckFromContents(player, deckContents.get(i - 1), LIBRARY));
            clocks.put(player, 0);
        }
        plan = SeatPlan.of(mode, players, Arrays.asList(sides));
        game = new DefaultSwccgGame(FORMATS.getFormat(format), plan, decks, feedback, LIBRARY, clocks, false);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(7);
    }

    GameState state() {
        return game.getGameState();
    }

    void seatBots() {
        for (String player : plan.getPlayers()) {
            SwccgAiController bot = HeadlessBotVsBotRunner.createAi(HeadlessBotVsBotRunner.AiSkill.BEGINNER);
            bot.setGame(game);
            bots.put(player, bot);
        }
    }

    /** The texts of all decisions that are open now, to tell what a test waits for in vain. */
    String pending() {
        StringBuilder text = new StringBuilder();
        for (String player : feedback.getUsersPendingDecision())
            text.append(player).append(": ").append(feedback.getAwaitingDecision(player).getText()).append(" ").append(actions(player)).append("; ");
        return text.toString();
    }

    /** Lets the players answer until the condition holds, the game ends or the limit is reached. */
    boolean playUntil(BooleanSupplier condition, int maxDecisions) {
        int limit = decisions + maxDecisions;
        while (!condition.getAsBoolean() && !game.isFinished() && decisions < limit) {
            List<String> pending = new ArrayList<>(feedback.getUsersPendingDecision());
            if (pending.isEmpty())
                throw new IllegalStateException("Nobody has anything to decide in " + state().getCurrentPhase());
            answer(pending.get(0));
        }
        return condition.getAsBoolean();
    }

    private void answer(String player) {
        AwaitingDecision decision = feedback.getAwaitingDecision(player);
        List<String> answers = new ArrayList<>();
        if (bots.containsKey(player))
            answers.add(bots.get(player).decide(player, decision, state()));
        answers.addAll(ForcedAnswers.answers(decision));
        for (String answer : answers) {
            feedback.participantDecided(player);
            try {
                decision.decisionMade(answer);
                decisions++;
                moves.add(new String[]{player, answer});
                game.carryOutPendingActionsUntilDecisionNeeded();
                return;
            } catch (DecisionResultInvalidException e) {
                feedback.sendAwaitingDecision(player, decision);
                if (bots.containsKey(player))
                    trouble.add("Not a legal answer of " + player + " to " + decision.getText() + ": " + answer);
            }
        }
        throw new IllegalStateException("No legal answer for " + player + ": " + decision.getText());
    }

    /** Answers the decision this player has now. */
    void answers(String player, String answer) throws DecisionResultInvalidException {
        AwaitingDecision decision = feedback.getAwaitingDecision(player);
        feedback.participantDecided(player);
        decision.decisionMade(answer);
        moves.add(new String[]{player, answer});
        game.carryOutPendingActionsUntilDecisionNeeded();
    }

    /** Plays with the simplest answers until this phase of this player's turn. */
    void playTo(String player, Phase phase) {
        assertTrue(playUntil(() -> state().getCurrentPlayerId().equals(player) && state().getCurrentPhase() == phase
                && feedback.getAwaitingDecision(player) != null && feedback.getAwaitingDecision(player).getText().startsWith("Choose " + phase.getHumanReadable() + " action"), 3000));
    }

    // Sites that no stock deck holds, for tables where the sites of the decks are used up
    private static final String[] SPARE_SITES = {"8_72", "8_158", "8_161", "8_73", "8_75", "8_77", "6_86", "7_132", "7_129", "7_130", "7_294", "12_85"};

    /** Puts a site with Force icons of both sides on table: from somebody's Reserve Deck or hand, or else one that is in no deck. */
    PhysicalCard site() {
        List<PhysicalCard> cards = new ArrayList<>();
        for (String player : plan.getPlayers())
            cards.addAll(state().getReserveDeck(player));
        for (String player : plan.getPlayers())
            cards.addAll(state().getHand(player));
        for (PhysicalCard card : cards) {
            if (Filters.exterior_site.accepts(game, card) && card.getBlueprint().getIconCount(Icon.DARK_FORCE) > 0
                    && card.getBlueprint().getIconCount(Icon.LIGHT_FORCE) > 0
                    && state().getTopLocations().stream().noneMatch(location -> location.getTitle().equals(card.getTitle()))
                    && putOnTable(card))
                return card;
        }
        for (String blueprintId : SPARE_SITES) {
            PhysicalCard card = create(plan.getPlayers().get(0), blueprintId);
            if (state().getTopLocations().stream().noneMatch(location -> location.getTitle().equals(card.getTitle())) && putOnTable(card))
                return card;
        }
        throw new IllegalStateException("No site can be put on table");
    }

    /** A card that was in no deck. */
    PhysicalCard create(String player, String blueprintId) {
        PhysicalCard card = state().createPhysicalCard(player, LIBRARY, blueprintId);
        card.setZoneOwner(player);
        return card;
    }

    /** Puts a location on table that was in no deck. */
    PhysicalCard newLocation(String player, String blueprintId) {
        PhysicalCard location = create(player, blueprintId);
        if (!putOnTable(location))
            throw new IllegalStateException(blueprintId + " cannot be put on table");
        return location;
    }

    /** Puts a location of the player on table. */
    PhysicalCard location(String player, String blueprintId) {
        List<PhysicalCard> cards = new ArrayList<>(state().getReserveDeck(player));
        cards.addAll(state().getHand(player));
        for (PhysicalCard card : cards) {
            if (card.getBlueprintId(true).equals(blueprintId) && putOnTable(card))
                return card;
        }
        throw new IllegalStateException(player + " cannot place " + blueprintId);
    }

    boolean canPlace(String player, String blueprintId) {
        return state().getReserveDeck(player).stream().anyMatch(card -> card.getBlueprintId(true).equals(blueprintId) && !placements(card).isEmpty());
    }

    private List<LocationPlacement> placements(PhysicalCard location) {
        List<LocationPlacement> placements = state().getLocationPlacement(game, location, null, null);
        return placements == null ? Collections.emptyList() : placements;
    }

    private boolean putOnTable(PhysicalCard location) {
        List<LocationPlacement> placements = placements(location);
        if (placements.isEmpty())
            return false;
        if (location.getZone() != null)
            state().removeCardsFromZone(Collections.singleton(location));
        state().addLocationToTable(game, location, placements.get(0));
        return true;
    }

    /** Puts a character of the player's Reserve Deck at the location without paying. */
    PhysicalCard characterAt(String player, PhysicalCard location) {
        for (PhysicalCard card : new ArrayList<>(state().getReserveDeck(player))) {
            if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER && game.getModifiersQuerying().getAbility(state(), card) >= 1) {
                state().removeCardsFromZone(Collections.singleton(card));
                state().playCardToLocation(card, location, player);
                return card;
            }
        }
        throw new IllegalStateException(player + " has no character left");
    }

    PhysicalCard at(PhysicalCard location, String player, String blueprintId) {
        PhysicalCard card = take(player, blueprintId);
        state().playCardToLocation(card, location, player);
        return card;
    }

    /** Lets a card of the player carry out an effect at the next opportunity, without a cost. */
    void willPerform(String player, PhysicalCard source, Function<Action, StandardEffect> effect) {
        boolean[] done = {false};
        game.getActionsEnvironment().addUntilEndOfTurnActionProxy(new AbstractActionProxy() {
            @Override
            public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                if (done[0])
                    return null;
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(source, source.getCardId());
                action.setPerformingPlayer(player);
                action.setText("Test");
                // Another required response can come first; then this one is gathered again
                action.appendEffect(new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        done[0] = true;
                    }
                });
                action.appendEffect(effect.apply(action));
                return Collections.singletonList(action);
            }
        });
    }

    /** Finds a card in the player's Reserve Deck or hand and takes it out. */
    PhysicalCard take(String player, String blueprintId) {
        List<PhysicalCard> cards = new ArrayList<>(state().getReserveDeck(player));
        cards.addAll(state().getHand(player));
        for (PhysicalCard card : cards) {
            if (card.getBlueprintId(true).equals(blueprintId)) {
                state().removeCardsFromZone(Collections.singleton(card));
                return card;
            }
        }
        throw new IllegalStateException(player + " has no " + blueprintId);
    }

    /** Also from the Lost Pile or from out of play, where an Objective is that could not be deployed at the start. */
    PhysicalCard takeFromAnywhere(String player, String blueprintId) {
        List<PhysicalCard> cards = new ArrayList<>(state().getLostPile(player));
        cards.addAll(state().getUsedPile(player));
        cards.addAll(state().getOutOfPlayPile(player));
        cards.addAll(state().getOutsideOfDeck(player));
        for (PhysicalCard card : cards) {
            if (card.getBlueprintId(true).equals(blueprintId)) {
                state().removeCardsFromZone(Collections.singleton(card));
                return card;
            }
        }
        return take(player, blueprintId);
    }

    PhysicalCard inHand(String player, String blueprintId) {
        PhysicalCard card = take(player, blueprintId);
        state().addCardToZone(card, Zone.HAND, player);
        return card;
    }

    void giveForce(String player, int amount) {
        for (int i = 0; i < amount; i++) {
            PhysicalCard card = state().getReserveDeck(player).get(0);
            state().removeCardsFromZone(Collections.singleton(card));
            state().addCardToTopOfZone(card, Zone.FORCE_PILE, player);
        }
    }

    /** What the player can do now, by the text of the action. */
    List<String> actions(String player) {
        String[] texts = feedback.getAwaitingDecision(player).getDecisionParameters().get("actionText");
        return texts == null ? Collections.emptyList() : Arrays.asList(texts);
    }

    void picks(String player, String action) throws DecisionResultInvalidException {
        int index = actions(player).indexOf(action);
        assertTrue(action + " is not one of " + actions(player), index >= 0);
        answers(player, String.valueOf(index));
    }

    /** Picks the action of this card. */
    void picksCard(String player, PhysicalCard card) throws DecisionResultInvalidException {
        String[] cards = feedback.getAwaitingDecision(player).getDecisionParameters().get("cardId");
        int index = Arrays.asList(cards).indexOf(String.valueOf(card.getCardId()));
        assertTrue(card.getTitle() + " cannot be used now", index >= 0);
        answers(player, String.valueOf(index));
    }

    List<String> messages() {
        return state().getLastMessages();
    }
}
