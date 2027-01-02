package com.gempukku.swccgo.ai.senatebattle;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.senatebattle.BattleDestiny;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleOption;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.timing.processes.senatebattle.SenateBattleProcess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The computer's side of a Senate Battle.
 *
 * <p>It knows what a player in its seat could know: the Senate, both scores, its own hand and what it has seen of the decks.
 * Every choice is worth the battle damage it is expected to make or save, less what the cards and the Force could do later.
 * A destiny it has not seen is as likely as the numbers in that deck.</p>
 */
public class SenateBattleAi implements SwccgAiController {
    /** What a point in the totals is worth in damage; some of it will be forfeited away. */
    private static final double POINT = 0.9;
    /** What a point of attrition is worth. */
    private static final double ATTRITION = 0.3;
    /** What a Force and a card kept for later are worth. */
    private static final double FORCE = 0.45;
    private static final double CARD = 0.6;
    /** What a point of forfeit at the Senate is worth. */
    private static final double SHIELD = 0.25;
    /** By how much the lead can still change while the other side has its turn, and after that. */
    private static final double EARLY = 8;
    private static final double LATE = 5;
    /** More than this cannot be told apart. */
    private static final double MOST_DIFFERENCE = 30;

    private final Random _random;
    private SwccgGame _game;
    private SenateBattleTable _table;
    private Delegation _me;
    private Delegation _other;
    /** How far ahead this side is in the battle as things are, and how much of that can still change. */
    private double _lead;
    private double _spread;

    public SenateBattleAi() {
        this(new Random());
    }

    public SenateBattleAi(Random random) {
        _random = random;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        _table = _game != null ? _game.getSenateBattleTable() : null;
        List<SenateBattleOption> options = _table != null ? _table.getOptions(playerId) : null;
        _me = _table != null ? _table.getDelegation(playerId) : null;
        if (options == null || options.isEmpty() || _me == null)
            return "0";
        _other = _table.getOther(_me);
        String ask = _table.getAsk(playerId);
        if (_table.isTutorial() && "turn".equals(ask) && isEnoughForABeginner(options))
            return String.valueOf(options.size() - 1);
        _lead = lead();
        _spread = "turn".equals(_table.getPhase()) ? _table.getProposer() == _me ? EARLY : LATE : 3;
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(options.get(i), ask) + _random.nextDouble() * 0.1;
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    /** Against somebody who plays for the first time: one senator beside the leader on the first motion, two later, and nothing else. */
    private boolean isEnoughForABeginner(List<SenateBattleOption> options) {
        if (!options.get(options.size() - 1).kind().equals("end"))
            return false;
        boolean canDeploy = false;
        for (SenateBattleOption option : options)
            canDeploy |= option.kind().equals("deploy");
        return !canDeploy || _me.getFloor().size() > _table.getNumber();
    }

    private double worth(SenateBattleOption option, String ask) {
        switch (ask) {
            case "turn":
                return inTurn(option);
            case "battle":
                return inBattle(option);
            case "drawn":
                return drawn(option);
            case "response":
                return response(option);
            case "forfeit":
                return forfeit(option);
            case "pick":
                return pick(option);
            default:
                return 0;
        }
    }

    // ---- what things are worth in general

    /** The motions that surely come after this one. */
    private int later() {
        return Math.max(0, _table.getTarget() - _table.getNumber());
    }

    private double price(int force) {
        return force * (later() == 0 ? 0.03 : force(_me) > 8 ? 0.67 * FORCE : FORCE);
    }

    private double cardPrice() {
        return later() == 0 ? 0.1 : CARD;
    }

    /** What a politician at the Senate is worth after this motion. */
    private double future(Politician politician) {
        return later() == 0 ? 0 : 0.8 + 0.45 * Math.min(2, later()) * (SenateBattleTable.politicsOf(politician) * 0.7 + (SenateBattleTable.needsMajority(politician) ? 0.3 : 0.6));
    }

    /** What a politician in hand is worth when used for something else. */
    private double spare(Politician politician) {
        if (later() == 0)
            return 0.1;
        int politicians = 0;
        for (PhysicalCard card : hand())
            politicians += Politician.forBlueprint(card.getBlueprintId(true)) != null ? 1 : 0;
        return 0.3 + 0.35 * SenateBattleTable.politicsOf(politician) + (politicians < 2 ? 0.8 : 0) + (_me.find(politician) != null ? -0.8 : 0);
    }

    /** How far ahead this side will probably be. */
    private double lead() {
        double lead = _table.politics(_me) - _table.politics(_other) + _me.getDestiny() + _me.getBonus() - _other.getDestiny() - _other.getBonus();
        BattleDestiny drawn = _table.getDrawn();
        if (drawn != null)
            return lead + (drawn.getSide() == _me ? drawn.getValue() : -drawn.getValue());
        return lead + _table.battleDestinies(_me) * mean(destinies(_me)) - _table.battleDestinies(_other) * mean(destinies(_other));
    }

    /** What this many points more in the totals are worth: little in a battle that is won or lost by far. */
    private double points(double more) {
        return POINT * (difference(_lead + more) - difference(_lead));
    }

    /** What a battle destiny of this much more is worth: points, and attrition. */
    private double drawn(double more) {
        return points(more) + ATTRITION * more;
    }

    /** The battle damage to expect from a lead, as far as that can be known: less than 0 when it goes against this side. */
    private double difference(double lead) {
        double sum = 0, weight = 0, most = MOST_DIFFERENCE;
        for (int i = -8; i <= 8; i++) {
            double chance = Math.exp(-i * i / 18.0);
            weight += chance;
            sum += chance * Math.max(-most, Math.min(most, lead + _spread * i / 4));
        }
        return sum / weight;
    }

    // ---- the turn

    private double inTurn(SenateBattleOption option) {
        Senator target = senator(option.target());
        switch (option.kind()) {
            case "end":
                return 0;
            case "deploy":
                return deploy(Politician.forBlueprint(option.card().blueprintId()));
            case "lobby": {
                double works = more(destinies(_me), option.value());
                return works * (won(target) + 0.5 + swing(target)) - price(SenateBattleTable.LOBBY_COST);
            }
            case "draw":
                return (hand().size() < 5 ? 0.85 : hand().size() < 7 && force(_me) > 4 ? 0.6 : 0.1) * (later() == 0 ? 0.2 : 1) - price(1);
            case "text":
                return text(option, target);
            default:
                return cardInTurn(option, target) - cardPrice();
        }
    }

    /** What it is worth when one of theirs crosses to this side. */
    private double won(Senator target) {
        return points(2 * _table.politics(target));
    }

    private double deploy(Politician politician) {
        double politics = SenateBattleTable.politicsOf(politician);
        if (politician == Politician.PASSEL_ARGENTE)
            politics += Math.min(2, _table.getLoyal(_other).size());
        int cost = politician.getDeploy();
        // whoever is there can be forfeited in place of the damage
        double shield = Math.min(politician.getForfeit(), 4) * SHIELD;
        return points(politics) + thresholdWorth(politician) + shield + future(politician) + objectiveWorth(politician) - price(cost);
    }

    /** What one more senator is worth for flipping the Objective, or keeping it flipped. */
    private double objectiveWorth(Politician politician) {
        if (!SenateBattleTable.isSenator(politician))
            return 0;
        int senators = _table.countSenators(_me);
        return _table.isFlipped(_me) ? senators < 3 ? 0.6 : 0 : senators >= 2 ? 1.6 : 0.6;
    }

    /** What it is worth for the Objectives when one of theirs crosses to this side. */
    private double swing(Senator target) {
        if (!SenateBattleTable.isSenator(target.getPolitician()))
            return 0;
        return (!_table.isFlipped(_me) && _table.countSenators(_me) == 2 ? 1 : 0) + (_table.isFlipped(_other) && _table.countSenators(_other) == 2 ? 1 : 0);
    }

    /** Whether this politician makes the difference between a battle destiny and none. */
    private double thresholdWorth(Politician politician) {
        int ability = 0;
        for (Senator senator : _table.getSupporters(_me))
            ability += senator.getPolitician().getAbility();
        boolean needed = ability < SenateBattleTable.ABILITY_FOR_DESTINY && ability + politician.getAbility() >= SenateBattleTable.ABILITY_FOR_DESTINY;
        return needed ? drawn(3) : 0;
    }

    private double text(SenateBattleOption option, Senator target) {
        switch (option.action()) {
            case "yarua":
                return points(Math.min(2, _table.politics(target))) - price(1);
            case "tendau_bendon":
                return hand().size() <= 2 ? 0.8 : -1;
            case "lott_dod":
                return hand().size() <= 5 && force(_me) > 2 ? 1 - price(1) : -0.2;
            case "yeb_yeb_ademthorn":
                return 0.4;
            case "valorum":
                return points(option.value()) - price(option.value());
            case "tikkes":
                return hand().size() < 7 && force(_me) > 2 ? 0.7 - price(1) * 0.5 : -0.2;
            case "objective_random":
                return (_game.getGameState().getHand(_other.getSeat()).size() >= 2 ? 1.5 : 0.8) * (later() == 0 ? 0.5 : 1) - price(3);
            case "objective_fetch":
                return holdsPolitician() ? 1 : 0.5;
            case "objective_clear": {
                int used = 0;
                for (EffectOnTable effect : _me.getEffects())
                    used += effect.getSenator() != null ? 1 : 0;
                return used * (spareSenators() > 0 ? 1.3 : 0.3) - price(2);
            }
            case "effect_12_40_mine":
            case "effect_12_40_theirs":
                return 0.4;
            case "effect_12_127":
                return 0.9;
            case "effect_12_48":
                return hand().size() > 5 || hasBarred() ? 0.7 : -0.3;
            default:
                return 0;
        }
    }

    private boolean hasBarred() {
        for (PhysicalCard card : hand())
            if (_me.barredAsUnique(card) != null)
                return true;
        return false;
    }

    /** The politicians in hand that could go on a Political Effect. */
    private int spareSenators() {
        int count = 0;
        for (PhysicalCard card : hand()) {
            Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
            count += politician != null && SenateBattleTable.isSenator(politician) ? 1 : 0;
        }
        return count;
    }

    private double cardInTurn(SenateBattleOption option, Senator target) {
        Tactic tactic = Tactic.forBlueprint(option.card().blueprintId());
        double force = price(tactic.getForce());
        switch (option.action()) {
            case "vote_now": {
                int cards = Math.min(Math.min(4, _table.politics(_me) - _table.politics(_other)), SenateBattleTable.MOST_CARDS + 1 - hand().size());
                return more(destinies(_me), 2) * cards * (later() == 0 ? 0.15 : 0.7);
            }
            case "might_retrieve": {
                int amount = Math.min(_me.getDamage(), _table.getLoyal(_me).size());
                return amount * (amount < 3 && later() > 0 ? 0.6 : 1) - force;
            }
            case "might_fetch":
                return (holdsPolitician() ? 0.4 : force(_me) >= 3 ? 2.5 : 1.2) * (later() == 0 ? 0.7 : 1) - force;
            case "leadership_activate":
                return 0.8 * price(1) + 0.3;
            case "leadership_send": {
                double least = 99;
                for (Senator mine : _table.getForfeitable(_me))
                    least = Math.min(least, points(_table.politics(mine)) + future(mine.getPolitician()));
                return points(_table.politics(target)) + future(target.getPolitician()) - least;
            }
            case "payroll":
                return points(2 * _table.politics(target)) - force;
            case "security_control":
            case "hovercam":
            case "subtract":
            case "add":
            case "leaving":
                return effect(tactic) - force;
            case "board":
                return bestEffect() - force;
            case "alter":
                return (1 - more(destinies(_me), _table.bestAbility(_me) - 1)) * 1.7;
            case "go_back":
                if (target.hasCrossed())
                    return points(_table.politics(target)) + 0.7;
                return -2;
            default:
                return 0;
        }
    }

    /** What an Effect on the table is worth. */
    private double effect(Tactic tactic) {
        switch (tactic) {
            case SECURITY_CONTROL:
                return _me.count(tactic) > 0 ? 0 : 0.5 + later();
            case HOVERCAM:
                return _me.count(tactic) > 0 ? 0 : later() * 0.7;
            case LEAVING:
                return 1.5 * later();
            case SUBTRACT:
            case ADD:
                return later() == 0 && !holdsPolitician() ? 0 : 1.2;
            default:
                return 0;
        }
    }

    /** What the best Effect that may still be in the Reserve Deck is worth, less the Force it takes to deploy it. */
    private double bestEffect() {
        double best = 0;
        for (PhysicalCard card : _game.getGameState().getReserveDeck(_me.getSeat())) {
            Tactic tactic = Tactic.forBlueprint(card.getBlueprintId(true));
            if (tactic != null && tactic.stays())
                best = Math.max(best, effect(tactic) - price(tactic.getForce()));
        }
        return best;
    }

    // ---- the battle

    private double inBattle(SenateBattleOption option) {
        Senator target = senator(option.target());
        double mean = mean(destinies(_me)), destiny = drawn(mean);
        if ("pass".equals(option.kind()))
            return 0;
        double force = option.action().endsWith("_use") ? 0 : price(Tactic.forBlueprint(option.card().blueprintId()).getForce());
        double worth;
        switch (option.action()) {
            case "go_back":
                worth = target.hasCrossed() ? points(_table.politics(target)) + 0.5 : -1;
                break;
            case "go_back_destiny":
                worth = points(mean - _table.politics(target)) + mean * ATTRITION;
                break;
            case "stay_here":
                worth = destiny;
                break;
            default:
                worth = 0;
                break;
        }
        return worth - force - cardPrice();
    }

    private double drawn(SenateBattleOption option) {
        BattleDestiny drawn = _table.getDrawn();
        int value = drawn.getValue();
        switch (option.action()) {
            case "add_use":
                return drawn(3) - spare(placed(option)) - 0.4;
            case "orn_free_taa":
                return hand().size() < 8 ? 0.8 : 0;
            case "subtract_use":
                return drawn(Math.min(3, value)) - spare(placed(option)) - 0.4;
            case "palpatine":
                return points(value) - price(1) - (value < 3 && _other.getAddedDestinies() > 0 ? 1 : 0);
            case "liana_merian":
                return drawn(value) * 0.7 + 0.1;
            default:
                return 0;
        }
    }

    private double response(SenateBattleOption option) {
        switch (option.action()) {
            case "sense":
                return (1 - more(destinies(_me), _table.bestAbility(_me) - 1)) * sensed() - cardPrice();
            case "pay":
                return drawn(option.value()) - price(2);
            case "lose_force":
                return option.value() > 0 ? drawn(option.value()) - 2 : -1;
            default:
                return 0;
        }
    }

    /** What the card they have just played will do to this side. */
    private double sensed() {
        for (SenateBattleOption option : _table.getOptions(_me.getSeat()))
            if ("pass".equals(option.action()) && option.card() != null) {
                Tactic tactic = Tactic.forBlueprint(option.card().blueprintId());
                Senator target = senator(option.target());
                if (tactic == Tactic.ACCUSATIONS && target != null)
                    return points(_table.politics(target));
                if (tactic == Tactic.PAYROLL && target != null)
                    return points(2 * _table.politics(target));
                return tactic == Tactic.BOARD || tactic == Tactic.ALTER ? 0.8 : 2.2;
            }
        return 0;
    }

    /** What is left to pay afterwards, and what the senator would still have done. */
    private double forfeit(SenateBattleOption option) {
        int attrition = _me.getAttrition(), damage = _me.getBattleDamage();
        switch (option.action()) {
            case "take":
                return -damage;
            case "leaving":
                return -(later() == 0 ? 0 : 1.5);
            default:
                break;
        }
        Senator senator = senator(option.target());
        int forfeit = _table.forfeit(senator);
        double left = Math.max(0, damage - forfeit), again = attrition > forfeit ? 2 : 0;
        // too much forfeit is wasted on little attrition
        return -left - again - future(senator.getPolitician()) - 0.05 * Math.max(0, forfeit - Math.max(attrition, damage));
    }

    private double pick(SenateBattleOption option) {
        Politician politician = option.card() != null ? Politician.forBlueprint(option.card().blueprintId()) : null;
        switch (option.action()) {
            case "top_mine":
                return option.value() * 0.3;
            case "top_theirs":
                return -option.value() * 0.3;
            case "place": {
                for (PhysicalCard card : hand())
                    if (card.getCardId() == option.card().cardId())
                        return _me.barredAsUnique(card) != null ? 2 : politician != null ? 0.5 - 0.2 * SenateBattleTable.politicsOf(politician) : 0.2;
                return 0;
            }
            case "fetch":
                if (politician == null)
                    return effect(Tactic.forBlueprint(option.card().blueprintId()));
                if (_me.find(politician) != null)
                    return 0.2;
                return deploy(politician) - (politician.getDeploy() > force(_me) ? 2 : 0);
            case "send": {
                Senator mine = senator(option.target());
                return points(-_table.politics(mine)) - future(mine.getPolitician());
            }
            case "take":
                if (politician != null)
                    return _me.find(politician) != null ? 0 : 2 + 0.3 * SenateBattleTable.politicsOf(politician);
                return 1.2 + (option.card().destiny() != null ? -0.05 * option.card().destiny() : 0);
            case "lose":
                return option.value() >= 4 ? (option.value() - 3) * 0.7 - 1 : -1;
            default:
                return 0;
        }
    }

    // ---- what it knows

    private Senator senator(int cardId) {
        if (cardId == 0)
            return null;
        Senator senator = _me.getSenator(cardId);
        return senator != null ? senator : _other.getSenator(cardId);
    }

    /** The politician in hand who would be placed on a Political Effect. */
    private Politician placed(SenateBattleOption option) {
        for (PhysicalCard card : hand())
            if (card.getCardId() == option.actor())
                return Politician.forBlueprint(card.getBlueprintId(true));
        return Politician.LEIA;
    }

    /** How likely each number is as the next destiny of a side: certain when this player has seen that card. */
    private double[] destinies(Delegation side) {
        double[] chances = new double[9];
        List<PhysicalCard> cards = new ArrayList<>(_game.getGameState().getReserveDeck(side.getSeat()));
        if (cards.isEmpty())
            cards.addAll(_game.getGameState().getUsedPile(side.getSeat()));
        if (cards.isEmpty()) {
            chances[0] = 1;
            return chances;
        }
        if (_me.knows(cards.get(0))) {
            chances[number(cards.get(0))] = 1;
            return chances;
        }
        // whatever is not known could be next, in the Force Pile or in their hand
        cards.removeIf(_me::knows);
        cards.addAll(_game.getGameState().getForcePile(side.getSeat()));
        if (side != _me)
            cards.addAll(_game.getGameState().getHand(side.getSeat()));
        for (PhysicalCard card : cards)
            chances[number(card)] += 1.0 / cards.size();
        return chances;
    }

    private static int number(PhysicalCard card) {
        return Math.max(0, Math.min(8, Math.round(SenateBattleProcess.destinyNumber(card))));
    }

    private double mean(double[] chances) {
        double mean = 0;
        for (int i = 0; i < chances.length; i++)
            mean += i * chances[i];
        return mean;
    }

    /** The chance of more than a number. */
    private static double more(double[] chances, int than) {
        double sum = 0;
        for (int i = Math.max(0, than + 1); i < chances.length; i++)
            sum += chances[i];
        return sum;
    }

    private boolean holdsPolitician() {
        for (PhysicalCard card : hand()) {
            Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
            if (politician != null && _me.find(politician) == null)
                return true;
        }
        return false;
    }

    private List<PhysicalCard> hand() {
        return _game.getGameState().getHand(_me.getSeat());
    }

    private int force(Delegation side) {
        return _game.getGameState().getForcePile(side.getSeat()).size();
    }
}
