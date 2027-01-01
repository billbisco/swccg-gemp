package com.gempukku.swccgo.sabacc.campaign;

import com.gempukku.swccgo.logic.sabacc.SabaccCheatWatch;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.sabacc.SabaccDealers;

/**
 * Lando's last stand in the campaign's finale (ticket 1828; Bill, 25 Dec 2026): once his bank is nearly
 * broken, the next hand mirrors the prologue. All in, ten against ten, his hands move a little too quickly, and a five
 * becomes a six. This time the player can call it, and the coach says to.
 *
 * <p>A {@link PrologueTable} (the same rigged shoe, scripted dealer, cheat and coach) that also lets the punter call
 * the cheat: its tell is the script's cheat. The campaign reads {@link #punterWon()} when the table closes.</p>
 */
public class LastStandTable extends PrologueTable implements SabaccCheatWatch {
    private volatile boolean _punterWon;

    public LastStandTable(PrologueBook.Item item, SabaccDealers.Dealer dealer, String punter, Done done) {
        super(item, dealer, punter, done);
    }

    @Override
    public boolean tellThisHand() {
        return cheatedThisHand();
    }

    @Override
    public synchronized int settle(int handNumber, int bet, SabaccHandResult result, int change) {
        if (result != null && getPunter().equals(result.winner()))
            _punterWon = true;
        return super.settle(handNumber, bet, result, change);
    }

    /** The prologue's coach and scenes, marked as the last stand (no Skip on the table page). */
    @Override
    public synchronized java.util.Map<String, Object> view() {
        java.util.Map<String, Object> view = super.view();
        view.put("lastStand", true);
        // The scene after the hand is Lando being caught: not for a player who missed it
        if (!_punterWon) {
            view.remove("sceneAfter");
            view.remove("sceneAfterKey");
        }
        return view;
    }

    /** True once the punter has won the last stand's hand (by calling the cheat). */
    public boolean punterWon() {
        return _punterWon;
    }

}
