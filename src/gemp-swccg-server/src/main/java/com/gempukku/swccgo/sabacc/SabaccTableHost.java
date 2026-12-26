package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

/**
 * The house at a sabacc table (swccg-guild/work#89): it keeps the punter's money (through a {@link SabaccBank}) and
 * gives the dealer a voice. On each table event the dealer says one of their lines from
 * resources/sabacc/dealer-lines.json: a speech bubble on the table page and a line in chat.
 *
 * <p>Line keys, each falling back to a plainer one when a dealer has none: open; bet / bigBet (half the table's limit
 * or more); punterWins / punterPerfect / punterStreak (three wins running) / dealerBust (the dealer went over 11);
 * dealerWins / dealerPerfect; draw; cheat (Lando's sleight of hand, said before the reveal); close / leaveUp /
 * leaveDown. A line's mood (happy, angry, smug, bored, surprised, neutral) moves the dealer's portrait.</p>
 */
public class SabaccTableHost implements SabaccTableListener, LandoSleight.Listener {
    private static final JSONObject LINES = loadLines();

    private final SabaccTableListener _bank;
    private final SabaccDealers.Dealer _dealer;
    private final Random _random = new Random();
    private SabaccTable _table;
    private int _punterStreak;
    private String _sleeveReveal;

    /**
     * Something besides the house's money that can choose the dealer's next line: a campaign table says
     * "bankLow" or "bankBroken" instead of a plain win line (swccg-guild/work#1802).
     */
    public interface LineCues {
        /** The line key to say instead of {@code key}, or null to keep it. */
        String cue(String key);
    }

    /** @param bank the punter's money: a {@link SabaccBank}, or a campaign's purse (any {@link SabaccTableListener}) */
    public SabaccTableHost(SabaccTableListener bank, SabaccDealers.Dealer dealer) {
        _bank = bank;
        _dealer = dealer;
    }

    /** The table this host serves; set once the table is made. */
    public void setTable(SabaccTable table) {
        _table = table;
    }

    @Override
    public int balance(String punterId) {
        return _bank.balance(punterId);
    }

    @Override
    public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
        return _bank.settle(handNumber, bet, result, change);
    }

    /** Lando's sleight of hand: the tell now, the reveal after the showdown. */
    @Override
    public void cheated(SwccgGame game, PhysicalCard palmed, PhysicalCard ditched) {
        _sleeveReveal = "After the hand you spot it: " + _dealer.getName() + " palmed " + GameUtils.getCardLink(palmed)
                + " from his sleeve and slipped " + GameUtils.getCardLink(ditched) + " back into the shoe.";
        game.getGameState().sendMessage("(" + _dealer.getName() + "'s hands move a little too quickly...)");
        onTableEvent(game, "cheat", null);
    }

    /** A tell with clean hands: the same words in chat and the same line, and nothing to reveal after the hand. */
    @Override
    public void falseTell(SwccgGame game) {
        game.getGameState().sendMessage("(" + _dealer.getName() + "'s hands move a little too quickly...)");
        onTableEvent(game, "cheat", null);
    }

    @Override
    public String currency() {
        return _bank.currency();
    }

    @Override
    public String closeReason() {
        return _bank.closeReason();
    }

    @Override
    public int betCap() {
        return _bank.betCap();
    }

    /** Says one of the dealer's lines for this key (a campaign's "pity" or "bossIntro"), if they have one. */
    public void sayLine(SwccgGame game, String key) {
        if (_table == null)
            return;
        JSONObject line = pick(key);
        if (line != null)
            speak(game, line);
    }

    @Override
    public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
        if (_table == null)
            return;
        if ("cheatCalled".equals(event) && _sleeveReveal != null) {
            game.getGameState().sendMessage("Caught! " + _sleeveReveal.replace("After the hand you spot it: ", ""));
            _sleeveReveal = null;
        }
        if (_sleeveReveal != null && ("dealerWins".equals(event) || "punterWins".equals(event) || "draw".equals(event)
                || "falseCall".equals(event))) {
            game.getGameState().sendMessage(_sleeveReveal);
            _sleeveReveal = null;
        }
        String key = keyFor(event, result);
        JSONObject line = null;
        if (_bank instanceof LineCues) {
            String cued = ((LineCues) _bank).cue(key);
            if (cued != null)
                line = pick(cued);
        }
        if (line == null)
            line = pick(key);
        if (line == null && !key.equals(event))
            line = pick(event);
        if (line == null && "cheatCalled".equals(event))
            line = pick("punterWins");
        if (line == null && "falseCall".equals(event))
            line = pick("dealerWins");
        if (line != null)
            speak(game, line);
        // The money hears every event too (a campaign saves its purse and notices a broken bank)
        _bank.onTableEvent(game, event, result);
    }

    private void speak(SwccgGame game, JSONObject line) {
        String say = line.getString("say");
        String means = line.getString("means");
        String mood = line.getString("mood") != null ? line.getString("mood") : "neutral";
        _table.say(say, means, mood);
        game.getGameState().sendMessage(chatLine(_dealer.getName(), say, means));
    }

    /**
     * A dealer's line as it goes in chat and the game log: the dealer's name, then just the words (no quote marks),
     * then the Basic translation in brackets when the dealer spoke another language.
     */
    static String chatLine(String dealerName, String say, String means) {
        return dealerName + ": " + say + (means != null && !means.isEmpty() ? " (" + means + ")" : "");
    }

    /** The most particular line key for an event. */
    String keyFor(String event, SabaccHandResult result) {
        switch (event) {
            case "bet":
                return _table.getMaximumBet() > 0 && _table.getBet() * 2 >= _table.getMaximumBet() ? "bigBet" : "bet";
            case "punterWins":
                _punterStreak++;
                if (result != null && result.perfect())
                    return "punterPerfect";
                if (_punterStreak >= 3)
                    return "punterStreak";
                if (result != null && result.dealersTotal() != null && result.dealersTotal() > 11)
                    return "dealerBust";
                return "punterWins";
            case "dealerWins":
                _punterStreak = 0;
                return result != null && result.perfect() ? "dealerPerfect" : "dealerWins";
            case "draw":
                return "draw";
            case "close": {
                int net = _table.getPunterBalance() - _table.getPunterStartingBalance();
                return _table.getHandNumber() == 0 ? "close" : net > 0 ? "leaveUp" : net < 0 ? "leaveDown" : "close";
            }
            default:
                return event;
        }
    }

    private JSONObject pick(String event) {
        JSONObject dealers = LINES.getJSONObject("dealers");
        JSONObject mine = dealers != null ? dealers.getJSONObject(_dealer.getId()) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        if (lines == null || lines.isEmpty())
            return null;
        return lines.getJSONObject(_random.nextInt(lines.size()));
    }

    /** Every line a dealer has for this key (none: an empty list). */
    public static List<Object> linesOf(String dealerId, String key) {
        JSONObject dealers = LINES.getJSONObject("dealers");
        JSONObject dealer = dealers != null ? dealers.getJSONObject(dealerId) : null;
        JSONArray lines = dealer != null ? dealer.getJSONArray(key) : null;
        return lines != null ? List.copyOf(lines) : List.of();
    }

    private static JSONObject loadLines() {
        JSONObject lines = read("/sabacc/dealer-lines.json");
        // The campaign's cast has its own file (swccg-guild/work#1802); its dealers are added alongside
        JSONObject campaign = read("/sabacc/campaign-lines.json");
        JSONObject dealers = lines.getJSONObject("dealers");
        if (dealers == null) {
            dealers = new JSONObject();
            lines.put("dealers", dealers);
        }
        JSONObject more = campaign.getJSONObject("dealers");
        if (more != null)
            for (String id : more.keySet()) {
                JSONObject mine = dealers.getJSONObject(id);
                if (mine == null)
                    dealers.put(id, more.getJSONObject(id));
                else
                    mine.putAll(more.getJSONObject(id));
            }
        return lines;
    }

    private static JSONObject read(String resource) {
        try (InputStream in = SabaccTableHost.class.getResourceAsStream(resource)) {
            if (in == null)
                return new JSONObject();
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
