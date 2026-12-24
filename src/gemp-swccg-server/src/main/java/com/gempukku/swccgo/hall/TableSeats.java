package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The seats of a waiting table for more than two players (docs/multiplayer.md): in turn order, each open, a person's
 * or a bot's. Seats are counted from 0 here and shown from 1. Not thread safe; the hall lock guards it.
 */
public final class TableSeats {
    /** One seat; never changes. An open seat has no player. */
    public static final class Seat {
        private final String _playerId;
        private final SwccgDeck _deck;
        private final Side _deckSide;
        private final String _botSkill;

        private Seat(String playerId, SwccgDeck deck, Side deckSide, String botSkill) {
            _playerId = playerId;
            _deck = deck;
            _deckSide = deckSide;
            _botSkill = botSkill;
        }

        public boolean isOpen() { return _playerId == null; }
        public boolean isBot() { return _botSkill != null; }
        public boolean isPerson() { return !isOpen() && !isBot(); }
        public String getPlayerId() { return _playerId; }
        public SwccgDeck getDeck() { return _deck; }
        public Side getDeckSide() { return _deckSide; }
        /** BEGINNER, ADVANCED or RANDO; null for a person or an open seat. */
        public String getBotSkill() { return _botSkill; }
    }

    private static final Seat OPEN = new Seat(null, null, null, null);

    private final SeatPlan.Mode _mode;
    private final boolean _anySide;
    private final boolean _noDuplicates;
    private final SwccgCardBlueprintLibrary _library;
    private final Seat[] _seats;
    private String _host;
    /** People the host took out, with that host's name. They can't sit down here again. */
    private final Map<String, String> _removed = new LinkedHashMap<>();

    /**
     * @param anySide      with two teams, whether a seat takes a deck of either side ("Deck: same side allowed")
     * @param noDuplicates whether teammates may not share a unique card or an Objective
     */
    public TableSeats(SeatPlan.Mode mode, boolean anySide, boolean noDuplicates, SwccgCardBlueprintLibrary library) {
        _mode = mode;
        _anySide = anySide || mode.getTeams() != 2;
        _noDuplicates = noDuplicates && mode.isTeams();
        _library = library;
        _seats = new Seat[mode.getSeats()];
        Arrays.fill(_seats, OPEN);
    }

    public SeatPlan.Mode getMode() { return _mode; }
    public boolean isNoDuplicates() { return _noDuplicates; }
    public int size() { return _seats.length; }
    public Seat get(int index) { return _seats[index]; }

    /** The person who may add bots and press Start; null when nobody sits here. */
    public String getHost() { return _host; }

    public boolean isHost(String playerId) { return _host != null && _host.equals(playerId); }

    /** The usual deck side of a seat with two teams (odd seats Dark, even seats Light); null when every player is alone or with three teams. */
    public Side getUsualSide(int index) {
        return _mode.getTeams() != 2 ? null : _mode.teamOf(index) == 0 ? Side.DARK : Side.LIGHT;
    }

    /** The only deck side a seat takes, or null when it takes both. */
    public Side getRequiredSide(int index) {
        return _anySide ? null : getUsualSide(index);
    }

    public int indexOf(String playerId) {
        for (int i = 0; i < _seats.length; i++)
            if (!_seats[i].isOpen() && _seats[i].getPlayerId().equals(playerId))
                return i;
        return -1;
    }

    /** The first open seat for a deck of this side: a seat where that side is usual if there is one, else any that takes it; -1 if none. */
    public int firstOpenFor(Side side) {
        int other = -1;
        for (int i = 0; i < _seats.length; i++) {
            if (!_seats[i].isOpen() || (getRequiredSide(i) != null && getRequiredSide(i) != side))
                continue;
            if (getUsualSide(i) == null || getUsualSide(i) == side)
                return i;
            if (other < 0)
                other = i;
        }
        return other;
    }

    public int countTaken() {
        int taken = 0;
        for (Seat seat : _seats)
            if (!seat.isOpen())
                taken++;
        return taken;
    }

    public boolean isFull() { return countTaken() == _seats.length; }

    public boolean hasBot() {
        for (Seat seat : _seats)
            if (seat.isBot())
                return true;
        return false;
    }

    /** The people here, in seat order; never a bot. */
    public List<String> getPeople() {
        List<String> people = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat.isPerson())
                people.add(seat.getPlayerId());
        return people;
    }

    /** Everyone seated, people and bots, in seat order. */
    public List<SwccgGameParticipant> getParticipants() {
        List<SwccgGameParticipant> participants = new ArrayList<>();
        for (Seat seat : _seats)
            if (!seat.isOpen())
                participants.add(new SwccgGameParticipant(seat.getPlayerId(), seat.getDeck()));
        return participants;
    }

    /** Bot player id to skill, in seat order. */
    public Map<String, String> getBots() {
        Map<String, String> bots = new LinkedHashMap<>();
        for (Seat seat : _seats)
            if (seat.isBot())
                bots.put(seat.getPlayerId(), seat.getBotSkill());
        return bots;
    }

    /**
     * Seats a person, or moves them (or gives them another deck) when they already sit here. The first person seated
     * is the host.
     */
    public void seatPerson(int index, String playerId, SwccgDeck deck) throws HallException {
        checkIndex(index);
        int own = indexOf(playerId);
        if (!_seats[index].isOpen() && own != index)
            throw new HallException("Seat " + (index + 1) + " is taken. Choose an open seat.");
        put(index, own, new Seat(playerId, deck, deck.getSide(_library), null));
        if (_host == null)
            _host = playerId;
    }

    /**
     * Puts a bot in an open seat, or replaces the bot in it. A second bot of the same skill gets a number (see
     * {@link BotIds#nextId}).
     */
    public String seatBot(int index, String skill, SwccgDeck deck) throws HallException {
        checkIndex(index);
        if (_seats[index].isPerson())
            throw new HallException("Seat " + (index + 1) + " is taken. Choose an open seat.");
        List<String> others = new ArrayList<>();
        for (int i = 0; i < _seats.length; i++)
            if (i != index && !_seats[i].isOpen())
                others.add(_seats[i].getPlayerId());
        String id = BotIds.nextId(skill, others);
        put(index, index, new Seat(id, deck, deck.getSide(_library), BotIds.normalizeSkill(skill)));
        return id;
    }

    public void removeBot(int index) throws HallException {
        checkIndex(index);
        if (!_seats[index].isBot())
            throw new HallException("There is no bot in seat " + (index + 1) + ".");
        _seats[index] = OPEN;
    }

    /**
     * The host takes another person out of their seat, for good.
     * @return who it was
     */
    public String removePersonForHost(int index) throws HallException {
        checkIndex(index);
        if (!_seats[index].isPerson())
            throw new HallException("Nobody sits in seat " + (index + 1) + ".");
        String person = _seats[index].getPlayerId();
        if (isHost(person))
            throw new HallException("You can't remove yourself. Leave the table instead.");
        removePerson(person);
        _removed.put(person, _host);
        return person;
    }

    /** The host who took this person out, or null. */
    public String getRemovedBy(String playerId) {
        return _removed.get(playerId);
    }

    /** Frees a person's seat. A leaving host hands the table to the next person in seat order. */
    public void removePerson(String playerId) {
        int own = indexOf(playerId);
        if (own < 0 || !_seats[own].isPerson())
            return;
        _seats[own] = OPEN;
        if (!playerId.equals(_host))
            return;
        _host = null;
        for (int step = 1; step < _seats.length && _host == null; step++) {
            Seat next = _seats[(own + step) % _seats.length];
            if (next.isPerson())
                _host = next.getPlayerId();
        }
    }

    /** Who sits where right now, to go back to with {@link #restore} when a start fails. */
    Object[] save() {
        return new Object[]{_seats.clone(), _host};
    }

    void restore(Object[] saved) {
        System.arraycopy((Seat[]) saved[0], 0, _seats, 0, _seats.length);
        _host = (String) saved[1];
    }

    /** The seat plan the engine plays. Every seat must be filled. */
    public SeatPlan toPlan() {
        List<String> players = new ArrayList<>();
        List<Side> sides = new ArrayList<>();
        for (Seat seat : _seats) {
            players.add(seat.getPlayerId());
            sides.add(seat.getDeckSide());
        }
        return SeatPlan.of(_mode, players, sides);
    }

    private void checkIndex(int index) throws HallException {
        if (index < 0 || index >= _seats.length)
            throw new HallException("This table has seats 1 to " + _seats.length + ".");
    }

    /** Checks the deck for the seat, then sits {@code seat} there and frees {@code from}. */
    private void put(int index, int from, Seat seat) throws HallException {
        if (seat.getDeckSide() == null)
            throw new HallException("Choose a deck that is all Dark Side or all Light Side.");
        Side required = getRequiredSide(index);
        if (required != null && required != seat.getDeckSide())
            throw new HallException("Seat " + (index + 1) + " needs a " + required.getHumanReadable() + " Side deck.");
        if (_noDuplicates)
            for (int i = 0; i < _seats.length; i++)
                if (i != index && i != from && !_seats[i].isOpen() && _mode.teamOf(i) == _mode.teamOf(index))
                    checkDuplicates(seat, _seats[i]);
        if (from >= 0)
            _seats[from] = OPEN;
        _seats[index] = seat;
    }

    private void checkDuplicates(Seat seat, Seat teammate) throws HallException {
        Map<String, String> mine = limitedTitles(seat.getDeck());
        for (Map.Entry<String, String> theirs : limitedTitles(teammate.getDeck()).entrySet())
            if (mine.containsKey(theirs.getKey()))
                throw new HallException("No duplicates in a team: " + theirs.getValue() + " is also in the deck of "
                        + teammate.getPlayerId() + ". Choose another deck.");
    }

    /**
     * What teammates may not both bring: a unique card, by title (each title of a combo card) and by persona (two
     * different Darth Vader cards are both Darth Vader), and an Objective. Locations and Defensive Shields don't count.
     * @return what is compared, to how it is named to the player
     */
    private Map<String, String> limitedTitles(SwccgDeck deck) {
        Map<String, String> titles = new LinkedHashMap<>();
        List<String> cards = new ArrayList<>(deck.getCards());
        cards.addAll(deck.getCardsOutsideDeck());
        for (String blueprintId : cards) {
            SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(blueprintId);
            if (card == null || card.getCardCategory() == CardCategory.LOCATION || card.getCardCategory() == CardCategory.DEFENSIVE_SHIELD)
                continue;
            if (card.getUniqueness() != Uniqueness.UNIQUE && card.getCardCategory() != CardCategory.OBJECTIVE)
                continue;
            for (String title : card.getTitles())
                titles.put(title.toLowerCase(Locale.ROOT), title);
            for (Persona persona : card.getPersonas())
                titles.put("persona " + persona.name(), persona.getHumanReadable());
        }
        return titles;
    }
}
