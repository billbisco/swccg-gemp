package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * There's Something Alive In Here (theres-something-alive-in-here), People, 3 points, Dark Side.
 * Catalog wording: "Your Dianoga eats a character."
 * <p>
 * Dianoga (2_110): "Ferocity = (power/ferocity of last character or creature eaten) + destiny. Habitat: ... Trash
 * Compactor". It attacks a Rebel Trooper (power 1) at Death Star: Trash Compactor in Dark's battle phase.
 */
public class Achievement_theres_something_alive_in_here_Tests {
    private static final String ID = "theres-something-alive-in-here";

    @Test
    public void TheresSomethingAliveInHereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There's Something Alive In Here", row.name());
        assertEquals("Your Dianoga eats a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    private static void dianogaAttacksTrooper(com.gempukku.swccgo.framework.VirtualTableScenario scn, int destiny) {
        var compactor = scn.GetLSCard("compactor");
        scn.MoveLocationToTable(compactor);
        scn.MoveCardsToLocation(compactor, scn.GetDSCard("dianoga"), scn.GetLSCard("trooper"));
        CreatureTable.darkCreatureAttacks(scn, scn.GetDSCard("dianoga"), destiny);
    }

    @Test
    public void DianogaEatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 0 + destiny 3 = 3 beats the trooper's power 1.
        dianogaAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DianogaThatMissesEarnsNothing() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 0 + destiny 0 = 0 does not beat power 1: the trooper stays.
        dianogaAttacksTrooper(scn, 0);
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DragonsnakeEatingIsNotADianoga() {
        var scn = CreatureTable.table();
        var swamp = scn.GetLSCard("swamp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, scn.GetDSCard("dragonsnake"), scn.GetLSCard("trooper"));

        // Dragonsnake: 3 + destiny 3 = 6 beats power 1.
        CreatureTable.darkCreatureAttacks(scn, scn.GetDSCard("dragonsnake"), 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
