package com.gempukku.swccgo.stakes;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.logic.stakes.Stakes;

/** A player's credits, the same money as the card store and the sabacc tables. */
public class CreditPurse implements Stakes.Purse {
    private final CollectionsManager _collections;
    private final Player _player;
    private final String _game;

    /** @param game what the credits are won and lost at, for the player's credit history: "Podrace" */
    public CreditPurse(CollectionsManager collections, Player player, String game) {
        _collections = collections;
        _player = player;
        _game = game;
    }

    @Override
    public int balance() {
        CardCollection collection = _collections.getPlayerCollection(_player, CollectionType.MY_CARDS.getCode());
        return collection == null ? 0 : collection.getCurrency();
    }

    @Override
    public void change(int amount) {
        if (amount > 0)
            _collections.addCurrencyToPlayerCollection(true, _game + " win", _player, CollectionType.MY_CARDS, amount);
        else if (amount < 0)
            _collections.removeCurrencyFromPlayerCollection(_game + " loss", _player, CollectionType.MY_CARDS, -amount);
    }
}
