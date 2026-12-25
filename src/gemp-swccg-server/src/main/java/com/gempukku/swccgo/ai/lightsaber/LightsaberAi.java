package com.gempukku.swccgo.ai.lightsaber;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.timing.processes.lightsaber.LightsaberGameProcess;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The computer's duelist in a lightsaber match.
 *
 * <p>It knows what a player in its seat could know: both characters, what lies open, how many combat cards the other one
 * has, its own hand and deck, and, because it keeps track, where the cards are that it has seen since the decks were
 * shuffled. A card it has not seen is only as likely as the numbers still missing. Each choice is worth what it changes in
 * the chance to win the round, less what it uses up. Now and then it loses track of a card.</p>
 */
public class LightsaberAi implements SwccgAiController {
    /** What a card kept for later is worth, as a chance to win a round. */
    private static final double CARD = 0.09;
    private static final double FORCE = 0.045;
    /** The other one's combat cards are chosen for their destiny numbers. */
    private static final int THEIR_COMBAT_CARD = 5;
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
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(table, me, table.getOther(me), options, options.get(i));
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double worth(LightsaberTable table, Duelist me, Duelist other, List<DuelOption> options, DuelOption option) {
        boolean decisive = other.getRounds() == table.getTarget() - 1 || me.getRounds() == table.getTarget() - 1;
        double keep = decisive ? CARD / 2 : CARD;
        double destiny = option.card() != null && option.card().printed() != null ? option.card().printed() : 0;
        FightCard fightCard = option.card() != null ? FightCard.forBlueprint(option.card().blueprintId()) : null;
        double average = average(unknown(me));
        String action = option.action();
        if (action.startsWith("activate"))
            return activate(me, Integer.parseInt(action.substring("activate".length())));
        switch (action) {
            // ---- before the attack
            case "stack":
                // a high number that is no use in hand comes around again; better than the best activation alone
                return bestActivation(me, options) + (destiny >= 5 && fightCard == null && me.getCombatCards().size() == 2 ? 0.3 : -5);
            case "place":
                return destiny - average - 0.8 - (fightCard != null ? 1 : 0);
            case "scheme":
                return destiny - 3.9;
            case "fetch":
                return 3;
            case "strike":
                return strike(me, other) - LightsaberTable.ATTACK_PRICE * FORCE;
            case "combat":
            case "duel":
            case "throw": {
                Attack attack = "combat".equals(action) ? Attack.COMBAT : Attack.DUEL;
                return edge(me, other, attack, ("throw".equals(action) ? 2 : 0) + (attack == Attack.DUEL ? LightsaberTable.CHALLENGE : 0)) + 0.03 * support(me, attack)
                        - (attack == Attack.COMBAT ? 0 : FORCE) - ("throw".equals(action) ? (decisive ? 0.02 : 0.2) : 0);
            }

            // ---- an answer
            case "pass":
            case "yield":
            case "allow":
            case "giveUp":
                return 0;
            case "pay":
                return 0.35 - (option.cost() != null && option.cost().contains("4") ? 0.2 : 0);

            // ---- combat cards or destiny
            case "use":
                return destiny + average(next(me, 0)) - 0.4;
            case "useBoth": {
                double sum = 0;
                for (PhysicalCard card : me.getCombatCards())
                    sum += LightsaberGameProcess.destinyNumber(card);
                return sum - 0.8;
            }
            case "draw":
                return average(next(me, 0)) + average(next(me, 1));

            // ---- in the clash
            case "press":
                return press(table, me, other, decisive);
            case "redraw":
                return over(next(me, 0), behind(table, me, other) + me.getDestiny(false).getValue()) + 0.5 * over(next(me, 0), me.getDestiny(false).getValue()) - 0.1;
            case "again":
                return 0.9;

            case "cancel":
                return 0.6;
            case "sense":
                return less(next(me, 0), me.getAbility()) - 0.35;
            default:
                break;
        }
        if (fightCard == null)
            return 0;
        double cost = keep + fightCard.getForce() * FORCE;
        if (table.getAttack() == null || table.getPhase().equals("attack"))
            return fightCard == FightCard.FORCE_PUSH ? (edge(me, other, Attack.COMBAT, 0) > 0.1 ? 2 : -1) : -1;
        if (table.getPhase().equals("answer"))
            return answer(table, me, other, fightCard) - cost;
        return clash(table, me, other, options, fightCard) - cost;
    }

    // ---- lining up the destinies

    /** What it is worth to have the destinies after this many cards on top, and the Force. */
    private double activate(Duelist me, int cards) {
        double worth = average(next(me, cards)) + average(next(me, cards + 1)) + 0.6 * average(next(me, cards + 2)) + 0.3 * average(next(me, cards + 3));
        int force = force(me);
        int need = LightsaberTable.PRESS_PRICE;
        for (int i = 0; i < cards; i++)
            worth += force + i < need ? 2.4 : force + i < need * 1.7 ? 1.5 / need : force + i < need * 2.4 ? 0.4 / need : 0;
        return worth;
    }

    private double bestActivation(Duelist me, List<DuelOption> options) {
        double best = 0;
        for (DuelOption option : options)
            if (option.action().startsWith("activate"))
                best = Math.max(best, activate(me, Integer.parseInt(option.action().substring("activate".length()))));
        return best;
    }

    // ---- choosing an attack

    private double strike(Duelist me, Duelist other) {
        double help = holds(me, FightCard.FORCE_LIGHTNING) ? 3.5 : holds(me, FightCard.DARK_STRIKE) ? 2.5 : 0;
        double hit = hits(me, other.getDefense(), help + 1.2 * (presses(me) - presses(other)));
        double back = other.canStrike() ? hits(other, me.getDefense(), 1.2 * (presses(other) - presses(me)) + (other.getId().equals("mace") ? 2 : 0)) : 0;
        return hit - (1 - hit) * back * 0.9;
    }

    private double hits(Duelist attacker, double defense, double help) {
        return over(sum(next(attacker, 0), next(attacker, 1)), defense - 2 * attacker.getStrikeBonus() - help);
    }

    /** Chance to win less chance to lose. */
    private double edge(Duelist me, Duelist other, Attack attack, double more) {
        double gap = more + (attack == Attack.DUEL ? me.getDuelNumber() + me.getDuelBonus() - other.getDuelNumber() - other.getDuelBonus()
                : me.getCombatBonus() - other.getCombatBonus());
        gap += courage(me, other) - courage(other, me);
        gap += 1.2 * (presses(me) - presses(other));
        double[] mine = attack == Attack.COMBAT ? withCombatCards(me) : sum(next(me, 0), next(me, 1));
        double[] theirs = sum(next(other, 0), next(other, 1));
        if (attack == Attack.COMBAT && !other.getCombatCards().isEmpty()) {
            double[] hidden = exactly(THEIR_COMBAT_CARD);
            theirs = other.getCombatCards().size() == 2 ? sum(hidden, hidden) : sum(hidden, next(other, 0));
        }
        double win = 0;
        for (int i = 0; i < MOST; i++)
            for (int j = 0; j < MOST; j++) {
                double chance = mine[i] * theirs[j];
                if (chance > 0)
                    win += chance * Math.max(-1, Math.min(1, (i + gap - j) / 1.5));
            }
        return win;
    }

    private double[] withCombatCards(Duelist me) {
        double[] best = sum(next(me, 0), next(me, 1));
        List<PhysicalCard> cards = me.getCombatCards();
        for (PhysicalCard card : cards) {
            double[] one = sum(exactly(LightsaberGameProcess.destinyNumber(card)), next(me, 0));
            if (average(one) > average(best))
                best = one;
        }
        if (cards.size() == 2) {
            double[] both = exactly(LightsaberGameProcess.destinyNumber(cards.get(0)) + LightsaberGameProcess.destinyNumber(cards.get(1)));
            if (average(both) > average(best))
                best = both;
        }
        return best;
    }

    private static double courage(Duelist duelist, Duelist other) {
        return duelist.getId().equals("luke") ? Math.max(0, other.getRounds() - duelist.getRounds()) : 0;
    }

    /** How often a duelist could press with the Force there is. */
    private double presses(Duelist duelist) {
        int force = force(duelist);
        return force >= LightsaberTable.PRESS_PRICE ? 1 : force > 0 ? 0.4 : 0;
    }

    // ---- answers and the clash

    /** How much of a round an answer saves. */
    private double answer(LightsaberTable table, Duelist me, Duelist other, FightCard fightCard) {
        double danger = table.getAttack() == Attack.STRIKE ? hits(other, me.getDefense(), 1.2 * (presses(other) - presses(me))) : -edge(me, other, table.getAttack(), 0);
        // a canceled strike can't be answered with a strike back
        if (table.getAttack() == Attack.STRIKE && !table.isStrikeBack())
            danger -= (1 - danger) * 0.3 * (me.canStrike() ? 1 : 0);
        switch (fightCard) {
            case DODGE:
                return danger * 0.95 + 0.1;
            case CLINGING_TO_THE_EDGE:
                return 0.3;
            case FORCE_PUSH:
                return 0.25;
            case PROJECTIVE_TELEPATHY:
                return Math.max(danger, 0) * (force(other) < 2 ? 1 : 0.6) + 0.05;
            default:
                return danger + 0.02;
        }
    }

    /** What must be made up to lead; in a strike the defender leads a tie. */
    private double behind(LightsaberTable table, Duelist me, Duelist other) {
        if (table.getAttack() != Attack.STRIKE)
            return other.getTotal() - me.getTotal();
        return me == table.getAttacker() ? table.getNeed() - me.getTotal() : other.getTotal() - table.getNeed() - 0.5;
    }

    private double press(LightsaberTable table, Duelist me, Duelist other, boolean decisive) {
        int price = table.getPressPrice();
        double needs = behind(table, me, other);
        double lift = (me.getId().equals("emperor") ? 1 : 0)
                + (table.getAttack() == Attack.STRIKE && me == table.getAttacker() ? me.getStrikeBonus() : 0);
        double[] first = next(me, 0);
        double now = over(first, needs - lift) + 0.3 * exact(first, needs - lift);
        // the other one may press too
        double stays = 1 - 0.13 * Math.min(3, presses(other));
        double value = decisive ? FORCE * 0.5 : FORCE;
        double lost = table.getAttack() == Attack.STRIKE && me == table.getAttacker() ? 0.8 : 1;
        return now * stays * lost - price * value - 0.02;
    }

    /** How likely a card, with what else can be played, turns the clash around. */
    private double clash(LightsaberTable table, Duelist me, Duelist other, List<DuelOption> options, FightCard fightCard) {
        double needs = behind(table, me, other);
        double[] next = next(me, 0);
        double turns;
        double gain = 0;
        switch (fightCard) {
            case HOUJIX:
            case GHHHK:
            case A_JEDIS_RESILIENCE:
                // when nothing else helps
                return needs > 6 || !table.canPress(me, force(me)) ? 0.8 : 0.2;
            case SWING_AND_A_MISS:
            case COURAGE_OF_A_SKYWALKER:
            case THE_FORCE_IS_STRONG_WITH_THIS_ONE:
            case FOCUSED_ATTACK:
            case I_HAVE_YOU_NOW:
            case RELEASE_YOUR_ANGER:
                turns = over(next, needs) + 0.3 * exact(next, needs);
                return turns + (1 - turns) * 0.3 * thenPress(table, me, needs - average(next), 1);
            case A_JEDIS_PATIENCE:
                return over(next, needs + me.getDestiny(false).getValue());
            case STRIKE_BLOCKED:
            case BLOW_PARRIED:
                return less(next(other, 0), other.getUsedCombatCard().getValue() - needs + 1);
            case A_JEDIS_FOCUS:
                gain = LightsaberGameProcess.destinyNumber(_game.getGameState().getTopOfLostPile(me.getSeat()));
                break;
            case GLANCING_BLOW:
            case END_THIS_DESTRUCTIVE_CONFLICT:
                gain = other.getDestiny(true).getValue();
                break;
            case SMOKE_SCREEN:
                gain = me.getAbility() - me.getDestiny(false).getValue();
                break;
            case DARK_STRIKE:
                gain = 3;
                break;
            case FORCE_LIGHTNING:
                gain = 4;
                break;
            case DONT_TREAD_ON_ME:
            case SURFACE_DEFENSE:
            case VADERS_ANGER:
            case THE_EBB_OF_BATTLE:
                gain = 1;
                break;
            default:
                return 0;
        }
        if (gain > needs)
            return 1;
        if (gain == needs)
            return 0.4;
        // it helps together with pressing
        return 0.75 * (thenPress(table, me, needs - gain, 0) - thenPress(table, me, needs, 0));
    }

    /** How likely one press makes up this much, once the next cards are used. */
    private double thenPress(LightsaberTable table, Duelist me, double needs, int after) {
        return table.canPress(me, force(me)) ? over(next(me, after), needs) : 0;
    }

    /** How many cards in hand help in this attack. */
    private int support(Duelist me, Attack attack) {
        int count = 0;
        for (PhysicalCard card : _game.getGameState().getHand(me.getSeat())) {
            FightCard fightCard = FightCard.forBlueprint(card.getBlueprintId(true));
            if (fightCard != null && fightCard.isFor(attack) && fightCard.getWhen().name().toLowerCase(Locale.ROOT).startsWith("behind"))
                count++;
        }
        return Math.min(3, count);
    }

    private boolean holds(Duelist me, FightCard wanted) {
        for (PhysicalCard card : _game.getGameState().getHand(me.getSeat()))
            if (FightCard.forBlueprint(card.getBlueprintId(true)) == wanted)
                return true;
        return false;
    }

    private int force(Duelist duelist) {
        return _game.getGameState().getForcePile(duelist.getSeat()).size();
    }

    // ---- how likely each destiny number is

    /** Its own cards it has seen; of the other's, those everybody has seen. */
    private boolean knows(Duelist duelist, PhysicalCard card) {
        return Math.floorMod(card.getCardId() * 7919, 100) < _memory && duelist.isKnown(card, !isMine(duelist));
    }

    private boolean isMine(Duelist duelist) {
        return duelist.getSeat().equals(_seat);
    }

    /** The destiny number of the card this far from the top of the Reserve Deck. */
    private double[] next(Duelist duelist, int place) {
        List<PhysicalCard> reserve = _game.getGameState().getReserveDeck(duelist.getSeat());
        if (place < reserve.size() && knows(duelist, reserve.get(place)))
            return exactly(LightsaberGameProcess.destinyNumber(reserve.get(place)));
        return unknown(duelist);
    }

    /** A card not seen yet: one of the numbers still missing. The other's deck is not known, only what decks are like. */
    private double[] unknown(Duelist duelist) {
        double[] chances = new double[MOST];
        if (!isMine(duelist)) {
            double[] usual = {0, 0.14, 0.14, 0.2, 0.12, 0.27, 0.13};
            for (int i = 0; i < usual.length; i++)
                chances[ZERO + i] = usual[i];
            return chances;
        }
        List<PhysicalCard> hidden = new ArrayList<>();
        for (List<PhysicalCard> pile : List.of(_game.getGameState().getReserveDeck(duelist.getSeat()), _game.getGameState().getForcePile(duelist.getSeat())))
            for (PhysicalCard card : pile)
                if (!knows(duelist, card))
                    hidden.add(card);
        for (PhysicalCard card : hidden)
            chances[place(LightsaberGameProcess.destinyNumber(card))] += 1.0 / hidden.size();
        if (hidden.isEmpty())
            chances[ZERO + 3] = 1;
        return chances;
    }

    private static int place(double number) {
        return Math.max(0, Math.min(MOST - 1, ZERO + (int) Math.round(number)));
    }

    private static double[] exactly(double number) {
        double[] chances = new double[MOST];
        chances[place(number)] = 1;
        return chances;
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

    private static double exact(double[] chances, double number) {
        return number == Math.rint(number) && number > -ZERO && number < MOST - ZERO ? chances[place(number)] : 0;
    }

    private static double less(double[] chances, double number) {
        double chance = 0;
        for (int i = 0; i < MOST; i++)
            if (i - ZERO < number)
                chance += chances[i];
        return chance;
    }
}
