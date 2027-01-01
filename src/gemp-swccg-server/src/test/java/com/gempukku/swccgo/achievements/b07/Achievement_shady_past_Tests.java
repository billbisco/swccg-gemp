package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Shady Past (shady-past), Characters, 3 points, Dark Side.
 * Catalog wording: "Your Labria reveals the top card of your Reserve Deck and it is not a vehicle or starship."
 * <p>
 * Changed by Bill 21 Dec 2026: just using Labria's ability successfully (was Labria at a Tatooine site with 3 other
 * thieves, gamblers or information brokers there).
 * <p>
 * Labria (Premiere): "Once each turn, during your control phase, you may reveal the top card of your Reserve Deck to
 * both players. If it is a vehicle or starship, card is immediately lost. Otherwise, return it to the top of your
 * Reserve Deck, Force Pile or Used Pile." Labria waits at Tatooine: Marketplace; in Dark's control phase Dark uses her
 * text. The Tonnika Sisters on top of the Reserve Deck succeed (Dark puts them on its Force Pile); a Dewback on top is
 * a vehicle and is lost.
 */
public class Achievement_shady_past_Tests {
    private static final String ID = "shady-past";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("labria", "1_184");     // Labria
                    put("tonnika", "1_195");    // Tonnika Sisters: a character
                    put("dewback", "7_312");    // Dewback: a vehicle
                }});
    }

    /** Dark uses Labria's text in its control phase with {@code top} on top of its Reserve Deck. */
    private static void labriaReveals(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl top) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("labria"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(top);
        assertSame(top, scn.GetTopOfDSReserveDeck());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("labria"), "Reveal top card of Reserve Deck"));

        scn.DSUseCardAction(scn.GetDSCard("labria"), "Reveal top card of Reserve Deck");
        // The card is revealed to both players.
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
    }

    @Test
    public void ShadyPastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Shady Past", row.name());
        assertEquals("Your Labria reveals the top card of your Reserve Deck and it is not a vehicle or starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LabriaRevealingTheTonnikaSistersEarnsItForDarkOnly() {
        var scn = table();
        var tonnika = scn.GetDSCard("tonnika");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        labriaReveals(scn, tonnika);
        scn.DSChooseOption("Force Pile");
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_FORCE_PILE, tonnika.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LabriaRevealingADewbackDoesNotEarnIt() {
        var scn = table();
        var dewback = scn.GetDSCard("dewback");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        labriaReveals(scn, dewback);
        scn.PassAllResponses();

        // A vehicle: "card is immediately lost".
        assertEquals(Zone.TOP_OF_LOST_PILE, dewback.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
