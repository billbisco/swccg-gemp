package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Known For His Patience (known-for-his-patience), People, 3 points, Light Side.
 * Catalog wording: "You win a battle at a battleground system while your Horox Ryyder is in a senate majority."
 * <p>
 * Horox Ryyder (12_8, politics 2): "While in a senate majority, opponent may not draw more than one battle destiny at
 * battleground systems ..." He sits at Coruscant: Galactic Senate (12_75), where Dark has no senator, so Light has
 * the majority. Light's B-wing Attack Fighter (7_140, power 4, permanent pilot) battles Dark's TIE Fighter (1_304,
 * power 1, permanent pilot) at Kashyyyk (2_64, a battleground system); nobody draws battle destiny.
 */
public class Achievement_known_for_his_patience_Tests {
    private static final String ID = "known-for-his-patience";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("horox", "12_8", "senate", "12_75", "kashyyyk", "2_64", "bwing", "7_140", "rebel", "1_28", "rebel2", "1_28"),
                Map.of("tie", "1_304", "trooper", "1_194"));
    }

    @Test
    public void KnownForHisPatienceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Known For His Patience", row.name());
        assertEquals("You win a battle at a battleground system while your Horox Ryyder is in a senate majority.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** The Galactic Senate and Kashyyyk on table, the B-wing and the TIE Fighter at Kashyyyk. Returns Kashyyyk. */
    private static PhysicalCardImpl spaceTable(VirtualTableScenario scn) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("bwing"), scn.GetDSCard("tie"));
        return kashyyyk;
    }

    @Test
    public void WinningAtKashyyykWithHoroxInTheMajorityEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = spaceTable(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("horox"));

        // 4 against 1: Dark owes 3.
        B26Table.lightBattlesAndWins(scn, kashyyyk, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void WinningAtKashyyykWithHoroxAwayFromTheSenateEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = spaceTable(scn);
        // Horox is at Light's Cloud City: Chasm Walkway, not at the Galactic Senate: no senate majority.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("horox"));

        B26Table.lightBattlesAndWins(scn, kashyyyk, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningAtASiteWithHoroxInTheMajorityEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        spaceTable(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("horox"));
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"), scn.GetDSCard("trooper"));

        // Tatooine: Marketplace is a site, not a system. 1 + 1 = 2 against 1: Dark owes 1.
        B26Table.lightBattlesAndWins(scn, marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
