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
 * Nightlilly (nightlilly), People, 3 points, Dark Side.
 * Catalog wording: "Your M'iiyoom Onith reveals an opponent's hand and makes 1 or more cards from it lost."
 * <p>
 * M'iiyoom Onith (Premiere): "Once during each of your control phases, may reveal opponent's hand by using X Force,
 * where X = number of cards in opponent's hand. All unique (•) male Rebels and unique (•) male aliens there are lost."
 * Light's hand is empty at the start, so the one card put there makes X = 1.
 */
public class Achievement_nightlilly_Tests {
    private static final String ID = "nightlilly";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");        // Luke Skywalker, unique male Rebel
                    put("rebel", "1_28");       // Rebel Trooper, not unique
                }},
                new HashMap<>() {{
                    put("miiyoom", "1_187");    // M'iiyoom Onith
                }});
    }

    @Test
    public void NightlillyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Nightlilly", row.name());
        assertEquals("Your M'iiyoom Onith reveals an opponent's hand and makes 1 or more cards from it lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark's M'iiyoom Onith, at the Marketplace, reveals Light's one-card hand in Dark's control phase. */
    private static void miiyoomRevealsHand(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("miiyoom"));
        assertEquals(1, scn.GetLSHandCount());
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("miiyoom"), "Reveal opponent's hand");
        scn.PassAllResponses();
        scn.DSExpectDecision("Opponent's hand");
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void MiiyoomMakingLukeLostEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));

        miiyoomRevealsHand(scn);

        // Luke is a unique male Rebel: he is lost.
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void MiiyoomRevealingOnlyARebelTrooperDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));

        miiyoomRevealsHand(scn);

        // A Rebel Trooper is not unique, so it stays in Light's hand.
        assertEquals(Zone.HAND, scn.GetLSCard("rebel").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
