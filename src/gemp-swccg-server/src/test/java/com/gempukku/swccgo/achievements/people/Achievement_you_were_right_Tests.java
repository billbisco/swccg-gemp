package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You Were Right (you-were-right), People, 10 points, Light Side.
 * Catalog wording: "An opponent's Vader crosses to the Light Side."
 */
public class Achievement_you_were_right_Tests {
    private static final String ID = "you-were-right";

    @Test
    public void YouWereRightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Were Right", row.name());
        assertEquals("An opponent's Vader crosses to the Light Side.", row.description());
        assertEquals(10, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AnakinSkywalkerCrossingVaderEarnsItForLightSideOnly() {
        var scn = VaderConversionHarness.anakinTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.anakinConverts(scn, 7, true);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnakinSkywalkerOneShortDoesNotCrossVader() {
        var scn = VaderConversionHarness.anakinTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 6 + 6 - 3 + 3 = 12, not more than 12.
        VaderConversionHarness.anakinConverts(scn, 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ICanSaveHimCrossingVaderEarnsItForLightSideOnly() {
        var scn = VaderConversionHarness.saveHimTable();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.saveHimDraws(scn, 3, 7, true);

        // Crossing Vader this way releases Luke (Light lets him escape) and totally depletes Dark's Life Force: the
        // game ends, and the earn came before that.
        scn.LSExpectDecision("Choose release option");
        scn.LSChoose("Escape (to Used Pile)");
        scn.PassAllResponsesUntilGameEnds();
        assertEquals(scn.LS, scn.GetGameWinner());
        awards.AssertEarnedBeforeGameEnded(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ICanSaveHimOneShortDoesNotCrossVader() {
        var scn = VaderConversionHarness.saveHimTable();
        var awards = AchievementRecorder.attach(scn);

        // 5 + 9 = 14, not more than 14.
        VaderConversionHarness.saveHimDraws(scn, 3, 5, false);

        awards.AssertNobodyEarned(ID);
    }
}
