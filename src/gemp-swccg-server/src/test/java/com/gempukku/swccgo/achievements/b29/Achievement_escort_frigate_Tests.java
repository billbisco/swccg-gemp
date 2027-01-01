package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Escort Frigate (escort-frigate), Ships and places, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Nebulon-B frigates on table (Redemption counts)."
 * Light has Nebulon-B Frigates (9_80) or Redemption (5_87) at Kashyyyk (2_64) and deploys one more Nebulon-B Frigate there.
 * Near miss: a Corellian Corvette (1_140) is the third capital starship, so only 2 frigates are on table.
 */
public class Achievement_escort_frigate_Tests {
    private static final String ID = "escort-frigate";

    /** Kashyyyk (2_64) is on table; Light's starships wait off table. */
    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(
                Map.of("kashyyyk", "2_64", "frigate1", "9_80", "frigate2", "9_80", "frigate3", "9_80",
                        "redemption", "5_87", "corvette", "1_140"),
                Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void DeployingAThirdNebulonBFrigateEarnsItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("frigate1"), scn.GetLSCard("frigate2"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.lightDeploys(scn, scn.GetLSCard("frigate3"), kashyyyk, 10);

        assertEquals(kashyyyk, scn.GetLSCard("frigate3").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RedemptionCountsAsANebulonBFrigate() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("frigate1"), scn.GetLSCard("redemption"));
        var awards = AchievementRecorder.attach(scn);

        // Nebulon-B Frigate + Redemption + the new Nebulon-B Frigate = 3.
        B29Harness.lightDeploys(scn, scn.GetLSCard("frigate2"), kashyyyk, 10);

        assertEquals(kashyyyk, scn.GetLSCard("frigate2").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoFrigatesAndACorvetteEarnNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("frigate1"), scn.GetLSCard("corvette"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.lightDeploys(scn, scn.GetLSCard("frigate2"), kashyyyk, 10);

        assertEquals(kashyyyk, scn.GetLSCard("frigate2").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EscortFrigateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Escort Frigate", row.name());
        assertEquals("You have 3 or more Nebulon-B frigates on table (Redemption counts).", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
