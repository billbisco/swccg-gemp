package com.gempukku.swccgo.asteroid;

import com.gempukku.swccgo.ai.asteroid.AsteroidAi;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.asteroid.AsteroidOption;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** A dogfight played headless on the real game engine, for the tests. */
class Dogfight {
    static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    static final String LIGHT = "light";
    static final String DARK = "~dark";
    /** Number-only cards of each destiny, to lay a deck out with. */
    private static final Map<Integer, String> NUMBERS = Map.of(1, "1_11", 2, "1_143", 3, "10_12", 4, "1_159", 5, "7_162", 6, "1_46");

    final DefaultSwccgGame game;
    final DefaultUserFeedback feedback = new DefaultUserFeedback();
    final AsteroidTable table;
    final Map<String, AsteroidAi> players = new HashMap<>();
    int decisions;

    Dogfight(String light, String dark, long seed) {
        this(light, dark, seed, true, true, false);
    }

    Dogfight(String light, String dark, long seed, boolean lightTracks, boolean darkTracks, boolean tutorial) {
        AsteroidShips.Entry one = AsteroidShips.get().byId(light), other = AsteroidShips.get().byId(dark);
        Map<String, SwccgDeck> decks = new HashMap<>();
        decks.put(LIGHT, one.deck(LIGHT));
        decks.put(DARK, other.deck(DARK));
        game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(seed);
        table = new AsteroidTable(one.atTable(LIGHT, false), other.atTable(DARK, true), null);
        table.setTutorial(tutorial);
        game.setAsteroidTable(table);
        for (String seat : List.of(LIGHT, DARK)) {
            AsteroidAi ai = new AsteroidAi(new Random(seed), LIGHT.equals(seat) ? lightTracks : darkTracks);
            ai.setGame(game);
            players.put(seat, ai);
        }
        game.startGame();
    }

    Dogfighter fighter(String seat) {
        return table.getFighter(seat);
    }

    GameState state() {
        return game.getGameState();
    }

    String asked() {
        return feedback.getUsersPendingDecision().iterator().next();
    }

    void answer(String seat, int index) {
        AwaitingDecision decision = feedback.getAwaitingDecision(seat);
        feedback.participantDecided(seat);
        try {
            decision.decisionMade(String.valueOf(index));
        } catch (DecisionResultInvalidException e) {
            throw new AssertionError(e);
        }
        game.carryOutPendingActionsUntilDecisionNeeded();
        decisions++;
        if (decisions > 20000)
            throw new AssertionError("the dogfight does not end");
    }

    /** Both seats answer like the computer, until the end. */
    void playOut() {
        while (table.getWinner() == null) {
            String seat = asked();
            answer(seat, Integer.parseInt(players.get(seat).decide(seat, feedback.getAwaitingDecision(seat), state())));
        }
    }

    void playRandomly(Random random) {
        while (table.getWinner() == null) {
            String seat = asked();
            answer(seat, random.nextInt(table.getOptions(seat).size()));
        }
    }

    /** Answers with the option of this action, on this card if one is given. */
    void choose(String seat, String action, DogfightCard card) {
        // on to the phase in which it can be done
        while (!can(seat, action, card) && can(seat, "next", null))
            choose(seat, "next", null);
        List<AsteroidOption> options = table.getOptions(seat);
        for (int i = 0; options != null && i < options.size(); i++)
            if (options.get(i).action().equals(action) && (card == null || options.get(i).card() != null && options.get(i).card().blueprintId().equals(card.getBlueprintId()))) {
                answer(seat, i);
                return;
            }
        throw new AssertionError(seat + " can't " + action + " " + card + ": " + options);
    }

    boolean can(String seat, String action, DogfightCard card) {
        List<AsteroidOption> options = table.getOptions(seat);
        if (options != null)
            for (AsteroidOption option : options)
                if (option.action().equals(action) && (card == null || option.card() != null && option.card().blueprintId().equals(card.getBlueprintId())))
                    return true;
        return false;
    }

    /** Goes on to this phase of the turn, if it is worth a stop. */
    void phase(String seat, String phase) {
        while (!phase.equals(table.getPhase()) && can(seat, "next", null))
            choose(seat, "next", null);
    }

    /** Passes on what is asked until this player is asked about this. */
    void until(String seat, String ask) {
        for (int i = 0; i < 200; i++) {
            if (ask.equals(table.getAsk(seat)))
                return;
            String who = asked();
            List<AsteroidOption> options = table.getOptions(who);
            answer(who, "activate".equals(table.getAsk(who)) ? 0 : options.size() - 1);
        }
        throw new AssertionError(seat + " is never asked about " + ask);
    }

    /** Empties a hand into the bottom of the Reserve Deck and gives these cards instead. */
    void hand(String seat, DogfightCard... cards) {
        for (PhysicalCard card : new ArrayList<>(state().getHand(seat))) {
            state().removeCardsFromZone(List.of(card));
            state().addCardToZone(card, Zone.RESERVE_DECK, seat);
        }
        for (DogfightCard wanted : cards) {
            PhysicalCard card = create(seat, wanted.getBlueprintId());
            state().addCardToZone(card, Zone.HAND, seat);
            fighter(seat).sees(card);
        }
    }

    /** Puts cards of these destinies on top of a Reserve Deck, the first one topmost; 0 is an asteroid sector. */
    void top(String seat, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            state().addCardToTopOfZone(create(seat, destinies[i] == 0 ? DogfightCard.ASTEROID_FIELD_LIGHT.getBlueprintId() : NUMBERS.get(destinies[i])), Zone.RESERVE_DECK, seat);
    }

    void force(String seat, int amount) {
        for (PhysicalCard card : new ArrayList<>(state().getForcePile(seat))) {
            state().removeCardsFromZone(List.of(card));
            state().addCardToZone(card, Zone.RESERVE_DECK, seat);
        }
        for (int i = 0; i < amount; i++)
            state().addCardToTopOfZone(create(seat, NUMBERS.get(1)), Zone.FORCE_PILE, seat);
    }

    void sectors(int amount) {
        while (table.getSectors().size() < amount)
            table.addSector(create(LIGHT, DogfightCard.ASTEROID_FIELD_LIGHT.getBlueprintId()));
    }

    private PhysicalCard create(String seat, String blueprintId) {
        return state().createPhysicalCard(seat, LIBRARY, blueprintId);
    }
}
