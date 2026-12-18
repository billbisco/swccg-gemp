package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You're My Only Hope (youre-my-only-hope), Force, 5 points, Light Side.
 * Catalog wording: "Your Our Most Desperate Hour retrieves 6 or more Force."
 * <p>
 * Played with real cards in UtinniRetrievalTable: Luke pilots the Millennium Falcon from Tatooine to Alderaan,
 * where Our Most Desperate Hour waits. It retrieves 2 for each Force-Sensitive or Jedi and 1 for each Force-Attuned
 * character Light has on table.
 */
public class Achievement_youre_my_only_hope_Tests {
    private static final String ID = "youre-my-only-hope";

    @Test
    public void YoureMyOnlyHopeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You're My Only Hope", row.name());
        assertEquals("Your Our Most Desperate Hour retrieves 6 or more Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukeObiWanAndBoShekRetrieveSixAndEarnItForLightOnly() {
        var scn = UtinniRetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        UtinniRetrievalTable.desperateHour(scn, scn.GetLSCard("obi"), scn.GetLSCard("boshek"));

        // Luke (ability 4) 2 + Obi-Wan (Jedi) 2 + BoShek (ability 4) 2 = 6 of the 10 come back.
        assertEquals(10 - 6 + 1, scn.GetLSLostPileCount()); // the Effect is lost too
        awards.AssertEarned(scn.LS, ID);
        assertEquals("6", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void LukeObiWanAndLeiaRetrieveFiveAndDoNotEarnIt() {
        var scn = UtinniRetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        UtinniRetrievalTable.desperateHour(scn, scn.GetLSCard("obi"), scn.GetLSCard("leia"));

        // Luke 2 + Obi-Wan 2 + Leia (ability 3, Force-Attuned) 1 = 5.
        assertEquals(10 - 5 + 1, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
