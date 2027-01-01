package com.gempukku.swccgo.game.capture;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Remembers in memory how a running game came to be where it is: seed, decks and every answer, so that a {@link GameCapture}
 * can be made of it when something goes wrong. People are called by neutral names from the start; bots keep theirs.
 * It has its own lock, so it can be read while the game is stuck in an answer.
 */
public final class GameTape {
    private final GameSaveHeader _header;
    private final Map<String, String> _names;
    private final List<GameCapture.Move> _moves = new ArrayList<>();
    private GameCapture.Move _trying;
    private String _asked;

    /** @param header a new game's header, or that of a saved game that goes on; it is copied */
    public GameTape(GameSaveHeader header) {
        this(header, List.of());
    }

    /** @param moves what was played before a saved game went on */
    public GameTape(GameSaveHeader header, List<DecisionLog.Entry> moves) {
        List<String> players = new ArrayList<>();
        for (GameSaveHeader.Seat seat : header.seats)
            players.add(seat.playerId);
        _names = neutralNames(players);
        _header = new GameSaveHeader();
        _header.gameId = header.gameId;
        _header.formatCode = header.formatCode;
        _header.gameSetup = header.gameSetup;
        _header.seed = header.seed;
        _header.startingCredits = header.startingCredits;
        _header.bonusAbilities = header.bonusAbilities;
        _header.buildCommit = header.buildCommit;
        _header.createdAt = header.createdAt;
        _header.mode = header.mode;
        // The same table, whose house answers keep coming in; the computer's seats keep their names
        _header.table = header.table;
        for (GameSaveHeader.Seat seat : header.seats) {
            GameSaveHeader.Seat copy = new GameSaveHeader.Seat();
            copy.playerId = copy.displayName = _names.get(seat.playerId);
            copy.bot = seat.bot;
            copy.deckName = "Deck";
            copy.cards.addAll(seat.cards);
            copy.cardsOutsideDeck.addAll(seat.cardsOutsideDeck);
            copy.deckHash = seat.deckHash;
            copy.side = seat.side;
            _header.seats.add(copy);
        }
        for (DecisionLog.Entry move : moves)
            _moves.add(new GameCapture.Move(renamed(move.player()), neutral(move.answer()), null));
    }

    /**
     * Neutral names that stand in the same order as the real ones, sorted and in a HashMap or HashSet of up to 256 places: the
     * engine keeps maps by name and sorts by it in places, and a game played again must take the same course.
     */
    static Map<String, String> neutralNames(Collection<String> players) {
        Map<String, String> names = new LinkedHashMap<>();
        for (String player : players)
            names.put(player, player);
        // Bots keep their names, which start with "~" and so sort after all the others
        char letter = 'A';
        for (String player : new TreeSet<>(players)) {
            if (Player.isBot(player))
                continue;
            String neutral = "Player" + letter++;
            int number = 0;
            while (place(neutral + number) != place(player))
                number++;
            names.put(player, neutral + number);
        }
        return names;
    }

    /** What a HashMap goes by. */
    private static int place(String name) {
        int hash = name.hashCode();
        return (hash ^ (hash >>> 16)) & 255;
    }

    /** The name in a move, with its mark ({@link DecisionLog.Mark}) if it has one. */
    private String renamed(String player) {
        DecisionLog.Mark mark = DecisionLog.Mark.in(player);
        if (mark == null)
            return _names.getOrDefault(player, player);
        String name = mark.playerIn(player);
        return mark.of(_names.getOrDefault(name, name));
    }

    /** A text without the names of the people in this game. */
    private String neutral(String text) {
        if (text == null)
            return null;
        for (Map.Entry<String, String> name : _names.entrySet())
            if (!name.getKey().equals(name.getValue()) && name.getKey().length() > 1)
                text = text.replace(name.getKey(), name.getValue());
        return text;
    }

    /** This answer is about to be given to the engine. If it fails, this is what it failed on. */
    public synchronized void trying(String player, String answer, AwaitingDecision question) {
        _trying = new GameCapture.Move(renamed(player), neutral(answer), question == null ? null : GameCapture.fingerprint(question));
        _asked = question == null ? null : neutral(question.getText());
    }

    /** The answer was carried out, and the game has run on to its next question. */
    public synchronized void answered(String player, String answer) {
        _moves.add(new GameCapture.Move(renamed(player), neutral(answer), _trying == null ? null : _trying.question()));
        _trying = null;
        _asked = null;
    }

    /** The answer was refused; the same question is asked again. */
    public synchronized void refused() {
        _trying = null;
        _asked = null;
    }

    public GameCapture capture(String id, String kind, long time, Throwable failure) {
        return capture(id, kind, time, failure, null);
    }

    /**
     * @param failure null when nobody knows of an error, only of a problem
     * @param moment  the place in the log that a player's report is about, or null
     */
    public synchronized GameCapture capture(String id, String kind, long time, Throwable failure, String moment) {
        GameCapture.Failure error = failure == null ? null : GameCapture.Failure.of(failure);
        if (error != null)
            error = new GameCapture.Failure(error.type(), neutral(error.message()), error.where(), error.line(), error.stack());
        return new GameCapture(id, kind, time, _header.gameId, _header, List.copyOf(_moves), _trying, _asked, error, neutral(moment));
    }
}
