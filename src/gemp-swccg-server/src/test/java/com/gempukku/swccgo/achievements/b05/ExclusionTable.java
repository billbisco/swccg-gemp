package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The table and moments shared by You Can Go About Your Business and its inverse He Can Go About His Business. Dark's
 * Tatooine: Cantina (interior) is put next to Dark's Tatooine: Marketplace, so a character there has somewhere to
 * move away to.
 */
final class ExclusionTable {
    private ExclusionTable() {
    }

    static VirtualTableScenario open() {
        return B05Table.open(
                new HashMap<>() {{
                    put("obiwan", "1_21");      // Obi-Wan Kenobi
                    put("luke", "1_19");        // Luke Skywalker, ability 4
                    put("quigon", "14_27");     // Qui-Gon Jinn With Lightsaber (a warrior with a lightsaber)
                    put("rebel", "1_28");       // Rebel Trooper, ability 1
                    put("rebel2", "1_28");
                    put("clash", "5_38");       // Clash Of Sabers
                    put("blast", "2_45");       // Blast The Door, Kid!
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");    // Tatooine: Cantina, next to the Marketplace
                    put("jquille", "6_110");    // J'Quille
                    put("blendin", "5_103");    // Trooper Jerrol Blendin
                    put("trooper", "1_194");    // Stormtrooper, ability 1
                    put("trooper2", "1_194");
                }});
    }

    /** Dark's Cantina goes on the table next to the Marketplace. */
    static void placeCantina(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetDSCard("cantina")));
    }

    /**
     * Obi-Wan Kenobi ("When a battle was just initiated where present, may use 1 Force to choose one opponent's
     * character of ability = 1 present to move away (for free), or that character is lost"): Light battles at the
     * Marketplace, Obi-Wan picks the Stormtrooper and Dark chooses to lose it.
     */
    static void obiWanMakesTheStormtrooperLost(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSUseCardAction(marketplace, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();   // BATTLE_INITIATED
        scn.LSUseCardAction(scn.GetLSCard("obiwan"), "Make a character move away or be lost");
        scn.LSChooseCard(trooper);
        scn.PassAllResponsesUntil("move away?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }

    /**
     * J'Quille ("At the start of a battle, may cause one opponent's character of ability &lt; 3 present to be excluded
     * from the battle"): Dark battles at the Marketplace and excludes a Rebel Trooper.
     */
    static void jQuilleExcludesARebelTrooper(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.DSExpectDecision("Battle just initiated");
        scn.DSUseCardAction(scn.GetDSCard("jquille"));
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(rebel));
    }

    /**
     * Blast The Door, Kid! ("If a battle was just initiated at an interior site, use 1 Force; for remainder of battle
     * all characters of ability &gt; 2 and all leaders (on both sides) are simultaneously excluded from that battle"):
     * Light battles at the Cantina with Luke (ability 4) and a Rebel Trooper against a Stormtrooper; only Luke goes.
     */
    static void blastTheDoorExcludesOnlyLuke(VirtualTableScenario scn) {
        var cantina = scn.GetDSCard("cantina");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLSHand(scn.GetLSCard("blast"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSUseCardAction(cantina, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();   // BATTLE_INITIATED
        scn.LSPlayCard(scn.GetLSCard("blast"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(luke));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("rebel")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("trooper")));
    }
}
