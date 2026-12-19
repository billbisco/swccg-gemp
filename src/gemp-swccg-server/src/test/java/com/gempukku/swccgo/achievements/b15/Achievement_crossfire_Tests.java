package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Crossfire (crossfire), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your Crossfire adds 5 to your total power in a battle."
 * At Kashyyyk (2_64) Dark's Imperial-Class Star Destroyer (1_302, power 8) carries two Turbolaser Batteries (1_323) and
 * battles two Light Corellian Corvettes (1_140). Crossfire (8_121) is on Dark's side of the table: "When you fire two
 * weapons (except lightsabers) in a battle, your total power is +5." Both shots miss (1 + 1 - 2 = 0); hitting does not matter.
 * Near misses: after only one weapon has fired; two weapons fired without Crossfire on table.
 */
public class Achievement_crossfire_Tests {
    private static final String ID = "crossfire";

    /** Kashyyyk: the Star Destroyer with two Turbolaser Batteries against two Corvettes; Crossfire optional. */
    private static VirtualTableScenario ready(boolean crossfire) {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "c1", "1_140", "c2", "1_140"),
                Map.of("destroyer", "1_302", "b1", "1_323", "b2", "1_323", "crossfire", "8_121"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("c1"), scn.GetLSCard("c2"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("b1"), scn.GetDSCard("b2"));
        if (crossfire)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crossfire"));
        return scn;
    }

    @Test
    public void TheSecondWeaponFiredWithCrossfireEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("b1"), scn.GetLSCard("c1"), 1, 1);
        // One weapon fired: no +5 yet.
        assertEquals(8, scn.GetDSTotalPower());
        awards.AssertNotEarned(scn.DS, ID);
        scn.LSPass();
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b2"), scn.GetLSCard("c2"), 1, 1);

        // Two weapons fired: 8 + 5 = 13.
        assertEquals(13, scn.GetDSTotalPower());
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoWeaponsWithoutCrossfireEarnNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("b1"), scn.GetLSCard("c1"), 1, 1);
        scn.LSPass();
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b2"), scn.GetLSCard("c2"), 1, 1);

        assertEquals(8, scn.GetDSTotalPower());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CrossfireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Crossfire", row.name());
        assertEquals("Your Crossfire adds 5 to your total power in a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
