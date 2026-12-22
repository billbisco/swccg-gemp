package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tell Your Sister (tell-your-sister), People, 3 points, Dark Side.
 * Catalog wording: "Your Vader crosses to the Light Side."
 */
public class Achievement_tell_your_sister_Tests {
    private static final String ID = "tell-your-sister";

    @Test
    public void TellYourSisterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tell Your Sister", row.name());
        assertEquals("Your Vader crosses to the Light Side.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AnakinSkywalkerCrossingVaderEarnsItForDarkSideOnly() {
        var scn = VaderConversionHarness.anakinTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.anakinConverts(scn, 7, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnakinSkywalkerOneShortDoesNotEarnIt() {
        var scn = VaderConversionHarness.anakinTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.anakinConverts(scn, 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ICanSaveHimCrossingVaderEarnsItForDarkSideOnly() {
        var scn = VaderConversionHarness.saveHimTable();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.saveHimDraws(scn, 3, 7, true);

        // Crossing Vader this way releases Luke (Light lets him escape) and totally depletes Dark's Life Force: the
        // game ends, and the earn came before that.
        scn.LSExpectDecision("Choose release option");
        scn.LSChoose("Escape (to Used Pile)");
        scn.PassAllResponsesUntilGameEnds();
        assertEquals(scn.LS, scn.GetGameWinner());
        awards.AssertEarnedBeforeGameEnded(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ICanSaveHimOneShortDoesNotEarnIt() {
        var scn = VaderConversionHarness.saveHimTable();
        var awards = AchievementRecorder.attach(scn);

        VaderConversionHarness.saveHimDraws(scn, 3, 5, false);

        awards.AssertNobodyEarned(ID);
    }
}
