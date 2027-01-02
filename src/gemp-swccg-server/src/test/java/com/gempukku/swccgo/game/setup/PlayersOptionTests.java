package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.setup.GameOption.Scope;
import org.junit.After;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/** The "players" setup option (ticket 18, #25; docs/multiplayer.md). */
public class PlayersOptionTests {
    private static final SwccgFormat OPEN = VirtualTableScenario._formatLibrary.getFormat("open");

    @After
    public void readTheConfigurationAgain() {
        Multiplayer.setForTests(null);
    }

    private static String refusal(Map<String, String> options, Scope scope) {
        return assertThrows(IllegalArgumentException.class, () -> GameSetup.of(OPEN, options, scope)).getMessage();
    }

    @Test
    public void OffRefusesMoreSeatsAndChangesNothingElse() {
        //test1: a test build has no test accounts, so games for more than two players are off
        assertFalse(Multiplayer.enabled());
        //test2: more seats are refused with a sentence a player understands
        assertEquals(Multiplayer.OFF_MESSAGE, refusal(Map.of("players", "2v2"), Scope.CASUAL));
        assertEquals(Multiplayer.OFF_MESSAGE, refusal(Map.of("teamNoDuplicates", "true"), Scope.CASUAL));
        //test3: asking for an ordinary game is still an ordinary game
        assertEquals(GameSetup.defaults("open"), GameSetup.of(OPEN, Map.of("players", "1v1"), Scope.CASUAL));
    }

    @Test
    public void OnTakesEveryModeInCasualAndBotTables() {
        Multiplayer.setForTests(true);
        for (SeatPlan.Mode mode : SeatPlan.Mode.values())
            for (Scope scope : List.of(Scope.CASUAL, Scope.BOT)) {
                //test1: the chosen mode is the setup's mode, and it survives being stored
                GameSetup setup = GameSetup.of(OPEN, Map.of("players", mode.getId()), scope);
                assertEquals(mode, setup.getSeatMode());
                assertEquals(setup, GameSetup.fromJson(setup.toJson(), "open"));
                assertEquals(mode, GameSetup.fromJson(setup.toJson(), "open").getSeatMode());
            }
        //test2: leagues and tournaments can't ask for it
        assertTrue(refusal(Map.of("players", "ffa3"), Scope.LEAGUE).contains("can't be changed"));
        assertTrue(refusal(Map.of("players", "ffa3"), Scope.TOURNAMENT).contains("can't be changed"));
        //test3: an unknown mode is refused
        assertTrue(refusal(Map.of("players", "ffa9"), Scope.CASUAL).contains("no choice"));
        //test4: the lists show it
        assertEquals("Players: 2 against 2", GameSetup.of(OPEN, Map.of("players", "2v2"), Scope.CASUAL).chipsText());
        assertEquals("Players: 5, every player alone", GameSetup.of(OPEN, Map.of("players", "ffa5"), Scope.CASUAL).chipsText());
    }

    @Test
    public void AGameForTwoIsStoredAndDescribedAsBefore() {
        GameSetup before = GameSetup.defaults("open");
        String json = before.toJson(), summary = before.summaryJson(OPEN);
        Multiplayer.setForTests(true);
        //test1: with multiplayer on, a 1 against 1 setup has the same stored form, chips and rules summary
        GameSetup setup = GameSetup.of(OPEN, Map.of("players", "1v1"), Scope.CASUAL);
        assertEquals(json, setup.toJson());
        assertEquals("", setup.chipsText());
        assertEquals(summary, setup.summaryJson(OPEN));
        assertEquals(SeatPlan.Mode.ONE_ON_ONE, setup.getSeatMode());
    }

    @Test
    public void NoDuplicatesInATeamNeedsTeams() {
        Multiplayer.setForTests(true);
        //test1: fine in 2 against 2, refused where every player is alone
        assertEquals("true", GameSetup.of(OPEN, Map.of("players", "2v2", "teamNoDuplicates", "true"), Scope.CASUAL)
                .getChosen(GameOptions.TEAM_NO_DUPLICATES));
        assertTrue(refusal(Map.of("players", "ffa4", "teamNoDuplicates", "true"), Scope.CASUAL).contains("only for games with teams"));
        //test2: the same for the limit on Force drains by a team; three teams are teams too
        assertEquals("Players: 2 against 2 against 2 · Players: every partner may Force drain",
                GameSetup.of(OPEN, Map.of("players", "2v2v2", "teamForceDrains", "noLimit"), Scope.CASUAL).chipsText());
        assertEquals("Players: 3 against 3", GameSetup.of(OPEN, Map.of("players", "3v3", "teamForceDrains", "once"), Scope.CASUAL).chipsText());
        //test3: teammates join attacks only in teams; who pays first is for every table with more than two players
        assertTrue(refusal(Map.of("players", "ffa4", "partnersJoinAttack", "true"), Scope.CASUAL).contains("only for games with teams"));
        for (String id : List.of("podraces:unlimited", "podraceLosers:everybody", "insertCards:eachPlayer", "uniqueCards:oneForAll", "sideCards:eachOpponent",
                "everyTurnLosses:everyTurn", "opponentsTurnForce:eachTurn", "presenceAllies:true"))
            assertTrue(refusal(Map.of(id.split(":")[0], id.split(":")[1]), Scope.CASUAL).contains("only for more than two players"));
        //one unique card for each team needs teams; the other choices do not
        assertTrue(refusal(Map.of("players", "ffa4", "uniqueCards", "perTeam"), Scope.CASUAL).contains("only for games with teams"));
        assertEquals("Players: 2 against 2 · Players: a unique card once in a team",
                GameSetup.of(OPEN, Map.of("players", "2v2", "uniqueCards", "perTeam"), Scope.CASUAL).chipsText());
        assertEquals("oneForAll", GameSetup.of(OPEN, Map.of("players", "ffa4", "uniqueCards", "oneForAll"), Scope.CASUAL).getChosen(GameOptions.UNIQUE_CARDS));
        for (String players : List.of("2v2", "ffa3"))
            assertEquals("true", GameSetup.of(OPEN, Map.of("players", players, "presenceAllies", "true"), Scope.CASUAL).getChosen(GameOptions.PRESENCE_ALLIES));
        //test4: what the seats window lists: every rule that counts with these seats, the usual ones too
        assertEquals("battlePayments:mostPaid,trueOutOfPlay:owner,uniqueCards:perPlayer,sideCards:onePlayer,everyTurnLosses:usual,opponentsTurnForce:oncePerRound,insertCards:one,podraces:unlimited,podraceLosers:one,presenceAllies:false",
                GameOptions.getTableRules(GameSetup.of(OPEN, Map.of("players", "ffa3", "podraces", "unlimited"), Scope.CASUAL), OPEN));
        assertTrue(GameOptions.getTableRules(GameSetup.of(OPEN, Map.of("players", "2v2"), Scope.CASUAL), OPEN).startsWith("teamNoDuplicates:false,teamForceDrains:once,"));
        assertEquals("", GameOptions.getTableRules(GameSetup.defaults("open"), OPEN));
        assertTrue(refusal(Map.of("trueOutOfPlay", "everyone"), Scope.CASUAL).contains("only for more than two players"));
        assertEquals("Players: 3, every player alone · Players: true out of play",
                GameSetup.of(OPEN, Map.of("players", "ffa3", "trueOutOfPlay", "everyone", "battlePayments", "mostPaid"), Scope.CASUAL).chipsText());
        assertTrue(refusal(Map.of("battlePayments", "fixed"), Scope.CASUAL).contains("only for more than two players"));
        assertEquals("Players: 4, every player alone · Players: battles paid in a fixed order",
                GameSetup.of(OPEN, Map.of("players", "ffa4", "battlePayments", "fixed"), Scope.CASUAL).chipsText());
        assertTrue(refusal(Map.of("players", "ffa4", "teamForceDrains", "noLimit"), Scope.CASUAL).contains("only for games with teams"));
    }
}
