package com.gempukku.swccgo.achievements.b04;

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
 * Counter-Espionage (counter-espionage), People, 3 points, Light Side.
 * Catalog wording: "Your Yarkora breaks the cover of an opponent's Undercover spy."
 * <p>
 * <b>Retired</b> (Bill, 23 Dec 2026): Don't Act So Surprised ("You break the cover of an opponent's Undercover spy.")
 * already covers it for any card. The catalog keeps it flagged {@code "retired": true} so awards stored before then still
 * show; these tests prove the Yarkora moment now earns Don't Act So Surprised and not this row.
 * <p>
 * Dark deploys Undercover on Garindan at Tatooine: Marketplace. In Light's next control phase a Yarkora at the same
 * site uses its own text: draw destiny; Garindan's cover is broken if destiny = his ability (1).
 */
public class Achievement_counter_espionage_Tests {
    private static final String ID = "counter-espionage";
    private static final String GENERIC = "dont-act-so-surprised";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("yarkora", "6_046");     // Yarkora (Jabba's Palace)
                }},
                new HashMap<>() {{
                    put("garindan", "1_177");     // Garindan (Premiere), a spy, ability 1
                    put("undercover", "2_129");     // Undercover (A New Hope)
                }});
    }

    @Test
    public void CounterEspionageCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Counter-Espionage", row.name());
        assertEquals("Your Yarkora breaks the cover of an opponent's Undercover spy.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
    }

    /** Dark's deploy phase: Undercover goes on Garindan at the Marketplace. */
    private static void garindanGoesUndercover(VirtualTableScenario scn) {
        var garindan = scn.GetDSCard("garindan");
        scn.MoveCardsToLocation(B04Table.marketplace(scn), garindan);
        B04Table.darkDeploys(scn, scn.GetDSCard("undercover"), garindan, 5);
        assertTrue(garindan.isUndercover());
    }

    /** Light's next control phase: the Yarkora at the Marketplace draws {@code destiny} against undercover Garindan. */
    private static void yarkoraTestsGarindan(VirtualTableScenario scn, int destiny) {
        var garindan = scn.GetDSCard("garindan");
        var yarkora = scn.GetLSCard("yarkora");
        scn.MoveCardsToLocation(B04Table.marketplace(scn), yarkora);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetAbility(garindan));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(yarkora, "Break a spy's cover");
        scn.LSChooseCard(garindan);
        // Yarkora's own "subtract 1" is optional: Light declines it.
        scn.PassAllResponses();
    }

    @Test
    public void YarkoraBreakingTheCoverEarnsDontActSoSurprisedInstead() {
        var scn = table();
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        garindanGoesUndercover(scn);

        // Destiny 1 = Garindan's ability 1: cover broken.
        yarkoraTestsGarindan(scn, 1);
        assertFalse(scn.GetDSCard("garindan").isUndercover());

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, GENERIC);
        awards.AssertNotEarned(scn.DS, GENERIC);
    }

    @Test
    public void YarkoraDestinyAboveTheSpysAbilityEarnsNeither() {
        var scn = table();
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        garindanGoesUndercover(scn);

        // Destiny 2 is not Garindan's ability 1: he stays undercover.
        yarkoraTestsGarindan(scn, 2);
        assertTrue(scn.GetDSCard("garindan").isUndercover());

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(GENERIC);
    }
}
