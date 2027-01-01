package com.gempukku.swccgo.ai.odds;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.odds.OddsCard;
import com.gempukku.swccgo.logic.odds.OddsOption;
import com.gempukku.swccgo.logic.odds.OddsPiece;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The computer's player in Never Tell Me The Odds.
 *
 * <p>It knows what a player in its seat could know: the table, both totals, its own hand, which cards its own deck is
 * made of, and the same rough warning about the insert in its own deck that a person gets. It never looks at where an
 * insert is or at the order of a deck. Everything is measured in Force: what a choice is expected to take from the other
 * player or save for itself.</p>
 */
public class OddsAi implements SwccgAiController {
    private static final double FORCE = 0.22;

    private final Random _random;
    private final boolean _careful;
    private final double _numbers;
    /** The last turn the computer did something in, and how many of its turns in a row it has only passed. */
    private int _actedTurn = -1;
    private int _idle;
    private SwccgGame _game;
    private OddsTable _table;
    private OddsSide _me;
    private OddsSide _other;
    private GameState _state;

    public OddsAi() {
        this(new Random(), true);
    }

    /** @param careful false for a player who takes no notice of the insert in the own deck */
    public OddsAi(Random random, boolean careful) {
        this(random, careful, 1);
    }

    /** @param numbers how much this player goes by the numbers rather than by Force drains: 1 is even, more is more */
    public OddsAi(Random random, boolean careful, double numbers) {
        _random = random;
        _careful = careful;
        _numbers = numbers;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        _table = _game != null ? _game.getOddsTable() : null;
        List<OddsOption> options = _table != null ? _table.getOptions(playerId) : null;
        _me = _table != null ? _table.getSide(playerId) : null;
        if (options == null || options.isEmpty() || _me == null)
            return "0";
        _other = _table.getOther(_me);
        _state = _game.getGameState();
        String ask = _table.getAsk(playerId);
        if ("activate".equals(ask))
            return String.valueOf(Math.min(options.size() - 1, activating(options.size() - 1)));
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(options.get(i), ask) + _random.nextDouble() * 0.001;
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        if ("turn".equals(ask)) {
            // Passing a whole turn changes nothing. After two such turns the computer does the least bad thing it can
            // do instead: a game is won by making something happen, and the other player may be waiting as well.
            if ("end".equals(options.get(best).kind()) && _actedTurn != _table.getTurn() && _idle >= 2) {
                double least = -3;
                for (int i = 0; i < options.size(); i++) {
                    OddsOption option = options.get(i);
                    double worth = inTurn(option);
                    if ("end".equals(option.kind()) || worth == -1 || worth <= least)
                        continue;
                    least = worth;
                    best = i;
                }
            }
            if ("end".equals(options.get(best).kind())) {
                _idle = _actedTurn != _table.getTurn() ? _idle + 1 : 0;
            } else {
                _actedTurn = _table.getTurn();
                _idle = 0;
            }
        }
        return String.valueOf(best);
    }

    private double worth(OddsOption option, String ask) {
        return switch (ask) {
            case "turn" -> inTurn(option);
            case "lose" -> losing(option);
            case "cancel" -> "cancel".equals(option.action()) ? 1 : 0;
            case "missing" -> gone(_other.getPiece(option.target()));
            // the Timer Mine takes one of the computer's own: the one it misses least
            case "mine" -> gone(_me.getPiece(option.target()));
            case "pay" -> "pay".equals(option.action()) ? 1 : 0;
            case "before" -> "pass".equals(option.kind()) ? 1 : 0;
            default -> 0;
        };
    }

    // ---- the insert in the own deck

    /** What a person in this seat is told: the chance, 0 to 1, that the insert comes up while this many cards leave the deck. */
    private double chance(int cards) {
        return OddsTable.chance(_state, _me.getSeat(), cards) / 100.0;
    }

    /** True when the insert in the own deck is likely to come up soon and would cost Force now. */
    private boolean inDanger() {
        return _careful && _table.getAtStake(_me) > 0 && chance(1) >= 0.12;
    }

    /** As much Force as is worth the risk: each Force against the chance of losing what the insert would take now. */
    private int activating(int most) {
        int stake = _table.getAtStake(_me);
        if (!_careful || stake == 0 || chance(1) == 0)
            return most;
        // never nothing: sitting still wins no game, and Force is what mends the numbers
        int least = Math.min(most, 3), best = least;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int amount = least; amount <= most; amount++) {
            double worth = amount - chance(amount) * stake;
            if (worth >= bestWorth) {
                bestWorth = worth;
                best = amount;
            }
        }
        return best;
    }

    private double losing(OddsOption option) {
        boolean danger = inDanger();
        if ("pile".equals(option.kind())) {
            if ("loseAll".equals(option.action()))
                return danger ? -5 : 4;
            return switch (option.site()) {
                case 0 -> danger ? -4 : 3;
                case 2 -> danger ? 3 : 2;
                default -> danger ? 2 : 1;
            };
        }
        return (danger ? 1.5 : 0.5) - keep(option.card().blueprintId()) * 0.2;
    }

    /** How much a card in hand is worth keeping, 1 to 9. */
    private static double keep(String blueprintId) {
        OddsCard what = OddsCard.forBlueprint(blueprintId);
        if (what == null)
            return 5;
        return switch (what.getKind()) {
            case INSERT -> 9;
            case FIRE, CANCEL -> 6;
            case RIFLE, TRAP, GRENADE -> 5;
            case PLAN -> 4;
            case MINE -> 5;
            case TRANSPORT -> 1;
        };
    }

    // ---- what the numbers are worth

    /** How much a point of a total matters: more while an insert is on its way. */
    private double weight() {
        return _numbers * (0.8 + (_me.getTicking() != null ? 0.3 : 0) + (_other.getTicking() != null ? 0.3 : 0));
    }

    private static int totalOf(List<Integer> numbers) {
        List<Integer> sorted = new ArrayList<>(numbers);
        sorted.sort(null);
        int total = 0;
        for (int i = 0; i < Math.min(3, sorted.size()); i++)
            total += sorted.get(i);
        return total;
    }

    private static List<Integer> numbers(OddsSide side, OddsPiece without) {
        List<Integer> numbers = new ArrayList<>();
        for (OddsPiece piece : side.getActive())
            if (piece != without)
                numbers.add(piece.getDestiny());
        return numbers;
    }

    private int ability(OddsSide side, int site, OddsPiece without) {
        int ability = 0;
        for (OddsPiece piece : side.getAt(site))
            if (piece != without)
                ability += piece.getAbility();
        return ability;
    }

    /** What the Force drains are worth to the computer, with these abilities at each site: its own less the other player's. */
    private double drains(int[] mine, int[] theirs) {
        double balance = 0;
        for (int site = 0; site < OddsTable.SITES; site++) {
            if (mine[site] >= 1 && theirs[site] < 1)
                balance += drainWeight() * _table.getDrain(_me, site);
            if (theirs[site] >= 1 && mine[site] < 1)
                balance -= drainWeight() * _table.getDrain(_other, site);
        }
        return balance;
    }

    private double drainWeight() {
        // with little Life Force left on either side, a Force drain may be what ends the game
        boolean late = _state.getPlayerLifeForce(_other.getSeat()) <= 8 || _state.getPlayerLifeForce(_me.getSeat()) <= 8;
        return Math.max(0.2, 2 - _numbers) * (late ? 2.5 : 1);
    }

    private int[] abilities(OddsSide side) {
        int[] ability = new int[OddsTable.SITES];
        for (int site = 0; site < OddsTable.SITES; site++)
            ability[site] = ability(side, site, null);
        return ability;
    }

    /** What it is worth to the computer when this character is gone or missing: one of the other player's is a gain, an own one a loss. */
    private double gone(OddsPiece piece) {
        if (piece == null)
            return 0;
        boolean own = piece.getOwner() == _me;
        OddsSide side = piece.getOwner();
        int total = side.getTotal() - totalOf(numbers(side, piece));
        int[] mine = abilities(_me), theirs = abilities(_other);
        double before = drains(mine, theirs);
        (own ? mine : theirs)[piece.getSite()] -= piece.getAbility();
        double drains = drains(mine, theirs) - before;
        return own ? -weight() * total + 1.2 * drains - 0.3 : weight() * total + 1.2 * drains + 0.3;
    }

    /** The chance that a destiny drawn from the computer's deck is at least this much. Its deck is known; the order is not. */
    private double chanceOfAtLeast(int number) {
        List<Integer> deck = deck();
        if (deck.isEmpty())
            return 0;
        int count = 0;
        for (int destiny : deck)
            if (destiny >= number)
                count++;
        return (double) count / deck.size();
    }

    private double chanceOf(int number) {
        List<Integer> deck = deck();
        if (deck.isEmpty())
            return 0;
        int count = 0;
        for (int destiny : deck)
            if (destiny == number)
                count++;
        return (double) count / deck.size();
    }

    private List<Integer> deck() {
        List<Integer> deck = new ArrayList<>();
        String seat = _me.getSeat();
        for (List<PhysicalCard> pile : List.of(_state.getReserveDeck(seat), _state.getForcePile(seat), _state.getUsedPile(seat)))
            for (PhysicalCard card : pile)
                deck.add(OddsPiece.destiny(card));
        return deck;
    }

    // ---- the own turn

    private double inTurn(OddsOption option) {
        double worth = switch (option.action()) {
            case "fire" -> firing(option);
            case "throw" -> throwing(option);
            case "drain" -> option.value() - 0.34 * option.cost();
            case "deploy" -> deploying(option);
            case "insert" -> inserting();
            case "defuse" -> _me.getAt(option.site()).size() * 0.9 - FORCE * option.cost();
            case "move" -> moving(option);
            case "draw" -> drawing();
            default -> "end".equals(option.kind()) ? 0 : -1;
        };
        if (worth <= 0)
            return worth;
        // What belongs to an earlier phase comes first, or its chance is gone
        return worth + switch (option.action()) {
            case "fire", "throw", "drain" -> 300;
            case "defuse" -> 250;
            case "deploy", "insert" -> 200;
            case "move" -> 100;
            default -> 0;
        };
    }

    private double firing(OddsOption option) {
        OddsPiece target = _other.getPiece(option.target());
        if (target == null)
            return -1;
        double hit = chanceOfAtLeast(target.getDefenseValue() + 1 - option.value());
        return hit * gone(target) - FORCE * option.cost() - 0.4;
    }

    private double throwing(OddsOption option) {
        OddsPiece thrower = _me.getPiece(option.by());
        double worth = chanceOf(0) * gone(thrower);
        for (int number = 1; number <= 7; number++) {
            double chance = chanceOf(number);
            if (chance == 0)
                continue;
            for (OddsPiece here : _table.getCharactersAt(option.site()))
                if (here.getDestiny() == number)
                    worth += chance * gone(here);
        }
        return worth - 0.4;
    }

    private double deploying(OddsOption option) {
        OddsCard what = OddsCard.forBlueprint(option.card().blueprintId());
        if (what == null)
            return character(option);
        return switch (what.getKind()) {
            case PLAN -> plan();
            case MINE -> mine(option);
            case RIFLE -> weapon(option, what);
            case GRENADE -> 0.5 - FORCE * option.cost();
            case TRAP -> trap(option);
            default -> -1;
        };
    }

    private double character(OddsOption option) {
        if (_me.getActive().size() >= 6)
            return -1;
        PhysicalCard card = null;
        for (PhysicalCard inHand : _state.getHand(_me.getSeat()))
            if (inHand.getCardId() == option.card().cardId())
                card = inHand;
        if (card == null)
            return -1;
        List<Integer> numbers = numbers(_me, null);
        numbers.add(OddsPiece.destiny(card));
        int total = totalOf(numbers) - _me.getTotal();
        int[] mine = abilities(_me), theirs = abilities(_other);
        double before = drains(mine, theirs);
        mine[option.site()] += OddsPiece.ability(card);
        double drains = drains(mine, theirs) - before;
        // a droid or a second character goes where a friend is, out of the way
        double company = drains == 0 && !_me.getAt(option.site()).isEmpty() ? 0.05 : 0;
        // a mining droid goes where their characters are, with a mine to follow
        String id = card.getBlueprintId(true);
        if ((OddsCard.LIN_V8K.equals(id) || OddsCard.LIN_V8M.equals(id)) && holds(OddsCard.Kind.MINE) && !_other.getAt(option.site()).isEmpty()) {
            double taken = 0;
            for (OddsPiece piece : _other.getAt(option.site()))
                taken = Math.max(taken, gone(piece));
            company += 0.4 + 0.5 * taken;
        }
        return weight() * total + 1.1 * drains - FORCE * option.cost() + company;
    }

    /** A mine is worth what it is likely to take: their characters at that site. */
    private double mine(OddsOption option) {
        List<OddsPiece> there = _other.getAt(option.site());
        if (there.isEmpty())
            return -1;
        double worth = 0;
        for (OddsPiece piece : there)
            worth = Math.max(worth, gone(piece));
        return 0.4 + 0.5 * worth;
    }

    private boolean holds(OddsCard.Kind kind) {
        for (PhysicalCard card : _state.getHand(_me.getSeat())) {
            OddsCard held = OddsCard.forBlueprint(card.getBlueprintId(true));
            if (held != null && held.getKind() == kind)
                return true;
        }
        return false;
    }

    private double plan() {
        double balance = drains(abilities(_me), abilities(_other));
        return balance < 0 ? -0.9 * balance + 0.3 : -1;
    }

    private double weapon(OddsOption option, OddsCard what) {
        OddsPiece piece = _me.getPiece(option.target());
        if (piece == null)
            return -1;
        boolean fire = true;
        boolean reach = false;
        for (OddsPiece target : _other.getActive())
            reach |= Math.abs(target.getSite() - piece.getSite()) <= 1;
        return (fire ? 1.4 : 0.5) + 0.1 * piece.getAim() + (reach ? 0.2 : 0) - FORCE * option.cost();
    }

    private double trap(OddsOption option) {
        OddsPiece droid = _table.getPiece(option.target());
        if (droid == null)
            return -1;
        List<OddsPiece> here = _table.getCharactersAt(droid.getSite());
        // about three destinies are drawn before the table changes much
        double chance = 1 - Math.pow(1 - chanceOf(here.size()), 3);
        double worth = 0;
        for (OddsPiece piece : here)
            worth += gone(piece);
        return chance * worth - FORCE * option.cost() - 0.2;
    }

    private double inserting() {
        int lead = _me.getTotal() - _other.getTotal();
        int held = 0;
        for (PhysicalCard card : _state.getHand(_me.getSeat())) {
            OddsCard what = OddsCard.forBlueprint(card.getBlueprintId(true));
            held += what != null && what.getKind() == OddsCard.Kind.INSERT ? 1 : 0;
        }
        // ahead: at once. Level, or a little behind with inserts to spare: a gamble on being ahead when it comes up
        boolean numbers = _me.getActive().size() >= 3;
        return lead > 0 ? 1.2 + 0.25 * lead : (numbers || _idle >= 1) && (lead == 0 || (held >= 2 && lead >= -2)) ? 0.3 : -0.5;
    }

    private double moving(OddsOption option) {
        OddsPiece piece = _me.getPiece(option.by());
        if (piece == null || piece.getAbility() == 0)
            return -1;
        int[] mine = abilities(_me), theirs = abilities(_other);
        double before = drains(mine, theirs);
        mine[piece.getSite()] -= piece.getAbility();
        mine[option.site()] += piece.getAbility();
        return drains(mine, theirs) - before - 0.3;
    }

    private double drawing() {
        int force = _state.getForcePile(_me.getSeat()).size(), hand = _state.getHand(_me.getSeat()).size();
        boolean drainer = false;
        for (int site = 0; site < OddsTable.SITES; site++)
            drainer |= _table.controls(_me, site);
        int keep = _table.isPlanOnTable() && drainer ? OddsTable.DRAIN_TAX : 0;
        // Cards are what the game is played with: Force left over buys them, but never the last of the Life Force.
        // Ahead on the numbers with no insert to play, or after a turn with nothing to do, it digs deeper for one.
        boolean wantsInsert = !holds(OddsCard.Kind.INSERT) && _me.getTicking() == null && _me.getTotal() >= _other.getTotal();
        if (_state.getPlayerLifeForce(_me.getSeat()) <= (_idle >= 1 || wantsInsert ? 3 : 6))
            return -1;
        return force > keep && hand < (wantsInsert || _idle >= 1 ? 16 : 10) ? 0.15 : -1;
    }
}
