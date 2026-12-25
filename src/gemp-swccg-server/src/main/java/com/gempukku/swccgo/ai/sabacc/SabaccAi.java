package com.gempukku.swccgo.ai.sabacc;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;

import java.util.*;

/**
 * The AI for a sabacc table (swccg-guild/work#89): the dealer, or a punter in bot-against-bot simulations.
 *
 * <p>What it knows is what a player at the table knows: its own sabacc hand, the cards in its own Reserve Deck (as
 * a player knows their own decklist, not the order), and how many cards the opponent holds. It never reads the
 * opponent's hidden hand.</p>
 *
 * <ul>
 *   <li><b>Drawing:</b> it draws when the expected chance of winning after drawing (looking up to two cards ahead,
 *   with every wild and clone card valued as well as it can be) is higher than standing now.</li>
 *   <li><b>Wild and clone cards:</b> it plans the values for the whole hand at once (closest to 11 without going
 *   over), sets wild and optional-wild cards first and clone cards last, and answers each prompt from the plan.</li>
 *   <li><b>Everything else:</b> passes on optional responses; as a punter it bets a fixed amount.</li>
 * </ul>
 */
public class SabaccAi implements SwccgAiController {
    /** How likely an opponent who has finished drawing ends on each total (index = total, 0..16; 16 = 16 or more).
     *  A starting estimate; the house-edge simulation refines it. */
    static final double[] OPPONENT_FINAL = {0.01, 0.01, 0.01, 0.01, 0.02, 0.04, 0.05, 0.08, 0.11, 0.14, 0.16, 0.14, 0.08, 0.05, 0.04, 0.03, 0.02};

    private SwccgGame _game;
    private final int _punterBet;
    private PhysicalCard _valuing; // the card whose value is being chosen (from "Choose card to set sabacc value")

    /** @param punterBet what to bet each hand when this AI sits as the punter (0 = leave the table) */
    public SabaccAi(int punterBet) {
        _punterBet = punterBet;
    }

    public SabaccAi() {
        this(0);
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        String text = decision.getText() == null ? "" : decision.getText();
        Map<String, String[]> params = decision.getDecisionParameters();
        switch (decision.getDecisionType()) {
            case MULTIPLE_CHOICE:
                return yesNo(params, multipleChoice(playerId, text));
            case INTEGER:
                return integer(playerId, text, params);
            case CARD_SELECTION:
            case ARBITRARY_CARDS:
                return cards(playerId, text, params);
            case ACTION_CHOICE: {
                String[] ids = params.get("actionId");
                return ids != null && ids.length > 0 ? ids[0] : "";
            }
            case CARD_ACTION_CHOICE:
            default:
                return "";
        }
    }

    // ---- reading the table

    private SabaccVariant variant() {
        GameState gameState = _game.getGameState();
        if (gameState.getSabaccState() != null && gameState.getSabaccState().getSabaccInterrupt() != null) {
            SabaccVariant v = SabaccVariant.forBlueprint(gameState.getSabaccState().getSabaccInterrupt().getBlueprintId(true));
            if (v != null)
                return v;
        }
        SabaccTable table = _game.getSabaccTable();
        return table != null ? table.getPlayedVariant() : null;
    }

    private boolean wildAndClone() {
        SabaccTable table = _game.getSabaccTable();
        return table == null || table.isWildAndCloneCards();
    }

    private SabaccHand hand(String playerId, Collection<PhysicalCard> cards) {
        return SabaccHand.read(_game, playerId, variant(), wildAndClone(), cards);
    }

    private List<PhysicalCard> myHand(String playerId) {
        return new ArrayList<>(_game.getGameState().getSabaccHand(playerId));
    }

    // ---- decisions

    /** Yes (true) or no (false) for a yes/no question. */
    private boolean multipleChoice(String playerId, String text) {
        if (text.startsWith("Do you want to draw another sabacc card"))
            return shouldDraw(playerId);
        // A tell and a loss at a campaign table: about two calls in three are right, so the AI always calls
        if (text.startsWith("Call the cheat?"))
            return true;
        if (text.startsWith("Do you want use") && text.contains("as a wild card")) {
            SabaccHand.Plan plan = hand(playerId, myHand(playerId)).best();
            return _valuing != null && plan != null && plan.usesAsWild(_valuing);
        }
        if (text.startsWith("Do you want use") && text.contains("as the clone card value")) {
            int perk = firstNumber(text);
            SabaccHand.Plan plan = hand(playerId, myHand(playerId)).best();
            return _valuing != null && plan != null && Objects.equals(plan.valueOf(_valuing), perk);
        }
        return true;
    }

    private String integer(String playerId, String text, Map<String, String[]> params) {
        int min = Integer.parseInt(params.get("min")[0]);
        int max = Integer.parseInt(params.get("max")[0]);
        if (text.contains("choose your bet"))
            return String.valueOf(Math.max(min, Math.min(max, _punterBet)));
        if (text.startsWith("Choose wild card value")) {
            SabaccHand.Plan plan = hand(playerId, myHand(playerId)).best();
            Integer value = plan != null && _valuing != null ? plan.valueOf(_valuing) : null;
            if (value != null)
                return String.valueOf(Math.max(min, Math.min(max, value)));
        }
        String[] defaults = params.get("defaultValue");
        return defaults != null && defaults.length > 0 ? defaults[0] : String.valueOf(min);
    }

    private String cards(String playerId, String text, Map<String, String[]> params) {
        String[] ids = params.get("cardId");
        String[] selectable = params.get("selectable");
        int min = Integer.parseInt(params.get("min")[0]);
        List<PhysicalCard> choices = new ArrayList<>();
        if (ids != null)
            for (int i = 0; i < ids.length; i++) {
                if (selectable != null && i < selectable.length && !"true".equals(selectable[i]))
                    continue;
                PhysicalCard card = byId(ids[i]);
                if (card != null)
                    choices.add(card);
            }

        if (text.startsWith("Choose card to set sabacc value")) {
            // Wild and optional-wild cards first, clone cards last, so a clone can copy a wild card's chosen value
            SabaccHand hand = hand(playerId, myHand(playerId));
            PhysicalCard pick = null;
            for (SabaccHand.Slot slot : hand.slots)
                if (choices.contains(slot.card) && slot.kind != SabaccHand.Kind.CLONE) {
                    pick = slot.card;
                    break;
                }
            if (pick == null && !choices.isEmpty())
                pick = choices.get(0);
            _valuing = pick;
            return pick == null ? "" : String.valueOf(pick.getCardId());
        }
        if (text.startsWith("Choose card to clone value")) {
            SabaccHand.Plan plan = hand(playerId, myHand(playerId)).best();
            Integer wanted = plan != null && _valuing != null ? plan.valueOf(_valuing) : null;
            PhysicalCard pick = null;
            for (PhysicalCard card : choices)
                if (wanted != null && Math.round(card.getSabaccValue()) == wanted) {
                    pick = card;
                    break;
                }
            if (pick == null) // copy the value that brings the total closest to 11
                pick = bestCloneTarget(playerId, choices);
            return pick == null ? "" : String.valueOf(pick.getCardId());
        }
        if (text.startsWith("Choose a character of yours to sit at the sabacc table")) {
            // Offered as "temp" indexes with blueprint IDs. Sit whoever gets this variant's perk (a trooper at Trooper
            // Sabacc, a gambler at Cloud City or Jabba's Palace), otherwise a gambler, otherwise nobody.
            String[] blueprints = params.get("blueprintId");
            if (blueprints == null)
                return "";
            List<com.gempukku.swccgo.common.Filterable> wanted = new ArrayList<>();
            SabaccVariant variant = variant();
            if (variant != null && wildAndClone()) {
                if (variant.wildCardPerks() != null)
                    wanted.addAll(variant.wildCardPerks().keySet());
                if (variant.cloneCardPerks() != null)
                    wanted.addAll(variant.cloneCardPerks().keySet());
            }
            wanted.add(Filters.gambler);
            for (com.gempukku.swccgo.common.Filterable filter : wanted)
                for (PhysicalCard card : _game.getGameState().getReserveDeck(playerId))
                    if (Filters.and(filter).accepts(_game.getGameState(), _game.getModifiersQuerying(), card))
                        for (int i = 0; i < blueprints.length; i++)
                            if (blueprints[i].equals(card.getBlueprintId(false)) || blueprints[i].equals(card.getBlueprintId(true)))
                                return ids[i];
            return "";
        }
        // Anything else: the fewest cards allowed, the first ones offered
        List<String> answer = new ArrayList<>();
        if (ids != null)
            for (int i = 0; i < ids.length && answer.size() < min; i++)
                if (selectable == null || i >= selectable.length || "true".equals(selectable[i]))
                    answer.add(ids[i]);
        return String.join(",", answer);
    }

    private PhysicalCard bestCloneTarget(String playerId, List<PhysicalCard> choices) {
        PhysicalCard best = null;
        int bestTotal = Integer.MIN_VALUE;
        int rest = 0;
        for (PhysicalCard card : myHand(playerId))
            if (card != _valuing && card.getSabaccValue() >= 0)
                rest += Math.round(card.getSabaccValue());
        for (PhysicalCard card : choices) {
            int total = rest + Math.round(card.getSabaccValue());
            if (best == null || SabaccHand.better(total, bestTotal)) {
                best = card;
                bestTotal = total;
            }
        }
        return best;
    }

    // ---- drawing

    /** Draw if the chance of winning after a draw (looking two cards ahead) beats standing now. */
    boolean shouldDraw(String playerId) {
        List<PhysicalCard> hand = myHand(playerId);
        if (hand.size() >= 6)
            return false;
        List<PhysicalCard> reserve = new ArrayList<>(_game.getGameState().getReserveDeck(playerId));
        if (reserve.isEmpty())
            return false;
        double stand = winChance(playerId, hand);
        double draw = drawValue(playerId, hand, reserve, 2);
        return draw > stand + 1e-9;
    }

    /** The chance of winning if this player draws one card now and then plays on as well as it can. */
    private double drawValue(String playerId, List<PhysicalCard> hand, List<PhysicalCard> reserve, int depth) {
        double sum = 0;
        int n = 0;
        Map<String, Double> seen = new HashMap<>(); // identical blueprints give identical outcomes
        for (int i = 0; i < reserve.size(); i++) {
            PhysicalCard next = reserve.get(i);
            String key = next.getBlueprintId(true);
            Double value = seen.get(key);
            if (value == null) {
                List<PhysicalCard> after = new ArrayList<>(hand);
                after.add(next);
                double stand = winChance(playerId, after);
                value = stand;
                if (depth > 1 && after.size() < 6 && reserve.size() > 1) {
                    List<PhysicalCard> rest = new ArrayList<>(reserve);
                    rest.remove(i);
                    value = Math.max(stand, drawValue(playerId, after, rest, depth - 1));
                }
                seen.put(key, value);
            }
            sum += value;
            n++;
        }
        return n == 0 ? 0 : sum / n;
    }

    /** The chance a hand wins against the opponent's likely final total (ties split, fewer cards breaks ties). */
    double winChance(String playerId, List<PhysicalCard> cards) {
        SabaccHand.Plan plan = hand(playerId, cards).best();
        if (plan == null)
            return 0;
        int mine = plan.total;
        int opponentsCards = _game.getGameState().getSabaccHand(_game.getOpponent(playerId)).size();
        double win = 0;
        for (int t = 0; t < OPPONENT_FINAL.length; t++) {
            double p = OPPONENT_FINAL[t];
            int theirs = t;
            if (mine == theirs || (mine > 15 && theirs >= 16)) {
                // Same total: the hand with fewer cards wins
                if (cards.size() < opponentsCards)
                    win += p;
                else if (cards.size() == opponentsCards)
                    win += p / 2;
            } else if (SabaccHand.better(mine, theirs))
                win += p;
        }
        return win;
    }

    // ---- helpers

    private PhysicalCard byId(String id) {
        try {
            return _game.getGameState().findCardById(Integer.parseInt(id));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String yesNo(Map<String, String[]> params, boolean yes) {
        String[] results = params.get("results");
        if (results != null)
            for (int i = 0; i < results.length; i++)
                if (results[i].equalsIgnoreCase(yes ? "Yes" : "No"))
                    return String.valueOf(i);
        return yes ? "0" : "1";
    }

    private static int firstNumber(String text) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(text);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }
}
