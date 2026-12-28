package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What a player, a watcher and a replay are sent never says which card a card is that they may not see. A replay is what
 * the same channel wrote down during the game, so this holds for replays too. Whole games between bots.
 */
public class WatcherFeedLeakTests {
    /** A channel that looks at every card it sends, at the moment it sends it. */
    private static final class CheckedChannel extends GameCommunicationChannel {
        private final String _viewer;
        private final boolean _all;
        private final Set<String> _leaks = new TreeSet<>();
        private GameEvent _last;
        private int _cards, _hidden;

        private CheckedChannel(String viewer) {
            this(viewer, false);
        }

        private CheckedChannel(String viewer, boolean all) {
            super(viewer, 0);
            _viewer = viewer;
            _all = all;
        }

        @Override
        protected synchronized void appendEvent(GameEvent event) {
            _last = event;
        }

        private boolean maySee(PhysicalCard card) {
            Zone zone = card.getZone();
            if (zone == null)
                return true;
            if (zone == Zone.STACKED_FACE_DOWN)
                return GameUtils.canExamineFaceDownStackedCard(null, _all ? card.getOwner() : _viewer, card);
            return zone.isPublic() || zone.isVisibleByOwner() && (_all || _viewer.equals(card.getOwner()));
        }

        private void check(PhysicalCard card, GameState state) {
            GameEvent event = _last;
            _last = null;
            if (event == null || event.getBlueprintId() == null)
                return;
            _cards++;
            // An Interrupt being played is in no zone yet, and everybody sees it
            if (event.getType() == GameEvent.Type.CAC && card.getZone() == Zone.VOID)
                return;
            boolean front = !GameUtils.isGenericCardBack(event.getBlueprintId());
            if (!front)
                _hidden++;
            if (front && !maySee(card))
                _leaks.add(event.getType() + " of a card in " + card.getZone());
            if (front && card.getZone() != null && card.getZone().isFaceDown() && card.getZone() != Zone.STACKED_FACE_DOWN
                    && GameUtils.isGenericCardBack(card.getBlueprintId(state, false)))
                _leaks.add(event.getType() + " of a face-down card in " + card.getZone());
        }

        @Override
        public void cardCreated(PhysicalCard card, GameState state, boolean restoreSnapshot) {
            super.cardCreated(card, state, restoreSnapshot);
            check(card, state);
        }

        @Override
        public void cardReplaced(PhysicalCard card, GameState state) {
            super.cardReplaced(card, state);
            check(card, state);
        }

        @Override
        public void cardMoved(PhysicalCard card, GameState state) {
            super.cardMoved(card, state);
            check(card, state);
        }

        @Override
        public void cardRotated(PhysicalCard card, GameState state) {
            super.cardRotated(card, state);
            check(card, state);
        }

        @Override
        public void cardFlipped(PhysicalCard card, GameState state) {
            super.cardFlipped(card, state);
            check(card, state);
        }

        @Override
        public void cardTurnedOver(PhysicalCard card, GameState state) {
            super.cardTurnedOver(card, state);
            check(card, state);
        }

        @Override
        public void addToBattle(PhysicalCard card, GameState state) {
            super.addToBattle(card, state);
            check(card, state);
        }

        @Override
        public void removeFromBattle(PhysicalCard card, GameState state) {
            super.removeFromBattle(card, state);
            check(card, state);
        }

        @Override
        public void cardActivated(String player, PhysicalCard card, GameState state) {
            super.cardActivated(player, card, state);
            check(card, state);
        }

        @Override
        public void destinyDrawn(PhysicalCard card, GameState state, String text) {
            super.destinyDrawn(card, state, text);
            check(card, state);
        }

        @Override
        public void cardAffectedByCard(String player, PhysicalCard card, Collection<PhysicalCard> affected, GameState state) {
            super.cardAffectedByCard(player, card, affected, state);
            check(card, state);
        }
    }

    private static void play(SeatPlan.Mode mode, String pack, int seed) {
        Side[] sides = new Side[mode.getSeats()];
        for (int i = 0; i < sides.length; i++)
            sides[i] = i % 2 == 0 ? Side.DARK : Side.LIGHT;
        SeatsTable table = SeatsTable.withStockDecks(mode, pack, sides);
        table.state().setRandomSeed(seed);
        table.seatBots();
        CheckedChannel player = new CheckedChannel("p1"), watcher = new CheckedChannel("watcher");
        CheckedChannel publicView = new CheckedChannel("~public");
        // The all-hands view of a replay sees every card as its owner does, and never a face-down card face up
        CheckedChannel allHands = new CheckedChannel("~all", true);
        allHands.showingAllCards();
        table.game.addGameStateListener("p1", player);
        table.game.addGameStateListener("watcher", watcher);
        table.game.addGameStateListener("~public", publicView);
        table.game.addGameStateListener("~all", allHands);
        table.game.startGame();
        table.playUntil(() -> false, 3000);
        String game = mode.getId() + " " + pack + " " + seed;
        assertTrue(watcher._cards > 200 && watcher._hidden > 20, game + ": cards sent " + watcher._cards + ", hidden " + watcher._hidden);
        assertTrue(publicView._cards > 200, game + ": public cards sent " + publicView._cards);
        assertEquals(Set.of(), player._leaks, game);
        assertEquals(Set.of(), watcher._leaks, game);
        assertEquals(Set.of(), publicView._leaks, game);
        assertEquals(Set.of(), allHands._leaks, game);
        assertTrue(allHands._cards - allHands._hidden > publicView._cards - publicView._hidden, game + ": the all-hands view saw the hands face up");
        // Somebody who comes later gets the table as it is, by the same rule
        CheckedChannel late = new CheckedChannel("late");
        table.game.addGameStateListener("late", late);
        assertEquals(Set.of(), late._leaks, game);
    }

    @Test
    public void nobodyIsSentACardTheyMayNotSee() {
        //test1: two players, two kinds of decks; test2: four players
        play(SeatPlan.Mode.ONE_ON_ONE, "wc96", 1);
        play(SeatPlan.Mode.ONE_ON_ONE, "open40", 2);
        play(SeatPlan.Mode.FREE_FOR_ALL_4, "open40", 3);
    }
}
