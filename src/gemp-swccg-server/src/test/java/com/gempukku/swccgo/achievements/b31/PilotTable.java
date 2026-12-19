package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Pilots for the pilot-boost rows, at Kashyyyk. Light: Luke Skywalker ("Adds 3 to power of anything he pilots") in Red 5,
 * Ellorrs Madak ("Deploy on your pilot. Adds 1 to power of anything that character pilots."), Leslomy Tacema ("While at
 * Audience Chamber, adds 2 to the power bonus provided by Ellorrs Madak") at Jabba's Palace: Audience Chamber. Dark: Darth
 * Vader ("Adds 3 to power of anything he pilots (or 4 to power and 3 to maneuver if Vader's Custom TIE)") in Vader's Custom
 * TIE, Baniss Keeg (the same text as Ellorrs Madak). A TIE Fighter and an X-wing (permanent pilots) are the opposition.
 */
final class PilotTable {
    private PilotTable() {
    }

    static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("kashyyyk", "2_64");     // Kashyyyk (Light)
                    put("red5", "2_71");         // Red 5
                    put("luke", "1_19");         // Luke Skywalker
                    put("ellorrs", "1_49");      // Ellorrs Madak
                    put("leslomy", "6_26");      // Leslomy Tacema
                    put("chamber", "6_81");      // Jabba's Palace: Audience Chamber (Light)
                    put("xwing", "1_146");       // X-wing (permanent pilot)
                }},
                new HashMap<>() {{
                    put("customtie", "1_306");   // Vader's Custom TIE
                    put("vader", "1_168");       // Darth Vader
                    put("baniss", "1_209");      // Baniss Keeg
                    put("tie", "1_304");         // TIE Fighter (permanent pilot)
                }}, 30);
    }

    static PhysicalCardImpl kashyyyk(VirtualTableScenario scn) {
        return scn.GetLSCard("kashyyyk");
    }

    /** Red 5 at Kashyyyk with Luke aboard as its pilot. */
    static void lukeInRed5(VirtualTableScenario scn) {
        scn.MoveLocationToTable(kashyyyk(scn));
        scn.MoveCardsToLocation(kashyyyk(scn), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
    }

    /** Vader's Custom TIE at Kashyyyk with Vader aboard as its pilot. */
    static void vaderInCustomTie(VirtualTableScenario scn) {
        scn.MoveLocationToTable(kashyyyk(scn));
        scn.MoveCardsToLocation(kashyyyk(scn), scn.GetDSCard("customtie"));
        scn.BoardAsPilot(scn.GetDSCard("customtie"), scn.GetDSCard("vader"));
    }

    /** In Light's deploy phase: Ellorrs Madak deploys on Luke (the pilot option, 1 Force). */
    static void lightDeploysEllorrsOnLuke(VirtualTableScenario scn) {
        var ellorrs = scn.GetLSCard("ellorrs");
        scn.MoveCardsToLSHand(ellorrs);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(ellorrs);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("luke"), ellorrs.getAttachedTo());
    }

    /** In Dark's deploy phase: Baniss Keeg deploys on Vader (the pilot option). */
    static void darkDeploysBanissOnVader(VirtualTableScenario scn) {
        var baniss = scn.GetDSCard("baniss");
        scn.MoveCardsToDSHand(baniss);
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(baniss);
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("vader"), baniss.getAttachedTo());
    }

    /** In Dark's deploy phase: Vader deploys aboard Vader's Custom TIE (already at Kashyyyk) as its pilot. */
    static void darkDeploysVaderAboardCustomTie(VirtualTableScenario scn) {
        var vader = scn.GetDSCard("vader");
        var tie = scn.GetDSCard("customtie");
        scn.MoveLocationToTable(kashyyyk(scn));
        scn.MoveCardsToLocation(kashyyyk(scn), tie);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(vader);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(tie, vader.getAttachedTo());
    }

    /** In Light's deploy phase: Luke deploys aboard Red 5 (already at Kashyyyk) as its pilot. */
    static void lightDeploysLukeAboardRed5(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var red5 = scn.GetLSCard("red5");
        scn.MoveLocationToTable(kashyyyk(scn));
        scn.MoveCardsToLocation(kashyyyk(scn), red5);
        scn.MoveCardsToLSHand(luke);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(red5);
        scn.PassAllResponses();
        assertEquals(red5, luke.getAttachedTo());
    }
}
