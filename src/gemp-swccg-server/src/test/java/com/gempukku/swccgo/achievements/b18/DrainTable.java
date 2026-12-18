package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Force drains of 6 at Alderaan, the table the Force group's drain tests use.
 * <ul>
 *   <li>Dark at Alderaan (1_281, "Force drain +1 here for each Death Star site you control"): its 1 Light Side icon,
 *   plus 5 Death Star sites Dark controls with a Stormtrooper each: 6. A TIE Fighter is at Alderaan.</li>
 *   <li>Light at Alderaan (no Dark Side icons) with an X-wing: Tanus Spijek (6_43) at a Yavin 4 site adds 1 for each of
 *   the 6 Yavin 4 sites Light controls: 6.</li>
 * </ul>
 * The drained player pays from the Reserve Deck; 70 fillers a side so the decks last.
 */
final class DrainTable {
    private static final List<String> DEATH_STAR_SITES = List.of("core", "detention", "bay", "corridor", "warroom");
    private static final List<String> YAVIN_SITES = List.of("dock", "jungle", "throne", "briefing", "ruins", "hq");

    private DrainTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tanus", "6_43");
                    put("xwing", "1_146");
                    put("dock", "1_136");
                    put("jungle", "1_137");
                    put("throne", "1_138");
                    put("briefing", "2_67");
                    put("ruins", "2_68");
                    put("hq", "7_134");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("alderaan", "1_281");
                    put("core", "1_283");
                    put("detention", "1_284");
                    put("bay", "1_285");
                    put("corridor", "1_286");
                    put("warroom", "1_287");
                }},
                70, 70,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Alderaan, the TIE there, and a Stormtrooper at each of the 5 Death Star sites. */
    static void darkSetUp(VirtualTableScenario scn) {
        var alderaan = scn.GetDSCard("alderaan");
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("tie"));
        for (int i = 0; i < DEATH_STAR_SITES.size(); i++) {
            var site = scn.GetDSCard(DEATH_STAR_SITES.get(i));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetDSFiller(i + 1));
        }
    }

    /** Alderaan, the X-wing there, Tanus Spijek at the first Yavin 4 site and a Rebel Trooper at each other one. */
    static void lightSetUp(VirtualTableScenario scn) {
        var alderaan = scn.GetDSCard("alderaan");
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetLSCard("xwing"));
        for (int i = 0; i < YAVIN_SITES.size(); i++) {
            var site = scn.GetLSCard(YAVIN_SITES.get(i));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, i == 0 ? scn.GetLSCard("tanus") : scn.GetLSFiller(i));
        }
    }

    /** In this control phase, Dark drains 6 at Alderaan and Light pays all 6 from its Reserve Deck. */
    static void darkDrainsSix(VirtualTableScenario scn) {
        var alderaan = scn.GetDSCard("alderaan");
        int lostBefore = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(alderaan);
        scn.PassAllResponses();
        assertEquals(6, scn.GetForceDrainTotal());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(6, scn.GetLSLostPileCount() - lostBefore);
    }

    /** In this control phase, Light drains 6 at Alderaan and Dark pays all 6 from its Reserve Deck. */
    static void lightDrainsSix(VirtualTableScenario scn) {
        var alderaan = scn.GetDSCard("alderaan");
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(alderaan);
        scn.PassAllResponses();
        assertEquals(6, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSLostPileCount() - lostBefore);
    }

    /** Dark drains 6 in each of its first {@code turns} turns. */
    static void darkDrainsSixEachTurn(VirtualTableScenario scn, int turns) {
        darkSetUp(scn);
        scn.SkipToPhase(Phase.CONTROL);
        darkDrainsSix(scn);
        for (int turn = 2; turn <= turns; turn++) {
            scn.SkipToDSTurn(Phase.CONTROL);
            darkDrainsSix(scn);
        }
    }

    /** Light drains 6 in each of its first {@code turns} turns. */
    static void lightDrainsSixEachTurn(VirtualTableScenario scn, int turns) {
        lightSetUp(scn);
        for (int turn = 1; turn <= turns; turn++) {
            scn.SkipToLSTurn(Phase.CONTROL);
            lightDrainsSix(scn);
        }
    }
}
