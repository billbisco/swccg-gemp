package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Hold Your Fire, There's No Life Forms (hold-your-fire-theres-no-life-forms), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Escape Pod or Evacuate? saves 1 or more of your characters from a capital starship about to be lost."
 * Light: Dark's Imperial-Class Star Destroyer (1_302) beats a Corellian Corvette (1_140) carrying a Rebel Trooper (1_28) at
 * Kashyyyk (2_64); Light forfeits the corvette and plays Escape Pod (1_79) to relocate the trooper to Tatooine: Marketplace.
 * Dark: two Mon Calamari Star Cruisers (9_79) beat the Star Destroyer carrying a Death Star Trooper (1_170); Dark forfeits
 * it and plays Evacuate? (1_245) to relocate the trooper to Tatooine: Marketplace.
 * Near miss: Light forfeits the corvette without playing Escape Pod (the trooper is lost with it).
 */
public class Achievement_hold_your_fire_theres_no_life_forms_Tests {
    private static final String ID = "hold-your-fire-theres-no-life-forms";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "corvette", "1_140", "rebel", "1_28", "pod", "1_79", "cruiser1", "9_79", "cruiser2", "9_79"),
                Map.of("kessel", "1_288", "isd", "1_302", "trooper", "1_170", "evacuate", "1_245"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        return scn;
    }

    /** Light's Corellian Corvette carrying a Rebel Trooper faces Dark's Star Destroyer: 8 against 5, Light owes 3. */
    private static void darkWinsAgainstTheCorvette(VirtualTableScenario scn) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette"), scn.GetDSCard("isd"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        FleetHarness.darkBattlesAndWins(scn, kashyyyk, 3);
        // Light forfeits the corvette (forfeit 8) although the Rebel Trooper aboard could be forfeited first.
        scn.LSChooseCard(scn.GetLSCard("corvette"));
        scn.LSChooseYes();
        scn.LSExpectDecision("About to forfeit");
    }

    @Test
    public void EscapePodSavingTheRebelTrooperEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWinsAgainstTheCorvette(scn);
        scn.LSPlayCard(scn.GetLSCard("pod"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("corvette").getZone());
        assertEquals(scn.GetDSStartingLocation(), scn.GetLSCard("rebel").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingTheCorvetteWithoutEscapePodEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWinsAgainstTheCorvette(scn);
        scn.PassAllResponses();
        // The corvette and the Rebel Trooper aboard go to the Lost Pile together; Light orders them.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertFalse(scn.GetLSCard("corvette").getZone().isInPlay());
        assertFalse(scn.GetLSCard("rebel").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EvacuateSavingTheDeathStarTrooperEarnsItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser1"), scn.GetLSCard("cruiser2"), scn.GetDSCard("isd"));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("evacuate"));
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 = 14 against the Star Destroyer's 8: Dark owes 6.
        FleetHarness.lightBattlesAndWins(scn, kashyyyk, 6);
        // Dark forfeits the Star Destroyer (forfeit 9) although the Death Star Trooper aboard could be forfeited first.
        scn.DSChooseCard(scn.GetDSCard("isd"));
        scn.DSChooseYes();
        scn.DSExpectDecision("About to forfeit");
        scn.DSPlayCard(scn.GetDSCard("evacuate"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("isd").getZone());
        assertEquals(scn.GetDSStartingLocation(), scn.GetDSCard("trooper").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HoldYourFireTheresNoLifeFormsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hold Your Fire, There's No Life Forms", row.name());
        assertEquals("Your Escape Pod or Evacuate? saves 1 or more of your characters from a capital starship about to be lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
