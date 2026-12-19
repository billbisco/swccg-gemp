package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Supply Lines (supply-lines), Ships and places, 3 points, Generic.
 * Catalog wording: "You get cards with the game text of 2 different systems in one game (Carida, Rendili, Nal Hutta,
 * Kirdo III or Tibrin)."
 * <p>
 * Played with real cards in {@link SystemsTable}. Dark: Carida then Nal Hutta in one control phase. Light: Tibrin then
 * Kirdo III in one control phase. Near miss: Nal Hutta twice, in two of Dark's turns (one system).
 */
public class Achievement_supply_lines_Tests {
    private static final String ID = "supply-lines";

    @Test
    public void SupplyLinesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Supply Lines", row.name());
        assertEquals("You get cards with the game text of 2 different systems in one game (Carida, Rendili, Nal Hutta, Kirdo III or Tibrin).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CaridaAndNalHuttaInOneGameEarnItForDarkOnly() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetDSCard("carida"), scn.GetDSCard("tie1"));
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.SkipToPhase(Phase.CONTROL);

        SystemsTable.caridaRetrievesTheTrooperGuard(scn);
        awards.AssertNotEarned(scn.DS, ID);
        // Light may act in Dark's control phase too; it passes.
        scn.LSPass();
        SystemsTable.nalHuttaTakesABounty(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Carida, Nal Hutta", awards.Detail(scn.DS, ID));
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void KirdoIIIAndTibrinInOneGameEarnItForLightOnly() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetLSCard("kirdo"), scn.GetLSCard("xwing1"));
        SystemsTable.occupy(scn, scn.GetLSCard("tibrin"), scn.GetLSCard("xwing2"));
        SystemsTable.readyTibrin(scn);
        scn.SkipToLSTurn(Phase.CONTROL);

        SystemsTable.tibrinExchanges(scn);
        awards.AssertNotEarned(scn.LS, ID);
        // Dark may act in Light's control phase too; it passes.
        scn.DSPass();
        SystemsTable.kirdoTakesTheKitonak(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tibrin, Kirdo III", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NalHuttaTwiceInTwoTurnsEarnsNothing() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.SkipToPhase(Phase.CONTROL);
        SystemsTable.nalHuttaTakesABounty(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("bounty"));
        SystemsTable.nalHuttaTakesABounty(scn);

        awards.AssertEarned(scn.DS, "local-suppliers");
        awards.AssertNobodyEarned(ID);
    }
}
