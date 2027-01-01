package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.common.AiCardHelper;
import com.gempukku.swccgo.ai.common.DrawLimit;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Lets a bot that knows one opponent play against several (#25). It answers only the questions that do not exist in a
 * two-player game (which opponent, which of several players' cards) and leaves everything else to the bot itself.
 * Games for two players never use it, so their bots decide exactly as before.
 */
public final class MultiSeatAi implements SwccgAiController {
    private static final int FULL_HAND = 12, LEAST_LIFE_FORCE = 4;

    private final SwccgAiController _bot;
    private final OpponentPicker _choice;
    private GameTable _table;
    private boolean _drawsFreely;
    /** The card of the bot's latest action: a battle or Force drain action belongs to its location. */
    private PhysicalCard _lastActionCard;
    /** Where the bot looked at a battle in this turn and thought better of it. */
    private final Set<PhysicalCard> _noBattleAt = new HashSet<>();
    private String _turn = "";
    private OpponentPicker.Reason _lastReason = OpponentPicker.Reason.TARGET;

    public MultiSeatAi(SwccgAiController bot) {
        this(bot, new WeakestFirst());
    }

    public MultiSeatAi(SwccgAiController bot, OpponentPicker choice) {
        _bot = bot;
        _choice = choice;
    }

    /** The bot behind this one. */
    public SwccgAiController getBot() {
        return _bot;
    }

    @Override
    public void setGame(SwccgGame game) {
        _table = game == null ? null : new GameTable(game);
        _bot.setGame(game);
    }

    /** Tests. */
    void setTable(GameTable table) {
        _table = table;
    }

    @Override
    public String getChatMessage() {
        return _bot.getChatMessage();
    }

    @Override
    public String decide(String player, AwaitingDecision decision, GameState gameState) {
        AwaitingDecisionType type = decision.getDecisionType();
        if (_table != null && gameState != null && gameState.getPlayerOrder() != null) {
            if (type == AwaitingDecisionType.MULTIPLE_CHOICE) {
                String battle = chooseBattleOrSide(player, decision);
                if (battle != null)
                    return battle;
                String answer = choosePlayer(player, decision);
                if (answer != null)
                    return answer;
            } else if (type == AwaitingDecisionType.CARD_SELECTION && "pay".equals(first(decision.getDecisionParameters().get("choose")))
                    && !passTo(decision).isEmpty()) {
                return payOrPass(player, decision, gameState);
            } else if (type == AwaitingDecisionType.CARD_SELECTION) {
                AwaitingDecision spared = spareTeammates(player, decision);
                return _bot.decide(player, lower(decision.getText()).startsWith("choose where to ") ? avoidStrongOpponents(player, spared) : spared, gameState);
            } else if (type == AwaitingDecisionType.CARD_ACTION_CHOICE) {
                return chooseAction(player, decision, gameState);
            }
        }
        return _bot.decide(player, decision, gameState);
    }

    // ---- battles with several players ------------------------------------------------------------------------------

    /** "Battle at X: whom?" and "Y attacks Z at X: join?" (BattleStart); null when it is another question. */
    private String chooseBattleOrSide(String player, AwaitingDecision decision) {
        Map<String, String[]> params = decision.getDecisionParameters();
        String choose = first(params.get("choose"));
        PhysicalCard location = _table.locationAt(SafeAnswers.number(params.get("locationIndex"), -1));
        if ("battle".equals(choose) && params.get("players") != null) {
            String[] players = params.get("players");
            List<List<String>> choices = new ArrayList<>();
            for (String each : players)
                choices.add(names(each));
            int chosen = _choice.chooseBattle(player, choices, location, _table);
            if (chosen < 0) {
                // Changed our mind: not here again until the next turn, or we would be asked for ever
                _noBattleAt.add(location);
                chosen = Math.max(0, choices.indexOf(Collections.<String>emptyList()));
            }
            return String.valueOf(chosen);
        }
        if ("join".equals(choose) && params.get("side") != null) {
            int side = _choice.chooseSide(player, names(first(params.get("attackers"))), names(first(params.get("defenders"))), location, _table);
            String wanted = side == 1 ? "attackers" : side == 2 ? "defenders" : "";
            for (int i = 0; i < params.get("side").length; i++)
                if (wanted.equals(params.get("side")[i]))
                    return String.valueOf(i);
            return "0";
        }
        String[] results = params.get("results");
        if ("destiny".equals(choose) && results != null) {
            String wanted = _choice.drawsDestiny(player, passTo(decision), _table) ? "Yes" : "No";
            for (int i = 0; i < results.length; i++)
                if (wanted.equals(results[i]))
                    return String.valueOf(i);
        }
        return null;
    }

    /** The teammates who are asked when the player passes (docs/multiplayer-battles.md). */
    private static List<String> passTo(AwaitingDecision decision) {
        return names(first(decision.getDecisionParameters().get("passTo")));
    }

    /** Forfeit a card or lose Force for the side, or leave it to a teammate: choosing nothing passes. */
    private String payOrPass(String player, AwaitingDecision decision, GameState gameState) {
        String[] cards = decision.getDecisionParameters().get("cardId");
        if (cards == null || cards.length == 0 || _choice.passesPayment(player, passTo(decision), _table.getTeammates(player).containsAll(passTo(decision)), _table))
            return "";
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < cards.length; i++)
            all.add(i);
        // The bot itself knows nothing of passing: for it a card has to be chosen
        Part mustChoose = new Part(decision, all, cards.length);
        mustChoose._params.put("min", new String[]{"1"});
        String answer = _bot.decide(player, mustChoose, gameState);
        return answer == null || answer.isEmpty() ? cards[0] : answer;
    }

    private static List<String> names(String joined) {
        return joined == null || joined.isEmpty() ? Collections.<String>emptyList() : List.of(joined.split(","));
    }

    /** The opponents at a location in groups that are battled together: a team as a whole. */
    private List<List<String>> groups(List<String> opponents) {
        List<List<String>> groups = new ArrayList<>();
        for (String opponent : opponents) {
            List<String> team = new ArrayList<>(_table.getTeammates(opponent));
            team.add(opponent);
            team.retainAll(opponents);
            Collections.sort(team);
            if (!groups.contains(team))
                groups.add(team);
        }
        return groups;
    }

    // ---- which player -----------------------------------------------------------------------------------------------

    /** Answers a question whose choices are players, or returns null when it is another question. */
    private String choosePlayer(String player, AwaitingDecision decision) {
        String[] results = decision.getDecisionParameters().get("results");
        if (results == null || results.length == 0)
            return null;
        Map<String, Integer> choices = new HashMap<>();
        List<String> players = _table.getPlayers();
        for (int i = 0; i < results.length; i++) {
            String named = playerIn(results[i], players);
            if (named != null)
                choices.putIfAbsent(named, i);
            else if (!SafeAnswers.isDeclining(results[i]))
                return null;
        }
        if (choices.isEmpty())
            return null;

        String text = lower(decision.getText());
        List<String> teammates = _table.getTeammates(player);
        if (helps(text)) {
            if (choices.containsKey(player))
                return String.valueOf(choices.get(player));
            for (String teammate : teammates)
                if (choices.containsKey(teammate))
                    return String.valueOf(choices.get(teammate));
        }
        List<String> opponents = new ArrayList<>(_table.getOpponents(player));
        opponents.retainAll(choices.keySet());
        if (opponents.isEmpty()) {
            // Only our own team is offered: decline when we can, else a teammate before ourselves only if we must
            for (int i = 0; i < results.length; i++)
                if (SafeAnswers.isDeclining(results[i]))
                    return String.valueOf(i);
            return null;
        }
        OpponentPicker.Reason reason = reasonOf(text);
        boolean aboutLastAction = reason == null || reason == _lastReason;
        PhysicalCard location = aboutLastAction ? locationOf(_lastActionCard) : null;
        String chosen = _choice.choose(reason != null ? reason : _lastReason, player, opponents, location, _table);
        return String.valueOf(choices.get(chosen));
    }

    /** The player a choice names: exactly, or followed by something else ("Bill (Dark)"). */
    static String playerIn(String text, List<String> players) {
        String found = null;
        for (String player : players)
            if (text != null && text.startsWith(player) && (text.length() == player.length() || !Character.isLetterOrDigit(text.charAt(player.length()))))
                if (found == null || player.length() > found.length())
                    found = player;
        return found;
    }

    private static OpponentPicker.Reason reasonOf(String text) {
        if (text.contains("drain"))
            return OpponentPicker.Reason.DRAIN;
        if (text.contains("battle") || text.contains("attack") || text.contains("duel") || text.contains("fight"))
            return OpponentPicker.Reason.FIGHT;
        return text.contains("opponent") || text.contains("player") ? OpponentPicker.Reason.TARGET : null;
    }

    /** Whether being the chosen player is good for that player. */
    private static boolean helps(String text) {
        return text.contains("retrieve") || text.contains("to activate") || text.contains("to draw") || text.contains("teammate");
    }

    // ---- which card ------------------------------------------------------------------------------------------------

    /** The same question without teammates' cards, when enough other cards are left to answer it. */
    private AwaitingDecision spareTeammates(String player, AwaitingDecision decision) {
        List<String> teammates = _table.getTeammates(player);
        String[] ids = decision.getDecisionParameters().get("cardId");
        if (teammates.isEmpty() || ids == null)
            return decision;
        List<Integer> kept = new ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            PhysicalCard card = _table.findCard(ids[i]);
            if (card == null || card.getZone() == Zone.LOCATIONS || !teammates.contains(card.getOwner()))
                kept.add(i);
        }
        int least = SafeAnswers.number(decision.getDecisionParameters().get("min"), 0);
        if (kept.size() == ids.length || kept.size() < Math.max(1, least))
            return decision;
        return new Part(decision, kept, ids.length);
    }

    /**
     * The same question ("Choose where to deploy", "Choose where to move") without the places where the opponents
     * together are too strong for the card and what is there already, when other places are left.
     */
    private AwaitingDecision avoidStrongOpponents(String player, AwaitingDecision decision) {
        String[] ids = decision.getDecisionParameters().get("cardId");
        // Weapons, Effects and the like have no power and may go anywhere
        float power = _lastActionCard != null && _lastActionCard.getBlueprint().hasPowerAttribute() ? AiCardHelper.getPower(_lastActionCard) : 0;
        if (ids == null || ids.length < 2 || power <= 0)
            return decision;
        List<String> opponents = _table.getOpponents(player);
        List<Integer> kept = new ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            PhysicalCard location = _table.locationOf(_table.findCard(ids[i]));
            if (location == null || _choice.isSafe(player, opponents, location, power, _table))
                kept.add(i);
        }
        int least = SafeAnswers.number(decision.getDecisionParameters().get("min"), 0);
        if (kept.size() == ids.length || kept.size() < Math.max(1, least))
            return decision;
        return new Part(decision, kept, ids.length);
    }

    // ---- which action ----------------------------------------------------------------------------------------------

    /**
     * Lets the bot choose its action without battles nobody there would let us win, then takes the best place for a
     * battle or a Force drain if the bot chose one.
     */
    private String chooseAction(String player, AwaitingDecision decision, GameState gameState) {
        String[] texts = decision.getDecisionParameters().get("actionText");
        String[] cards = decision.getDecisionParameters().get("cardId");
        if (texts == null || cards == null || texts.length != cards.length)
            return _bot.decide(player, decision, gameState);

        String turn = gameState.getCurrentPlayerId() + gameState.getPlayersLatestTurnNumber(gameState.getCurrentPlayerId());
        if (!turn.equals(_turn)) {
            _turn = turn;
            _noBattleAt.clear();
        }
        List<Integer> kept = new ArrayList<>();
        for (int i = 0; i < texts.length; i++)
            if (DrawLimit.isDraw(texts[i]) ? !drawsTooMuch(player) : !isBattle(texts[i]) || canWin(player, texts[i], cards[i]))
                kept.add(i);
        boolean mayPass = !"true".equals(first(decision.getDecisionParameters().get("noPass")));
        if (kept.isEmpty() && mayPass)
            return "";
        String answer;
        if (kept.size() == texts.length || kept.isEmpty()) {
            answer = _bot.decide(player, decision, gameState);
        } else {
            answer = _bot.decide(player, new Part(decision, kept, texts.length), gameState);
            int index = SafeAnswers.number(new String[]{answer}, -1);
            if (index >= 0 && index < kept.size())
                answer = String.valueOf(kept.get(index));
        }

        int chosen = SafeAnswers.number(new String[]{answer}, -1);
        if (chosen < 0 || chosen >= texts.length)
            return answer;
        if (isBattle(texts[chosen]) || isDrain(texts[chosen]))
            chosen = bestPlace(player, chosen, texts, cards, kept);
        _lastActionCard = _table.findCard(cards[chosen]);
        _lastReason = isBattle(texts[chosen]) ? OpponentPicker.Reason.FIGHT
                : isDrain(texts[chosen]) ? OpponentPicker.Reason.DRAIN : OpponentPicker.Reason.TARGET;
        return String.valueOf(chosen);
    }

    /**
     * With several opponents Life Force goes fast, and the bots behind this one draw as long as they can. Keeps two rounds
     * of what the opponents can do now, and stops at a full hand. Nearly without cards: one round is enough.
     */
    private boolean drawsTooMuch(String player) {
        if (_drawsFreely || _table.isEndless(player))
            return false;
        int hand = _table.getHandSize(player), threat = _table.getThreat(player);
        return hand >= FULL_HAND || DrawLimit.leavesTooLittle(_table.getLifeForce(player), LEAST_LIFE_FORCE + (hand <= 2 ? threat : 2 * threat));
    }

    /** Measurements only: draws as the bot itself likes. */
    void drawFreely() {
        _drawsFreely = true;
    }

    private static boolean isBattle(String text) {
        return lower(text).startsWith("initiate battle");
    }

    private static boolean isDrain(String text) {
        String lower = lower(text);
        return lower.startsWith("force drain") || lower.startsWith("initiate force drain");
    }

    /** The opponents an action can be about: the one its text names, or everyone with something at the location. */
    private List<String> opponentsFor(String player, String text, PhysicalCard location) {
        List<String> opponents = new ArrayList<>();
        for (String opponent : _table.getOpponents(player))
            if (text.contains(opponent) && opponent.equals(longestIn(text)))
                return new ArrayList<>(List.of(opponent));
            else if (location == null || _table.getPower(opponent, location) > 0)
                opponents.add(opponent);
        return opponents;
    }

    private String longestIn(String text) {
        String found = null;
        for (String player : _table.getPlayers())
            if (text.contains(player) && (found == null || player.length() > found.length()))
                found = player;
        return found;
    }

    private boolean canWin(String player, String text, String cardId) {
        PhysicalCard location = _table.findCard(cardId);
        List<String> opponents = opponentsFor(player, text, location);
        if (opponents.isEmpty())
            return true;   // nobody with power there: nothing to fear
        return !_noBattleAt.contains(location) && _choice.chooseBattle(player, groups(opponents), location, _table) >= 0;
    }

    /** Among actions of the same kind, the one where the battle is the surest, or the drained player the weakest. */
    private int bestPlace(String player, int chosen, String[] texts, String[] cards, List<Integer> kept) {
        boolean battle = isBattle(texts[chosen]);
        int best = chosen;
        float bestValue = value(player, battle, texts[chosen], cards[chosen]);
        for (int i : kept) {
            if (i == chosen || isBattle(texts[i]) != battle || isDrain(texts[i]) == battle)
                continue;
            float value = value(player, battle, texts[i], cards[i]);
            if (value > bestValue) {
                best = i;
                bestValue = value;
            }
        }
        return best;
    }

    private float value(String player, boolean battle, String text, String cardId) {
        PhysicalCard location = _table.findCard(cardId);
        float best = Float.NEGATIVE_INFINITY;
        if (battle) {
            for (List<String> group : groups(opponentsFor(player, text, location))) {
                float power = 0;
                for (String opponent : group)
                    power += _table.getPower(opponent, location);
                best = Math.max(best, _table.getPower(player, location) - power);
            }
        } else {
            String named = longestIn(text);
            for (String opponent : _table.getOpponents(player))
                if (named == null || named.equals(opponent))
                    best = Math.max(best, -_table.getLifeForce(opponent));
        }
        return best;
    }

    private static PhysicalCard locationOf(PhysicalCard card) {
        return card != null && card.getZone() == Zone.LOCATIONS ? card : null;
    }

    private static String lower(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }

    private static String first(String[] values) {
        return values == null || values.length == 0 ? null : values[0];
    }

    /** A question with some of its choices left out. The bot answers it; the real question gets the answer. */
    private static final class Part implements AwaitingDecision {
        private final AwaitingDecision _whole;
        private final Map<String, String[]> _params = new HashMap<>();

        private Part(AwaitingDecision whole, List<Integer> kept, int size) {
            _whole = whole;
            for (Map.Entry<String, String[]> param : whole.getDecisionParameters().entrySet()) {
                String[] values = param.getValue();
                if (values == null || values.length != size || isSetting(param.getKey())) {
                    _params.put(param.getKey(), values);
                    continue;
                }
                String[] part = new String[kept.size()];
                for (int i = 0; i < part.length; i++)
                    part[i] = "actionId".equals(param.getKey()) ? String.valueOf(i) : values[kept.get(i)];
                _params.put(param.getKey(), part);
            }
            String[] most = _params.get("max");
            if (most != null && _params.get("cardId") != null)
                _params.put("max", new String[]{String.valueOf(Math.min(SafeAnswers.number(most, kept.size()), kept.size()))});
        }

        /** Parameters about the whole question; with one choice they are as long as the lists of choices. */
        private static boolean isSetting(String name) {
            return !(name.equals("actionId") || name.equals("cardId") || name.equals("blueprintId") || name.equals("actionText")
                    || name.equals("testingText") || name.equals("backSideTestingText") || name.equals("horizontal")
                    || name.equals("selectable") || name.equals("cardText"));
        }

        @Override
        public int getAwaitingDecisionId() { return _whole.getAwaitingDecisionId(); }
        @Override
        public String getText() { return _whole.getText(); }
        @Override
        public AwaitingDecisionType getDecisionType() { return _whole.getDecisionType(); }
        @Override
        public Map<String, String[]> getDecisionParameters() { return _params; }
        @Override
        public void decisionMade(String result) throws DecisionResultInvalidException { _whole.decisionMade(result); }
    }
}
