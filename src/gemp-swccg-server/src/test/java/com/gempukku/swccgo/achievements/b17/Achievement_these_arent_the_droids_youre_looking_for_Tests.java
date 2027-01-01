package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * These Aren't The Droids You're Looking For (these-arent-the-droids-youre-looking-for), Plays group, 3 points, Generic.
 * Catalog wording: "You play 20 Interrupts in one game."
 * <p>
 * Every Interrupt played counts, the same title again too, across the whole game (see InterruptTable).
 */
public class Achievement_these_arent_the_droids_youre_looking_for_Tests {
    private static final String ID = "these-arent-the-droids-youre-looking-for";

    @Test
    public void TheseArentTheDroidsYoureLookingForCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("These Aren't The Droids You're Looking For", row.name());
        assertEquals("You play 20 Interrupts in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwentyInterruptsOverTwoTurnsEarnItForDarkOnly() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.darkDeployPhaseWith(scn, "ommni1", "ommni2", "ommni3", "ommni4", "ommni5", "ommni6", "ommni7", "ommni8", "ommni9", "ommni10");
        for (int i = 1; i <= 10; i++)
            InterruptTable.darkOmmniBox(scn, "ommni" + i);
        InterruptTable.nextDarkDeployPhaseWith(scn, "ommni11", "ommni12", "ommni13", "ommni14", "ommni15", "ommni16", "ommni17", "ommni18", "ommni19", "ommni20");
        for (int i = 11; i <= 19; i++)
            InterruptTable.darkOmmniBox(scn, "ommni" + i);
        awards.AssertNotEarned(scn.DS, ID);
        InterruptTable.darkOmmniBox(scn, "ommni20");

        awards.AssertEarned(scn.DS, ID);
        assertEquals("20", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwentyInterruptsEarnItForLightOnly() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.lightDeployPhaseWith(scn, "bith1", "bith2", "bith3", "bith4", "bith5", "bith6", "bith7", "bith8", "bith9", "bith10",
                "bith11", "bith12", "bith13", "bith14", "bith15", "bith16", "bith17", "bith18", "bith19", "bith20");
        for (int i = 1; i <= 20; i++)
            InterruptTable.lightBithShuffle(scn, "bith" + i);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NineteenInterruptsDoNotEarnIt() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.darkDeployPhaseWith(scn, "ommni1", "ommni2", "ommni3", "ommni4", "ommni5", "ommni6", "ommni7", "ommni8", "ommni9", "ommni10");
        for (int i = 1; i <= 10; i++)
            InterruptTable.darkOmmniBox(scn, "ommni" + i);
        InterruptTable.nextDarkDeployPhaseWith(scn, "ommni11", "ommni12", "ommni13", "ommni14", "ommni15", "ommni16", "ommni17", "ommni18", "ommni19");
        for (int i = 11; i <= 19; i++)
            InterruptTable.darkOmmniBox(scn, "ommni" + i);

        awards.AssertNobodyEarned(ID);
    }
}
