package com.gempukku.swccgo.sabacc.campaign;

import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.sabacc.SabaccHandHook;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Test server only: a "lucky player" shoe for campaign playthroughs (swccg-guild/work#1802). Bill, 25 Dec 2026: "Maybe
 * you should just cheat a little bit so that you win some of these." On most hands it puts two plain cards that make
 * 11 (else 10 or 9) on top of the punter's shoe, so the opponent's bank drains quickly; the dealer's cards stay random,
 * so the punter still loses or ties some hands.
 *
 * <p>Off unless the server runs with test accounts on ({@code testAccounts.enabled=true}, never set on Play) and the
 * player is listed in {@code sabacc.luckyPlayers} (comma-separated). Never used at the prologue's scripted tables.</p>
 */
public class LuckyShoe implements SabaccHandHook {
    static final double LUCKY_RATE = 0.8;

    private final SabaccHandHook _delegate;
    private final SabaccVariant _variant;
    private final Random _random;
    private final double _rate;

    public LuckyShoe(SabaccHandHook delegate, SabaccVariant variant, Random random, double rate) {
        _delegate = delegate;
        _variant = variant;
        _random = random;
        _rate = rate;
    }

    /** True if this player gets the lucky shoe on this server. */
    public static boolean isLucky(String player) {
        return isLucky(player, ApplicationConfiguration.getProperty("testAccounts.enabled"),
                ApplicationConfiguration.getProperty("sabacc.luckyPlayers"));
    }

    static boolean isLucky(String player, String testAccountsEnabled, String luckyPlayers) {
        if (player == null || testAccountsEnabled == null || !Boolean.parseBoolean(testAccountsEnabled.trim())
                || luckyPlayers == null || luckyPlayers.isBlank())
            return false;
        return Arrays.stream(luckyPlayers.split(",")).map(String::trim).anyMatch(player::equalsIgnoreCase);
    }

    /** The table's hook for this player: the lucky shoe around {@code delegate} if the player is lucky, else {@code delegate}. */
    public static SabaccHandHook wrapFor(String player, SabaccHandHook delegate, SabaccVariant variant) {
        return isLucky(player) ? new LuckyShoe(delegate, variant, new Random(), LUCKY_RATE) : delegate;
    }

    @Override
    public void beforeDeal(SwccgGame game, String dealer, String punter) {
        if (_delegate != null)
            _delegate.beforeDeal(game, dealer, punter);
        if (_random.nextDouble() >= _rate)
            return;
        List<String> pair = luckyPair(game, punter);
        if (pair != null)
            PrologueTable.stack(game.getGameState(), punter, pair);
    }

    /** Two plain cards (no wild, clone or perk-wild) in the punter's Reserve Deck that make 11, else 10, else 9; or null. */
    List<String> luckyPair(SwccgGame game, String punter) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiers = game.getModifiersQuerying();
        List<PhysicalCard> plain = new ArrayList<>();
        // The Reserve Deck first, then the Used Pile (the shoe is short just before it is refilled)
        for (PhysicalCard card : gameState.getReserveDeck(punter))
            if (isPlain(gameState, modifiers, card))
                plain.add(card);
        for (PhysicalCard card : gameState.getUsedPile(punter))
            if (isPlain(gameState, modifiers, card))
                plain.add(card);
        for (int target = 11; target >= 9; target--)
            for (int i = 0; i < plain.size(); i++)
                for (int j = i + 1; j < plain.size(); j++) {
                    int sum = Math.round(modifiers.getDestiny(gameState, plain.get(i))) + Math.round(modifiers.getDestiny(gameState, plain.get(j)));
                    if (sum == target)
                        return List.of(plain.get(i).getBlueprintId(true), plain.get(j).getBlueprintId(true));
                }
        return null;
    }

    private boolean isPlain(GameState gameState, ModifiersQuerying modifiers, PhysicalCard card) {
        if (Filters.and(_variant.wildCards()).accepts(gameState, modifiers, card)
                || Filters.and(_variant.cloneCards()).accepts(gameState, modifiers, card))
            return false;
        Map<Filterable, Filterable> perks = _variant.wildCardPerks();
        if (perks != null)
            for (Filterable perk : perks.values())
                if (Filters.and(perk).accepts(gameState, modifiers, card))
                    return false;
        return true;
    }

    @Override
    public void afterDrawing(SwccgGame game, String dealer, String punter) {
        if (_delegate != null)
            _delegate.afterDrawing(game, dealer, punter);
    }

    @Override
    public void beforeReveal(SwccgGame game, String dealer, String punter) {
        if (_delegate != null)
            _delegate.beforeReveal(game, dealer, punter);
    }
}
