package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Down (three-down), Plays group, 3 points.
 * Catalog wording: "You have 3 or more face-down cards on characters and/or sites at once."
 * <p>
 * Hem Dazon takes one card face down in each of Dark's deploy phases (see {@link ThreeDown}). Counts are at least:
 * the third card reports it. Flexible (Bill, 21 Dec 2026): cards under a card attached to a character count too, such
 * as those 'stored' in Cyborg Construct (5_013) on Kabe, and 'bluff cards' at Tatooine: Bluffs (2_150).
 */
public class Achievement_three_down_Tests {
    private static final String ID = "three-down";

    @Test
    public void ThreeDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Down", row.name());
        assertEquals("You have 3 or more face-down cards on characters and/or sites at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeCardsUnderHemEarnItForDarkOnly() {
        var scn = ThreeDown.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ThreeDown.setUp(scn);
        ThreeDown.salt(scn, scn.GetDSFiller(1));
        ThreeDown.nextDarkDeployPhase(scn);
        ThreeDown.salt(scn, scn.GetDSFiller(2));
        ThreeDown.nextDarkDeployPhase(scn);
        ThreeDown.salt(scn, scn.GetDSFiller(3));

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoCardsUnderHemDoNotEarnIt() {
        var scn = ThreeDown.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ThreeDown.setUp(scn);
        ThreeDown.salt(scn, scn.GetDSFiller(1));
        ThreeDown.nextDarkDeployPhase(scn);
        ThreeDown.salt(scn, scn.GetDSFiller(2));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeCardsStoredInCyborgConstructEarnItForLightOnly() {
        var scn = ThreeDown.cyborgScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ThreeDown.storeThree(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeBluffCardsAtTatooineBluffsEarnItForDarkOnly() {
        var scn = ThreeDown.bluffsScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ThreeDown.bluffThree(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
