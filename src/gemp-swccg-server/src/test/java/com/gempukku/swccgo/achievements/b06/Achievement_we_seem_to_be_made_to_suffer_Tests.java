package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * We Seem To Be Made To Suffer (we-seem-to-be-made-to-suffer), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your R2-D2 and C-3PO both take part."
 * <p>
 * R2-D2, C-3PO and a Rebel Trooper (the droids have no ability, so the trooper gives presence) battle a Stormtrooper
 * at Cloud City: Chasm Walkway. Nobody draws battle destiny.
 */
public class Achievement_we_seem_to_be_made_to_suffer_Tests {
    private static final String ID = "we-seem-to-be-made-to-suffer";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("r2", "2_14");          // R2-D2 (Artoo-Detoo)
                    put("c3po", "1_5");         // C-3PO (See-Threepio)
                    put("k3po", "3_12");        // K-3PO (Kay-Threepio): a protocol droid, not C-3PO
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void WeSeemToBeMadeToSufferCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Seem To Be Made To Suffer", row.name());
        assertEquals("You win a battle in which your R2-D2 and C-3PO both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void R2D2AndC3POWinningABattleEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("c3po"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // R2-D2 1 + C-3PO 1 + Rebel Trooper 1, and C-3PO's "+2 for each of your droid/Rebel pairs present": one
        // Rebel makes one pair. 3 + 2 = 5 against 1.
        B06Table.lightBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void R2D2AndKThreepioWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("k3po"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // R2-D2 1 + K-3PO 1 (his bonus is only at Hoth or Yavin 4 sites) + Rebel Trooper 1 = 3 against 1.
        B06Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
