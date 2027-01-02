package com.gempukku.swccgo.credits;

import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.GuestIdentity;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** What is paid, to whom, and how often (#2001). */
public class CreditRewardsTests {
    private static final int MONDAY = 20270104, SUNDAY = 20270110, NEXT_MONDAY = 20270111;
    private static final String AMOUNTS = "{\"newAccount\":500,\"weekly\":500,\"joinLeague\":0,\"foil\":500,\"foilStraight\":2000,\"giftsPerDay\":3,"
            + "\"game\":{\"credits\":150,\"opponentsPerWeek\":5,\"minTurns\":4},"
            + "\"firstTime\":{\"tutorial\":50,\"sabaccChapter\":200,\"sabaccCampaign\":1000,\"holocronTournament\":500,\"holocronTournamentWon\":1000,\"bossRushYear\":100}}";

    private final PlayerDAO _players = mock(PlayerDAO.class);
    private final TestCollections _collections = new TestCollections(_players);
    private final CreditRewardDAO _dao = new CreditRewardDAO.InMemory();
    private int _today = MONDAY;
    private final Map<String, Map<String, Object>> _lines = new HashMap<>();

    private CreditRewards rewards(String amounts) {
        return new CreditRewards(CreditTable.parse(amounts), _dao, _collections.manager, _players, () -> _today);
    }

    private Player member(int id, String name) {
        Player player = new Player(id, name, "x", "u", null, null, null, null);
        when(_players.getPlayer(name)).thenReturn(player);
        return player;
    }

    private SwccgGameMediator game(String id, String one, String two, int turnsOne, int turnsTwo) {
        SwccgGameMediator game = mock(SwccgGameMediator.class);
        GameState state = mock(GameState.class);
        when(state.getPlayersLatestTurnNumber(one)).thenReturn(turnsOne);
        when(state.getPlayersLatestTurnNumber(two)).thenReturn(turnsTwo);
        when(game.getGameId()).thenReturn(id);
        when(game.getGameState()).thenReturn(state);
        when(game.getPlayersPlaying()).thenReturn(List.of(new SwccgGameParticipant(one, null), new SwccgGameParticipant(two, null)));
        doAnswer(i -> _lines.put(i.getArgument(0), i.getArgument(1))).when(game).setCreditLine(anyString(), any());
        return game;
    }

    private Object why(String player) {
        return _lines.get(player).get("why");
    }

    @Test
    public void theTableHasTheAmountsThatWereAgreed() {
        CreditTable table = CreditTable.get();
        assertEquals(500, table.newAccount);
        assertEquals(500, table.weekly);
        assertEquals(0, table.joinLeague);
        assertEquals(500, table.foil);
        assertEquals(2000, table.foilStraight);
        assertEquals(List.of(150, 5, 4), List.of(table.game, table.opponentsPerWeek, table.minTurns));
        assertEquals(List.of(50, 200, 1000), List.of(table.tutorial, table.sabaccChapter, table.sabaccCampaign));
        assertEquals(List.of(500, 1000, 100), List.of(table.holocronTournament, table.holocronTournamentWon, table.bossRushYear));
    }

    @Test
    public void aTableWithAMissingOrNegativeAmountIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> CreditTable.parse(AMOUNTS.replace("\"weekly\":500,", "")));
        assertThrows(IllegalArgumentException.class, () -> CreditTable.parse(AMOUNTS.replace("\"tutorial\":50", "\"tutorial\":-50")));
        assertThrows(IllegalArgumentException.class, () -> CreditTable.parse("{\"newAccount\":1,\"weekly\":1,\"joinLeague\":0,\"foil\":1}"));
    }

    @Test
    public void bothPlayersArePaidAndReadWhy() {
        Player rey = member(1, "Rey"), finn = member(2, "Finn");
        rewards(AMOUNTS).gameFinished(game("g1", "Rey", "Finn", 2, 2));
        assertEquals(150, _collections.credits(rey));
        assertEquals(150, _collections.credits(finn));
        assertEquals(List.of("Rey +150 Game with Finn", "Finn +150 Game with Rey"), _collections.history);
        assertEquals(CreditRewards.PAID, why("Rey"));
        assertEquals(150, _lines.get("Finn").get("credits"));
        assertEquals("Rey", _lines.get("Finn").get("opponent"));
    }

    @Test
    public void anAmountChangedInTheTableIsPaidAndShown() {
        Player rey = member(1, "Rey");
        member(2, "Finn");
        CreditRewards rewards = rewards(AMOUNTS.replace("\"credits\":150", "\"credits\":175").replace("\"tutorial\":50", "\"tutorial\":60"));
        rewards.gameFinished(game("g1", "Rey", "Finn", 2, 2));
        assertEquals(175, _lines.get("Rey").get("credits"));
        assertEquals(60, rewards.tutorialStillPays("Rey", "odds"));
        assertEquals(60, rewards.finishedTutorial("Rey", "odds", "Never Tell Me The Odds"));
        assertEquals(235, _collections.credits(rey));
        assertEquals(175, rewards.describe(rey).get("game"));
    }

    @Test
    public void theSameOpponentPaysOnceAWeek() {
        Player rey = member(1, "Rey"), finn = member(2, "Finn");
        CreditRewards rewards = rewards(AMOUNTS);
        rewards.gameFinished(game("g1", "Rey", "Finn", 2, 2));
        _today = SUNDAY;
        rewards.gameFinished(game("g2", "Finn", "Rey", 5, 4));
        assertEquals(CreditRewards.SAME_OPPONENT, why("Rey"));
        assertEquals(CreditRewards.SAME_OPPONENT, why("Finn"));
        assertEquals(0, _lines.get("Rey").get("credits"));
        assertEquals(150, _collections.credits(rey));
        _today = NEXT_MONDAY;
        rewards.gameFinished(game("g3", "Rey", "Finn", 5, 4));
        assertEquals(300, _collections.credits(rey));
        assertEquals(300, _collections.credits(finn));
    }

    @Test
    public void aGameThatEndsTwiceIsPaidOnceAlsoInTheNextWeekAndAfterARestart() {
        Player rey = member(1, "Rey");
        member(2, "Finn");
        rewards(AMOUNTS).gameFinished(game("g1", "Rey", "Finn", 2, 2));
        _today = NEXT_MONDAY;
        // a new server on the same database
        rewards(AMOUNTS).gameFinished(game("g1", "Rey", "Finn", 2, 2));
        assertEquals(150, _collections.credits(rey));
    }

    @Test
    public void fiveOpponentsAWeekArePaidAndTheSixthStillGetsTheirs() {
        Player rey = member(1, "Rey");
        CreditRewards rewards = rewards(AMOUNTS);
        for (int i = 1; i <= 5; i++) {
            member(10 + i, "P" + i);
            rewards.gameFinished(game("g" + i, "Rey", "P" + i, 2, 2));
            assertEquals(CreditRewards.PAID, why("Rey"));
        }
        assertEquals(5, rewards.describe(rey).get("opponentsThisWeek"));
        Player sixth = member(16, "P6");
        rewards.gameFinished(game("g6", "Rey", "P6", 2, 2));
        assertEquals(750, _collections.credits(rey));
        assertEquals(CreditRewards.WEEK_FULL, why("Rey"));
        assertEquals(150, _collections.credits(sixth));
        // somebody who was already paid for is told so, not that the week is full
        rewards.gameFinished(game("g7", "Rey", "P1", 2, 2));
        assertEquals(CreditRewards.SAME_OPPONENT, why("Rey"));
        _today = NEXT_MONDAY;
        rewards.gameFinished(game("g8", "Rey", "P6", 2, 2));
        assertEquals(900, _collections.credits(rey));
    }

    @Test
    public void gamesThatEndTogetherCantBothBeTheFifth() throws Exception {
        Player rey = member(1, "Rey");
        CreditRewards rewards = rewards(AMOUNTS);
        ExecutorService threads = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        for (int i = 0; i < 16; i++) {
            Player other = member(20 + i, "P" + i);
            String id = "g" + i;
            threads.submit(() -> {
                start.await();
                return rewards.payForGame(rey, other, other.getName(), id, 9);
            });
        }
        start.countDown();
        threads.shutdown();
        assertTrue(threads.awaitTermination(20, TimeUnit.SECONDS));
        assertEquals(750, _collections.credits(rey));
        assertEquals(5, _collections.history.size());
    }

    @Test
    public void aShortGamePaysNothingAndDoesNotUseUpTheOpponent() {
        Player rey = member(1, "Rey");
        member(2, "Finn");
        CreditRewards rewards = rewards(AMOUNTS);
        rewards.gameFinished(game("g1", "Rey", "Finn", 2, 1));
        assertEquals(CreditRewards.TOO_SHORT, why("Rey"));
        assertEquals(0, _collections.credits(rey));
        rewards.gameFinished(game("g2", "Rey", "Finn", 2, 2));
        assertEquals(150, _collections.credits(rey));
    }

    @Test
    public void botsPayNothing() {
        Player rey = member(1, "Rey");
        // some bots have an account of their own
        member(2, "~OzzelBot");
        SwccgGameMediator game = game("g1", "Rey", "~OzzelBot", 9, 9);
        when(game.isBotGame()).thenReturn(true);
        rewards(AMOUNTS).gameFinished(game);
        assertEquals(0, _collections.credits(rey));
        assertTrue(_lines.isEmpty());
    }

    @Test
    public void visitorsNeitherGetNorGiveCredits() {
        Player rey = member(1, "Rey");
        String guest = GuestIdentity.ID_PREFIX + "abc";
        CreditRewards rewards = rewards(AMOUNTS);
        rewards.gameFinished(game("g1", "Rey", guest, 9, 9));
        assertEquals(0, _collections.credits(rey));
        assertEquals(CreditRewards.OPPONENT_HAS_NO_ACCOUNT, why("Rey"));
        assertNull(_lines.get(guest));
        assertEquals(0, rewards.finishedTutorial(guest, "odds", "Never Tell Me The Odds"));
        assertEquals(0, rewards.tutorialStillPays(guest, "odds"));
        assertTrue(_collections.history.isEmpty());
    }

    @Test
    public void minigamesBetweenPeopleArePlayedForTheirBets() {
        Player rey = member(1, "Rey");
        member(2, "Finn");
        SwccgGameMediator game = game("g1", "Rey", "Finn", 9, 9);
        when(game.isMiniGame()).thenReturn(true);
        rewards(AMOUNTS).gameFinished(game);
        assertEquals(0, _collections.credits(rey));
    }

    @Test
    public void aTutorialPaysOnceForEverPerMinigame() {
        Player rey = member(1, "Rey");
        assertEquals(50, rewards(AMOUNTS).finishedTutorial("Rey", "odds", "Never Tell Me The Odds"));
        _today = NEXT_MONDAY;
        CreditRewards restarted = rewards(AMOUNTS);
        assertEquals(0, restarted.tutorialStillPays("Rey", "odds"));
        assertEquals(0, restarted.finishedTutorial("Rey", "odds", "Never Tell Me The Odds"));
        assertEquals(50, restarted.finishedTutorial("Rey", "asteroids", "Asteroid Dogfight"));
        assertEquals(100, _collections.credits(rey));
        assertEquals("Rey +50 Finished the tutorial of Never Tell Me The Odds", _collections.history.get(0));
    }

    @Test
    public void aFreeLeagueTakesNothingAlsoFromAnEmptyPurse() {
        Player rey = member(1, "Rey");
        assertTrue(_collections.manager.removeCurrencyFromPlayerCollection("Joining a league", rey, com.gempukku.swccgo.db.vo.CollectionType.MY_CARDS, CreditTable.get().joinLeague));
        assertEquals(0, _collections.credits(rey));
    }

    @Test
    public void aFailingPaymentDoesNotStopTheEndOfAGame() {
        member(1, "Rey");
        Player finn = member(2, "Finn");
        when(_players.getPlayer("Rey")).thenThrow(new RuntimeException("no database"));
        assertDoesNotThrow(() -> rewards(AMOUNTS).gameFinished(game("g1", "Rey", "Finn", 2, 2)));
        assertEquals(0, _collections.credits(finn));
    }
}
