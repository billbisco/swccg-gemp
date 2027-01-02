package com.gempukku.swccgo.credits;

import com.gempukku.swccgo.DateUtils;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.GuestIdentity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * Pays credits for playing and for finishing things (#2001, docs/credits.md). The amounts are {@link CreditTable}'s, every
 * payment is in the player's credit history with its reason, and each is noted under a name of its own, so that nothing is
 * paid twice, also after a restart of the server.
 */
public class CreditRewards {
    private static final Logger LOG = LogManager.getLogger(CreditRewards.class);

    /** Why a finished game paid, or did not: what the page makes a sentence of. */
    public static final String PAID = "paid", SAME_OPPONENT = "same", WEEK_FULL = "week", TOO_SHORT = "short", OPPONENT_HAS_NO_ACCOUNT = "visitor", TUTORIAL = "tutorial";

    private static final String GAME = "game/", TUTORIALS = "tutorial/";

    private final CreditTable _table;
    private final CreditRewardDAO _dao;
    private final CollectionsManager _collections;
    private final PlayerDAO _players;
    private final IntSupplier _today;

    public CreditRewards(CreditTable table, CreditRewardDAO dao, CollectionsManager collections, PlayerDAO players) {
        this(table, dao, collections, players, DateUtils::getCurrentDate);
    }

    /** @param today the date as yyyymmdd, in GMT as for the weekly credits */
    public CreditRewards(CreditTable table, CreditRewardDAO dao, CollectionsManager collections, PlayerDAO players, IntSupplier today) {
        _table = table;
        _dao = dao;
        _collections = collections;
        _players = players;
        _today = today;
    }

    public CreditTable getTable() {
        return _table;
    }

    /** The account of that name, or null for a visitor, a bot or a name nobody has. */
    private Player account(String name) {
        return name == null || GuestIdentity.isGuestId(name) ? null : _players.getPlayer(name);
    }

    // ---- for the first time

    /**
     * Pays a reward that an account gets once for ever.
     *
     * @param reward its name, such as "tutorial/asteroids": never change one, or it is paid again
     * @param reason what the credit history says
     * @return whether it was paid now
     */
    public boolean payOnce(String playerName, String reward, int credits, String reason) {
        Player player = account(playerName);
        if (player == null || credits <= 0)
            return false;
        _dao.prepare();
        return _collections.addCurrencyIfClaimed(true, reason, player, CollectionType.MY_CARDS, credits,
                () -> _dao.claim(player.getId(), reward, null, credits, System.currentTimeMillis()));
    }

    /** The names of this player's rewards that start like this; none for a visitor. */
    public java.util.Set<String> paid(String playerName, String prefix) {
        Player player = account(playerName);
        return player == null ? java.util.Set.of() : _dao.paid(player.getId(), prefix);
    }

    /** What finishing this minigame's tutorial would still give the player: 0 when it was paid, or for a visitor. */
    public int tutorialStillPays(String playerName, String minigame) {
        return account(playerName) == null || !paid(playerName, TUTORIALS + minigame).isEmpty() ? 0 : _table.tutorial;
    }

    /** The player finished this minigame's tutorial. Returns the credits paid now. */
    public int finishedTutorial(String playerName, String minigame, String title) {
        return payOnce(playerName, TUTORIALS + minigame, _table.tutorial, "Finished the tutorial of " + title) ? _table.tutorial : 0;
    }

    // ---- games

    /** A game is over. Never throws: an ending must go on even when a payment fails. */
    public void gameFinished(SwccgGameMediator game) {
        try {
            if (game.isMiniGame()) {
                tutorialFinished(game);
                return;
            }
            List<SwccgGameParticipant> seats = game.getPlayersPlaying();
            if (seats.size() != 2 || game.isBotGame())
                return;
            String one = seats.get(0).getPlayerId(), two = seats.get(1).getPlayerId();
            GameState state = game.getGameState();
            int turns = state.getPlayersLatestTurnNumber(one) + state.getPlayersLatestTurnNumber(two);
            pay(game, one, two, turns);
            pay(game, two, one, turns);
        } catch (RuntimeException exp) {
            LOG.error("The credits for game " + game.getGameId() + " were not paid", exp);
        }
    }

    private void pay(SwccgGameMediator game, String name, String opponentName, int turns) {
        try {
            Player player = account(name);
            if (player == null)
                return;
            Map<String, Object> line = new LinkedHashMap<>();
            String why = payForGame(player, account(opponentName), opponentName, game.getGameId(), turns);
            line.put("why", why);
            line.put("credits", PAID.equals(why) ? _table.game : 0);
            line.put("opponent", opponentName);
            line.put("opponents", _table.opponentsPerWeek);
            line.put("turns", _table.minTurns);
            game.setCreditLine(name, line);
        } catch (RuntimeException exp) {
            LOG.error(name + " was not paid for game " + game.getGameId(), exp);
        }
    }

    /**
     * Pays one of the two players of a finished game.
     *
     * @return {@link #PAID}, or the reason why not
     */
    String payForGame(Player player, Player opponent, String opponentName, String gameId, int turns) {
        if (opponent == null || opponent.getId() == player.getId())
            return OPPONENT_HAS_NO_ACCOUNT;
        if (turns < _table.minTurns)
            return TOO_SHORT;
        final String week = GAME + DateUtils.getMondayBeforeOrOn(_today.getAsInt()) + "/", reward = week + opponent.getId();
        _dao.prepare();
        final String[] why = {SAME_OPPONENT};
        boolean paid = _collections.addCurrencyIfClaimed(true, "Game with " + opponentName, player, CollectionType.MY_CARDS, _table.game, () -> {
            // Counted in the same transaction, with the player's collection locked: two games that end together can't both be the fifth
            java.util.Set<String> opponents = _dao.paid(player.getId(), week);
            if (!opponents.contains(reward) && opponents.size() >= _table.opponentsPerWeek) {
                why[0] = WEEK_FULL;
                return false;
            }
            return _dao.claim(player.getId(), reward, gameId, _table.game, System.currentTimeMillis());
        });
        return paid ? PAID : why[0];
    }

    /** A tutorial that was played to its end, not left: the table itself knows a winner then. */
    private void tutorialFinished(SwccgGameMediator game) {
        final String minigame, title;
        if (game.getAsteroidTable() != null && game.getAsteroidTable().isTutorial() && game.getAsteroidTable().getWinner() != null) {
            minigame = "asteroids";
            title = "Asteroid Dogfight";
        } else if (game.getOddsTable() != null && game.getOddsTable().isTutorial() && game.getOddsTable().getWinner() != null) {
            minigame = "odds";
            title = "Never Tell Me The Odds";
        } else if (game.getSenateBattleTable() != null && game.getSenateBattleTable().isTutorial() && game.getSenateBattleTable().getWinner() != null) {
            minigame = "senate";
            title = "Senate Politics";
        } else
            return;
        for (SwccgGameParticipant seat : game.getPlayersPlaying()) {
            int credits = finishedTutorial(seat.getPlayerId(), minigame, title);
            if (credits > 0) {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("why", TUTORIAL);
                line.put("credits", credits);
                game.setCreditLine(seat.getPlayerId(), line);
            }
        }
    }

    // ---- what the pages say

    /** The amounts for the pages, and how this player's week stands (nothing of it for nobody). */
    public Map<String, Object> describe(Player player) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("newAccount", _table.newAccount);
        body.put("weekly", _table.weekly);
        body.put("joinLeague", _table.joinLeague);
        body.put("foil", _table.foil);
        body.put("game", _table.game);
        body.put("opponentsPerWeek", _table.opponentsPerWeek);
        body.put("minTurns", _table.minTurns);
        body.put("tutorial", _table.tutorial);
        body.put("sabaccChapter", _table.sabaccChapter);
        body.put("sabaccCampaign", _table.sabaccCampaign);
        if (player != null)
            body.put("opponentsThisWeek", _dao.paid(player.getId(), GAME + DateUtils.getMondayBeforeOrOn(_today.getAsInt()) + "/").size());
        return body;
    }
}
