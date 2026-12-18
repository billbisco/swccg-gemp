package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Sad Devotion (your-sad-devotion), Force group, 3 points, Generic.
 * Catalog wording: "You cancel an opponent's Force retrieval, or cancel an opponent's Interrupt or Utinni Effect that would have retrieved Force."
 * <p>
 * Secret Plans and Aim High cancel a retrieval the opponent will not pay for; Sense cancels a retrieving Interrupt
 * (On The Edge) before it retrieves (see RetrievalTable). The inverse row is The Stolen Data Tapes.
 */
public class Achievement_your_sad_devotion_Tests {
    private static final String ID = "your-sad-devotion";
    private static final String INVERSE = "the-stolen-data-tapes";

    @Test
    public void YourSadDevotionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Sad Devotion", row.name());
        assertEquals("You cancel an opponent's Force retrieval, or cancel an opponent's Interrupt or Utinni Effect that would have retrieved Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecretPlansCancelsLightsRetrievalEarningItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightRefusesSecretPlans(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, INVERSE);
    }

    @Test
    public void AimHighCancelsDarksRetrievalEarningItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkRefusesAimHigh(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, INVERSE);
    }

    @Test
    public void SenseCancelingOnTheEdgeEarnsItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.senseCancelsOnTheEdge(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, INVERSE);
    }

    @Test
    public void PaidRetrievalIsNotCanceledAndEarnsNothing() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightPaysSecretPlans(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(INVERSE);
    }

    @Test
    public void SenseAndUncertainIsTheFutureCancelingOnTheEdgeEarnsItForDarkOnly() {
        // Sense & Uncertain Is The Future is a combo card: its USED half is Sense.
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("senseCombo"));
        RetrievalTable.senseCancelsOnTheEdge(scn, "senseCombo");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, INVERSE);
    }

    @Test
    public void AlterAndCollateralDamageVCancelingKesselRunEarnsItForDarkOnly() {
        // Alter & Collateral Damage (V) is a combo card: its LOST half is Alter. Kessel Run is a Utinni Effect that retrieves Force.
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.alterCancelsKesselRun(scn, "alterCombo");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, INVERSE);
    }
}
