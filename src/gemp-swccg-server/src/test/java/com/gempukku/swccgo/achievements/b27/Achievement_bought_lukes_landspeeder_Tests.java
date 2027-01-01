package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Bought Luke's Landspeeder (bought-lukes-landspeeder), People, 3 points, Light Side.
 * Catalog wording: "Your Wioslea 'purchases' an opponent's transport vehicle or droid, or your Spaceport Speeders
 * sells your vehicle or droid at her site."
 * <p>
 * Wioslea (1_33, Premiere): "During your control phase, may use 1 Force to target an opponent's unoccupied transport
 * vehicle or droid present. Draw destiny. If destiny &gt; target's destiny number, use Force equal to target's deploy
 * cost to 'purchase' target (use as if stolen)." Spaceport Speeders (1_112): "Sell one of your vehicles or droids at
 * Mos Eisley or same site as Wioslea ..." (it reports the card fact sale-completed).
 * <ul>
 *   <li>Wioslea purchases Dark's MSE-6 'Mouse' Droid (1_188, destiny 0) at Tatooine: Marketplace with destiny 4.</li>
 *   <li>Spaceport Speeders sells Luke's X-34 Landspeeder (1_149) at the Marketplace, where Wioslea is.</li>
 *   <li>Near misses: the purchase destiny 0 is not more than the droid's 0; Spaceport Speeders sells the landspeeder at
 *   Tatooine: Mos Eisley (1_133), away from Wioslea.</li>
 * </ul>
 */
public class Achievement_bought_lukes_landspeeder_Tests {
    private static final String ID = "bought-lukes-landspeeder";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("wioslea", "1_33");
                    put("speeders", "1_112");
                    put("x34", "1_149");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("mouse", "1_188");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mosEisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wioslea"));
        return scn;
    }

    /** Light's control phase: Wioslea targets the Mouse Droid with purchase destiny {@code destiny}. */
    private static void wiosleaTargetsTheMouseDroid(VirtualTableScenario scn, int destiny) {
        var mouse = scn.GetDSCard("mouse");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mouse);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("wioslea"));
        scn.LSChooseCard(mouse);
        scn.PassAllResponses();
    }

    /** Light's control phase: Spaceport Speeders sells Luke's X-34 Landspeeder at {@code site}. */
    private static void sellTheLandspeederAt(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site) {
        var x34 = scn.GetLSCard("x34");
        scn.MoveCardsToLocation(site, x34);
        scn.MoveCardsToLSHand(scn.GetLSCard("speeders"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("speeders"));
        scn.LSChooseCard(x34);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, x34.getZone());
    }

    @Test
    public void BoughtLukesLandspeederCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bought Luke's Landspeeder", row.name());
        assertEquals("Your Wioslea 'purchases' an opponent's transport vehicle or droid, or your Spaceport Speeders sells your vehicle or droid at her site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void WiosleaPurchasingTheMouseDroidEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4 > the droid's destiny 0.
        wiosleaTargetsTheMouseDroid(scn, 4);
        assertEquals(scn.LS, scn.GetDSCard("mouse").getOwner());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("MSE-6 'Mouse' Droid", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ALostPurchaseDestinyEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0 is not more than the droid's destiny 0.
        wiosleaTargetsTheMouseDroid(scn, 0);
        assertEquals(scn.DS, scn.GetDSCard("mouse").getOwner());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SellingTheLandspeederAtWiosleasSiteEarnsItForLight() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        sellTheLandspeederAt(scn, scn.GetDSStartingLocation());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Luke's X-34 Landspeeder", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SellingTheLandspeederAtMosEisleyAwayFromWiosleaEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        sellTheLandspeederAt(scn, scn.GetLSCard("mosEisley"));

        awards.AssertNobodyEarned(ID);
    }
}
