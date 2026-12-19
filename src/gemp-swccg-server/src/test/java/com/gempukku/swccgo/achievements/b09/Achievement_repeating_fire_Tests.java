package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Repeating Fire (repeating-fire), Battle, 3 points, Light Side.
 * Catalog wording: "Your Medium Repeating Blaster Cannon hits 2 characters with one shot."
 * <p>
 * At the Cantina, a Rebel Trooper (warrior) fires the Medium Repeating Blaster Cannon, powered by EG-4, at two
 * Stormtroopers (defense value 1 each, 2 in all). Two destiny are drawn; both targets are hit if the total destiny is
 * greater than 2.
 */
public class Achievement_repeating_fire_Tests {
    private static final String ID = "repeating-fire";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("cantina", "1_128");    // Tatooine: Cantina
                    put("mrbc", "3_77");        // Medium Repeating Blaster Cannon
                    put("eg4", "3_8");          // EG-4, a power droid (the artillery's power source)
                    put("rebel", "1_28");       // Rebel Trooper, a warrior
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");   // Stormtrooper, ability 1
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void RepeatingFireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Repeating Fire", row.name());
        assertEquals("Your Medium Repeating Blaster Cannon hits 2 characters with one shot.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void HittingBothStormtroopersEarnsItForLightOnly() {
        var scn = table();
        var awards = fireAtBoth(scn, 2, 2);
        orderTheHits(scn);
        // 2 + 2 = 4 > 2: both are hit.
        assertTrue(scn.GetDSCard("trooper1").isHit());
        assertTrue(scn.GetDSCard("trooper2").isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MissingBothStormtroopersDoesNotEarnIt() {
        var scn = table();
        var awards = fireAtBoth(scn, 1, 1);
        // 1 + 1 = 2 is not greater than 2: neither is hit.
        assertFalse(scn.GetDSCard("trooper1").isHit());
        assertFalse(scn.GetDSCard("trooper2").isHit());

        awards.AssertNobodyEarned(ID);
    }

    /** Light battles at the Cantina and fires the cannon at both Stormtroopers, drawing {@code first} and {@code second}. */
    private static AchievementRecorder fireAtBoth(VirtualTableScenario scn, int first, int second) {
        var cantina = scn.GetLSCard("cantina");
        var mrbc = scn.GetLSCard("mrbc");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("eg4"), rebel, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(cantina);

        scn.LSUseCardAction(mrbc, "at 2 targets");
        scn.LSChooseCard(rebel);
        scn.LSChooseCards(scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.PassWeaponFireWithDestinyDraw(2);
        scn.PassAllResponses();
        return awards;
    }

    /** Both Stormtroopers are hit at once: Light picks which hit resolves first. */
    private static void orderTheHits(VirtualTableScenario scn) {
        scn.LSExpectDecision("Choose effect to be performed first");
        scn.LSDecided("0");
        scn.PassAllResponses();
    }
}
