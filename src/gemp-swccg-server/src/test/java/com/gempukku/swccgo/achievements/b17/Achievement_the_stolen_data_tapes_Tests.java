package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Stolen Data Tapes (the-stolen-data-tapes), Force group, 1 point, Generic.
 * Catalog wording: "An opponent cancels your Force retrieval, or cancels your Interrupt or Utinni Effect that would have retrieved Force."
 * <p>
 * The inverse row of Your Sad Devotion: the player whose retrieval (or retrieving Interrupt) is canceled earns it
 * (see RetrievalTable).
 */
public class Achievement_the_stolen_data_tapes_Tests {
    private static final String ID = "the-stolen-data-tapes";

    @Test
    public void TheStolenDataTapesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Stolen Data Tapes", row.name());
        assertEquals("An opponent cancels your Force retrieval, or cancels your Interrupt or Utinni Effect that would have retrieved Force.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsCanceledRetrievalEarnsItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightRefusesSecretPlans(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksCanceledRetrievalEarnsItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkRefusesAimHigh(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PayingToRetrieveEarnsNothing() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkPaysAimHigh(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SenseAndUncertainIsTheFutureCancelingLightsOnTheEdgeEarnsItForLightOnly() {
        // Sense & Uncertain Is The Future is a combo card: its USED half is Sense.
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("senseCombo"));
        RetrievalTable.senseCancelsOnTheEdge(scn, "senseCombo");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AlterAndCollateralDamageVCancelingLightsKesselRunEarnsItForLightOnly() {
        // Alter & Collateral Damage (V) is a combo card: its LOST half is Alter.
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.alterCancelsKesselRun(scn, "alterCombo");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
