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

import java.util.List;
import java.util.Locale;

/**
 * The computer's duelist in a lightsaber match.
 *
 * <p>It knows what a player at the table knows: both characters, what lies open, how many combat cards the other one has,
 * its own hand and which cards are still in its own Reserve Deck (not their order). Each choice is worth what it changes
 * in the chance to win the round, less what it uses up.</p>
 */
public class LightsaberAi implements SwccgAiController {
    /** What a card kept for later is worth, as a chance to win a round. */
    private static final double CARD = 0.12;
    private static final double FORCE = 0.03;
    /** The other one's combat cards are chosen for their destiny numbers. */
    private static final double THEIR_COMBAT_CARD = 5;
    private static final int MOST = 12;

    private SwccgGame _game;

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
        double[] deck = destinies(me);
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(table, me, table.getOther(me), options, options.get(i), deck);
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double worth(LightsaberTable table, Duelist me, Duelist other, List<DuelOption> options, DuelOption option, double[] deck) {
        boolean lastChance = other.getRounds() == table.getTarget() - 1;
        double keep = lastChance ? CARD / 3 : CARD;
        double destiny = option.card() != null && option.card().printed() != null ? option.card().printed() : 0;
        FightCard fightCard = option.card() != null ? FightCard.forBlueprint(option.card().blueprintId()) : null;
        double average = average(deck);
        switch (option.action()) {
            // ---- before the attack
            case "place":
                return destiny - average - 1 - (fightCard != null ? 1 : 0);
            case "fetch":
                return 3;
            case "strike":
                return chanceToHit(me, other.getDefense() - (holds(me, FightCard.FORCE_LIGHTNING) ? 4 : holds(me, FightCard.DARK_STRIKE) ? 3 : 0), deck) - 0.12;
            case "combat":
            case "duel":
            case "throw": {
                double edge = edge(me, other, "combat".equals(option.action()) ? Attack.COMBAT : Attack.DUEL, deck);
                if ("throw".equals(option.action()))
                    edge += 0.24 - (lastChance || me.getRounds() == table.getTarget() - 1 ? 0.05 : 0.3);
                return edge + 0.05 * support(me, "combat".equals(option.action()) ? Attack.COMBAT : Attack.DUEL) - ("combat".equals(option.action()) ? 0 : FORCE);
            }

            // ---- an answer
            case "pass":
            case "yield":
            case "allow":
            case "giveUp":
                return 0;
            case "pay":
                return 0.4 - (option.cost() != null && option.cost().contains("4") ? 0.2 : 0);

            // ---- combat cards or destiny
            case "use":
                return destiny + average - 0.7;
            case "useBoth": {
                double sum = 0;
                for (PhysicalCard card : me.getCombatCards())
                    sum += LightsaberGameProcess.destinyNumber(card);
                return sum - 1.4;
            }
            case "draw":
                return 2 * average;

            // ---- the special abilities in the clash cost no card
            case "redraw":
            case "again":
                return 1;

            case "cancel":
                return 0.6;
            case "sense":
                return less(deck, me.getAbility()) - 0.35;
            default:
                break;
        }
        if (fightCard == null)
            return 0;
        double cost = keep + fightCard.getForce() * FORCE;
        if (table.getAttack() == null || table.getPhase().equals("attack"))
            return fightCard == FightCard.FORCE_PUSH ? 2 : -1;
        if (table.getPhase().equals("answer"))
            return answer(table, me, other, fightCard, deck) - cost;
        return clash(table, me, other, options, fightCard, deck) - cost;
    }

    /** How much of a round an answer saves. */
    private double answer(LightsaberTable table, Duelist me, Duelist other, FightCard fightCard, double[] deck) {
        double danger = table.getAttack() == Attack.STRIKE ? chanceToHit(other, me.getDefense(), deck) : -edge(me, other, table.getAttack(), deck);
        switch (fightCard) {
            case DODGE:
                return danger * 0.9;
            case CLINGING_TO_THE_EDGE:
                return 0.35;
            case FORCE_PUSH:
                return table.getAttack() == Attack.STRIKE ? 0.1 : 0.3;
            case PROJECTIVE_TELEPATHY:
                return Math.max(danger, 0.1) * (force(other) < 2 ? 1 : 0.6) + 0.05;
            default:
                return danger + 0.05;
        }
    }

    /** How likely a card, with what else can be played, turns the clash around. */
    private double clash(LightsaberTable table, Duelist me, Duelist other, List<DuelOption> options, FightCard fightCard, double[] deck) {
        double behind;
        boolean defendingStrike = false;
        if (table.getAttack() == Attack.STRIKE) {
            boolean attacking = me == table.getAttacker();
            behind = attacking ? table.getNeed() - me.getTotal() : other.getTotal() - table.getNeed() - 0.5;
            defendingStrike = !attacking;
        } else
            behind = other.getTotal() - me.getTotal();
        // each further card may add about this much
        double more = 0;
        for (DuelOption option : options) {
            FightCard also = "card".equals(option.kind()) ? FightCard.forBlueprint(option.card().blueprintId()) : null;
            if (also != null && also != fightCard)
                more += 1;
        }
        double needs = behind - Math.min(more, 2);
        switch (fightCard) {
            case HOUJIX:
            case GHHHK:
            case A_JEDIS_RESILIENCE:
                // when nothing else helps
                return more > 0 && behind <= 4 ? 0.25 : 0.8;
            case SWING_AND_A_MISS:
                return over(deck, needs);
            case A_JEDIS_FOCUS:
                return sure(LightsaberGameProcess.destinyNumber(_game.getGameState().getTopOfLostPile(me.getSeat())), needs);
            case A_JEDIS_PATIENCE:
                return over(deck, needs + me.getDestiny(false).getValue());
            case COURAGE_OF_A_SKYWALKER:
            case THE_FORCE_IS_STRONG_WITH_THIS_ONE:
            case FOCUSED_ATTACK:
            case I_HAVE_YOU_NOW:
            case RELEASE_YOUR_ANGER:
                return over(deck, needs);
            case GLANCING_BLOW:
            case END_THIS_DESTRUCTIVE_CONFLICT:
                return sure(other.getDestiny(true).getValue(), needs);
            case STRIKE_BLOCKED:
            case BLOW_PARRIED:
                return less(deck, other.getUsedCombatCard().getValue() - needs + 1);
            case SMOKE_SCREEN:
                return sure(me.getAbility() - me.getDestiny(false).getValue(), needs);
            case DARK_STRIKE:
                return sure(3, needs);
            case FORCE_LIGHTNING:
                return sure(4, needs);
            case DONT_TREAD_ON_ME:
            case SURFACE_DEFENSE:
            case VADERS_ANGER:
            case THE_EBB_OF_BATTLE:
                return sure(1, needs);
            default:
                return defendingStrike ? 0.2 : 0;
        }
    }

    private static double sure(double gain, double needs) {
        return gain > needs ? 1 : gain == needs ? 0.4 : 0;
    }

    /** Chance to win less chance to lose. */
    private double edge(Duelist me, Duelist other, Attack attack, double[] deck) {
        double mine = attack == Attack.DUEL ? me.getDuelNumber() + me.getDuelBonus() : me.getCombatBonus();
        double theirs = attack == Attack.DUEL ? other.getDuelNumber() + other.getDuelBonus() : other.getCombatBonus();
        double average = average(deck);
        double gap = mine - theirs;
        for (PhysicalCard card : me.getCombatCards())
            gap += Math.max(0, LightsaberGameProcess.destinyNumber(card) - average);
        gap -= other.getCombatCards().size() * (THEIR_COMBAT_CARD - average);
        // the difference of four destiny spreads about 3.8
        return Math.tanh(gap / 3.8 * 0.8);
    }

    private double chanceToHit(Duelist attacker, double defense, double[] deck) {
        double needs = defense - 2 * attacker.getStrikeBonus();
        double chance = 0;
        for (int i = 0; i < MOST; i++)
            for (int j = 0; j < MOST; j++)
                if (i + j > needs)
                    chance += deck[i] * deck[j];
        return chance;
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

    /** How likely each destiny number is, from the cards still in the duelist's own Reserve Deck. */
    private double[] destinies(Duelist me) {
        double[] chances = new double[MOST];
        List<PhysicalCard> cards = _game.getGameState().getReserveDeck(me.getSeat());
        for (PhysicalCard card : cards)
            chances[Math.max(0, Math.min(MOST - 1, Math.round(LightsaberGameProcess.destinyNumber(card))))] += 1.0 / cards.size();
        if (cards.isEmpty())
            chances[3] = 1;
        return chances;
    }

    private static double average(double[] deck) {
        double sum = 0;
        for (int i = 0; i < deck.length; i++)
            sum += i * deck[i];
        return sum;
    }

    private static double over(double[] deck, double number) {
        double chance = 0;
        for (int i = 0; i < deck.length; i++)
            if (i > number)
                chance += deck[i];
        return chance;
    }

    private static double less(double[] deck, double number) {
        double chance = 0;
        for (int i = 0; i < deck.length; i++)
            if (i < number)
                chance += deck[i];
        return chance;
    }
}
