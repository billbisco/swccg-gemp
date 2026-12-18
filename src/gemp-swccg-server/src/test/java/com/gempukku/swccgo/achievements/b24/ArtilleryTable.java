package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Ground weapons that fire at the same or an adjacent site, on three Hoth sites in a row: Defensive Perimeter (3rd
 * Marker, 3_144), North Ridge (4th Marker, 3_149), Ice Plains (5th Marker, 3_148). Every battle is at the Ice Plains.
 * <ul>
 *     <li>E-web Blaster (3_159, Dark artillery): "Your warrior present may target a ... character ... using 2 Force.
 *     Draw destiny. Target hit if destiny +1 &gt; defense value." Fired by a Snowtrooper (3_91); the power droid EG-6 (1_175) is its power source.</li>
 *     <li>AT-AT Cannon (3_158, Dark) on Blizzard 2 (3_155): may target a character at same or adjacent site; "Add 1
 *     if targeting a character ... Target hit if total destiny &gt; defense value."</li>
 *     <li>Medium Repeating Blaster Cannon (3_77, Light artillery): "Your warrior present may target two characters
 *     at same or adjacent site using 2 Force. Draw two destiny. Characters hit if total destiny &gt; total ability."
 *     Fired by an Echo Base Trooper (3_6); it needs a power source present, the power droid EG-4 (3_8).</li>
 * </ul>
 * Electro-Rangefinder (3_95) on the AT-AT Cannon: "It may fire at targets two sites away."
 * Targets: Light's Rebel Trooper (1_28) and Dark's Snowtroopers, defense value (ability) 1 each.
 */
final class ArtilleryTable {
    private ArtilleryTable() {
    }

    static VirtualTableScenario table() {
        return B24Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("echo", "3_6");
                    put("echo2", "3_6");
                    put("cannon", "3_77");
                    put("eg4", "3_8");
                }},
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("eweb", "3_159");
                    put("blizzard2", "3_155");
                    put("atat", "3_158");
                    put("rangefinder", "3_95");
                    put("snow", "3_91");
                    put("snow2", "3_91");
                    put("eg6", "1_175");
                }});
    }

    static PhysicalCardImpl site(VirtualTableScenario scn, String name) {
        return scn.GetDSCard(name);
    }

    static void layOutHoth(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
    }

    /** Artillery deploys on a site: {@code weapon} sits on {@code site}. */
    static void placeArtillery(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl weapon) {
        scn.AttachCardsTo(site, weapon);
    }

    /** Sites between two cards, as the game counts them. */
    static int distance(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to) {
        return scn.game().getModifiersQuerying().getDistanceBetweenSites(scn.gameState(), from.getAtLocation(), to.getAtLocation());
    }

    /** Dark battles at the Ice Plains (1 Force) and reaches its weapons segment, with {@code force} more Force. */
    static void darkBattlesAtThePlains(VirtualTableScenario scn, int force) {
        scn.DSActivateForceCheat(1 + force);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("plains"));
    }

    /** Light battles at the Ice Plains (1 Force) and reaches its weapons segment, with {@code force} more Force. */
    static void lightBattlesAtThePlains(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1 + force);
        scn.LSInitiateBattle(scn.GetDSCard("plains"));
        scn.PassAllResponses();
        scn.LSExpectDecision("weapons segment");
    }

    /** The Snowtrooper fires the E-web Blaster at the Rebel Trooper, weapon destiny {@code destiny}. */
    static void darkFiresTheEweb(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("eweb"), "Fire");
        scn.DSExpectDecision("Choose character to fire");
        scn.DSChooseCard(scn.GetDSCard("snow"));
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("plains"), scn.GetLSCard("rebel").getAtLocation());
    }

    /** Blizzard 2 fires the AT-AT Cannon at the Rebel Trooper, weapon destiny {@code destiny}. */
    static void darkFiresTheAtAtCannon(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("atat"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    /** The Echo Base Trooper fires the Medium Repeating Blaster Cannon at {@code target}; two weapon destiny. */
    static void lightFiresTheCannon(VirtualTableScenario scn, PhysicalCardImpl target, int first, int second) {
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSExpectDecision("Choose character to fire");
        scn.LSChooseCard(scn.GetLSCard("echo"));
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }
}
