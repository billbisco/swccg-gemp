package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It's A Trap! (its-a-trap), Force, 1 points, Light Side.
 * Catalog wording: "You lose 4 or more Force at once to an opponent's That Thing's Operational."
 * <p>
 * Played with real cards in OperationalTable: Death Star II orbits Tatooine and Dark uses That Thing's Operational
 * in its control phase. X = 2 plus the related battleground sites Dark occupies: 2 sites make 4, 1 site makes 3.
 * The player who loses the Force (Light) earns it.
 */
public class Achievement_its_a_trap_Tests {
    private static final String ID = "its-a-trap";

    @Test
    public void ItsATrapCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's A Trap!", row.name());
        assertEquals("You lose 4 or more Force at once to an opponent's That Thing's Operational.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LosingFourAtOnceEarnsItForLightOnly() {
        var scn = OperationalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        OperationalTable.ready(scn, 2);

        // 2 + 2 occupied battleground sites = 4.
        OperationalTable.makeLightLose(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void LosingThreeDoesNotEarnIt() {
        var scn = OperationalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        OperationalTable.ready(scn, 1);

        // 2 + 1 occupied battleground site = 3.
        OperationalTable.makeLightLose(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
