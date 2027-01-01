package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Desperate To Escape (desperate-to-escape), People, 3 points, Light Side.
 * Catalog wording: "Your Oola reveals an opponent's hand and places 1 or more cards from it in their Used Pile."
 * <p>
 * Oola (Jabba's Palace): "During your control phase, may cause opponent to reveal entire hand by using X Force, where
 * X = number of cards in opponent's hand. All unique (•) male Imperials or unique (•) male aliens there are placed in
 * opponent's Used Pile." Dark's hand is empty at the start, so the one card put there makes X = 1.
 */
public class Achievement_desperate_to_escape_Tests {
    private static final String ID = "desperate-to-escape";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("oola", "6_29");        // Oola
                }},
                new HashMap<>() {{
                    put("greedo", "2_89");      // Greedo, unique male alien
                    put("rodian", "2_104");     // Rodian, not unique
                }});
    }

    @Test
    public void DesperateToEscapeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Desperate To Escape", row.name());
        assertEquals("Your Oola reveals an opponent's hand and places 1 or more cards from it in their Used Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light's Oola, at the Marketplace, reveals Dark's one-card hand in Light's control phase. */
    private static void oolaRevealsHand(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("oola"));
        assertEquals(1, scn.GetDSHandCount());
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("oola"), "Reveal opponent's hand");
        scn.PassAllResponses();
        scn.LSExpectDecision("Opponent's hand");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void OolaPlacingGreedoInTheUsedPileEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("greedo"));

        oolaRevealsHand(scn);

        // Greedo is a unique male alien: he goes to Dark's Used Pile.
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("greedo").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void OolaRevealingOnlyANonUniqueRodianDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("rodian"));

        oolaRevealsHand(scn);

        // The Rodian is not unique, so it stays in Dark's hand.
        assertEquals(Zone.HAND, scn.GetDSCard("rodian").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
