package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Local Suppliers (local-suppliers), Ships and places, 1 point, Generic.
 * Catalog wording: "You get a card with the game text of Carida, Rendili, Nal Hutta or Kirdo III."
 * <p>
 * Played with real cards in {@link SystemsTable}. Near miss: Tibrin's exchange (left to its own row, Tibrin Trade).
 */
public class Achievement_local_suppliers_Tests {
    private static final String ID = "local-suppliers";

    @Test
    public void LocalSuppliersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Local Suppliers", row.name());
        assertEquals("You get a card with the game text of Carida, Rendili, Nal Hutta or Kirdo III.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void NalHuttaTakingABountyIntoHandEarnsItForDarkOnly() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.SkipToPhase(Phase.CONTROL);

        SystemsTable.nalHuttaTakesABounty(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Nal Hutta", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CaridaRetrievingATrooperEarnsIt() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetDSCard("carida"), scn.GetDSCard("tie1"));
        scn.SkipToPhase(Phase.CONTROL);

        SystemsTable.caridaRetrievesTheTrooperGuard(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Carida", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RendiliRetrievingAVictoryClassStarDestroyerEarnsIt() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetDSCard("rendili"), scn.GetDSCard("tie1"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);

        SystemsTable.rendiliRetrievesTheStarDestroyer(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rendili", awards.Detail(scn.DS, ID));
    }

    @Test
    public void KirdoIIITakingAKitonakIntoHandEarnsItForLightOnly() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetLSCard("kirdo"), scn.GetLSCard("xwing1"));
        scn.SkipToLSTurn(Phase.CONTROL);

        SystemsTable.kirdoTakesTheKitonak(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Kirdo III", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TibrinsExchangeEarnsNothing() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetLSCard("tibrin"), scn.GetLSCard("xwing1"));
        SystemsTable.readyTibrin(scn);
        scn.SkipToLSTurn(Phase.CONTROL);

        SystemsTable.tibrinExchanges(scn);

        awards.AssertNobodyEarned(ID);
    }
}
