package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Something Spat Him Out (something-spat-him-out), People, 3 points, Dark Side.
 * Catalog wording: "Your Dragonsnake defeats a character."
 * <p>
 * Dragonsnake (4_109): "Ferocity = 3 + destiny. Habitat: swamps, jungles and Dark Waters. May attack droids. Defeated
 * droids are relocated to an adjacent exterior site." It attacks at Dagobah: Swamp in Dark's battle phase (no adjacent
 * site here, so a defeated droid is eaten).
 */
public class Achievement_something_spat_him_out_Tests {
    private static final String ID = "something-spat-him-out";

    @Test
    public void SomethingSpatHimOutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Something Spat Him Out", row.name());
        assertEquals("Your Dragonsnake defeats a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    private static void dragonsnakeAttacks(com.gempukku.swccgo.framework.VirtualTableScenario scn, String victim, int destiny) {
        var swamp = scn.GetLSCard("swamp");
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, scn.GetDSCard("dragonsnake"), scn.GetLSCard(victim));
        CreatureTable.darkCreatureAttacks(scn, scn.GetDSCard("dragonsnake"), destiny);
    }

    @Test
    public void DragonsnakeDefeatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 3 + destiny 3 = 6 beats the trooper's power 1.
        dragonsnakeAttacks(scn, "trooper", 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DragonsnakeDefeatsADroidAndEarnsIt() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // "May attack droids": 3 + 3 = 6 beats R2-D2 (power 0); a droid is a character too.
        dragonsnakeAttacks(scn, "r2", 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("r2"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DianogaDefeatingIsNotADragonsnake() {
        var scn = CreatureTable.table();
        var compactor = scn.GetLSCard("compactor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(compactor);
        scn.MoveCardsToLocation(compactor, scn.GetDSCard("dianoga"), scn.GetLSCard("trooper"));

        CreatureTable.darkCreatureAttacks(scn, scn.GetDSCard("dianoga"), 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
