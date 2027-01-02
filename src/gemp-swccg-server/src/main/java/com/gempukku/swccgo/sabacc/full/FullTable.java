package com.gempukku.swccgo.sabacc.full;

import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.crowd.CrowdTable;
import com.gempukku.swccgo.sabacc.SabaccDealers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * A sabacc table for up to eight (#91). Everybody has points and a house deck of their own. Each hand one of them, in
 * turn, names the bet and everybody puts it in. Two cards each; then, around the table, draw one or pass, and a pass is
 * final. When all have passed the hands are turned over together: closest to 11 wins (if all are over, the lowest), fewer
 * cards win a tie, and 11 with the first two cards is a perfect sabacc, which ends the hand at once and pays double.
 *
 * <p>The house's own dealer stands at the head of the table: they deal and talk, and do not play. People come and go between
 * hands; gamblers of the house keep seats warm and get up for them. Everybody has a face of the sabacc dealers' cast, and
 * nobody the same as another; people may choose theirs. The table has no clock
 * of its own: {@link #tick} moves it on whenever somebody looks. Everything takes the time as a parameter.</p>
 *
 * <p>The same seed and the same steps at the same times make the same table again. Each step that changed something goes to
 * the {@link CrowdTable.Keeper}, and {@link #again} repeats it (#1902, FullTableRecords).</p>
 */
public final class FullTable implements CrowdTable {
    public static final int SEATS = 8;
    public static final int POINTS = 100;
    static final int MOST_CARDS = 6;
    /** How long a person may think about a bet and about a card. */
    static final long BET_MS = 45_000, DRAW_MS = 45_000;
    /** The hands lie open this long before the next bet can be named by the clock or by the house: longer the more there are. */
    static final long LOOK_MS = 5_000, LOOK_HAND_MS = 450, LOOK_MANY_MS = 1_500;
    /**
     * The gamblers of the house think all at the same time, each from their cards on: this long, shorter when no person
     * plays on. After a person they wait a moment, so that one sees what the person did.
     */
    static final long HOUSE_MS = 1_300, HOUSE_ALONE_MS = 800, HOUSE_BEAT_MS = 400;
    /** A person whose page has not asked for this long is gone. */
    static final long AWAY_MS = 150_000;
    /** A person who let the time run out this often in a row is asked to get up. */
    static final int MOST_MISSED = 3;
    /** What is said can be read this long, and after a hand for as long as the hands lie open. */
    private static final long SAYS_MS = 6_000;
    /** A bet of at least this part of what the bettor has is a big one. */
    private static final int BIG_BET_PART = 4;
    /** So many wins in a row are worth a word. */
    private static final int STREAK = 3;
    /** Pictures that do not work small at a table: no face to see, or too dark. */
    private static final Set<String> NOT_CAST = Set.of("cc-technician", "ootoo", "tiree");

    public enum Phase {WAITING, BET, DRAW}

    /** Stands for the clock in the steps: the house played, or somebody's time ran out. No name holds a "!". */
    static final String CLOCK = "!clock";

    /** What somebody has won or lost here in all, and how many hands they played. */
    record Standing(String name, boolean house, String deck, int net, int hands) {
    }

    /** Somebody at the table. */
    static final class Seat {
        final int number;
        final String name;
        /** The house's gambler who sits here, or null for a person. */
        final SabaccDealers.Dealer house;
        SabaccDealers.Dealer face;
        int points = POINTS;
        int bought = POINTS;
        long seen;
        int missed;
        boolean in;
        boolean passed;
        boolean leaving;
        int stake;
        /** Hands won in a row, shared ones too. */
        int streak;
        int hands;
        /** Since when a gambler of the house has thought about the next card. */
        long thinks;
        final List<SabaccValues.Card> hand = new ArrayList<>();
        final List<SabaccValues.Card> shoe = new ArrayList<>();
        Shown shown;
        Map<String, Object> says;

        Seat(int number, String name, SabaccDealers.Dealer house, SabaccDealers.Dealer face, long now) {
            this.number = number;
            this.name = name;
            this.house = house;
            this.face = face;
            seen = now;
        }
    }

    /** How a seat's last hand ended, open to all. */
    record Shown(List<SabaccValues.Card> cards, int[] values, int total, boolean perfect, boolean won, int change) {
    }

    private final String _code;
    private final SabaccValues _values;
    private final boolean _open;
    /** The cards, the gamblers and their bets; and apart from it what is said, so that new lines do not change the game. */
    private final Random _random, _talk;
    private final Seat[] _seats = new Seat[SEATS];
    private final List<String> _log = new ArrayList<>();
    /** The faces people had here, by their name: theirs again when they sit down again. */
    private final Map<String, SabaccDealers.Dealer> _faces = new HashMap<>();
    private String _host;
    private Phase _phase = Phase.WAITING;
    private int _hand;
    private int _bet;
    private int _bettor = -1;
    private int _turn = -1;
    private long _since;
    /** The last one to draw or pass was a person. */
    private boolean _afterPerson;
    private long _handEnded;
    private long _look;
    private Map<String, Object> _dealerSays;
    private Map<String, Object> _last;
    private long _lastPerson;
    private String _result;
    private int _version = 1;
    private final Map<String, Standing> _gone = new LinkedHashMap<>();
    private Keeper _keeper;
    private long _at;

    /** @param open listed for everybody, not only for those with the link */
    FullTable(String code, SabaccValues values, String host, boolean open, int gamblers, Random random, long now) {
        _code = code;
        _values = values;
        _open = open;
        _random = random;
        _talk = new Random(random.nextLong());
        _host = host;
        _lastPerson = _at = now;
        sitDown(host, now);
        for (int i = 0; i < gamblers; i++)
            seatGambler(now);
        dealerSays("open", now);
        goOn(now);
    }

    @Override
    public String code() {
        return _code;
    }

    public boolean isOpen() {
        return _open;
    }

    public synchronized String host() {
        return _host;
    }

    /** The dealer of this table, who does not play. */
    public SabaccDealers.Dealer house() {
        return _values.dealer();
    }

    // ---- the record

    @Override
    public synchronized void keepIn(Keeper keeper) {
        _keeper = keeper;
    }

    private void kept(String who, String what, long now) {
        _at = now;
        if (_keeper != null)
            _keeper.played(this, who, what + " " + now);
    }

    /**
     * Repeats a step that was kept. Nobody is sent away for being away here: that was a step of its own.
     * @throws IllegalStateException when the table is not where it was then
     */
    @Override
    public synchronized void again(String who, String what) {
        String[] words = what.split(" ");
        long now = Long.parseLong(words[words.length - 1]);
        int version = _version;
        boolean done = true;
        switch (words[0]) {
            case "tick" -> {
                moveOn(now);
                done = _version != version;
            }
            case "back" -> back(now);
            case "sit" -> done = sit(who, now) != null;
            case "leave" -> {
                done = seatOf(who) != null;
                leave(who, now);
            }
            case "bet" -> done = bet(who, Integer.parseInt(words[1]), now);
            case "draw" -> done = draw(who, true, now);
            case "pass" -> done = draw(who, false, now);
            case "buyBack" -> done = buyBack(who, now);
            case "come" -> done = gambler(who, true, now);
            case "go" -> done = gambler(who, false, now);
            case "face" -> done = chooseFace(who, words[1]);
            default -> throw new IllegalStateException("Nobody knows the step " + what);
        }
        if (!done)
            throw new IllegalStateException(who + " can't do this now: " + what);
        _at = now;
    }

    /** The server was away: whoever is up has all their time again, and nobody was gone. */
    @Override
    public synchronized void back(long now) {
        _since = now;
        for (Seat seat : _seats)
            if (seat != null)
                seat.seen = seat.thinks = now;
        _lastPerson = now;
        changed();
        kept(CLOCK, "back", now);
    }

    /** Short for where the table is: two tables with the same one play on alike. */
    @Override
    public synchronized String hash() {
        StringBuilder text = new StringBuilder().append(_phase).append(' ').append(_hand).append(' ').append(_bet).append(' ').append(_bettor).append(' ')
                .append(_turn).append(' ').append(_host).append('\n');
        for (Seat seat : _seats)
            if (seat != null) {
                text.append(seat.number).append(' ').append(seat.name).append(' ').append(seat.points).append(' ').append(seat.bought).append(' ')
                        .append(seat.stake).append(' ').append(seat.missed).append(' ').append(seat.in).append(seat.passed).append(seat.leaving);
                seat.hand.forEach(card -> text.append(' ').append(card.blueprintId()));
                text.append(" |");
                seat.shoe.forEach(card -> text.append(' ').append(card.blueprintId()));
                text.append('\n');
            }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.toString().getBytes(StandardCharsets.UTF_8)), 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Everybody who ever sat here, in the order they came, people and gamblers of the house. */
    synchronized List<Standing> standings() {
        Map<String, Standing> all = new LinkedHashMap<>(_gone);
        for (Seat seat : _seats)
            if (seat != null)
                count(all, seat);
        return new ArrayList<>(all.values());
    }

    private void count(Map<String, Standing> all, Seat seat) {
        Standing before = all.get(seat.name);
        all.put(seat.name, new Standing(seat.name, seat.house != null, house().getName() + "'s deck", seat.points - seat.bought + (before == null ? 0 : before.net),
                seat.hands + (before == null ? 0 : before.hands)));
    }

    /** The seat is free now; what its player won or lost stays known. */
    private void free(Seat seat) {
        count(_gone, seat);
        _seats[seat.number] = null;
    }

    /**
     * The table for a replay: as anybody may see it, and apart from that what only each seat knows, by seat number.
     * For a table that is over.
     */
    @Override
    public synchronized Map<String, Object> frame() {
        Map<String, Object> view = look(null, _at);
        view.remove("me");
        view.remove("seconds");
        view.remove("log"); // the page does not show it
        Map<String, Object> own = new LinkedHashMap<>();
        for (Seat seat : _seats)
            if (seat != null)
                own.put(String.valueOf(seat.number), own(seat));
        Map<String, Object> frame = new LinkedHashMap<>();
        frame.put("at", _at);
        frame.put("view", view);
        frame.put("own", own);
        return frame;
    }

    // ---- coming and going

    /** Sits this person down, or finds their seat. Null when the table is full of people. */
    public synchronized Integer sit(String name, long now) {
        Seat mine = seatOf(name);
        boolean sits = mine != null && !mine.leaving;
        Integer number = sitDown(name, now);
        if (number != null && !sits)
            kept(name, "sit", now);
        return number;
    }

    private Integer sitDown(String name, long now) {
        Seat mine = seatOf(name);
        if (mine != null) {
            mine.leaving = false;
            mine.seen = now;
            return mine.number;
        }
        int free = freeSeat();
        boolean wasTurn = false;
        if (free < 0) {
            // a gambler of the house gets up, one without cards if there is any; what they had bet is the house's loss
            Seat gambler = null;
            for (Seat seat : _seats)
                if (seat != null && seat.house != null && (gambler == null || gambler.in && !seat.in))
                    gambler = seat;
            if (gambler == null)
                return null;
            wasTurn = _phase == Phase.BET && _bettor == gambler.number || _phase == Phase.DRAW && _turn == gambler.number;
            free(gambler);
            free = gambler.number;
        }
        _seats[free] = new Seat(free, name, null, faceOf(name), now);
        changed();
        log(name + " sits down.");
        if (_host == null)
            _host = name;
        if (wasTurn && _phase == Phase.DRAW)
            nextTurn(now);
        else if (wasTurn)
            _since = now;
        goOn(now);
        return free;
    }

    /** Gets up. In the middle of a hand the bet stays on the table, and the seat is free when the hand is over. */
    public synchronized void leave(String name, long now) {
        Seat seat = seatOf(name);
        if (seat == null || seat.leaving)
            return;
        getUp(seat, now);
        kept(name, "leave", now);
    }

    private void getUp(Seat seat, long now) {
        String name = seat.name;
        log(name + " gets up" + (seat.points > seat.bought ? ", " + (seat.points - seat.bought) + " ahead." : "."));
        seat.leaving = true;
        seat.passed = true;
        if (name.equals(_host)) {
            _host = null;
            for (Seat other : _seats)
                if (_host == null && other != null && other.house == null && !other.leaving)
                    _host = other.name;
        }
        changed();
        if (!(seat.in && _phase == Phase.DRAW))
            free(seat);
        if (_phase == Phase.BET && _bettor == seat.number)
            nextHand(now);
        else if (_phase == Phase.DRAW && _turn == seat.number)
            nextTurn(now);
        goOn(now);
    }

    /** The host asks a gambler of the house to the table, or sends one away. */
    public synchronized boolean gambler(String name, boolean come, long now) {
        if (!name.equals(_host))
            return false;
        if (come) {
            if (freeSeat() < 0)
                return false;
            seatGambler(now);
        } else {
            Seat last = null;
            for (Seat seat : _seats)
                if (seat != null && seat.house != null && !seat.leaving)
                    last = seat;
            if (last == null)
                return false;
            last.leaving = true;
            last.passed = true;
            if (!(last.in && _phase == Phase.DRAW))
                free(last);
            if (_phase == Phase.BET && _bettor == last.number)
                nextHand(now);
            else if (_phase == Phase.DRAW && _turn == last.number)
                nextTurn(now);
        }
        changed();
        goOn(now);
        kept(name, come ? "come" : "go", now);
        return true;
    }

    private void seatGambler(long now) {
        int free = freeSeat();
        SabaccDealers.Dealer who = freeFace();
        if (free < 0 || who == null)
            return;
        _seats[free] = new Seat(free, who.getName(), who, who, now);
        changed();
    }

    // ---- faces

    /** Everybody who may sit here or lend a person their face: the house's kind of sabacc first, never the dealer nor a namesake. */
    private List<SabaccDealers.Dealer> cast() {
        List<SabaccDealers.Dealer> cast = new ArrayList<>();
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().everyone())
            if (!NOT_CAST.contains(dealer.getId()) && !isSame(dealer, house()))
                cast.add(dealer);
        cast.sort(Comparator.comparing(dealer -> dealer.getVariant() != house().getVariant()));
        return cast;
    }

    private static boolean isSame(SabaccDealers.Dealer one, SabaccDealers.Dealer other) {
        return one.getId().equals(other.getId()) || one.getName().equals(other.getName()) || one.getArt().equals(other.getArt());
    }

    /** Whether somebody at the table, other than this one, has this face or this name. */
    private boolean isTaken(SabaccDealers.Dealer face, Seat butFor) {
        for (Seat seat : _seats)
            if (seat != null && seat != butFor && seat.face != null && isSame(seat.face, face))
                return true;
        return false;
    }

    /** A face nobody at the table has, if possible not one that somebody who got up may come back for. */
    private SabaccDealers.Dealer freeFace() {
        List<SabaccDealers.Dealer> cast = cast();
        Collections.shuffle(cast, _random);
        cast.sort(Comparator.comparing((SabaccDealers.Dealer face) -> _faces.containsValue(face)).thenComparing(face -> face.getVariant() != house().getVariant()));
        for (SabaccDealers.Dealer face : cast)
            if (!isTaken(face, null))
                return face;
        return null;
    }

    /** The face this person had here before, or a new one. */
    private SabaccDealers.Dealer faceOf(String name) {
        SabaccDealers.Dealer face = _faces.get(name);
        if (face == null || isTaken(face, null))
            face = freeFace();
        if (face != null)
            _faces.put(name, face);
        return face;
    }

    /** The faces to choose from, always in the same order; taken: somebody else at the table has it. */
    public synchronized List<Map<String, Object>> faces(String viewer) {
        Seat mine = seatOf(viewer);
        List<Map<String, Object>> faces = new ArrayList<>();
        for (SabaccDealers.Dealer dealer : cast()) {
            Map<String, Object> face = face(dealer);
            face.put("taken", isTaken(dealer, mine));
            faces.add(face);
        }
        return faces;
    }

    /** This person takes another face; false when somebody has it. */
    public synchronized boolean chooseFace(String name, String id) {
        Seat seat = seatOf(name);
        if (seat == null)
            return false;
        for (SabaccDealers.Dealer face : cast())
            if (face.getId().equals(id) && !isTaken(face, seat)) {
                seat.face = face;
                _faces.put(name, face);
                changed();
                kept(name, "face " + id, _at);
                return true;
            }
        return false;
    }

    private static Map<String, Object> face(SabaccDealers.Dealer dealer) {
        Map<String, Object> face = new LinkedHashMap<>();
        face.put("id", dealer.getId());
        face.put("name", dealer.getName());
        face.put("portrait", portrait(dealer));
        return face;
    }

    private static String portrait(SabaccDealers.Dealer dealer) {
        return dealer != null ? "images/sabacc/" + dealer.getArt() : null;
    }

    /** People spread out: the free seat with the most room beside it. */
    private int freeSeat() {
        int best = -1, room = -1;
        for (int i = 0; i < SEATS; i++) {
            if (_seats[i] != null)
                continue;
            int near = SEATS;
            for (int k = 0; k < SEATS; k++)
                if (_seats[k] != null)
                    near = Math.min(near, Math.min((i - k + SEATS) % SEATS, (k - i + SEATS) % SEATS));
            if (near > room) {
                room = near;
                best = i;
            }
        }
        return best;
    }

    synchronized Seat seatOf(String name) {
        for (Seat seat : _seats)
            if (seat != null && seat.house == null && seat.name.equals(name))
                return seat;
        return null;
    }

    public synchronized int people() {
        int people = 0;
        for (Seat seat : _seats)
            if (seat != null && seat.house == null && !seat.leaving)
                people++;
        return people;
    }

    /** Whether one more person could sit down. */
    public synchronized boolean hasRoom() {
        return people() < SEATS;
    }

    /** Nobody is left, and has not been for a while. */
    public synchronized boolean isDeserted(long now) {
        return people() == 0 && now - _lastPerson > AWAY_MS;
    }

    // ---- a hand

    /** What a person does when it is their turn; false when it is not. */
    public synchronized boolean bet(String name, int amount, long now) {
        Seat seat = seatOf(name);
        if (seat == null || _phase != Phase.BET || _bettor != seat.number || amount < 1 || amount > mostBet())
            return false;
        seat.missed = 0;
        deal(amount, now);
        kept(name, "bet " + amount, now);
        return true;
    }

    public synchronized boolean draw(String name, boolean another, long now) {
        Seat seat = seatOf(name);
        if (seat == null || _phase != Phase.DRAW || _turn != seat.number)
            return false;
        seat.missed = 0;
        act(seat, another, now);
        kept(name, another ? "draw" : "pass", now);
        return true;
    }

    /** Somebody out of points gets the same again. */
    public synchronized boolean buyBack(String name, long now) {
        Seat seat = seatOf(name);
        if (seat == null || seat.points > 0 || seat.in && _phase == Phase.DRAW)
            return false;
        seat.points += POINTS;
        seat.bought += POINTS;
        log(name + " is back with " + POINTS + " points.");
        changed();
        goOn(now);
        kept(name, "buyBack", now);
        return true;
    }

    /** Moves the table on to this moment. */
    public synchronized void tick(long now) {
        for (Seat seat : _seats)
            if (seat != null && seat.house == null && !seat.leaving && now - seat.seen > AWAY_MS)
                leave(seat.name, now);
        if (people() > 0)
            _lastPerson = now;
        else
            return; // the house does not play against itself
        int version = _version;
        moveOn(now);
        if (_version != version)
            kept(CLOCK, "tick", now);
    }

    /** The house plays, and whoever's time ran out is played for. */
    private void moveOn(long now) {
        for (int guard = 0; guard < 4 * SEATS * MOST_CARDS; guard++) {
            if (_phase == Phase.BET && _seats[_bettor] != null) {
                Seat seat = _seats[_bettor];
                long ready = betReady();
                if (seat.house != null && now >= ready + HOUSE_MS) {
                    int most = mostBet();
                    deal(Math.max(1, Math.min(most, new int[]{2, 5, 5, 10, 10, 15, 20}[_random.nextInt(7)])), Math.min(now, ready + HOUSE_MS));
                    continue;
                }
                if (seat.house == null && now >= ready + BET_MS) {
                    if (!missed(seat, now))
                        deal(Math.min(5, mostBet()), now);
                    continue;
                }
            } else if (_phase == Phase.DRAW && _turn >= 0) {
                Seat seat = _seats[_turn];
                long ready = seat.house != null ? houseReady(seat) : 0;
                if (seat.house != null && now >= ready) {
                    act(seat, wantsCard(seat), ready);
                    continue;
                }
                if (seat.house == null && now >= _since + DRAW_MS) {
                    if (!missed(seat, now))
                        act(seat, false, now);
                    continue;
                }
            }
            return;
        }
    }

    /** When the gambler of the house who is up has decided: with the others who sit before the next person, all in one moment. */
    private long houseReady(Seat seat) {
        boolean people = false;
        for (Seat other : _seats)
            people |= other != null && other.house == null && other.in && !other.passed;
        return Math.max(seat.thinks + (people ? HOUSE_MS : HOUSE_ALONE_MS), _since + (_afterPerson ? HOUSE_BEAT_MS : 0));
    }

    /** When the next bet can be named by the clock or by the house: everybody has seen the last hands. */
    private long betReady() {
        return Math.max(_since, _handEnded == 0 ? 0 : _handEnded + _look);
    }

    /** One more missed turn; true when it was one too many and the seat is free now. */
    private boolean missed(Seat seat, long now) {
        if (++seat.missed < MOST_MISSED)
            return false;
        getUp(seat, now);
        return true;
    }

    /** Starts the next hand when none is on and there are two to play it. */
    private void goOn(long now) {
        if (_phase == Phase.DRAW)
            return;
        if (ready() < 2) {
            if (_phase != Phase.WAITING) {
                _phase = Phase.WAITING;
                changed();
            }
        } else if (_phase == Phase.WAITING)
            nextHand(now);
    }

    private int ready() {
        int ready = 0;
        for (Seat seat : _seats)
            if (seat != null && !seat.leaving && seat.points > 0)
                ready++;
        return ready;
    }

    private void nextHand(long now) {
        for (Seat seat : _seats)
            if (seat != null) {
                if (seat.leaving)
                    free(seat);
                else if (seat.house != null && seat.points <= 0) {
                    seat.points += POINTS;
                    seat.bought += POINTS;
                }
            }
        _turn = -1;
        _since = now;
        changed();
        if (ready() < 2) {
            _phase = Phase.WAITING;
            return;
        }
        do
            _bettor = (_bettor + 1) % SEATS;
        while (_seats[_bettor] == null || _seats[_bettor].points <= 0);
        _phase = Phase.BET;
    }

    /** The bettor can't name more than they have, nor more than the second richest: nobody could answer it. */
    int mostBet() {
        int richest = 0;
        for (Seat seat : _seats)
            if (seat != null && seat.number != _bettor && !seat.leaving)
                richest = Math.max(richest, seat.points);
        return Math.max(1, Math.min(_seats[_bettor].points, richest));
    }

    private void deal(int bet, long now) {
        _bet = bet;
        _hand++;
        _phase = Phase.DRAW;
        _afterPerson = false;
        _result = null;
        log("Hand " + _hand + ": " + _seats[_bettor].name + " bets " + bet + ".");
        boolean perfect = false;
        for (Seat seat : _seats) {
            if (seat == null)
                continue;
            seat.shown = null;
            seat.hand.clear();
            seat.in = !seat.leaving && seat.points > 0;
            seat.thinks = now;
            seat.passed = !seat.in;
            seat.stake = seat.in ? Math.min(bet, seat.points) : 0;
            if (!seat.in)
                continue;
            if (seat.shoe.size() < 2 * MOST_CARDS) {
                seat.shoe.clear();
                seat.shoe.addAll(_values.deck());
                Collections.shuffle(seat.shoe, _random);
            }
            take(seat);
            take(seat);
            perfect |= _values.isPerfect(seat.hand);
        }
        changed();
        if (perfect) {
            reveal(now);
            return;
        }
        talkAboutTheBet(now);
        _turn = (_bettor + SEATS - 1) % SEATS;
        nextTurn(now);
    }

    /** Now and then the gambler who bets has a word for it, else the dealer: always for a big bet, every other time for a small one. */
    private void talkAboutTheBet(long now) {
        Seat bettor = _seats[_bettor];
        hush();
        if (_bet * BIG_BET_PART >= bettor.points)
            dealerSays("bigBet", now);
        else if (bettor.house != null && _talk.nextInt(6) == 0)
            say(bettor, "bet", now);
        else if (_talk.nextBoolean())
            dealerSays("bet", now);
    }

    private static void take(Seat seat) {
        seat.hand.add(seat.shoe.remove(seat.shoe.size() - 1));
    }

    private void act(Seat seat, boolean another, long now) {
        if (another && seat.hand.size() < MOST_CARDS)
            take(seat);
        else
            seat.passed = true;
        if (seat.hand.size() >= MOST_CARDS)
            seat.passed = true;
        seat.thinks = now;
        _afterPerson = seat.house == null;
        changed();
        nextTurn(now);
    }

    /** To the next one who has not passed; when all have, the hands are turned over. */
    private void nextTurn(long now) {
        _since = now;
        for (int i = 1; i <= SEATS; i++) {
            Seat seat = _seats[(_turn + i) % SEATS];
            if (seat != null && seat.in && !seat.passed) {
                _turn = seat.number;
                changed();
                return;
            }
        }
        reveal(now);
    }

    private void reveal(long now) {
        List<Seat> in = new ArrayList<>();
        boolean perfect = false;
        for (Seat seat : _seats)
            if (seat != null && seat.in) {
                in.add(seat);
                perfect |= _values.isPerfect(seat.hand) && !seat.leaving;
            }
        Map<Seat, SabaccValues.Best> best = new LinkedHashMap<>();
        for (Seat seat : in)
            best.put(seat, _values.best(seat.hand));
        List<Seat> winners = new ArrayList<>();
        for (Seat seat : in) {
            if (seat.leaving || perfect && !_values.isPerfect(seat.hand))
                continue;
            int compared = winners.isEmpty() ? 1 : compare(best.get(seat).total(), seat.hand.size(), best.get(winners.get(0)).total(), winners.get(0).hand.size());
            if (compared > 0)
                winners.clear();
            if (compared >= 0)
                winners.add(seat);
        }
        Map<Seat, Integer> change = new LinkedHashMap<>();
        for (Seat seat : in)
            change.put(seat, 0);
        int times = perfect ? 2 : 1;
        // What a loser pays is shared by the winners; nobody wins more from one person than they have put at risk themselves
        for (Seat loser : in)
            if (!winners.contains(loser) && !winners.isEmpty()) {
                int pays = Math.min(times * loser.stake, loser.points) / winners.size();
                for (Seat winner : winners) {
                    int won = Math.min(pays, times * winner.stake);
                    change.merge(loser, -won, Integer::sum);
                    change.merge(winner, won, Integer::sum);
                }
            }
        List<String> names = new ArrayList<>();
        int pot = 0;
        for (Seat seat : in) {
            pot += seat.stake;
            seat.points += change.get(seat);
            boolean won = winners.contains(seat);
            seat.shown = new Shown(List.copyOf(seat.hand), best.get(seat).values(), best.get(seat).total(), _values.isPerfect(seat.hand), won, change.get(seat));
            if (won)
                names.add(seat.name);
            if (won || !winners.isEmpty())
                seat.streak = won ? seat.streak + 1 : 0;
            seat.in = false;
            seat.hands++;
            seat.stake = 0;
            seat.hand.clear();
        }
        _result = names.isEmpty() ? "Nobody is left to win this hand."
                : together(names) + (names.size() > 1 ? " share the hand" : " wins the hand") + (perfect ? " with a perfect sabacc: double!" : " with " + best.get(winners.get(0)).total() + ".");
        log(_result);
        _last = last(in, perfect, pot);
        _look = LOOK_MS + LOOK_HAND_MS * in.size() + (in.size() > 2 ? LOOK_MANY_MS : 0);
        talkAboutTheHand(in, winners, perfect, now);
        _handEnded = now;
        nextHand(now);
    }

    /** One of the gamblers has something to say about it, never several at once, and the dealer when it was a special hand. */
    private void talkAboutTheHand(List<Seat> in, List<Seat> winners, boolean perfect, long now) {
        List<Seat> talkers = new ArrayList<>();
        for (Seat seat : winners)
            if (seat.house != null)
                talkers.add(seat);
        if (talkers.isEmpty())
            for (Seat seat : in)
                if (seat.house != null && !seat.leaving && _talk.nextInt(seat.shown.total > 11 ? 2 : 4) == 0)
                    talkers.add(seat);
        boolean streak = false;
        for (Seat winner : winners)
            streak |= winner.streak == STREAK;
        hush();
        if (perfect)
            dealerAdds("perfect", now);
        else if (streak)
            dealerAdds("streak", now);
        else if (winners.size() > 1)
            dealerAdds("shared", now);
        else if (talkers.isEmpty() && _talk.nextInt(3) == 0)
            dealerAdds("showdown", now);
        if (talkers.isEmpty())
            return;
        Seat seat = talkers.get(_talk.nextInt(talkers.size()));
        boolean won = winners.contains(seat);
        seat.says = said(HouseLines.gambler(seat.house.getId(), won ? perfect ? "dealerPerfect" : "dealerWins"
                : seat.shown.total > 11 ? "dealerBust" : perfect ? "punterPerfect" : "punterWins", _talk), now);
    }

    /** What the page shows of a hand that is over, from the worst hand to the best: whoever left first, the winners last. */
    private Map<String, Object> last(List<Seat> in, boolean perfect, int pot) {
        List<Seat> order = new ArrayList<>(in);
        order.sort(Comparator.comparing((Seat seat) -> seat.shown.won).thenComparing(seat -> !seat.leaving)
                .thenComparing((one, other) -> compare(one.shown.total, one.shown.cards.size(), other.shown.total, other.shown.cards.size())));
        List<Map<String, Object>> seats = new ArrayList<>();
        for (Seat seat : order) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("seat", seat.number);
            s.put("name", seat.name);
            s.put("portrait", portrait(seat.face));
            s.putAll(shown(seat.shown));
            s.put("leaving", seat.leaving);
            seats.add(s);
        }
        Map<String, Object> last = new LinkedHashMap<>();
        last.put("hand", _hand);
        last.put("bet", _bet);
        last.put("perfect", perfect);
        last.put("pot", pot);
        last.put("seats", seats);
        return last;
    }

    /** "Rey", "Rey and Finn", "Rey, Finn and Poe". */
    private static String together(List<String> names) {
        int last = names.size() - 1;
        return last < 1 ? names.get(0) : String.join(", ", names.subList(0, last)) + " and " + names.get(last);
    }

    /** Above 0 when the first hand beats the second. */
    static int compare(int total, int cards, int otherTotal, int otherCards) {
        if (total != otherTotal)
            return SabaccHand.better(total, otherTotal) ? 1 : -1;
        return Integer.compare(otherCards, cards);
    }

    // ---- the house

    /** Whether one more card makes it likelier to beat everybody who is in. */
    private boolean wantsCard(Seat seat) {
        int others = 0;
        for (Seat other : _seats)
            if (other != null && other != seat && other.in)
                others++;
        int now = _values.best(seat.hand).total();
        if (now == 11 || seat.hand.size() >= MOST_CARDS)
            return false;
        double stand = chance(now, others), sum = 0;
        for (SabaccValues.Card card : seat.shoe) {
            List<SabaccValues.Card> more = new ArrayList<>(seat.hand);
            more.add(card);
            sum += chance(_values.best(more).total(), others);
        }
        return sum / seat.shoe.size() > stand;
    }

    /** How likely one other hand ends below this total (by totals from 0 to 11; anything over 11 rarely wins). */
    private static final double[] BEATS = {0.14, 0.15, 0.16, 0.17, 0.18, 0.2, 0.24, 0.3, 0.38, 0.5, 0.66, 0.88};

    private static double chance(int total, int others) {
        return Math.pow(total > 11 ? 0.06 : BEATS[Math.max(0, total)], Math.max(1, others));
    }

    /** A gambler says something, and everybody else is quiet; without a line for it nothing changes. */
    private void say(Seat seat, String event, long now) {
        Map<String, Object> line = said(HouseLines.gambler(seat.house.getId(), event, _talk), now);
        if (line == null)
            return;
        hush();
        seat.says = line;
    }

    /** The dealer says something, and everybody else is quiet. */
    private void dealerSays(String event, long now) {
        hush();
        dealerAdds(event, now);
    }

    /** The dealer says something beside what somebody else says. */
    private void dealerAdds(String event, long now) {
        _dealerSays = said(HouseLines.dealer(house().getId(), event, _talk), now);
    }

    private void hush() {
        _dealerSays = null;
        for (Seat seat : _seats)
            if (seat != null)
                seat.says = null;
    }

    private static Map<String, Object> said(Map<String, Object> line, long now) {
        if (line != null)
            line.put("at", now);
        return line;
    }

    // ---- what the page shows

    private void changed() {
        _version++;
    }

    private void log(String line) {
        _log.add(line);
        if (_log.size() > 60)
            _log.remove(0);
    }

    /** The table as this person sees it; asking also keeps their seat. Hidden hands show how many cards, nothing else. */
    public synchronized Map<String, Object> view(String viewer, long now) {
        Seat mine = seatOf(viewer);
        if (mine != null)
            mine.seen = now;
        tick(now);
        return look(seatOf(viewer), now);
    }

    /** @param mine the seat that looks, which sees its own cards; null for somebody who sees none */
    private Map<String, Object> look(Seat mine, long now) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("code", _code);
        view.put("version", _version);
        view.put("name", _values.dealer().getVariant().getName() + " Sabacc");
        view.put("house", _values.dealer().getId());
        view.put("wild", _values.dealer().getVariant().shortWild());
        view.put("clone", _values.dealer().getVariant().shortClone());
        view.put("perk", _values.dealer().getVariant().shortTablePerk(true));
        Map<String, Object> dealer = face(house());
        dealer.put("says", says(_dealerSays, now));
        view.put("dealer", dealer);
        view.put("open", _open);
        view.put("host", _host);
        view.put("me", mine != null ? mine.number : null);
        view.put("phase", _phase.name().toLowerCase(java.util.Locale.ROOT));
        view.put("hand", _hand);
        view.put("bet", _bet);
        view.put("result", _result);
        int turn = _phase == Phase.BET ? _bettor : _phase == Phase.DRAW ? _turn : -1;
        view.put("turn", turn < 0 ? null : turn);
        if (turn >= 0 && _seats[turn] != null && _seats[turn].house == null)
            view.put("seconds", Math.max(0, (_phase == Phase.BET ? betReady() + BET_MS : _since + DRAW_MS) - now) / 1000);
        if (_phase == Phase.BET && mine != null && _bettor == mine.number)
            view.put("most", mostBet());
        List<Map<String, Object>> seats = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat != null)
                seats.add(seat(seat, seat == mine, now));
        view.put("seats", seats);
        view.put("last", _last);
        view.put("log", new ArrayList<>(_log.subList(Math.max(0, _log.size() - 30), _log.size())));
        return view;
    }

    private Map<String, Object> seat(Seat seat, boolean mine, long now) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("seat", seat.number);
        s.put("name", seat.name);
        s.put("house", seat.house != null);
        s.put("face", seat.face != null ? seat.face.getId() : null);
        s.put("portrait", portrait(seat.face));
        s.put("points", seat.points - (seat.in ? seat.stake : 0));
        s.put("net", seat.points - seat.bought);
        s.put("stake", seat.stake);
        s.put("in", seat.in);
        s.put("passed", seat.in && seat.passed);
        s.put("leaving", seat.leaving);
        s.put("bettor", _phase != Phase.WAITING && _bettor == seat.number);
        s.put("streak", seat.streak);
        s.put("count", seat.hand.size());
        if (mine)
            s.putAll(own(seat));
        if (seat.shown != null && !seat.in)
            s.put("shown", shown(seat.shown));
        Map<String, Object> says = says(seat.says, now);
        if (says != null)
            s.put("says", says);
        return s;
    }

    /** What only the one who sits here may know. */
    private Map<String, Object> own(Seat seat) {
        Map<String, Object> own = new LinkedHashMap<>();
        own.put("deck", seat.shoe.isEmpty() ? _values.deck().size() : seat.shoe.size());
        if (seat.in) {
            SabaccValues.Best best = _values.best(seat.hand);
            own.put("cards", cards(seat.hand, best.values()));
            own.put("total", best.total());
        }
        return own;
    }

    private static Map<String, Object> shown(Shown hand) {
        Map<String, Object> shown = new LinkedHashMap<>();
        shown.put("cards", cards(hand.cards, hand.values));
        shown.put("total", hand.total);
        shown.put("perfect", hand.perfect);
        shown.put("won", hand.won);
        shown.put("change", hand.change);
        return shown;
    }

    /** What somebody says, as long as it is to be read, or null. */
    private Map<String, Object> says(Map<String, Object> line, long now) {
        if (line == null)
            return null;
        long at = (long) line.get("at");
        if (now - at >= (at == _handEnded ? Math.max(SAYS_MS, _look) : SAYS_MS))
            return null;
        return Map.of("say", line.get("say"), "means", line.getOrDefault("means", ""), "mood", line.getOrDefault("mood", "neutral"));
    }

    private static List<Map<String, Object>> cards(List<SabaccValues.Card> hand, int[] values) {
        List<Map<String, Object>> cards = new ArrayList<>();
        for (int i = 0; i < hand.size(); i++) {
            SabaccValues.Card card = hand.get(i);
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("blueprintId", card.blueprintId());
            c.put("title", card.title());
            c.put("value", values[i]);
            c.put("kind", card.kind() == SabaccValues.Kind.CLONE ? "clone" : card.kind() == SabaccValues.Kind.WILD
                    || card.kind() == SabaccValues.Kind.OPTIONAL_WILD && values[i] != card.value() ? "wild" : "fixed");
            cards.add(c);
        }
        return cards;
    }

    /** All points at the table, less what was bought: always 0, points only change hands. */
    synchronized int balance() {
        int sum = 0;
        for (Seat seat : _seats)
            if (seat != null)
                sum += seat.points - seat.bought;
        return sum;
    }

    synchronized Phase phase() {
        return _phase;
    }

    synchronized int handNumber() {
        return _hand;
    }

    synchronized Seat[] seats() {
        return _seats;
    }
}
