package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Now, Young Skywalker, You Will Die (now-young-skywalker-you-will-die), People group, 5 points, Dark Side.
 * Catalog wording: "You place an opponent's Luke out of play."
 * Cards and table: see {@link SarlaccTable}.
 */
public class Achievement_now_young_skywalker_you_will_die_Tests {
    private static final String ID = "now-young-skywalker-you-will-die";

    @Test
    public void NowYoungSkywalkerYouWillDieCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Now, Young Skywalker, You Will Die", row.name());
        assertEquals("You place an opponent's Luke out of play.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SarlaccEatsLukeEarningItForDarkOnly() {
        var scn = SarlaccTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Ferocity 4 + 2 = 6 against Luke's power 3: Luke is eaten and placed out of play.
        SarlaccTable.sarlaccAttacksLuke(scn, 2);

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("luke").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SarlaccEatingARebelTrooperInsteadEarnsNothing() {
        var scn = SarlaccTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SarlaccTable.sarlaccAttacksTheTrooper(scn, 2);

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("trooper").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
