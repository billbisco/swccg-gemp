package com.gempukku.swccgo.ai.podrace;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.podrace.PodraceOption;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.timing.processes.podrace.PodraceGameProcess;

import java.util.List;

/**
 * The computer's racer in a Podrace.
 *
 * <p>It knows what a player at the table knows: both race totals, the race destinies and Force on the table, its own hand
 * and which cards are still in its own Reserve Deck (not their order). Each choice is worth what it is expected to change
 * in the gap between the race totals; a card is played when that is worth more than keeping it for a better moment, and
 * anything goes once either racer could finish.</p>
 */
public class PodraceAi implements SwccgAiController {
    /** What a pit card should gain before it is worth playing now. */
    private static final double WORTH_PLAYING = 2.0;
    /** What 1 Force is worth in race total. */
    private static final double FORCE = 0.6;

    private SwccgGame _game;

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        PodraceTable table = _game != null ? _game.getPodraceTable() : null;
        List<PodraceOption> options = table != null ? table.getOptions(playerId) : null;
        PodraceRacer me = table != null ? table.getRacer(playerId) : null;
        if (options == null || options.isEmpty() || me == null)
            return "0";
        int best = 0;
        double bestWorth = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            double worth = worth(table, me, options.get(i));
            if (worth > bestWorth) {
                bestWorth = worth;
                best = i;
            }
        }
        return String.valueOf(best);
    }

    private double worth(PodraceTable table, PodraceRacer me, PodraceOption option) {
        PodraceRacer other = table.getOther(me);
        double average = averageDraw(me);
        double myLeg = average * draws(me);
        double theirLeg = 5;
        double mine = PodraceTable.getTotal(_game, me);
        double theirs = PodraceTable.getTotal(_game, other);
        int force = _game.getGameState().getForcePile(me.getSeat()).size();
        List<PhysicalCard> myDestinies = PodraceTable.getRaceDestinies(_game, me);
        List<PhysicalCard> theirDestinies = PodraceTable.getRaceDestinies(_game, other);
        double cardValue = option.card() != null && option.card().value() != null ? option.card().value() : 0;
        // The end is near: a card kept is a card wasted
        boolean closing = Math.max(mine + myLeg, theirs + theirLeg) > table.getTarget();
        double keep = closing ? 0.3 : WORTH_PLAYING;

        switch (option.action()) {
            // ---- race destiny
            case "draw": {
                int short_ = me.isDamaged() ? Math.max(0, draws(me) - force) : 0;
                double paid = me.isDamaged() ? Math.min(force, draws(me)) * FORCE : 0;
                return myLeg - short_ * average - paid;
            }
            case "pitstop": {
                // What being 'damaged' would cost over the legs still to come
                double legsLeft = Math.max(1, (table.getTarget() + 1 - mine) / Math.max(1, myLeg));
                return closing ? -1 : Math.max(0, legsLeft * draws(me) - force - legsLeft) * average * 0.8;
            }
            case "prep":
                return cardValue >= 6 || closing ? cardValue - keep * 0.5 : cardValue - keep;
            case "leaveOut":
                return -cardValue;

            // ---- pit cards
            case "done":
                return 0;
            case "redraw":
                return average - value(top(myDestinies)) - FORCE - keep;
            case "repair":
                return 1.5 * draws(me) - FORCE + (closing ? -2 : 0);
            case "attempt":
                return chance(me, destiny(other)) * 2.5 - (closing ? 1.5 : 0.6);
            case "hit":
                return chance(me, destiny(other)) * (theirLeg + 1.5) - 2 * FORCE - keep * 0.4;
            case "collision":
                return theirs / Math.max(1, theirDestinies.size()) - FORCE - keep;
            case "peek":
                return spread(me) - (closing ? 0.6 : 1.2);
            case "shoot":
                return chance(me, 3) * largestPlaced(theirDestinies, other) - 3 * FORCE - keep * 0.7;
            case "stepBack":
                return value(top(theirDestinies)) - value(top(myDestinies)) - keep;
            case "neck":
                return theirLeg - FORCE - keep;
            case "trade": {
                double gain = 0;
                for (PhysicalCard card : _game.getGameState().getHand(me.getSeat()))
                    gain = Math.max(gain, number(card) + PodraceGameProcess.bonusOf(me) - lowest(myDestinies));
                return gain - keep;
            }
            case "bay": {
                PhysicalCard lost = _game.getGameState().getTopOfLostPile(me.getSeat());
                return lost == null ? -1 : number(lost) - number(top(myDestinies)) - keep;
            }

            // ---- Podracers
            case "teemto":
                return average - average(myDestinies) - FORCE - (closing ? 0 : 0.8);
            case "ben":
                return 2 * (number(top(theirDestinies)) - number(top(myDestinies))) - 2 * FORCE - (closing ? 0 : 1);
            case "sebulba":
                return theirLeg - 2 * FORCE;

            // ---- answers
            case "cancel":
                return 1;
            case "keepOnTop":
            case "tradeIn":
                return cardValue;
            case "tradeOut":
                return -cardValue;
            case "keep":
                return lowest(myDestinies);
            default:
                return 0;
        }
    }

    private int draws(PodraceRacer racer) {
        return Math.max(1, _game.getModifiersQuerying().getNumRaceDestinyToDraw(_game.getGameState(), racer.getSeat(), racer.getPodracer()));
    }

    /** What a race destiny is worth on average, from the cards still in the racer's own Reserve Deck. */
    private double averageDraw(PodraceRacer me) {
        double sum = 0;
        int count = 0;
        for (PhysicalCard card : _game.getGameState().getReserveDeck(me.getSeat())) {
            sum += number(card);
            count++;
        }
        return (count == 0 ? 3 : sum / count) + PodraceGameProcess.bonusOf(me);
    }

    /** How much better the best of three cards is than one, from the cards still in the Reserve Deck. */
    private double spread(PodraceRacer me) {
        double average = averageDraw(me) - PodraceGameProcess.bonusOf(me);
        double deviation = 0;
        int count = 0;
        for (PhysicalCard card : _game.getGameState().getReserveDeck(me.getSeat())) {
            deviation += Math.pow(number(card) - average, 2);
            count++;
        }
        return count == 0 ? 0 : Math.sqrt(deviation / count) * 0.85;
    }

    /** How likely a destiny from the racer's own Reserve Deck is more than a number. */
    private double chance(PodraceRacer me, double need) {
        int count = 0;
        int more = 0;
        for (PhysicalCard card : _game.getGameState().getReserveDeck(me.getSeat())) {
            count++;
            if (number(card) > need)
                more++;
        }
        return count == 0 ? 0 : (double) more / count;
    }

    private double destiny(PodraceRacer racer) {
        return _game.getModifiersQuerying().getDestiny(_game.getGameState(), racer.getPodracer());
    }

    private double value(PhysicalCard raceDestiny) {
        return raceDestiny == null ? 0 : _game.getModifiersQuerying().getRaceDestiny(_game.getGameState(), raceDestiny);
    }

    private double average(List<PhysicalCard> raceDestinies) {
        return raceDestinies.stream().mapToDouble(this::value).average().orElse(0);
    }

    private double lowest(List<PhysicalCard> raceDestinies) {
        return raceDestinies.stream().mapToDouble(this::value).min().orElse(0);
    }

    /** The offer names the best race destiny placed this leg; the top one or two are this leg's. */
    private double largestPlaced(List<PhysicalCard> raceDestinies, PodraceRacer other) {
        return raceDestinies.subList(Math.max(0, raceDestinies.size() - draws(other)), raceDestinies.size()).stream()
                .mapToDouble(this::value).max().orElse(0);
    }

    private static PhysicalCard top(List<PhysicalCard> raceDestinies) {
        return raceDestinies.isEmpty() ? null : raceDestinies.get(raceDestinies.size() - 1);
    }

    private static double number(PhysicalCard card) {
        Float destiny = card == null ? null : card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }
}
