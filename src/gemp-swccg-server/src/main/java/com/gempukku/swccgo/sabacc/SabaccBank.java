package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

/**
 * The punter's money at a sabacc table (swccg-guild/work#89).
 *
 * <ul>
 *   <li><b>Credits:</b> the player's credits, the same money as the card store (stored as silver: 1 credit = 1 silver,
 *   100 credits = 1 gold). Each hand is
 *   paid or taken right away, as "Sabacc win" / "Sabacc loss".</li>
 *   <li><b>For fun:</b> 100 points for the sitting, kept only at the table; nothing is spent.</li>
 * </ul>
 * A loss is never more than the punter holds.
 */
public class SabaccBank implements SabaccTableListener {
    public static final int FOR_FUN_POINTS = 100;

    private final CollectionsManager _collections;
    private final Player _player;
    private final boolean _forFun;
    private int _funPoints = FOR_FUN_POINTS;

    /**
     * @param collections the collections (null only when playing for fun)
     * @param player      the punter
     * @param forFun      true to play for 100 for-fun points instead of credits
     */
    public SabaccBank(CollectionsManager collections, Player player, boolean forFun) {
        _collections = collections;
        _player = player;
        _forFun = forFun;
    }

    public boolean isForFun() {
        return _forFun;
    }

    @Override
    public int balance(String punterId) {
        if (_forFun)
            return _funPoints;
        CardCollection collection = _collections.getPlayerCollection(_player, CollectionType.MY_CARDS.getCode());
        return collection == null ? 0 : collection.getCurrency();
    }

    @Override
    public int settle(int handNumber, int bet, SabaccHandResult result) {
        int balance = balance(_player.getName());
        int delta = bet * result.payoutMultiple(result.punter());
        if (delta < -balance)
            delta = -balance;
        if (_forFun) {
            _funPoints = balance + delta;
            return _funPoints;
        }
        if (delta > 0)
            _collections.addCurrencyToPlayerCollection(true, "Sabacc win", _player, CollectionType.MY_CARDS, delta);
        else if (delta < 0)
            _collections.removeCurrencyFromPlayerCollection("Sabacc loss", _player, CollectionType.MY_CARDS, -delta);
        return balance(_player.getName());
    }

    @Override
    public String currency() {
        return _forFun ? "points" : "credits";
    }
}
