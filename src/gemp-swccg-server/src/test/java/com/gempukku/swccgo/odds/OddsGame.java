package com.gempukku.swccgo.odds;

import com.gempukku.swccgo.ai.odds.OddsAi;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.odds.OddsEvent;
import com.gempukku.swccgo.logic.odds.OddsOption;
import com.gempukku.swccgo.logic.odds.OddsPiece;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** A game of Never Tell Me The Odds played headless on the real game engine, for the tests. */
class OddsGame {
    static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    static final String LIGHT = "light";
    static final String DARK = "~dark";
    /** Number-only cards of each destiny, to lay a deck out with: characters that are not in the decks. */
    private static final Map<Integer, String> NUMBERS = Map.of(1, "1_19", 2, "1_143", 3, "10_12", 4, "1_159", 5, "7_162", 6, "1_46");

    final DefaultSwccgGame game;
    final DefaultUserFeedback feedback = new DefaultUserFeedback();
    final OddsTable table;
    final Map<String, OddsAi> players = new HashMap<>();
    int decisions;

    OddsGame(long seed) {
        this(seed, true, true, false);
    }

    OddsGame(long seed, boolean lightCareful, boolean darkCareful, boolean tutorial) {
        OddsDecks.Entry one = OddsDecks.get().byId("light"), other = OddsDecks.get().byId("dark");
        Map<String, SwccgDeck> decks = new HashMap<>();
        decks.put(LIGHT, one.deck(LIGHT));
        decks.put(DARK, other.deck(DARK));
        game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(seed);
        table = new OddsTable(one.atTable(LIGHT, false), other.atTable(DARK, true));
        table.setTutorial(tutorial);
        if (System.getenv("ODDS_TURNS") != null)
            table.setMostTurns(Integer.parseInt(System.getenv("ODDS_TURNS")));
        String icons = System.getenv("ODDS_ICONS");
        if (icons != null)
            for (int i = 0; i < 6; i++)
                OddsTable.ICONS[i / 2][i % 2] = icons.charAt(i) - '0';
        game.setOddsTable(table);
        for (String seat : List.of(LIGHT, DARK)) {
            String styles = System.getenv("ODDS_STYLES");
            double numbers = styles == null ? 1 : Double.parseDouble(styles.split(",")[LIGHT.equals(seat) ? 0 : 1]);
            OddsAi ai = new OddsAi(new Random(seed), LIGHT.equals(seat) ? lightCareful : darkCareful, numbers);
            ai.setGame(game);
            players.put(seat, ai);
        }
        game.startGame();
    }

    OddsSide side(String seat) {
        return table.getSide(seat);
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
            throw new AssertionError("the game does not end");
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

    /** The place of the first option with this action, on this card in hand if one is given and for this site if it is 0 or more; -1 without one. */
    int find(String seat, String action, String blueprintId, int site) {
        List<OddsOption> options = table.getOptions(seat);
        for (int i = 0; options != null && i < options.size(); i++) {
            OddsOption option = options.get(i);
            if (option.action().equals(action) && (blueprintId == null || option.card() != null && option.card().blueprintId().equals(blueprintId)) && (site < 0 || option.site() == site))
                return i;
        }
        return -1;
    }

    boolean can(String seat, String action, String blueprintId) {
        return find(seat, action, blueprintId, -1) >= 0;
    }

    void choose(String seat, String action, String blueprintId) {
        choose(seat, action, blueprintId, -1);
    }

    void choose(String seat, String action, String blueprintId, int site) {
        int index = find(seat, action, blueprintId, site);
        if (index < 0)
            throw new AssertionError(seat + " can't " + action + " " + blueprintId + " at " + site + ": " + table.getOptions(seat));
        answer(seat, index);
    }

    /** Passes on what is asked until this player is asked about this: nothing is activated and every turn is ended. */
    void until(String seat, String ask) {
        for (int i = 0; i < 200; i++) {
            if (ask.equals(table.getAsk(seat)))
                return;
            String who = asked();
            List<OddsOption> options = table.getOptions(who);
            answer(who, "activate".equals(table.getAsk(who)) ? 0 : options.size() - 1);
        }
        throw new AssertionError(seat + " is never asked about " + ask);
    }

    /** Empties a hand into the bottom of the Reserve Deck and gives these cards instead. */
    void hand(String seat, String... blueprintIds) {
        for (PhysicalCard card : new ArrayList<>(state().getHand(seat))) {
            state().removeCardsFromZone(List.of(card));
            state().addCardToZone(card, Zone.RESERVE_DECK, seat);
        }
        for (String wanted : blueprintIds)
            state().addCardToZone(create(seat, wanted), Zone.HAND, seat);
    }

    /** Puts cards of these destinies on top of a Reserve Deck, the first one topmost. */
    void top(String seat, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            state().addCardToTopOfZone(create(seat, NUMBERS.get(destinies[i])), Zone.RESERVE_DECK, seat);
    }

    void force(String seat, int amount) {
        for (PhysicalCard card : new ArrayList<>(state().getForcePile(seat))) {
            state().removeCardsFromZone(List.of(card));
            state().addCardToZone(card, Zone.RESERVE_DECK, seat);
        }
        for (int i = 0; i < amount; i++)
            state().addCardToTopOfZone(create(seat, NUMBERS.get(1)), Zone.FORCE_PILE, seat);
    }

    /** Puts a character on table at a site. */
    OddsPiece piece(String seat, String blueprintId, int site) {
        PhysicalCard card = create(seat, blueprintId);
        state().addCardToZone(card, Zone.SIDE_OF_TABLE, seat);
        return side(seat).add(card, site);
    }

    /** Gives a character on table a weapon or a Program Trap. */
    PhysicalCard attach(String owner, String blueprintId, OddsPiece piece, boolean trap) {
        PhysicalCard card = create(owner, blueprintId);
        state().attachCard(card, piece.getCard());
        if (trap)
            piece.setTrap(card);
        else
            piece.setWeapon(card);
        return card;
    }

    /** Takes every character of a player off the table. */
    void clear(String seat) {
        for (OddsPiece piece : side(seat).getPieces()) {
            state().removeCardsFromZone(List.of(piece.getCard()));
            side(seat).remove(piece);
        }
    }

    /** Takes Battle Plan and Battle Order off the table: a Force drain is free. */
    void noPlan() {
        for (OddsSide side : table.getSides())
            if (side.getPlan() != null) {
                state().removeCardsFromZone(List.of(side.getPlan()));
                side.setPlan(null);
            }
    }

    /** Takes the other player's insert out of this deck, so that nothing comes up by surprise. */
    void noInsert(String seat) {
        for (PhysicalCard card : new ArrayList<>(state().getReserveDeck(seat, false)))
            if (card.isInserted()) {
                state().removeCardsFromZone(List.of(card));
                table.getSide(card.getOwner()).setTicking(null);
            }
    }

    /** Puts the other player's insert under this many cards of this deck. */
    void insertAt(String seat, int depth) {
        noInsert(seat);
        OddsSide owner = table.getOther(side(seat));
        List<PhysicalCard> above = new ArrayList<>();
        for (int i = 0; i < depth; i++) {
            PhysicalCard top = state().getTopOfReserveDeck(seat);
            state().removeCardsFromZone(List.of(top));
            above.add(top);
        }
        PhysicalCard insert = create(owner.getSeat(), owner.getSeat().equals(LIGHT) ? "4_27" : "4_114");
        insert.setInserted(true);
        state().addCardToTopOfZone(insert, Zone.RESERVE_DECK, seat);
        for (int i = above.size() - 1; i >= 0; i--)
            state().addCardToTopOfZone(above.get(i), Zone.RESERVE_DECK, seat);
        owner.setTicking(insert);
    }

    OddsEvent last(String type) {
        OddsEvent found = null;
        for (OddsEvent event : table.getEvents())
            if (event.getType().equals(type))
                found = event;
        return found;
    }

    int life(String seat) {
        return state().getPlayerLifeForce(seat);
    }

    PhysicalCard create(String seat, String blueprintId) {
        return state().createPhysicalCard(seat, LIBRARY, blueprintId);
    }
}
