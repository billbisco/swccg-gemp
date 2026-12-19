package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Search Your Feelings (search-your-feelings), People group, 5 points, Dark Side.
 * Catalog wording: "Your I Am Your Father deploys on an opponent's Luke."
 * Cards and table: see {@link LukeTable}.
 */
public class Achievement_search_your_feelings_Tests {
    private static final String ID = "search-your-feelings";

    @Test
    public void SearchYourFeelingsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Search Your Feelings", row.name());
        assertEquals("Your I Am Your Father deploys on an opponent's Luke.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void IAmYourFatherOnLukeEarnsItForDarkOnly() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.vaderWinsABattleAgainst(scn, scn.GetLSCard("luke"));
        LukeTable.iAmYourFather(scn);

        assertEquals(scn.GetLSCard("luke"), scn.GetDSCard("father").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderBeatingHanInsteadOfLukeEarnsNothing() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.vaderWinsABattleAgainst(scn, scn.GetLSCard("han"));
        // I Am Your Father needs a Luke beaten by Vader: Dark is not offered it and it stays in hand.
        LukeTable.lightPaysThreeBattleDamage(scn);
        assertEquals(Zone.HAND, scn.GetDSCard("father").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
