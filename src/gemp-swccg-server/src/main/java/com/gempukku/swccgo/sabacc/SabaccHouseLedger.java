package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

import java.util.List;

/**
 * Stands between a sabacc table and its house, and writes down every answer the house gives the table (a balance, a
 * bet cap, a reason to close) in order. Made again from those answers, a table plays exactly as it did, without
 * the house: nothing is paid, and the dealer says nothing.
 */
public final class SabaccHouseLedger implements SabaccTableListener {
    private final SabaccTableListener _house;
    private final List<String> _told;
    private final String _currency;
    private int _next;

    private SabaccHouseLedger(SabaccTableListener house, List<String> told, String currency) {
        _house = house;
        _told = told;
        _currency = currency;
    }

    /** Asks the house and adds each answer to {@code told}. */
    public static SabaccHouseLedger recording(SabaccTableListener house, List<String> told) {
        return new SabaccHouseLedger(house, told, null);
    }

    /** Gives the answers in {@code told} again, in order. */
    public static SabaccHouseLedger replaying(List<String> told, String currency) {
        return new SabaccHouseLedger(null, told, currency);
    }

    private String told(java.util.function.Supplier<String> ask) {
        if (_house != null) {
            String answer = ask.get();
            _told.add(answer);
            return answer;
        }
        if (_told == null || _next >= _told.size())
            throw new IllegalStateException("The table asks the house more than it did when it was played");
        return _told.get(_next++);
    }

    private int number(java.util.function.IntSupplier ask) {
        return Integer.parseInt(told(() -> String.valueOf(ask.getAsInt())));
    }

    @Override
    public int balance(String punterId) {
        return number(() -> _house.balance(punterId));
    }

    @Override
    public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
        return number(() -> _house.settle(handNumber, bet, result, change));
    }

    @Override
    public String closeReason() {
        return told(() -> _house.closeReason());
    }

    @Override
    public int beforeBet(String punterId, int balance) {
        return number(() -> _house.beforeBet(punterId, balance));
    }

    @Override
    public int betCap() {
        return number(() -> _house.betCap());
    }

    @Override
    public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
        if (_house != null)
            _house.onTableEvent(game, event, result);
    }

    @Override
    public String currency() {
        return _house != null ? _house.currency() : _currency;
    }
}
