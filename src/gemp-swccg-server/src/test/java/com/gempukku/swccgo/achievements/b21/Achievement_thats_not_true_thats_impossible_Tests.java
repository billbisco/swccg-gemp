package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * That's Not True! That's Impossible! (thats-not-true-thats-impossible), People group, 1 point, Light Side.
 * Catalog wording: "An opponent's I Am Your Father deploys on your Luke."
 * The inverse row of Search Your Feelings. Cards and table: see {@link LukeTable}.
 */
public class Achievement_thats_not_true_thats_impossible_Tests {
    private static final String ID = "thats-not-true-thats-impossible";

    @Test
    public void ThatSNotTrueThatSImpossibleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That's Not True! That's Impossible!", row.name());
        assertEquals("An opponent's I Am Your Father deploys on your Luke.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void IAmYourFatherOnLukeEarnsItForLightOnly() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.vaderWinsABattleAgainst(scn, scn.GetLSCard("luke"));
        LukeTable.iAmYourFather(scn);

        assertEquals(scn.GetLSCard("luke"), scn.GetDSCard("father").getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
