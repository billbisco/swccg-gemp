package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Never Even Asked Me Any Questions (they-never-even-asked-me-any-questions), Plays, 3 points, Dark Side.
 * Catalog wording: "An opponent loses Force to your Interrogation Array or your Aiiii! Aaa! Agggggggggg!."
 * <p>
 * Interrogation Array (5_108, on a prison): "During your control phase, opponent loses 1 Force for each captive of
 * ability > 2 here." Aiiii! Aaa! Agggggggggg! (5_130): "If you have a Rebel of ability > 1 captive at a prison you
 * control, opponent loses X Force, where X = the number of opponent's characters with ability > 2 on table." Leia
 * (ability 3) is escorted by a Stormtrooper at Death Star: Detention Block Corridor (1_284, a prison); Luke (ability 4)
 * is on table at Dark's site. A second Stormtrooper alone at Light's site can Force drain there for the near miss. See
 * {@link DeviceTable}.
 */
public class Achievement_they_never_even_asked_me_any_questions_Tests {
    private static final String ID = "they-never-even-asked-me-any-questions";

    @Test
    public void TheyNeverEvenAskedMeAnyQuestionsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Never Even Asked Me Any Questions", row.name());
        assertEquals("An opponent loses Force to your Interrogation Array or your Aiiii! Aaa! Agggggggggg!.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    /**
     * Leia captive at the Detention Block Corridor (Interrogation Array on it), Luke at Dark's site, a Stormtrooper
     * alone at Light's site; Dark's control phase.
     */
    private static void prison(VirtualTableScenario scn) {
        var corridor = scn.GetDSCard("corridor");
        var escort = scn.GetDSCard("stormtrooper");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, escort);
        scn.CaptureCardWith(escort, scn.GetLSCard("leia"));
        scn.AttachCardsTo(corridor, scn.GetDSCard("array"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("stormtrooper2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("aiiii"));
        scn.SkipToPhase(Phase.CONTROL);
    }

    /** Light loses 1 Force to the Interrogation Array (one captive of ability > 2 there). */
    private static void arrayTortures(VirtualTableScenario scn) {
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("array"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }

    /** Dark plays Aiiii! Aaa! Agggggggggg! on Leia: X = 1 (Luke); Light loses 1 Force. */
    private static void aiiii(VirtualTableScenario scn) {
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSPlayCard(scn.GetDSCard("aiiii"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }

    /** Dark Force drains at Light's site instead: Light loses Force to the drain, not to a torture card. */
    private static void drain(VirtualTableScenario scn) {
        int reserve = scn.GetLSReserveDeckCount();
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSStartingLocation()));
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }

    @Test
    public void InterrogationArrayMakesLightLoseForceAndEarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        prison(scn);

        arrayTortures(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AiiiiMakesLightLoseForceAndEarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        prison(scn);

        aiiii(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ArrayAndAiiiiInOneTurnEarnItOnce() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        prison(scn);

        arrayTortures(scn);
        // The opponent passes between Dark's control actions.
        scn.LSPass();
        aiiii(scn);

        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AForceDrainAtThePrisonEarnsNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        prison(scn);

        drain(scn);

        awards.AssertNobodyEarned(ID);
    }
}
