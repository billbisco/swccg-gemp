package com.gempukku.swccgo.ai.asteroid;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.asteroid.AsteroidOption;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.processes.asteroid.AsteroidGameProcess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The computer's pilot in an Asteroid Dogfight.
 *
 * <p>It knows what a player in its seat could know: both ships, its own hand, the cards it has seen go by in either deck, and
 * how many cards the other one put back from hand face down. It never looks at a card it has not seen. Everything is
 * measured in "harm": the share of a hull that a destiny is expected to cost, 1 for a ship destroyed.</p>
 */
public class AsteroidAi implements SwccgAiController {
    /** How likely a card put back from hand face down is an asteroid sector, and when its owner also activated less than they could. */
    private static final double RETURNED_SECTOR = 0.3;
    private static final double SUSPICIOUS = 0.65;
    private static final double FORCE = 0.015;

    private final Random _random;
    private final boolean _tracks;
    private SwccgGame _game;
    private AsteroidTable _table;
    private Dogfighter _me;
    private Dogfighter _other;
    private GameState _state;

    public AsteroidAi() {
        this(new Random(), true);
    }

    /** @param tracks false for a player who does not remember which cards went by */
    public AsteroidAi(Random random, boolean tracks) {
        _random = random;
        _tracks = tracks;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        _table = _game != null ? _game.getAsteroidTable() : null;
        List<AsteroidOption> options = _table != null ? _table.getOptions(playerId) : null;
        _me = _table != null ? _table.getFighter(playerId) : null;
        if (options == null || options.isEmpty() || _me == null)
            return "0";
        _other = _table.getOther(_me);
        _state = _game.getGameState();
        String ask = _table.getAsk(playerId);
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(options.get(i), ask) + _random.nextDouble() * 0.001;
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double worth(AsteroidOption option, String ask) {
        if ("pass".equals(option.kind()) || "end".equals(option.kind()))
            return 0;
        if ("phase".equals(option.kind()))
            // the next phase, never past one
            return -0.01 * option.value();
        return switch (ask) {
            case "activate" -> activating(option.value());
            case "before" -> _table.getActive() == _me ? beforeTheirDraw(option) : beforeMyDraw(option);
            case "drawn" -> closeCall();
            case "cancel" -> canceling();
            case "dodge" -> 1;
            case "aim" -> aiming(option.value());
            case "brace" -> bracing();
            case "roll" -> 1;
            case "shot" -> afterShot(option);
            case "shoo" -> 1;
            case "slug" -> defending();
            case "swap" -> DogfightCard.forBlueprint(option.card().blueprintId()) == null ? 0.2 : isSector(option) ? 0.1 : -1;
            case "turn" -> inTurn(option);
            default -> 0;
        };
    }

    // ---- what a destiny does

    /** The share of the hull a total costs. */
    private double harm(Dogfighter target, double total) {
        return Math.min(1, (double) _table.getHullLost(target, total) / target.getHull());
    }

    private double asteroid(Dogfighter target, double number, double extra) {
        return harm(target, Math.max(0, _table.getAsteroidTotal(target, (float) number) + extra));
    }

    /** What an asteroid destiny by a deck is expected to cost when nobody knows the card. */
    private double asteroidUnknown(Dogfighter target, double extra, double sectorChance) {
        List<Float> numbers = numbers(_table.getOther(target));
        double sum = 0;
        int count = 0;
        for (Float number : numbers)
            if (number != null) {
                sum += asteroid(target, number, extra);
                count++;
            }
        double chance = sectorChance >= 0 ? sectorChance : (double) (numbers.size() - count) / numbers.size();
        return chance + (1 - chance) * (count == 0 ? 0 : sum / count);
    }

    /** What the card at this place of a deck is expected to cost the target as asteroid destiny. */
    private double asteroidAt(Dogfighter drawer, int place, double extra) {
        Dogfighter target = _table.getOther(drawer);
        List<PhysicalCard> cards = order(drawer);
        if (place >= cards.size())
            return 0;
        PhysicalCard card = cards.get(place);
        if (knows(drawer, card))
            return AsteroidGameProcess.isSector(card) ? 1 : asteroid(target, AsteroidGameProcess.destiny(card), extra);
        if (drawer != _me && _tracks && drawer.isReturned(card))
            return asteroidUnknown(target, extra, place == 0 && activatedLess(drawer) ? SUSPICIOUS : RETURNED_SECTOR);
        return asteroidUnknown(target, extra, -1);
    }

    /** What a shot with the card at this place of the own deck is expected to cost the other ship. */
    private double shotAt(int place, double add) {
        List<PhysicalCard> cards = order(_me);
        if (place >= cards.size())
            return 0;
        PhysicalCard card = cards.get(place);
        double bonus = _table.getWeaponBonus(_me) + add;
        if (knows(_me, card))
            return harm(_other, AsteroidGameProcess.destiny(card) + bonus);
        double sum = 0;
        List<Float> numbers = numbers(_me);
        for (Float number : numbers)
            sum += harm(_other, (number == null ? 0 : number) + bonus);
        return numbers.isEmpty() ? 0 : sum / numbers.size();
    }

    /** The cards of a deck in the order in which they will come: the Used Pile goes under the Reserve Deck at the end of the turn. */
    private List<PhysicalCard> order(Dogfighter fighter) {
        List<PhysicalCard> cards = new ArrayList<>(_state.getReserveDeck(fighter.getSeat()));
        cards.addAll(_state.getUsedPile(fighter.getSeat()));
        return cards;
    }

    private boolean knows(Dogfighter owner, PhysicalCard card) {
        return _tracks && owner.isKnown(card, owner != _me);
    }

    /** The destiny numbers that a card of this deck nobody has seen may have; null for an asteroid sector. Decks are shown in the Hall. */
    private List<Float> numbers(Dogfighter fighter) {
        List<Float> numbers = new ArrayList<>();
        List<PhysicalCard> cards = new ArrayList<>(order(fighter));
        cards.addAll(_state.getForcePile(fighter.getSeat()));
        // what is in the other one's hand can't be told from what is in their deck
        if (fighter != _me)
            cards.addAll(_state.getHand(fighter.getSeat()));
        for (PhysicalCard card : cards)
            if (!knows(fighter, card))
                numbers.add(AsteroidGameProcess.isSector(card) ? null : AsteroidGameProcess.destiny(card));
        if (numbers.isEmpty())
            numbers.add(3f);
        return numbers;
    }

    private boolean activatedLess(Dogfighter fighter) {
        var events = _table.getEvents();
        for (int i = events.size() - 1; i >= 0; i--) {
            var event = events.get(i);
            if ("activate".equals(event.getType()) && fighter.getSeat().equals(event.getSeat()) && event.getExtra().get("most") != null)
                return (Integer) event.getExtra().get("amount") < (Integer) event.getExtra().get("most");
        }
        return false;
    }

    private int force() {
        return _state.getForcePile(_me.getSeat()).size();
    }

    private boolean holds(DogfightCard wanted) {
        for (PhysicalCard card : _state.getHand(_me.getSeat()))
            if (DogfightCard.forBlueprint(card.getBlueprintId(true)) == wanted)
                return true;
        return false;
    }

    // ---- the Space Slug

    /** What an attack of a Space Slug of this player is expected to cost the other ship, with its destinies from this place of the deck on. */
    private double biteAt(Dogfighter owner, int place) {
        Dogfighter target = _table.getOther(owner);
        List<PhysicalCard> cards = order(owner);
        List<Float> unseen = numbers(owner), defense = target.getAbility() >= AsteroidTable.ABILITY_FOR_DESTINY ? numbers(target) : List.of(0f);
        double hits = 0;
        int count = 0;
        for (Float one : destiniesAt(owner, cards, place, unseen))
            for (Float two : destiniesAt(owner, cards, place + 1, unseen))
                for (Float added : defense) {
                    hits += number(one) + number(two) > target.getPower() + number(added) ? 1 : 0;
                    count++;
                }
        return count == 0 ? 0 : hits / count / target.getHull();
    }

    private List<Float> destiniesAt(Dogfighter owner, List<PhysicalCard> cards, int place, List<Float> unseen) {
        if (place >= cards.size())
            return List.of(0f);
        return knows(owner, cards.get(place)) ? List.of(AsteroidGameProcess.destiny(cards.get(place))) : unseen;
    }

    private static float number(Float destiny) {
        return destiny == null ? 0 : destiny;
    }

    /** How many cards the own Space Slug will still draw before this battle phase ends. */
    private int slugDraws() {
        return _me.getSlug() != null && !_me.hasUsed("slug") ? 2 : 0;
    }

    /** What the rest of the turn is worth with this many cards drawn off the deck for something else first: an attack of the Space Slug, and the next asteroid destiny. */
    private double restOfTurn(int place) {
        int slug = slugDraws();
        return (slug > 0 ? biteAt(_me, place) : 0) + asteroidAt(_me, place + slug, 0);
    }

    /** A destiny added to the own power saves the ship, or is only a card less on top. */
    private double defending() {
        var events = _table.getEvents();
        double over = 0;
        for (var event : events)
            if ("slugDestiny".equals(event.getType()))
                over = (Float) event.getExtra().get("total") - _me.getPower();
        int saves = 0;
        List<Float> numbers = destiniesAt(_me, order(_me), 0, numbers(_me));
        for (Float number : numbers)
            saves += number(number) >= over ? 1 : 0;
        return (double) saves / numbers.size() / _me.getHull() + asteroidAt(_me, 1, 0) - asteroidAt(_me, 0, 0);
    }

    /** Whether a Space Slug is worth its 2 Force, and whether the other one's has to go. */
    private double deployingSlug() {
        if (_other.getSlug() != null)
            return biteAt(_other, 0) > 0.1 ? 18 : -1;
        return biteAt(_me, 0) > 0.07 ? 18 : -1;
    }

    // ---- the decisions

    /** What is on top afterwards is either shot with now or drawn against the other ship next turn. */
    private double activating(int amount) {
        double x = _me.getWeapon().x() ? Math.min(3, force() + amount) : 0;
        double shoot = shotAt(amount, x) + restOfTurn(amount + 1), hold = restOfTurn(amount);
        return Math.max(shoot, hold) + FORCE * Math.min(amount, 4) + FORCE / 3 * amount;
    }

    private double beforeTheirDraw(AsteroidOption option) {
        double now = asteroidAt(_other, 0, 0);
        switch (option.action()) {
            case "other":
                return now - asteroidAt(_other, 1, 0) - 0.15;
            case "self":
                // moving the own cards can wait
                return -1;
            case "concentrate":
                return now - asteroidUnknown(_me, 0, -1) - 0.12;
            default:
                if (isManeuver(option))
                    // it can wait for the draw
                    return -1;
                // Take Evasive Action
                return now - asteroidAt(_other, 0, -3) - 0.13;
        }
    }

    private double beforeMyDraw(AsteroidOption option) {
        double now = asteroidAt(_me, 0, 0);
        switch (option.action()) {
            case "self":
                return asteroidAt(_me, 1, 0) - now - 0.2;
            case "other":
            case "concentrate":
                return -1;
            default:
                if (isManeuver(option))
                    return -1;
                double with = DogfightCard.forBlueprint(option.card().blueprintId()) == DogfightCard.THEYD_BE_CRAZY ? 2 : 1;
                return asteroidAt(_me, 0, with) - now - 0.05 * with;
        }
    }

    private double closeCall() {
        // against me: whatever comes is likely to be better. By me: only when a second draw is worth the card
        if (_table.getTarget() == _me)
            return lastAsteroidHarm() - asteroidAt(_other, 0, 0) - 0.08;
        return asteroidAt(_me, 0, 0) - 0.4;
    }

    private double lastAsteroidHarm() {
        var events = _table.getEvents();
        for (int i = events.size() - 1; i >= 0; i--)
            if ("asteroidDestiny".equals(events.get(i).getType()))
                return Boolean.TRUE.equals(events.get(i).getExtra().get("sector")) ? 1 : harm(_table.getTarget(), (Float) events.get(i).getExtra().get("total"));
        return 0;
    }

    /** Close Call spares the other ship, or strikes mine; a maneuver always helps the other ship. */
    private double canceling() {
        return 1;
    }

    private double aiming(int value) {
        return shotAt(0, value) - shotAt(0, 0) - (value == 2 ? 0.04 : 0.1);
    }

    private double bracing() {
        double bonus = _table.getWeaponBonus(_other), sum = 0;
        List<Float> numbers = numbers(_other);
        for (Float number : numbers)
            sum += harm(_me, (number == null ? 0 : number) + bonus) - harm(_me, Math.max(0, (number == null ? 0 : number) - 2) + bonus);
        return sum / numbers.size() - 0.05;
    }

    private double afterShot(AsteroidOption option) {
        double total = _table.getAgainst(), now = harm(_other, total);
        if ("redraw".equals(option.action()))
            // a destiny that hits stays
            return now > 0 ? -1 : shotAt(0, 0) + asteroidAt(_me, 1, 0) - asteroidAt(_me, 0, 0) - now - 0.03;
        return harm(_other, total + 1) - now - 0.03;
    }

    private double inTurn(AsteroidOption option) {
        DogfightCard what = option.card() != null ? DogfightCard.forBlueprint(option.card().blueprintId()) : null;
        switch (option.action()) {
            case "return":
                if (isSector(option))
                    return thicken() > 0 ? -1 : 20;
                // a mere number is of more use in the deck; so is a second copy of what can be had only once
                if (what != null && what.isSpaceSlug() && _me.getSlug() != null)
                    return 21;
                return what == null || what == DogfightCard.BROKEN_CONCENTRATION && _me.getConcentration() != null
                        || what == DogfightCard.SPECIAL_MODIFICATIONS && _me.getModifications() != null
                        || what == DogfightCard.TALLON_ROLL && (!_me.has(Dogfighter.Trait.TIE_LN) || _other.has(Dogfighter.Trait.NO_TALLON_ROLL)) ? 21 : -1;
            case "deploy":
                return what != null && what.isAsteroidField() ? thicken() > 0 ? 19 : -1 : what != null && what.isSpaceSlug() ? deployingSlug() : 18;
            case "play":
                return playing(what);
            case "self":
                // at the end of the turn: a better card for the next asteroid destiny
                return asteroidAt(_me, 1, 0) - asteroidAt(_me, 0, 0) - 0.25;
            case "fire":
            case "moveFire":
                double gain = shotAt(0, option.value() + expectedAim()) + restOfTurn(1) - restOfTurn(0) - FORCE * option.cost();
                return gain > 0 ? 10 + gain : -1;
            case "attackSlug":
                // it would attack in each of their turns
                return 10 + 1.5 * biteAt(_other, 0);
            case "slug":
                // it attacks in any case: before the shot when its destinies, or what then lies on top, are better for it
                double first = biteAt(_me, 0) + (_me.hasUsed("fire") ? 0 : shotAt(2, 0)), last = (_me.hasUsed("fire") ? 0 : shotAt(0, 0)) + biteAt(_me, 1);
                return first > last ? 11.5 : 9;
            case "swap":
                return hasNumberOnly() ? 0.5 : -1;
            case "draw":
                return _state.getHand(_me.getSeat()).size() < 7 && force() > (_me.getConcentration() != null ? 2 : 1) ? 0.1 : -1;
            default:
                return -1;
        }
    }

    private double playing(DogfightCard what) {
        switch (what) {
            case DARK_MANEUVERS:
                // before a Tallon Roll it counts twice: for the roll, and against a shot later
                return holds(DogfightCard.TALLON_ROLL) && _me.has(Dogfighter.Trait.TIE_LN) && "battle".equals(_table.getPhase()) && worthRolling(2) ? 12.5 : -1;
            case STAY_SHARP: {
                double gain = shotAt(0, _me.has(Dogfighter.Trait.HAN_ABOARD) ? 2 : 0) + asteroidAt(_me, 1, 0) - asteroidAt(_me, 0, 0) - 0.05;
                return gain > 0 ? 22 + gain : -1;
            }
            case CORELLIAN_SLIP:
            case ON_THE_LEADER:
                return gainForShot(1) > 0.06 ? 12 : -1;
            case THEYD_BE_CRAZY:
                return gainForShot(2) > 0.12 ? 13 : -1;
            case TALLON_ROLL:
                return worthRolling(0) ? 12 : -1;
            case DEFENSIVE_FIRE:
                return 9;
            default:
                return -1;
        }
    }

    private boolean worthRolling(int more) {
        return _me.getPower() + _me.getManeuver() + more > _other.getPower() + 1;
    }

    private static boolean isManeuver(AsteroidOption option) {
        DogfightCard what = option.card() != null ? DogfightCard.forBlueprint(option.card().blueprintId()) : null;
        return what == DogfightCard.DARK_MANEUVERS || what == DogfightCard.A_FEW_MANEUVERS;
    }

    /** What this much more would add to the next shot, if there is one worth taking. */
    private double gainForShot(double more) {
        if (shotAt(0, expectedAim()) + asteroidAt(_me, 1, 0) <= asteroidAt(_me, 0, 0))
            return 0;
        double x = _me.getWeapon().x() ? Math.min(3, force()) : 0;
        return shotAt(0, x + more) - shotAt(0, x);
    }

    private double expectedAim() {
        return holds(DogfightCard.STEADY_AIM) || holds(DogfightCard.FLAWLESS_MARKSMANSHIP) ? 2 : 0;
    }

    /** Whether one more asteroid sector on table is worth more than one in the deck. */
    private double thicken() {
        if (!_table.hasRoom())
            return -1;
        double theirs = asteroidUnknown(_other, 1, 0) - asteroidUnknown(_other, 0, 0), mine = asteroidUnknown(_me, 1, 0) - asteroidUnknown(_me, 0, 0);
        return 5 * (theirs - mine) + 0.1;
    }

    private boolean hasNumberOnly() {
        for (PhysicalCard card : _state.getHand(_me.getSeat()))
            if (DogfightCard.forBlueprint(card.getBlueprintId(true)) == null)
                return true;
        return false;
    }

    private static boolean isSector(AsteroidOption option) {
        DogfightCard what = option.card() != null ? DogfightCard.forBlueprint(option.card().blueprintId()) : null;
        return what != null && what.isAsteroidField();
    }
}
