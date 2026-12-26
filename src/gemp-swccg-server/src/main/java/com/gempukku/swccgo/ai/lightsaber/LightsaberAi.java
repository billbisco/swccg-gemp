package com.gempukku.swccgo.ai.lightsaber;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelEvent;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.DuelShownCard;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.EffectKind;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.timing.processes.lightsaber.LightsaberGameProcess;

import java.util.ArrayList;
import java.util.List;

/**
 * The computer's duelist in a lightsaber match.
 *
 * <p>It knows what a player in its seat could know: both characters, what lies open, how many cards the other one holds,
 * its own hand and deck, and, because it keeps track, where the cards are that it has seen since the decks were shuffled.
 * A card it has not seen is only as likely as the numbers still missing. Now and then it loses track of a card.</p>
 *
 * <p>Everything is worth what it does to the round: 1 when it is won, -1 when it is lost, 0 when nobody wins it, less what
 * is used up on the way. Cards are judged by their {@link EffectKind effects}, never by name, so a new card needs nothing
 * here. A fight is thought through to the end: both draw, whoever is behind draws 1 more destiny (where a low number, a
 * feint, is worth the highest destiny of the other), then plays cards.</p>
 */
public class LightsaberAi implements SwccgAiController {
    /** What Force and cards kept for later are worth. */
    private static final double FORCE = 0.05;
    private static final double CARD = 0.07;
    /** The other one's combat cards are chosen for their destiny numbers. */
    private static final int THEIR_COMBAT_CARD = 5;
    /** What a feint cancels, before anything is drawn: the higher of two destinies. */
    private static final int USUAL_HIGHEST = 5;
    /** How often a card in the other's hand helps them when they are behind. */
    private static final double THEIR_CARD_HELPS = 0.08;
    private static final int THEIR_CARD = 4;
    /** Sums are looked at from -20 to 39. */
    private static final int MOST = 60;
    private static final int ZERO = 20;

    /** It loses track of some cards, as people do: out of 100 it still knows this many. */
    private static final int MEMORY = 65;

    private final int _memory;
    private SwccgGame _game;
    private String _seat;

    public LightsaberAi() {
        this(MEMORY);
    }

    /** @param memory how many of 100 cards it keeps track of; 0 to go by the average of the deck */
    public LightsaberAi(int memory) {
        _memory = memory;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        LightsaberTable table = _game != null ? _game.getLightsaberTable() : null;
        List<DuelOption> options = table != null ? table.getOptions(playerId) : null;
        Duelist me = table != null ? table.getDuelist(playerId) : null;
        if (options == null || options.isEmpty() || me == null)
            return "0";
        _seat = playerId;
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        Clash clash = "clash".equals(table.getAsk(playerId)) ? new Clash(table, me) : null;
        for (int i = 0; i < options.size(); i++) {
            DuelOption option = options.get(i);
            double worth = clash != null ? clash.worth(option) : worth(table, me, table.getOther(me), option);
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double worth(LightsaberTable table, Duelist me, Duelist other, DuelOption option) {
        double destiny = option.card() != null && option.card().printed() != null ? option.card().printed() : 0;
        FightCard fightCard = fightCard(option.card());
        List<PhysicalCard> reserve = reserve(me);
        String action = option.action();
        if (action.startsWith("activate"))
            return activate(table, me, reserve, Integer.parseInt(action.substring("activate".length())), force(me));
        switch (action) {
            // ---- before the attack
            case "stack":
                return bestActivation(table, me, reserve, force(me)) + (fightCard == null && destiny >= 4 && plainCards(me) + me.getCombatCards().size() > 2 ? 0.01 : -1);
            case "ready":
                return ready(table, me, other, reserve, fightCard) - keep(table, fightCard);
            case "top":
                return bestActivation(table, me, onTop(reserve, option.card()), force(me));
            case "place":
                return destiny - average(unknown(me)) - 0.8 - (fightCard != null ? 1.2 : 0);
            case "scheme":
                return destiny - 3.9;
            case "fetch":
                return 3;
            case "strike":
                return new Fight(table, Attack.STRIKE, me).worth() - LightsaberTable.ATTACK_PRICE * force(table);
            case "combat":
                return new Fight(table, Attack.COMBAT, me).worth();
            case "duel":
                return new Fight(table, Attack.DUEL, me).worth() - LightsaberTable.ATTACK_PRICE * force(table);
            case "throw": {
                Fight fight = new Fight(table, Attack.DUEL, me);
                fight.more += 2;
                return fight.worth() - LightsaberTable.ATTACK_PRICE * force(table) - (isDecisive(table) ? 0.05 : 0.35);
            }

            // ---- an answer; standing and fighting is worth nothing more than the fight
            case "pass":
            case "allow":
            case "giveUp":
                return 0;
            case "pay": {
                Fight fight = new Fight(table, table.getAttack(), me);
                int amount = number(option.cost());
                fight.myForce -= amount;
                return fight.worth() - amount * force(table);
            }

            // ---- combat cards or destiny
            case "use":
                return drawn(table, me, sum(exactly(destiny), next(me, 0)), 1);
            case "useBoth": {
                double sum = 0;
                for (PhysicalCard card : me.getCombatCards())
                    sum += LightsaberGameProcess.destinyNumber(card);
                return drawn(table, me, exactly(sum), 2);
            }
            case "draw":
                return drawn(table, me, sum(next(me, 0), next(me, 1)), 0);

            case "cancel":
                return threat(table, me, other) - keep(table, fightCard);
            case "sense":
                return less(next(me, 0), LightsaberTable.SENSE_DESTINY + 1) * threat(table, me, other) - keep(table, fightCard);
            default:
                break;
        }
        if (fightCard == null)
            return 0;
        if ("answer".equals(table.getPhase()))
            return answer(table, me, other, fightCard) - keep(table, fightCard);
        return -1;
    }

    // ---- what is used up

    /** When the next round decides the match, there is little to keep anything for. */
    private static boolean isDecisive(LightsaberTable table) {
        for (Duelist duelist : table.getDuelists())
            if (duelist.getRounds() == table.getTarget() - 1)
                return true;
        return false;
    }

    private static double force(LightsaberTable table) {
        return isDecisive(table) ? FORCE / 2 : FORCE;
    }

    /** What a card is worth in hand, with the Force it takes: the more it does, the more. */
    private static double keep(LightsaberTable table, FightCard card) {
        double keep = CARD + 0.02 * strength(card) + (card.isLostWhenPlayed() ? 0.03 : 0);
        return (isDecisive(table) ? keep / 2 : keep) + card.getForce() * force(table) * (card.isForceLost() ? 1.5 : 1);
    }

    /** About how many points of destiny the effects of a card are worth. */
    private static double strength(FightCard card) {
        double strength = 0;
        for (FightCard.Effect effect : card.getEffects())
            strength = Math.max(strength, strength(effect));
        return strength;
    }

    private static double strength(FightCard.Effect effect) {
        switch (effect.kind()) {
            case ADD:
            case SUBTRACT:
            case NEED:
                return effect.number();
            case LESS:
                return 2 * effect.number();
            case CANCEL:
            case AWAY:
            case CANCEL_HIGHEST:
                return 5;
            case PAY:
            case PAY_LOST:
            case ADD_DESTINY:
            case SUBTRACT_DESTINY:
            case ABILITY:
            case LOWER_WINS:
                return 3.5;
            case SENSE:
            case CANCEL_COMBAT_CARD:
            case REDRAW:
            case BEST_OF_3:
            case ADD_LOST:
                return 2;
            default:
                return 1;
        }
    }

    // ---- lining up the destinies

    /** What it is worth to begin the exchange with this Reserve Deck after activating this much Force. */
    private double activate(LightsaberTable table, Duelist me, List<PhysicalCard> reserve, int cards, int force) {
        List<PhysicalCard> after = reserve.subList(Math.min(cards, reserve.size()), reserve.size());
        int then = force + Math.min(cards, reserve.size());
        // enough for an attack or an answer, and for one more destiny; beyond that Force is worth little
        double kept = 0;
        for (int i = 1; i <= then; i++)
            kept += i <= 3 ? 0.12 : i <= 5 ? 0.06 : 0.008;
        return stand(table, me, after, then) + kept;
    }

    private double bestActivation(LightsaberTable table, Duelist me, List<PhysicalCard> reserve, int force) {
        double best = Double.NEGATIVE_INFINITY;
        int most = Math.max(0, Math.min(LightsaberTable.MOST_ACTIVATED, reserve.size() - LightsaberTable.LEFT_IN_RESERVE));
        for (int i = 0; i <= most; i++)
            best = Math.max(best, activate(table, me, reserve, i, force));
        return best;
    }

    /** How the exchange looks before the attack: whoever attacks picks what suits them. */
    private double stand(LightsaberTable table, Duelist me, List<PhysicalCard> reserve, int force) {
        Duelist attacker = attacksNext(table);
        double best = 0;
        double all = 0;
        int count = 0;
        for (Attack attack : Attack.values()) {
            if (attack == attacker.getLastAttack() || attack == Attack.STRIKE && !attacker.canStrike()
                    || attack != Attack.COMBAT && attacker == me && force < LightsaberTable.ATTACK_PRICE)
                continue;
            Fight fight = new Fight(table, attack, attacker);
            fight.myReserve = reserve;
            fight.myForce = force;
            double worth = fight.worth();
            best = count == 0 ? worth : attacker == me ? Math.max(best, worth) : Math.min(best, worth);
            all += worth;
            count++;
        }
        // the other one does not see these cards, so their choice is only partly the worst
        return count == 0 ? 0 : attacker == me ? best : 0.4 * best + 0.6 * all / count;
    }

    private static Duelist attacksNext(LightsaberTable table) {
        List<DuelEvent> events = table.getEvents();
        for (int i = events.size() - 1; i >= 0; i--)
            if ("exchange".equals(events.get(i).getType()))
                return table.getDuelist(events.get(i).getSeat());
        return table.getDuelists().get(0);
    }

    private double ready(LightsaberTable table, Duelist me, Duelist other, List<PhysicalCard> reserve, FightCard fightCard) {
        double now = bestActivation(table, me, reserve, force(me));
        List<PhysicalCard> after = reserve;
        int force = force(me);
        double more = 0;
        for (FightCard.Effect effect : fightCard.getEffects()) {
            int number = Math.min(effect.number(), after.size());
            switch (effect.kind()) {
                case ARRANGE: {
                    List<PhysicalCard> best = after;
                    double bestWorth = now;
                    for (PhysicalCard card : after.subList(0, number)) {
                        if (!knows(me, card)) {
                            more += 0.25 / number;
                            continue;
                        }
                        List<PhysicalCard> moved = onTop(after, card);
                        double worth = bestActivation(table, me, moved, force);
                        if (worth > bestWorth) {
                            bestWorth = worth;
                            best = moved;
                        }
                    }
                    after = best;
                    break;
                }
                case ON_TOP: {
                    double best = Double.NEGATIVE_INFINITY;
                    List<PhysicalCard> with = after;
                    for (PhysicalCard card : _game.getGameState().getHand(me.getSeat())) {
                        FightCard held = FightCard.forBlueprint(card.getBlueprintId(true));
                        if (held == fightCard)
                            continue;
                        List<PhysicalCard> put = onTop(after, card);
                        double worth = bestActivation(table, me, put, force) - (held != null ? keep(table, held) : 0.02);
                        if (worth > best) {
                            best = worth;
                            with = put;
                        }
                    }
                    after = with;
                    break;
                }
                case UNDER:
                    after = after.subList(number, after.size());
                    break;
                case DRAW:
                    after = after.subList(number, after.size());
                    more += number * CARD * 1.3;
                    break;
                case ACTIVATE:
                    after = after.subList(number, after.size());
                    force += number;
                    break;
                case RATTLE: {
                    // they have most likely lined something up
                    List<PhysicalCard> theirs = reserve(other);
                    more += !theirs.isEmpty() && knows(other, theirs.get(0)) ? 0.06 * (LightsaberGameProcess.destinyNumber(theirs.get(0)) - 3) + 0.05 : 0.12;
                    break;
                }
                case PEEK:
                    more += 0.03 * number;
                    break;
                default:
                    break;
            }
        }
        double then = bestActivation(table, me, after, force) + more;
        return then;
    }

    private static List<PhysicalCard> onTop(List<PhysicalCard> reserve, PhysicalCard card) {
        List<PhysicalCard> moved = new ArrayList<>(reserve);
        moved.remove(card);
        moved.add(0, card);
        return moved;
    }

    private List<PhysicalCard> onTop(List<PhysicalCard> reserve, DuelShownCard shown) {
        for (List<PhysicalCard> pile : List.of(reserve, _game.getGameState().getHand(_seat)))
            for (PhysicalCard card : pile)
                if (shown != null && card.getCardId() == shown.cardId())
                    return onTop(reserve, card);
        return reserve;
    }

    private int plainCards(Duelist me) {
        int count = 0;
        for (PhysicalCard card : _game.getGameState().getHand(me.getSeat()))
            if (FightCard.forBlueprint(card.getBlueprintId(true)) == null)
                count++;
        return count;
    }

    // ---- a whole fight, before the destinies are drawn

    /** What an attack is worth to this duelist, thought through with what both most likely draw. */
    private final class Fight {
        private final LightsaberTable _table;
        private final Attack _attack;
        private final Duelist _me;
        private final Duelist _other;
        private final Duelist _attacker;
        private List<PhysicalCard> myReserve;
        private int myForce;
        private int theirForce;
        /** What is added to the own total, above what the characters add. */
        private double more;
        private int less;
        private boolean bestOf3;
        private boolean lowerWins;
        /** The own total when it is known what will be drawn, and how many cards of the Reserve Deck that takes. */
        private double[] mine;
        private int used = 2;
        private boolean strikeBack;

        private Fight(LightsaberTable table, Attack attack, Duelist attacker) {
            _table = table;
            _attack = attack;
            _attacker = attacker;
            _me = table.getDuelist(_seat);
            _other = table.getOther(_me);
            myReserve = reserve(_me);
            myForce = force(_me) - (table.getAttack() == null && attack != Attack.COMBAT && attacker == _me ? LightsaberTable.ATTACK_PRICE : 0);
            theirForce = force(_other) - (table.getAttack() == null && attack != Attack.COMBAT && attacker == _other ? LightsaberTable.ATTACK_PRICE : 0);
        }

        private double worth() {
            return _attack == Attack.STRIKE ? strike(_attacker, 0, 0, strikeBack) : totals();
        }

        private double strike(Duelist attacker, int myPlace, int theirPlace, boolean back) {
            boolean attacking = attacker == _me;
            Duelist defender = attacking ? _other : _me;
            double[] total = new double[MOST];
            double[] first = attacking ? mine(myPlace) : theirs(theirPlace);
            double[] second = attacking ? mine(myPlace + 1) : theirs(theirPlace + 1);
            int each = attacker.getStrikeBonus() - (back ? 0 : less);
            total = sum(changed(first, each), changed(second, each));
            double bonus = courage(attacker, defender) + (back && attacker.getId().equals("mace") ? 2 : 0) - defender.getDefense() + (attacking ? more : 0);
            double hits = 0;
            // what the own cards can do, when they are behind
            Help help = help(attacking);
            for (int i = 0; i < MOST; i++)
                if (total[i] > 0) {
                    double over = i - ZERO + bonus;
                    // a tie misses
                    double lead = attacking ? over - 0.5 : -over + 0.5;
                    double ahead = afterMore(lead, attacking ? myPlace + 2 : myPlace, attacking ? theirPlace : theirPlace + 2, attacking, help);
                    hits += total[i] * (attacking ? ahead : 1 - ahead);
                }
            if (attacker.getId().equals("maul") && !attacker.isPerkUsed() && !back)
                hits += (1 - hits) * hits * 0.8;
            double worth = attacking ? hits : -hits;
            if (!back && defender.canStrike())
                worth += (1 - hits) * strike(defender, attacking ? myPlace + 2 : myPlace, attacking ? theirPlace : theirPlace + 2, true);
            return worth;
        }

        private double totals() {
            boolean attacking = _attacker == _me;
            double gap = more + courage(_me, _other) - courage(_other, _me);
            if (_attack == Attack.DUEL)
                gap += _me.getDuelNumber() + _me.getDuelBonus() - _other.getDuelNumber() - _other.getDuelBonus() + (attacking ? LightsaberTable.CHALLENGE : -LightsaberTable.CHALLENGE);
            else
                gap += _me.getCombatBonus() - _other.getCombatBonus();
            int myEach = attacking ? -less : 0, theirEach = attacking ? 0 : -less;
            double[] ours = mine;
            if (ours == null) {
                ours = !attacking && bestOf3 ? bestOf3() : _attack == Attack.COMBAT ? withCombatCards(myEach) : sum(changed(mine(0), myEach), changed(mine(1), myEach));
                if (!attacking && bestOf3)
                    used = 3;
            }
            double[] theirs = sum(changed(theirs(0), theirEach), changed(theirs(1), theirEach));
            int theirUsed = 2;
            if (_attack == Attack.COMBAT && !_other.getCombatCards().isEmpty()) {
                double[] hidden = changed(theirCombatCard(_other), theirEach);
                theirUsed = 2 - _other.getCombatCards().size();
                theirs = theirUsed == 0 ? sum(hidden, hidden) : sum(hidden, changed(theirs(0), theirEach));
                if (lowerWins) {
                    theirs = sum(theirs(0), theirs(1));
                    theirUsed = 2;
                }
            }
            double[] lead = new double[MOST];
            for (int i = 0; i < MOST; i++)
                if (ours[i] > 0)
                    for (int j = 0; j < MOST; j++)
                        if (theirs[j] > 0)
                            lead[place(lowerWins ? j - i - gap : i + gap - j)] += ours[i] * theirs[j];
            Help help = help(attacking);
            double worth = 0;
            for (int i = 0; i < MOST; i++)
                if (lead[i] > 0)
                    worth += lead[i] * (2 * afterMore(i - ZERO, used, theirUsed, attacking, help) - 1);
            return worth;
        }

        /** How likely this duelist is ahead in the end, from this lead; each may draw 1 more destiny and play cards. */
        private double afterMore(double lead, int myPlace, int theirPlace, boolean attacking, Help help) {
            int price = _attack == Attack.DUEL ? LightsaberTable.PRESS_PRICE_IN_DUEL : LightsaberTable.PRESS_PRICE;
            boolean mine = myForce >= price, theirs = theirForce >= price;
            if (lead == 0)
                return 0.5 + (mine ? 0.15 : 0) - (theirs ? 0.15 : 0) + 0.1 * help.chance;
            double theirCards = Math.min(0.45, THEIR_CARD_HELPS * _game.getGameState().getHand(_other.getSeat()).size());
            double[] myMore = mine ? pressed(mine(myPlace), _me, attacking) : exactly(0);
            double[] theirMore = theirs ? pressed(theirs(theirPlace), _other, !attacking) : exactly(0);
            double ahead = 0;
            if (lead < 0) {
                for (int i = 0; i < MOST; i++)
                    if (myMore[i] > 0) {
                        double now = lead + i - ZERO;
                        double chance = 1;
                        if (now <= 0) {
                            now += help.points;
                            chance = help.chance;
                        }
                        if (now > 0)
                            ahead += myMore[i] * chance * (1 - over(theirMore, now - 0.5)) * (now < THEIR_CARD ? 1 - theirCards : 1);
                    }
                return ahead;
            }
            for (int i = 0; i < MOST; i++)
                if (theirMore[i] > 0) {
                    double now = lead - (i - ZERO);
                    if (now > 0) {
                        double answered = now < THEIR_CARD ? theirCards : 0;
                        ahead += theirMore[i] * (1 - answered * (1 - over(myMore, THEIR_CARD - now - 0.5)));
                    } else
                        ahead += theirMore[i] * Math.max(over(myMore, -now), help.points > -now ? help.chance : 0);
                }
            return ahead;
        }

        /** By how much 1 more destiny brings somebody forward: a feint is worth what it cancels. */
        private double[] pressed(double[] number, Duelist duelist, boolean attacking) {
            double[] worth = new double[MOST];
            int bonus = (duelist.getId().equals("emperor") ? 1 : 0) + (attacking ? (_attack == Attack.STRIKE ? duelist.getStrikeBonus() : 0) - less : 0);
            int feint = _attack == Attack.STRIKE && attacking ? LightsaberTable.FEINT_AGAINST_DEFENSE : USUAL_HIGHEST - (attacking ? 0 : less);
            for (int i = 0; i < MOST; i++)
                if (number[i] > 0) {
                    int value = Math.max(0, i - ZERO + bonus);
                    worth[ZERO + (i - ZERO <= LightsaberTable.FEINT ? Math.max(feint, value) : value)] += number[i];
                }
            return worth;
        }

        /** The best that the cards in hand do when they are behind. */
        private Help help(boolean attacking) {
            Help best = new Help(0, 0);
            for (PhysicalCard card : _game.getGameState().getHand(_seat)) {
                FightCard fightCard = FightCard.forBlueprint(card.getBlueprintId(true));
                if (fightCard == null || !fightCard.getWhen().isBehind() || fightCard.getForce() > myForce
                        || fightCard.getWhen() == (attacking ? FightCard.When.BEHIND_DEFENDING : FightCard.When.BEHIND_ATTACKING))
                    continue;
                double points = 0;
                for (FightCard.Effect effect : fightCard.getEffects(_attack))
                    if (helps(effect.kind(), _attack == Attack.STRIKE, attacking, lowerWins))
                        points += strength(effect);
                if (points > best.points)
                    best = new Help(points, 0.6);
            }
            return best;
        }

        private double[] mine(int place) {
            return place < myReserve.size() && knows(_me, myReserve.get(place)) ? exactly(LightsaberGameProcess.destinyNumber(myReserve.get(place))) : unknown(_me);
        }

        private double[] theirs(int place) {
            // before the attack they may still activate, so the cards on top are not the ones they draw
            return _table.getAttack() == null && !"attack".equals(_table.getPhase()) ? unknown(_other) : next(_other, place);
        }

        private double[] bestOf3() {
            double[] first = mine(0), second = mine(1), third = mine(2), best = new double[MOST];
            for (int i = 0; i < MOST; i++)
                if (first[i] > 0)
                    for (int j = 0; j < MOST; j++)
                        if (second[j] > 0)
                            for (int k = 0; k < MOST; k++)
                                if (third[k] > 0)
                                    best[place(i + j + k - Math.min(i, Math.min(j, k)) - 2 * ZERO)] += first[i] * second[j] * third[k];
            return best;
        }

        private double[] withCombatCards(int each) {
            double[] best = sum(changed(mine(0), each), changed(mine(1), each));
            List<PhysicalCard> cards = _me.getCombatCards();
            for (PhysicalCard card : cards) {
                double[] one = sum(exactly(Math.max(0, LightsaberGameProcess.destinyNumber(card) + each)), changed(mine(0), each));
                if (better(one, best)) {
                    best = one;
                    used = 1;
                }
            }
            if (cards.size() == 2) {
                double[] both = exactly(Math.max(0, LightsaberGameProcess.destinyNumber(cards.get(0)) + each) + Math.max(0, LightsaberGameProcess.destinyNumber(cards.get(1)) + each));
                if (better(both, best)) {
                    best = both;
                    used = 0;
                }
            }
            return best;
        }

        private boolean better(double[] one, double[] other) {
            return lowerWins ? average(one) < average(other) : average(one) > average(other);
        }
    }

    /** Whether an effect for when they are behind does anything for this side of the fight. */
    private static boolean helps(EffectKind kind, boolean strike, boolean attacking, boolean lowerWins) {
        switch (kind) {
            case AWAY:
                return !strike || !attacking;
            case REDRAW:
                return !lowerWins && (!strike || attacking);
            case SUBTRACT:
            case SUBTRACT_DESTINY:
                return strike && !attacking;
            case NEED:
                return strike && attacking;
            case CANCEL_HIGHEST:
                return !lowerWins && (!strike || !attacking);
            case CANCEL_COMBAT_CARD:
                return !lowerWins && !strike;
            default:
                // ADD and the like
                return !lowerWins && (!strike || attacking);
        }
    }

    /** What cards in hand add when they are behind, and how likely that comes through. */
    private record Help(double points, double chance) {
    }

    /** What the fight is worth with this drawn, or with combat cards used. */
    private double drawn(LightsaberTable table, Duelist me, double[] total, int combatCards) {
        Fight fight = fightNow(table);
        fight.mine = total;
        fight.used = 2 - combatCards;
        return fight.worth() - combatCards * (isDecisive(table) ? 0.01 : 0.04);
    }

    private Fight fightNow(LightsaberTable table) {
        Fight fight = new Fight(table, table.getAttack(), table.getAttacker());
        fight.strikeBack = table.isStrikeBack();
        fight.less = table.getLess();
        fight.bestOf3 = table.isBestOf3();
        fight.lowerWins = table.isLowerWins();
        return fight;
    }

    /** What an answer makes better, over standing and fighting. */
    private double answer(LightsaberTable table, Duelist me, Duelist other, FightCard fightCard) {
        double now = fightNow(table).worth();
        Fight fight = fightNow(table);
        fight.myForce -= fightCard.getForce();
        double worth = now;
        for (FightCard.Effect effect : fightCard.getEffects(table.getAttack()))
            switch (effect.kind()) {
                case CANCEL:
                    return -now;
                case LESS:
                    fight.less += effect.number();
                    worth = fight.worth();
                    break;
                case PAY:
                case PAY_LOST:
                    if (fight.theirForce < effect.number())
                        return -now;
                    fight.theirForce -= effect.number();
                    // they choose
                    worth = Math.min(0, fight.worth()) + effect.number() * force(table) / 2;
                    break;
                case BEST_OF_3:
                    fight.bestOf3 = true;
                    worth = fight.worth();
                    break;
                case LOWER_WINS:
                    fight.lowerWins = true;
                    worth = fight.worth();
                    break;
                default:
                    break;
            }
        return worth - now;
    }

    /** What the card they just played would do to this duelist. */
    private double threat(LightsaberTable table, Duelist me, Duelist other) {
        FightCard played = null;
        for (DuelEvent event : table.getEvents())
            if ("play".equals(event.getType()) && other.getSeat().equals(event.getSeat()))
                played = fightCard(event.getCard());
        if (played == null)
            return 0.4;
        if (played.isSense())
            return 0.5;
        if (played.getWhen() == FightCard.When.READY)
            return 0.05 + 0.03 * strength(played);
        if (table.getAttack() == null)
            return 0.2;
        if (!played.getWhen().isBehind()) {
            // the own attack, about to be spoiled
            double worth = fightNow(table).worth();
            return played.has(EffectKind.CANCEL) ? worth : 0.12 * strength(played) * Math.max(0.3, worth + 0.5);
        }
        double points = 0;
        for (FightCard.Effect effect : played.getEffects(table.getAttack())) {
            if (effect.kind() == EffectKind.AWAY)
                return 1;
            points += strength(effect);
        }
        double lead = -behind(table, me, other);
        return points + 1 >= lead ? 1.1 : 0.15;
    }

    /** What must be made up to lead; in a strike the defender leads a tie. */
    private static double behind(LightsaberTable table, Duelist me, Duelist other) {
        if (table.getAttack() == Attack.STRIKE)
            return me == table.getAttacker() ? table.getNeed() - total(me) : total(other) - table.getNeed() - 0.5;
        return table.isLowerWins() ? total(me) - total(other) : total(other) - total(me);
    }

    private static double total(Duelist duelist) {
        return duelist.getTotal() != null ? duelist.getTotal() : 0;
    }

    // ---- the clash: every way to go on, card after card

    private final class Clash {
        private final LightsaberTable _table;
        private final Duelist _me;
        private final Duelist _other;
        private final boolean _attacking;
        private final boolean _strike;
        private final double _won;
        private final double _lost;
        private final State _now;

        /** How it stands: the points behind, the destinies that count, the cards and Force left. */
        private final class State {
            private double gap;
            private List<Double> mine;
            private List<Double> theirs;
            private List<FightCard> cards;
            private int force;
            private int place;
            private boolean pressed;

            private State copy() {
                State state = new State();
                state.gap = gap;
                state.mine = new ArrayList<>(mine);
                state.theirs = new ArrayList<>(theirs);
                state.cards = new ArrayList<>(cards);
                state.force = force;
                state.place = place;
                state.pressed = pressed;
                return state;
            }

            private void lowerTheirs() {
                Double highest = theirs.stream().max(Double::compare).orElse(null);
                if (highest != null) {
                    theirs.remove(highest);
                    gap -= highest;
                }
            }

            /** Replaces one of the own destinies: the lowest, or the highest when the lower total wins. */
            private void replace(double with) {
                Double old = worst();
                if (old != null) {
                    mine.remove(old);
                    mine.add(with);
                    gap += _table.isLowerWins() ? with - old : old - with;
                }
            }

            private Double worst() {
                return (_table.isLowerWins() ? mine.stream().max(Double::compare) : mine.stream().min(Double::compare)).orElse(null);
            }
        }

        private Clash(LightsaberTable table, Duelist me) {
            _table = table;
            _me = me;
            _other = table.getOther(me);
            _attacking = me == table.getAttacker();
            _strike = table.getAttack() == Attack.STRIKE;
            // a strike that misses is answered with a strike back
            double back = 0;
            if (_strike && !table.isStrikeBack() && (_attacking ? _other : me).canStrike()) {
                Fight fight = new Fight(table, Attack.STRIKE, _attacking ? _other : me);
                fight.strikeBack = true;
                back = fight.worth();
            }
            _won = _strike && !_attacking ? back : 1;
            _lost = _strike && _attacking ? back : -1;
            _now = new State();
            _now.gap = behind(table, me, _other);
            _now.mine = values(me);
            _now.theirs = values(_other);
            _now.force = force(me);
            _now.pressed = !table.canPress(me, LightsaberTable.PRESS_PRICE);
            _now.cards = new ArrayList<>();
            for (PhysicalCard card : _game.getGameState().getHand(me.getSeat())) {
                FightCard fightCard = FightCard.forBlueprint(card.getBlueprintId(true));
                if (fightCard != null && !_now.cards.contains(fightCard) && fightCard.getWhen().isBehind() && fightCard.isFor(table.getAttack())
                        && fightCard.getWhen() != (_attacking ? FightCard.When.BEHIND_DEFENDING : FightCard.When.BEHIND_ATTACKING))
                    _now.cards.add(fightCard);
            }
        }

        private List<Double> values(Duelist duelist) {
            List<Double> values = new ArrayList<>();
            for (Duelist.Destiny destiny : duelist.getDestinies())
                if (!destiny.isCanceled())
                    values.add((double) destiny.getValue());
            return values;
        }

        private double worth(DuelOption option) {
            switch (option.action()) {
                case "press":
                    return press(_now, 2);
                case "yield":
                    return stop(_now);
                case "again": {
                    int each = _me.getStrikeBonus();
                    double hits = over(sum(changed(next(_me, 0), each), changed(next(_me, 1), each)), _table.getNeed());
                    return hits * _won + (1 - hits) * _lost + 0.1;
                }
                case "redraw":
                    return redraw(_now, 2) - 0.05;
                default: {
                    FightCard fightCard = fightCard(option.card());
                    return fightCard != null ? play(_now, fightCard, 2) : 0;
                }
            }
        }

        /** The best way on from here. */
        private double best(State state, int deep) {
            double best = stop(state);
            if (state.gap < 0 || deep == 0)
                return best;
            best = Math.max(best, press(state, deep - 1));
            for (FightCard card : state.cards)
                best = Math.max(best, play(state, card, deep - 1));
            return best;
        }

        /** What it is worth to leave it like this: ahead, but the other one may still draw 1 more destiny or play a card. */
        private double stop(State state) {
            if (state.gap > 0)
                return _lost;
            boolean theyPress = _table.canPress(_other, force(_other));
            if (state.gap == 0)
                return theyPress ? 0.5 * _lost : 0;
            double turned = 0;
            double lead = -state.gap;
            if (theyPress) {
                double[] next = next(_other, 0);
                Double highest = state.mine.stream().max(Double::compare).orElse(0.0);
                for (int i = 0; i < MOST; i++)
                    if (next[i] > 0 && Math.max(_table.getPressValue(_other, i - ZERO), i - ZERO > LightsaberTable.FEINT ? 0
                            : _strike && !_attacking ? LightsaberTable.FEINT_AGAINST_DEFENSE : highest) > lead)
                        turned += next[i];
            }
            double cards = lead < THEIR_CARD + 1 ? Math.min(0.45, THEIR_CARD_HELPS * _game.getGameState().getHand(_other.getSeat()).size()) : 0;
            turned = 1 - (1 - turned) * (1 - cards);
            // what is left to answer with
            double left = (!state.pressed && state.force >= _table.getPressPrice() ? 0.4 : 0) + Math.min(0.4, 0.2 * state.cards.size());
            turned *= 1 - Math.min(0.6, left);
            return _won * (1 - turned) + _lost * turned;
        }

        private double press(State state, int deep) {
            int price = _table.getPressPrice();
            if (state.pressed || state.force < price)
                return Double.NEGATIVE_INFINITY;
            double[] next = next(_me, state.place);
            double worth = 0;
            for (int i = 0; i < MOST; i++)
                if (next[i] > 0) {
                    State then = state.copy();
                    then.pressed = true;
                    then.force -= price;
                    then.place++;
                    double printed = i - ZERO;
                    double value = _table.getPressValue(_me, (float) printed);
                    List<Double> from = _table.isLowerWins() ? then.mine : then.theirs;
                    Double highest = from.stream().max(Double::compare).orElse(0.0);
                    double feint = _strike && _attacking ? LightsaberTable.FEINT_AGAINST_DEFENSE : highest;
                    if (printed <= LightsaberTable.FEINT && feint > 0 && feint >= value) {
                        then.gap -= feint;
                        if (!(_strike && _attacking))
                            from.remove(highest);
                    } else {
                        then.gap -= value;
                        if (!_table.isPressSubtracted(_me))
                            then.mine.add(value);
                    }
                    worth += next[i] * best(then, deep);
                }
            return worth - price * force(_table);
        }

        private double redraw(State state, int deep) {
            double[] next = next(_me, state.place);
            double worth = 0;
            for (int i = 0; i < MOST; i++)
                if (next[i] > 0) {
                    State then = state.copy();
                    then.place++;
                    then.replace(_table.getValue(_me, i - ZERO));
                    worth += next[i] * best(then, deep);
                }
            return worth;
        }

        private double play(State state, FightCard card, int deep) {
            if (state.force < card.getForce())
                return Double.NEGATIVE_INFINITY;
            State then = state.copy();
            then.cards.remove(card);
            then.force -= card.getForce();
            double cost = keep(_table, card);
            for (FightCard.Effect effect : card.getEffects(_table.getAttack())) {
                if (!helps(effect.kind(), _strike, _attacking, _table.isLowerWins()))
                    continue;
                switch (effect.kind()) {
                    case AWAY:
                        return -cost;
                    case ADD:
                    case SUBTRACT:
                    case NEED:
                        then.gap -= effect.number();
                        break;
                    case ADD_LOST:
                        then.gap -= LightsaberGameProcess.destinyNumber(_game.getGameState().getTopOfLostPile(_seat));
                        break;
                    case CANCEL_HIGHEST:
                        then.lowerTheirs();
                        break;
                    case ABILITY:
                        then.replace(_me.getAbility());
                        break;
                    case CANCEL_COMBAT_CARD:
                        if (_other.getUsedCombatCard() != null)
                            then.gap -= (_other.getUsedCombatCard().getValue() - average(next(_other, 0)) + effect.number());
                        break;
                    case REDRAW:
                        return redraw(then, deep) - cost;
                    case ADD_DESTINY:
                    case SUBTRACT_DESTINY: {
                        double[] next = next(_me, then.place);
                        double worth = 0;
                        for (int i = 0; i < MOST; i++)
                            if (next[i] > 0) {
                                State drawn = then.copy();
                                drawn.place++;
                                boolean subtracted = effect.kind() == EffectKind.SUBTRACT_DESTINY;
                                double value = subtracted ? i - ZERO + effect.number() : _table.getValue(_me, i - ZERO + effect.number());
                                drawn.gap -= value;
                                if (!subtracted)
                                    drawn.mine.add(value);
                                worth += next[i] * best(drawn, deep);
                            }
                        return worth - cost;
                    }
                    default:
                        break;
                }
            }
            return best(then, deep) - cost;
        }
    }

    // ---- what is known

    private static FightCard fightCard(DuelShownCard card) {
        return card != null ? FightCard.forBlueprint(card.blueprintId()) : null;
    }

    private static int number(String cost) {
        String digits = cost == null ? "" : cost.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    private static double courage(Duelist duelist, Duelist other) {
        return duelist.getId().equals("luke") ? Math.max(0, other.getRounds() - duelist.getRounds()) : 0;
    }

    private int force(Duelist duelist) {
        return _game.getGameState().getForcePile(duelist.getSeat()).size();
    }

    private List<PhysicalCard> reserve(Duelist duelist) {
        return _game.getGameState().getReserveDeck(duelist.getSeat());
    }

    /** Darth Sidious sees the combat cards; the others only know what they are chosen for. */
    private double[] theirCombatCard(Duelist other) {
        if (!_game.getLightsaberTable().getOther(other).getId().equals("sidious"))
            return exactly(THEIR_COMBAT_CARD);
        double sum = 0;
        for (PhysicalCard card : other.getCombatCards())
            sum += LightsaberGameProcess.destinyNumber(card);
        return exactly(sum / other.getCombatCards().size());
    }

    /** Its own cards it has seen; of the other's, those they have shown. */
    private boolean knows(Duelist duelist, PhysicalCard card) {
        return Math.floorMod(card.getCardId() * 7919, 100) < _memory && _game.getLightsaberTable().isKnownTo(_seat, duelist, card);
    }

    private boolean isMine(Duelist duelist) {
        return duelist.getSeat().equals(_seat);
    }

    /** The destiny number of the card this far from the top of the Reserve Deck. */
    private double[] next(Duelist duelist, int place) {
        List<PhysicalCard> reserve = reserve(duelist);
        if (place < reserve.size() && knows(duelist, reserve.get(place)))
            return exactly(LightsaberGameProcess.destinyNumber(reserve.get(place)));
        return unknown(duelist);
    }

    /** A card not seen yet: one of the numbers still missing. The other's deck is not known, only what decks are like. */
    private double[] unknown(Duelist duelist) {
        double[] chances = new double[MOST];
        if (!isMine(duelist)) {
            double[] usual = {0, 0.13, 0.17, 0.23, 0.13, 0.22, 0.12};
            for (int i = 0; i < usual.length; i++)
                chances[ZERO + i] = usual[i];
            return chances;
        }
        List<PhysicalCard> hidden = new ArrayList<>();
        for (List<PhysicalCard> pile : List.of(reserve(duelist), _game.getGameState().getForcePile(duelist.getSeat())))
            for (PhysicalCard card : pile)
                if (!knows(duelist, card))
                    hidden.add(card);
        for (PhysicalCard card : hidden)
            chances[place(LightsaberGameProcess.destinyNumber(card))] += 1.0 / hidden.size();
        if (hidden.isEmpty())
            chances[ZERO + 3] = 1;
        return chances;
    }

    // ---- chances

    private static int place(double number) {
        return Math.max(0, Math.min(MOST - 1, ZERO + (int) Math.round(number)));
    }

    private static double[] exactly(double number) {
        double[] chances = new double[MOST];
        chances[place(number)] = 1;
        return chances;
    }

    /** Each number changed by this much, but not below 0. */
    private static double[] changed(double[] chances, double by) {
        if (by == 0)
            return chances;
        double[] changed = new double[MOST];
        for (int i = 0; i < MOST; i++)
            if (chances[i] > 0)
                changed[place(Math.max(0, i - ZERO + by))] += chances[i];
        return changed;
    }

    private static double[] sum(double[] first, double[] second) {
        double[] sum = new double[MOST];
        for (int i = 0; i < MOST; i++)
            if (first[i] > 0)
                for (int j = 0; j < MOST; j++)
                    if (second[j] > 0)
                        sum[place(i - ZERO + j - ZERO)] += first[i] * second[j];
        return sum;
    }

    private static double average(double[] chances) {
        double sum = 0;
        for (int i = 0; i < MOST; i++)
            sum += (i - ZERO) * chances[i];
        return sum;
    }

    private static double over(double[] chances, double number) {
        double chance = 0;
        for (int i = 0; i < MOST; i++)
            if (i - ZERO > number)
                chance += chances[i];
        return chance;
    }

    private static double less(double[] chances, double number) {
        double chance = 0;
        for (int i = 0; i < MOST; i++)
            if (i - ZERO < number)
                chance += chances[i];
        return chance;
    }
}
