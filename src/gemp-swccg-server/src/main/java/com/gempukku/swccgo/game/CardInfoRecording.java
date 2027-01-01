package com.gempukku.swccgo.game;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Writes the card info of the cards on table into the replays of a game, so that the inspector says in a replay what it said
 * in the game: values, what changes them, where the card is. Each time the game waits for an answer, the infos that
 * changed since the last time are added.
 * <p>
 * All replays get the same: what somebody watching the game may know ({@link CardInfoText#hidesIdentity}). So a replay never
 * says more than its player could have looked up at that moment. Cards in a hand have no info.
 */
final class CardInfoRecording {
    private static final Logger LOG = LogManager.getLogger(CardInfoRecording.class);
    private static final Set<GameEvent.Type> SAYS_NOTHING_OF_THE_TABLE = EnumSet.of(GameEvent.Type.D, GameEvent.Type.CI,
            GameEvent.Type.W, GameEvent.Type.WF, GameEvent.Type.PS, GameEvent.Type.ACH);
    /** The name of nobody at the table. */
    static final String EVERYBODY = "";

    private final Supplier<Collection<PhysicalCard>> _cards;
    private final IntFunction<String> _info;
    private final UnaryOperator<Supplier<List<GameEvent>>> _together;
    private final Map<Integer, String> _written = new HashMap<>();
    private AwaitingDecision _moment;
    private boolean _somethingHappened = true;
    private List<GameEvent> _changes = List.of();
    private boolean _broken;

    CardInfoRecording(SwccgGameMediator game) {
        this(() -> cardsOnTable(game.getSwccgGame()), cardId -> game.cardInfoFor(EVERYBODY, cardId),
                infos -> () -> game.getSwccgGame().getModifiersQuerying().withQueryCache(infos));
    }

    CardInfoRecording(Supplier<Collection<PhysicalCard>> cards, IntFunction<String> info) {
        this(cards, info, infos -> infos);
    }

    /** @param together computes the infos of all cards at once: what one card asked the others need not work out again */
    private CardInfoRecording(Supplier<Collection<PhysicalCard>> cards, IntFunction<String> info, UnaryOperator<Supplier<List<GameEvent>>> together) {
        _cards = cards;
        _info = info;
        _together = together;
    }

    private static Collection<PhysicalCard> cardsOnTable(SwccgGame game) {
        List<PhysicalCard> cards = new ArrayList<>(Filters.filterAllOnTable(game, Filters.any));
        for (PhysicalCard card : List.copyOf(cards))
            cards.addAll(game.getGameState().getStackedCards(card));
        return cards;
    }

    /** The replay of one player, to be added to the game as a listener. */
    GameCommunicationChannel channelFor(String player) {
        return new GameCommunicationChannel(player, 0) {
            @Override
            public void decisionRequired(String playerId, AwaitingDecision decision) {
                changesAt(decision).forEach(this::appendEvent);
                super.decisionRequired(playerId, decision);
            }

            @Override
            protected synchronized void appendEvent(GameEvent event) {
                heard(event);
                super.appendEvent(event);
            }
        };
    }

    /** What happens in the game, as each replay hears it. */
    synchronized void heard(GameEvent event) {
        // The table is sent anew, at the start and after going back
        if (event.getType() == GameEvent.Type.P) {
            _written.clear();
            _moment = null;
        }
        if (!SAYS_NOTHING_OF_THE_TABLE.contains(event.getType()))
            _somethingHappened = true;
    }

    /** Every replay of the game asks once for each decision, and gets the same. */
    synchronized List<GameEvent> changesAt(AwaitingDecision decision) {
        if (_broken || decision == _moment)
            return _broken ? List.of() : _changes;
        _moment = decision;
        List<GameEvent> changes = List.of();
        // Most questions follow another at once ("Optional responses", passed): then nobody saw anything change
        if (!_somethingHappened)
            return _changes = changes;
        _somethingHappened = false;
        try {
            changes = _together.apply(this::changes).get();
        } catch (RuntimeException exp) {
            // A replay without card infos is still a replay; the game goes on
            LOG.error("No more card infos in the replays of this game", exp);
            _broken = true;
        }
        _changes = changes;
        return changes;
    }

    private List<GameEvent> changes() {
        List<GameEvent> changes = new ArrayList<>();
        for (PhysicalCard card : _cards.get()) {
            String info = _info.apply(card.getCardId());
            if (!info.isEmpty() && !info.equals(_written.put(card.getCardId(), info)))
                changes.add(new GameEvent(GameEvent.Type.CI).cardInfo(card.getCardId(), info));
        }
        return changes;
    }
}
