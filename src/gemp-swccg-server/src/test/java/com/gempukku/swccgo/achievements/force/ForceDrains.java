package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Shared table for the Force-drain achievements. The drain itself is still a real Force drain action.
 * <p>
 * Dark at Alderaan: 1 Light Side icon, plus 1 for each Death Star site Dark controls (Alderaan's own text).
 * Light at Alderaan: no Dark Side icons. Tanus Spijek at a Yavin 4 site adds 1 for each Yavin 4 site Light controls.
 */
final class ForceDrains {
    private static final List<String> DEATH_STAR_SITES = List.of("core", "detention", "bay", "corridor", "warroom");
    private static final List<String> YAVIN_SITES = List.of("dock", "jungle", "throne", "briefing", "ruins", "hq");
    private static final List<String> ONE_LIGHT_ICON = List.of("narrow1", "narrow2", "narrow3", "narrow4", "narrow5", "narrow6");
    private static final List<String> ONE_DARK_ICON = List.of("wide1", "wide2", "wide3", "wide4", "wide5", "wide6");

    private ForceDrains() {
    }

    static VirtualTableScenario open() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tanus", "6_043");
                    put("xwing", "1_146");
                    put("dock", "1_136");
                    put("jungle", "1_137");
                    put("throne", "1_138");
                    put("briefing", "2_067");
                    put("ruins", "2_068");
                    put("hq", "7_134");
                    put("entrenchment", "7_061");
                    put("narrow1", "1_130");
                    put("narrow2", "1_131");
                    put("narrow3", "3_058");
                    put("narrow4", "3_059");
                    put("narrow5", "1104_010");
                    put("narrow6", "211_044");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("alderaan", "1_281");
                    put("core", "1_283");
                    put("detention", "1_284");
                    put("bay", "1_285");
                    put("corridor", "1_286");
                    put("warroom", "1_287");
                    put("den", "6_143");
                    put("jawa", "1_182");
                    put("wide1", "1_291");
                    put("wide2", "1_292");
                    put("wide3", "204_052");
                    put("wide4", "1113_017");
                    put("wide5", "1116_053");
                    put("wide6", "5_168");
                }},
                30,
                30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark controls {@code amount - 1} Death Star sites and drains at Alderaan. Alderaan's icon makes the rest. */
    static void darkDrains(VirtualTableScenario scn, int amount) {
        int sites = amount - 1;
        var alderaan = scn.GetDSCard("alderaan");
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("tie"));
        for (int i = 0; i < sites; i++) {
            var site = scn.GetDSCard(DEATH_STAR_SITES.get(i));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetDSFiller(i + 1));
        }
        scn.SkipToPhase(Phase.CONTROL);
        int lostBefore = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(alderaan);
        scn.PassAllResponses();
        assertEquals(amount, scn.GetForceDrainTotal());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount() - lostBefore);
    }

    /** Light controls {@code amount} Yavin 4 sites, with Tanus Spijek at the first, and drains at Alderaan. */
    static void lightDrains(VirtualTableScenario scn, int amount) {
        var alderaan = scn.GetDSCard("alderaan");
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetLSCard("xwing"));
        for (int i = 0; i < amount; i++) {
            var site = scn.GetLSCard(YAVIN_SITES.get(i));
            scn.MoveLocationToTable(site);
            if (i == 0)
                scn.MoveCardsToLocation(site, scn.GetLSCard("tanus"));
            else
                scn.MoveCardsToLocation(site, scn.GetLSFiller(i));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(alderaan);
        scn.PassAllResponses();
        assertEquals(amount, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetDSLostPileCount() - lostBefore);
    }

    /** Dark Force drains at {@code count} different sites that each have one Light Side icon, this control phase. */
    static void darkDrainsAtDistinctSites(VirtualTableScenario scn, int count) {
        darkDrainsAtDistinctSites(scn, 0, count, true);
    }

    /**
     * Places the next {@code count} one-icon sites, starting at {@code start}, and drains them.
     * {@code firstControlPhase} skips to the opening control phase. Otherwise it skips to Dark's next turn.
     */
    static void darkDrainsAtDistinctSites(VirtualTableScenario scn, int start, int count, boolean firstControlPhase) {
        for (int i = 0; i < count; i++) {
            var site = scn.GetLSCard(ONE_LIGHT_ICON.get(start + i));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetDSFiller(start + i + 1));
        }
        if (firstControlPhase)
            scn.SkipToPhase(Phase.CONTROL);
        else
            scn.SkipToDSTurn(Phase.CONTROL);
        for (int i = 0; i < count; i++)
            finishDarkDrainOfOne(scn, scn.GetLSCard(ONE_LIGHT_ICON.get(start + i)));
    }

    /** Light Force drains at {@code count} different sites that each have one Dark Side icon. */
    static void lightDrainsAtDistinctSites(VirtualTableScenario scn, int count) {
        for (int i = 0; i < count; i++) {
            var site = scn.GetDSCard(ONE_DARK_ICON.get(i));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetLSFiller(i + 1));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 0; i < count; i++)
            finishLightDrainOfOne(scn, scn.GetDSCard(ONE_DARK_ICON.get(i)));
    }

    private static void finishDarkDrainOfOne(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassForceDrainEndResponses();
        scn.LSPass();
    }

    private static void finishLightDrainOfOne(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.LSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassForceDrainEndResponses();
        scn.DSPass();
    }
}
