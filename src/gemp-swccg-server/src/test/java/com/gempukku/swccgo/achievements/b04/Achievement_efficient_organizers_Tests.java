package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Efficient Organizers (efficient-organizers), People, 3 points, Light Side.
 * Catalog wording: "Your Shasa Tiel examines and reorders an opponent's Force Pile."
 * <p>
 * Shasa Tiel (Jabba's Palace): during the opponent's control phase, may use 3 Force to examine the cards in the
 * opponent's Force Pile, reorder them and replace them. Dark's Force Pile holds exactly 2 known cards.
 */
public class Achievement_efficient_organizers_Tests {
    private static final String ID = "efficient-organizers";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("shasa", "6_039");     // Shasa Tiel (Jabba's Palace)
                }},
                new HashMap<>() {{

                }});
    }

    @Test
    public void EfficientOrganizersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Efficient Organizers", row.name());
        assertEquals("Your Shasa Tiel examines and reorders an opponent's Force Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Dark's next control phase, with exactly 2 cards in Dark's Force Pile and Shasa Tiel at Light's site. */
    private static void darkControlPhaseWithTwoForce(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("shasa"));
        scn.SkipToDSTurn(Phase.CONTROL);
        for (var card : new ArrayList<>(scn.gameState().getCardPile(scn.DS, Zone.FORCE_PILE)))
            scn.MoveCardsToDSHand((PhysicalCardImpl) card);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSDestiny(1), scn.GetDSDestiny(2));
        scn.LSActivateForceCheat(3);
    }

    @Test
    public void ShasaTielReorderingDarksForcePileEarnsItForLightOnly() {
        var scn = table();
        var shasa = scn.GetLSCard("shasa");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        darkControlPhaseWithTwoForce(scn);
        var first = scn.GetDSDestiny(1);
        var second = scn.GetDSDestiny(2);

        scn.DSPass();
        scn.LSUseCardAction(shasa, "Examine and reorder");
        scn.PassAllResponses();
        // Light puts the old top card second: the other one is now on top.
        scn.LSChooseCard(first);
        scn.PassAllResponses();
        assertEquals(second, scn.gameState().getCardPile(scn.DS, Zone.FORCE_PILE).get(0));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ShasaTielNotUsingHerTextDoesNotEarnIt() {
        var scn = table();
        var shasa = scn.GetLSCard("shasa");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        darkControlPhaseWithTwoForce(scn);

        // Shasa Tiel's text is available, but Light passes Dark's control phase without using it.
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(shasa, "Examine and reorder"));
        scn.LSPass();
        assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());

        awards.AssertNobodyEarned(ID);
    }
}
