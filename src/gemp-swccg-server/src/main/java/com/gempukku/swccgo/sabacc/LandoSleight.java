package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.sabacc.SabaccHandHook;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;

import java.util.*;

/**
 * Lando cheats (swccg-guild/work#89; Bill, 13 Dec 2026: "eventually we want lando to cheat").
 *
 * <p>Once both players have finished drawing, a Lando dealer holding a poor hand sometimes palms a better card. He
 * swaps one card of his sabacc hand for one from his own shoe (his Reserve Deck), whichever pair brings his total
 * closest to 11, and shuffles the shoe. Every card stays a real card of his deck: nothing is added and the punter loses
 * nothing beyond the normal bet. He never looks at the punter's hand.</p>
 *
 * <p>The punter gets a tell at once (a line from Lando and a note in chat, before the reveal), and after the
 * showdown the game log says which card came out of his sleeve. The odds are seeded so tests are repeatable.</p>
 */
public class LandoSleight implements SabaccHandHook {
    /** A hand at or above this total, without going over 11, is good enough: no need to cheat. */
    static final int GOOD_ENOUGH = 9;

    private final double _rate;
    private final Random _random;
    private final Listener _listener;
    private int _cheats;

    /** Told when Lando cheats. */
    public interface Listener {
        /**
         * @param game    the game
         * @param palmed  the card Lando slipped into his hand
         * @param ditched the card he slipped back into the shoe
         */
        void cheated(SwccgGame game, PhysicalCard palmed, PhysicalCard ditched);
    }

    /**
     * @param rate     the chance he cheats when his hand is poor (0..1)
     * @param seed     random seed
     * @param listener told of each cheat (the dealer's tell and the reveal), or null
     */
    public LandoSleight(double rate, long seed, Listener listener) {
        _rate = rate;
        _random = new Random(seed);
        _listener = listener;
    }

    /** How many times he has cheated at this table. */
    public int getCheats() {
        return _cheats;
    }

    @Override
    public void afterDrawing(SwccgGame game, String dealer, String punter) {
        GameState gameState = game.getGameState();
        SabaccTable table = game.getSabaccTable();
        List<PhysicalCard> hand = new ArrayList<>(gameState.getSabaccHand(dealer));
        List<PhysicalCard> shoe = new ArrayList<>(gameState.getReserveDeck(dealer));
        if (hand.isEmpty() || shoe.isEmpty() || table == null)
            return;
        SabaccHand.Plan now = SabaccHand.read(game, dealer, table.getPlayedVariant(), table.isWildAndCloneCards(), hand).best();
        if (now == null || (now.total >= GOOD_ENOUGH && now.total <= 11))
            return;
        // Decide before looking, so the rate is the same whatever the hand
        if (_random.nextDouble() >= _rate)
            return;

        int bestTotal = now.total;
        PhysicalCard palm = null, ditch = null;
        Set<String> tried = new HashSet<>();
        for (PhysicalCard candidate : shoe) {
            if (!tried.add(candidate.getBlueprintId(true)))
                continue;
            for (PhysicalCard out : hand) {
                List<PhysicalCard> after = new ArrayList<>(hand);
                after.set(after.indexOf(out), candidate);
                SabaccHand.Plan plan = SabaccHand.read(game, dealer, table.getPlayedVariant(), table.isWildAndCloneCards(), after).best();
                if (plan != null && SabaccHand.better(plan.total, bestTotal)) {
                    bestTotal = plan.total;
                    palm = candidate;
                    ditch = out;
                }
            }
        }
        if (palm == null)
            return;
        gameState.removeCardsFromZone(List.of(ditch, palm));
        ditch.setSabaccValue(-1);
        palm.setSabaccValue(-1);
        gameState.addCardToZone(palm, Zone.SABACC_HAND, dealer);
        gameState.addCardToZone(ditch, Zone.RESERVE_DECK, dealer);
        gameState.shuffleReserveDeck(dealer);
        _cheats++;
        if (_listener != null)
            _listener.cheated(game, palm, ditch);
    }
}
