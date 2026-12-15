package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * No Match For A Sith (no-match-for-a-sith), Duels and Lightsaber Combat, 1 point.
 * Catalog wording: "Your character loses a duel or lightsaber combat to Maul."
 */
public class Achievement_no_match_for_a_sith_Tests {
    private static final String ID = "no-match-for-a-sith";

    @Test
    public void NoMatchForASithCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Match For A Sith", row.name());
        assertEquals("Your character loses a duel or lightsaber combat to Maul.", row.description());
        assertEquals(1, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingADuelToMaulEarnsItForLightSideOnly() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul, obi);
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        // Duel totals are destiny only. Dark draws 6 then 5 (11). Light draws 0 then 1 (1).
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(5), scn.GetDSDestiny(6));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));

        LightsaberHarness.maulDuels(scn, obi);
        assertEquals(Zone.TOP_OF_LOST_PILE, obi.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingLightsaberCombatToMaulEarnsItForLightSideOnly() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        // Dark draws 4 then 2 (6). Light draws 3 then 2 (5).
        LightsaberHarness.stack(scn, 4, 2, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, obi.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingLightsaberCombatToSomeoneOtherThanMaulDoesNotEarnIt() {
        var scn = LightsaberHarness.openTable();
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, vader, obi);
        // Dark draws 4 then 2 (6). Light draws 3 then 2 (5). Obi-Wan loses to Vader.
        LightsaberHarness.stack(scn, 4, 2, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, vader, obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, obi.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
