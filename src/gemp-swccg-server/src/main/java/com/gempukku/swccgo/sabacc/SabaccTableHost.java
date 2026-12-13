package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * The house at a sabacc table (swccg-guild/work#89): it keeps the punter's money (through a {@link SabaccBank}) and
 * gives the dealer a voice. On each table event the dealer says one of their lines from
 * resources/sabacc/dealer-lines.json: a speech bubble on the table page and a line in chat.
 */
public class SabaccTableHost implements SabaccTableListener {
    private static final JSONObject LINES = loadLines();

    private final SabaccBank _bank;
    private final SabaccDealers.Dealer _dealer;
    private final Random _random = new Random();
    private SabaccTable _table;

    public SabaccTableHost(SabaccBank bank, SabaccDealers.Dealer dealer) {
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
    public int settle(int handNumber, int bet, SabaccHandResult result) {
        return _bank.settle(handNumber, bet, result);
    }

    @Override
    public String currency() {
        return _bank.currency();
    }

    @Override
    public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
        if (_table == null)
            return;
        String key = event;
        if ("dealerWins".equals(event) && result != null && result.perfect())
            key = "dealerPerfect";
        JSONObject line = pick(key);
        if (line == null && "dealerPerfect".equals(key))
            line = pick("dealerWins");
        if (line == null)
            return;
        String say = line.getString("say");
        String means = line.getString("means");
        String mood = line.getString("mood") != null ? line.getString("mood") : "neutral";
        _table.say(say, means, mood);
        game.getGameState().sendMessage(_dealer.getName() + ": «" + say + "»" + (means != null ? " (" + means + ")" : ""));
    }

    private JSONObject pick(String event) {
        JSONObject dealers = LINES.getJSONObject("dealers");
        JSONObject mine = dealers != null ? dealers.getJSONObject(_dealer.getId()) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        if (lines == null || lines.isEmpty())
            return null;
        return lines.getJSONObject(_random.nextInt(lines.size()));
    }

    private static JSONObject loadLines() {
        try (InputStream in = SabaccTableHost.class.getResourceAsStream("/sabacc/dealer-lines.json")) {
            if (in == null)
                return new JSONObject();
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
