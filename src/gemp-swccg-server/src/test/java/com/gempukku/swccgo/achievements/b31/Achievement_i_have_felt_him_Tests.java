package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I Have Felt Him (i-have-felt-him), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Vader alone at Executor: Meditation Chamber applies his ability to draw battle destiny at a
 * system, and you win that battle."
 * <p>
 * Executor: Meditation Chamber (Dagobah, Dark Side text): "If Vader alone here, once per turn, may apply his ability to
 * draw battle destiny at any system." Darth Vader sits alone in the Meditation Chamber; Dark's four TIE Fighters
 * (permanent pilots, ability 1 each) battle Light's X-wing at Kashyyyk. Near miss: Dark wins the same battle without
 * using the Meditation Chamber. Light has no Meditation Chamber text, so Light never earns it.
 */
public class Achievement_i_have_felt_him_Tests {
    private static final String ID = "i-have-felt-him";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("kashyyyk", "2_64");     // Kashyyyk (Light)
                    put("xwing", "1_146");       // X-wing (permanent pilot)
                }},
                new HashMap<>() {{
                    put("chamber", "4_163");     // Executor: Meditation Chamber
                    put("vader", "1_168");       // Darth Vader, ability 6
                    put("tie1", "1_304");        // TIE Fighter (permanent pilot)
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                }}, 30);
    }

    /** Vader alone in the Meditation Chamber; four TIE Fighters face the X-wing at Kashyyyk; Dark battles there. */
    private static void darkBattlesAtKashyyyk(VirtualTableScenario scn) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var chamber = scn.GetDSCard("chamber");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"), scn.GetDSCard("tie4"),
                scn.GetLSCard("xwing"));
        scn.DSActivateForceCheat(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(kashyyyk);
    }

    /** Dark wins on power 4 to 3 (its battle destiny, if any, is a 0); Light pays the 1 damage from its Reserve Deck. */
    private static void darkWins(VirtualTableScenario scn, int battleDestinies) {
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(battleDestinies, scn.GetDSBattleDestinyCount());
        // Four TIE Fighters (power 1 each) against the X-wing's 3; a battle destiny of 0 adds nothing and causes no attrition.
        assertEquals(4, scn.GetDSTotalPower());
        assertEquals(3, scn.GetLSTotalPower());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertTrue(scn.DSWonBattle());
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void IHaveFeltHimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Have Felt Him", row.name());
        assertEquals("Your Vader alone at Executor: Meditation Chamber applies his ability to draw battle destiny at a system, and you win that battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VadersAbilityAppliedFromTheMeditationChamberAndAWinEarnItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkBattlesAtKashyyyk(scn);

        scn.DSUseCardAction(scn.GetDSCard("chamber"), "Apply Vader's ability for battle destiny");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(0);
        // Vader's ability lets Dark draw one battle destiny at Kashyyyk.
        darkWins(scn, 1);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Kashyyyk", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheSameWinWithoutTheMeditationChamberEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkBattlesAtKashyyyk(scn);

        // Without the Meditation Chamber, Dark draws no battle destiny in this battle.
        darkWins(scn, 0);

        awards.AssertNobodyEarned(ID);
    }
}
