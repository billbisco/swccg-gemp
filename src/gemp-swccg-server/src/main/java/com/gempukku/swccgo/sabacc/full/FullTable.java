package com.gempukku.swccgo.sabacc.full;

import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.sabacc.SabaccDealers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A sabacc table for up to eight (#91). Everybody has points and a house deck of their own. Each hand one of them, in
 * turn, names the bet and everybody puts it in. Two cards each; then, around the table, draw one or pass, and a pass is
 * final. When all have passed the hands are turned over together: closest to 11 wins (if all are over, the lowest), fewer
 * cards win a tie, and 11 with the first two cards is a perfect sabacc, which ends the hand at once and pays double.
 *
 * <p>People come and go between hands; gamblers of the house keep seats warm and get up for them. The table has no clock
 * of its own: {@link #tick} moves it on whenever somebody looks. Everything takes the time as a parameter.</p>
 */
public final class FullTable {
    public static final int SEATS = 8;
    public static final int POINTS = 100;
    static final int MOST_CARDS = 6;
    /** How long a person may think about a bet and about a card. */
    static final long BET_MS = 45_000, DRAW_MS = 45_000;
    /** The hands lie open this long before the next bet can be named by the clock or by the house. */
    static final long LOOK_MS = 7_000;
    static final long HOUSE_MS = 1_300;
    /** A person whose page has not asked for this long is gone. */
    static final long AWAY_MS = 150_000;
    /** A person who let the time run out this often in a row is asked to get up. */
    static final int MOST_MISSED = 3;

    public enum Phase {WAITING, BET, DRAW}

    /** Somebody at the table. */
    static final class Seat {
        final int number;
        final String name;
        /** The house's gambler who sits here, or null for a person. */
        final SabaccDealers.Dealer house;
        final SabaccDealers.Dealer face;
        int points = POINTS;
        int bought = POINTS;
        long seen;
        int missed;
        boolean in;
        boolean passed;
        boolean leaving;
        int stake;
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
    private final Random _random;
    private final Seat[] _seats = new Seat[SEATS];
    private final List<String> _log = new ArrayList<>();
    private String _host;
    private Phase _phase = Phase.WAITING;
    private int _hand;
    private int _bet;
    private int _bettor = -1;
    private int _turn = -1;
    private long _since;
    private long _handEnded;
    private long _lastPerson;
    private String _result;
    private int _version = 1;

    /** @param open listed for everybody, not only for those with the link */
    FullTable(String code, SabaccValues values, String host, boolean open, int gamblers, Random random, long now) {
        _code = code;
        _values = values;
        _open = open;
        _random = random;
        _host = host;
        _lastPerson = now;
        sit(host, now);
        for (int i = 0; i < gamblers; i++)
            seatGambler(now);
        goOn(now);
    }

    public String code() {
        return _code;
    }

    public boolean isOpen() {
        return _open;
    }

    public synchronized String host() {
        return _host;
    }

    public SabaccDealers.Dealer house() {
        return _values.dealer();
    }

    // ---- coming and going

    /** Sits this person down, or finds their seat. Null when the table is full of people. */
    public synchronized Integer sit(String name, long now) {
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
            _seats[gambler.number] = null;
            free = gambler.number;
        }
        _seats[free] = new Seat(free, name, null, face(false), now);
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
            _seats[seat.number] = null;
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
                _seats[last.number] = null;
            if (_phase == Phase.BET && _bettor == last.number)
                nextHand(now);
            else if (_phase == Phase.DRAW && _turn == last.number)
                nextTurn(now);
        }
        changed();
        goOn(now);
        return true;
    }

    private void seatGambler(long now) {
        int free = freeSeat();
        SabaccDealers.Dealer who = face(true);
        if (free < 0 || who == null)
            return;
        _seats[free] = new Seat(free, who.getName(), who, who, now);
        if (who.getId().equals(house().getId())) // the others are guests here as well
            say(_seats[free], "open", now);
        changed();
    }

    /** A face nobody at the table has. */
    private SabaccDealers.Dealer face(boolean gambler) {
        List<SabaccDealers.Dealer> faces = new ArrayList<>(SabaccDealers.get().all());
        Collections.shuffle(faces, _random);
        faces.sort(Comparator.comparing(face -> face.getId().equals(house().getId()) != gambler)); // the host's face is the host's
        for (SabaccDealers.Dealer face : faces) {
            boolean taken = false;
            for (Seat seat : _seats)
                taken |= seat != null && seat.face != null && seat.face.getArt().equals(face.getArt());
            if (!taken)
                return face;
        }
        return null;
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
        return true;
    }

    public synchronized boolean draw(String name, boolean another, long now) {
        Seat seat = seatOf(name);
        if (seat == null || _phase != Phase.DRAW || _turn != seat.number)
            return false;
        seat.missed = 0;
        act(seat, another, now);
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
        for (int guard = 0; guard < 4 * SEATS * MOST_CARDS; guard++) {
            if (_phase == Phase.BET && _seats[_bettor] != null) {
                Seat seat = _seats[_bettor];
                long ready = Math.max(_since, _handEnded == 0 ? 0 : _handEnded + LOOK_MS);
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
                if (seat.house != null && now >= _since + HOUSE_MS) {
                    act(seat, wantsCard(seat), _since + HOUSE_MS);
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

    /** One more missed turn; true when it was one too many and the seat is free now. */
    private boolean missed(Seat seat, long now) {
        if (++seat.missed < MOST_MISSED)
            return false;
        leave(seat.name, now);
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
                    _seats[seat.number] = null;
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
        _result = null;
        log("Hand " + _hand + ": " + _seats[_bettor].name + " bets " + bet + ".");
        boolean perfect = false;
        for (Seat seat : _seats) {
            if (seat == null)
                continue;
            seat.shown = null;
            seat.hand.clear();
            seat.in = !seat.leaving && seat.points > 0;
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
        _turn = (_bettor + SEATS - 1) % SEATS;
        nextTurn(now);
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
        for (Seat seat : in) {
            seat.points += change.get(seat);
            boolean won = winners.contains(seat);
            seat.shown = new Shown(List.copyOf(seat.hand), best.get(seat).values(), best.get(seat).total(), _values.isPerfect(seat.hand), won, change.get(seat));
            if (won)
                names.add(seat.name);
            seat.in = false;
            seat.stake = 0;
            seat.hand.clear();
        }
        _result = names.isEmpty() ? "Nobody is left to win this hand."
                : together(names) + (names.size() > 1 ? " share the hand" : " wins the hand") + (perfect ? " with a perfect sabacc: double!" : " with " + best.get(winners.get(0)).total() + ".");
        log(_result);
        // One of the house has something to say about it, never several at once.
        List<Seat> talkers = new ArrayList<>();
        for (Seat seat : in)
            if (seat.house != null && (winners.contains(seat) || _random.nextInt(4) == 0))
                talkers.add(seat);
        if (!talkers.isEmpty()) {
            Seat seat = talkers.get(_random.nextInt(talkers.size()));
            say(seat, winners.contains(seat) ? "dealerWins" : seat.shown.total > 11 ? "dealerBust" : "punterWins", now);
        }
        _handEnded = now;
        nextHand(now);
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

    private void say(Seat seat, String event, long now) {
        Map<String, Object> line = HouseLines.pick(seat.house.getId(), event, _random);
        if (line != null) {
            for (Seat other : _seats)
                if (other != null)
                    other.says = null;
            line.put("at", now);
            seat.says = line;
        }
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
        mine = seatOf(viewer);
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("code", _code);
        view.put("version", _version);
        view.put("name", _values.dealer().getVariant().getName() + " Sabacc");
        view.put("house", _values.dealer().getId());
        view.put("wild", _values.dealer().getVariant().shortWild());
        view.put("clone", _values.dealer().getVariant().shortClone());
        view.put("perk", _values.dealer().getVariant().shortTablePerk(true));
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
            view.put("seconds", Math.max(0, (_phase == Phase.BET ? Math.max(_since, _handEnded == 0 ? 0 : _handEnded + LOOK_MS) + BET_MS : _since + DRAW_MS) - now) / 1000);
        if (_phase == Phase.BET && mine != null && _bettor == mine.number)
            view.put("most", mostBet());
        List<Map<String, Object>> seats = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat != null)
                seats.add(seat(seat, seat == mine, now));
        view.put("seats", seats);
        view.put("log", new ArrayList<>(_log.subList(Math.max(0, _log.size() - 30), _log.size())));
        return view;
    }

    private Map<String, Object> seat(Seat seat, boolean mine, long now) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("seat", seat.number);
        s.put("name", seat.name);
        s.put("house", seat.house != null);
        s.put("portrait", seat.face != null ? "images/sabacc/" + seat.face.getArt() : null);
        s.put("points", seat.points - (seat.in ? seat.stake : 0));
        s.put("net", seat.points - seat.bought);
        s.put("stake", seat.stake);
        s.put("in", seat.in);
        s.put("passed", seat.in && seat.passed);
        s.put("leaving", seat.leaving);
        s.put("count", seat.hand.size());
        if (mine && seat.in) {
            SabaccValues.Best best = _values.best(seat.hand);
            s.put("cards", cards(seat.hand, best.values()));
            s.put("total", best.total());
        }
        if (seat.shown != null && !seat.in) {
            Map<String, Object> shown = new LinkedHashMap<>();
            shown.put("cards", cards(seat.shown.cards, seat.shown.values));
            shown.put("total", seat.shown.total);
            shown.put("perfect", seat.shown.perfect);
            shown.put("won", seat.shown.won);
            shown.put("change", seat.shown.change);
            s.put("shown", shown);
        }
        if (seat.says != null && now - (long) seat.says.get("at") < 6_000)
            s.put("says", Map.of("say", seat.says.get("say"), "means", seat.says.getOrDefault("means", ""), "mood", seat.says.getOrDefault("mood", "neutral")));
        return s;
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
