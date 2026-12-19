package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Hunt In Packs (hunt-in-packs), People, 3 points, Dark Side.
 * Catalog wording: "You capture an opponent's character with We Have A Prisoner at a site where your Yuzzum is."
 * <p>
 * We Have A Prisoner (2_142): "Use 1 Force if opponent's character is about to be lost or forfeited from battle. It
 * is captured instead." Dark battles Light's Rebel Trooper (1_28, power 1) at Dark's Tatooine: Marketplace with a
 * Yuzzum (6_137, power 2) or Dengar (4_100, power 2, "+1 for each opponent's character present"); nobody draws battle destiny, so Light owes battle damage and forfeits
 * the Rebel Trooper, and Dark captures it instead.
 */
public class Achievement_hunt_in_packs_Tests {
    private static final String ID = "hunt-in-packs";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("rebel", "1_28"), Map.of("yuzzum", "6_137", "dengar", "4_100", "whap", "2_142"));
    }

    @Test
    public void HuntInPacksCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hunt In Packs", row.name());
        assertEquals("You capture an opponent's character with We Have A Prisoner at a site where your Yuzzum is.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark's {@code attacker} battles the Rebel Trooper at the Marketplace; Light forfeits it and We Have A Prisoner captures it. */
    private static void captureTheRebelTrooper(VirtualTableScenario scn, PhysicalCardImpl attacker, int damage) {
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(marketplace, attacker, rebel);
        scn.MoveCardsToDSHand(scn.GetDSCard("whap"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        // Light owes the difference and forfeits the Rebel Trooper (forfeit 2) for it.
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(rebel);
        scn.DSExpectDecision("About to forfeit");
        scn.DSPlayCard(scn.GetDSCard("whap"));
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose option for capturing");
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(rebel.isCaptive());
        assertEquals(attacker, rebel.getAttachedTo());
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void CapturingWithTheYuzzumThereEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Yuzzum 2 against 1: Light owes 1.
        captureTheRebelTrooper(scn, scn.GetDSCard("yuzzum"), 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void CapturingWithTheYuzzumAtAnotherSiteEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Dark's Yuzzum is at Light's Cloud City: Chasm Walkway; Dengar battles.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("yuzzum"));

        // Dengar 2, +1 for the Rebel Trooper present, against 1: Light owes 2.
        captureTheRebelTrooper(scn, scn.GetDSCard("dengar"), 2);

        awards.AssertNobodyEarned(ID);
    }
}
