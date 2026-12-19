package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Not On The Guest List (not-on-the-guest-list), People, 3 points, Generic.
 * Catalog wording: "Your Nizuc Bek or Neb Dulo makes an opponent's character move away or be lost."
 * <p>
 * Nizuc Bek (Dark): "When present at the start of a battle, may cause one opponent's character of ability &lt; X to
 * move away for free (or that character is immediately lost) where X = the number of your musicians present." Neb
 * Dulo (Light) is the mirror. Two musicians present make X = 2, so an ability 1 trooper can be targeted. The battle
 * is at Tatooine: Marketplace with Tatooine: Cantina next to it, so the target has somewhere to move.
 */
public class Achievement_not_on_the_guest_list_Tests {
    private static final String ID = "not-on-the-guest-list";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("neb", "7_034");
                    put("kitonak1", "6_023");
                    put("kitonak2", "6_023");
                    put("rebel", "1_028");      // ability 1
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");    // Tatooine: Cantina, next to the Marketplace
                    put("nizuc", "6_116");
                    put("techmor", "2_105");
                    put("lynme", "7_188");
                    put("trooper", "1_194");    // Stormtrooper, ability 1
                }});
    }

    @Test
    public void NotOnTheGuestListCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Not On The Guest List", row.name());
        assertEquals("Your Nizuc Bek or Neb Dulo makes an opponent's character move away or be lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    /** Nizuc Bek, Tech Mo'r and Lyn Me battle the Rebel Trooper; Nizuc targets it and Light is asked to move away. */
    private static void nizucTargetsTheRebel(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        assertTrue(scn.IsAdjacentTo(site, cantina));
        scn.MoveCardsToLocation(site, scn.GetDSCard("nizuc"), scn.GetDSCard("techmor"), scn.GetDSCard("lynme"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();   // BATTLE_INITIATED
        scn.DSExpectDecision("Battle just initiated");
        scn.DSUseCardAction(scn.GetDSCard("nizuc"), "Make a character move away or be lost");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponsesUntil("move away?");
    }

    @Test
    public void NizucMakingTheRebelTrooperLostEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        nizucTargetsTheRebel(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("rebel"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NizucMakingTheRebelTrooperMoveAwayEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        nizucTargetsTheRebel(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("cantina"), scn.GetLSCard("rebel").getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NizucNotUsingHisTextEarnsNothing() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("nizuc"), scn.GetDSCard("techmor"), scn.GetDSCard("lynme"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);

        // Dark passes on Nizuc Bek's trigger; the Rebel Trooper stays in the battle.
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("Battle just initiated");
        scn.DSPass();
        scn.PassAllResponsesUntil("weapons segment");
        assertEquals(site, scn.GetLSCard("rebel").getAtLocation());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void NebDuloMakingAStormtrooperLostEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("neb"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), trooper);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Battle just initiated");
        scn.LSUseCardAction(scn.GetLSCard("neb"), "Make a character move away or be lost");
        scn.LSChooseCard(trooper);
        scn.PassAllResponsesUntil("move away?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
