package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Bring Me Solo And The Wookiee (bring-me-solo-and-the-wookiee), People, 3 points, Dark Side.
 * Catalog wording: "Your character with Binders escorts 2 or more captives at once."
 * <p>
 * Played with real cards in {@link CaptureTable}: Vader wears Binders ("May now escort any number of captives"). He
 * battles a Rebel Trooper and We Have A Prisoner captures it; he seizes it.
 */
public class Achievement_bring_me_solo_and_the_wookiee_Tests {
    private static final String ID = "bring-me-solo-and-the-wookiee";

    @Test
    public void BringMeSoloAndTheWookieeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bring Me Solo And The Wookiee", row.name());
        assertEquals("Your character with Binders escorts 2 or more captives at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VaderWithBindersSeizingASecondCaptiveEarnsItForDarkOnly() {
        var scn = CaptureTable.table();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(CaptureTable.market(scn), vader);
        scn.AttachCardsTo(vader, scn.GetDSCard("binders"));
        // Vader already escorts one Rebel Trooper (put in place).
        scn.CaptureCardWith(vader, scn.GetLSCard("trooper2"));
        var awards = AchievementRecorder.attach(scn);

        CaptureTable.vaderCapturesTrooper(scn);

        assertEquals(2, scn.gameState().getCaptivesOfEscort(vader).size());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Darth Vader", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderWithBindersSeizingHisFirstCaptiveEarnsNothing() {
        var scn = CaptureTable.table();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(CaptureTable.market(scn), vader);
        scn.AttachCardsTo(vader, scn.GetDSCard("binders"));
        var awards = AchievementRecorder.attach(scn);

        CaptureTable.vaderCapturesTrooper(scn);

        assertTrue(scn.GetLSCard("trooper").isCaptive());
        assertEquals(1, scn.gameState().getCaptivesOfEscort(vader).size());
        awards.AssertNobodyEarned(ID);
    }
}
