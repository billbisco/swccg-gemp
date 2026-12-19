package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Calling Your Bluff (calling-your-bluff), Ships and places, 3 points, Light Side.
 * Catalog wording: "You flip an opponent's bluff card at Tatooine: Bluffs and they lose 2 Force."
 * <p>
 * Tatooine: Bluffs (2_150), 'Bluff Rules': in its deploy phase Dark places a card from hand face down there; during
 * Dark's deploy phase Light may flip one. A flipped character or vehicle may deploy there for free; anything else (or
 * a character its owner won't deploy) is lost and its owner loses 2 Force. The bluff card: Presence Of The Force
 * (1_227, an Effect). A Rebel Trooper (1_28) drains there in the near miss.
 */
public class Achievement_calling_your_bluff_Tests {
    private static final String ID = "calling-your-bluff";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bluffs", "2_150");
                    put("presence", "1_227");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bluffs"));
        return scn;
    }

    /**
     * Dark's first deploy phase: Dark places {@code card}, its only card in hand, as a bluff card (nothing to choose);
     * Light, next to act, flips it.
     */
    private static void darkBluffsAndLightFlips(VirtualTableScenario scn, PhysicalCardImpl card) {
        var bluffs = scn.GetDSCard("bluffs");
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetDSHandCount());
        scn.DSUseCardAction(bluffs, "Place 'bluff card' here");
        scn.PassAllResponses();
        assertTrue(card.isBluffCard());
        scn.LSUseCardAction(bluffs, "Flip over a 'bluff card' here");
    }

    @Test
    public void CallingYourBluffCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Calling Your Bluff", row.name());
        assertEquals("You flip an opponent's bluff card at Tatooine: Bluffs and they lose 2 Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FlippingAnEffectBluffCardEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var presence = scn.GetDSCard("presence");

        darkBluffsAndLightFlips(scn, presence);
        scn.PassAllResponses();
        // An Effect can't deploy there: Dark loses 2 Force and the bluff card.
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, presence.getZone());
        assertEquals(3, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ForceLostToADrainAtBluffsDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var bluffs = scn.GetDSCard("bluffs");
        // Presence Of The Force gives Bluffs a Dark Side icon, so Light can drain there.
        scn.AttachCardsTo(bluffs, scn.GetDSCard("presence"));
        scn.MoveCardsToLocation(bluffs, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // Dark loses 1 Force at Bluffs, but to a Force drain, not to a flipped bluff card.
        B30Table.lightDrains(scn, bluffs, 1);

        awards.AssertNobodyEarned(ID);
    }
}
