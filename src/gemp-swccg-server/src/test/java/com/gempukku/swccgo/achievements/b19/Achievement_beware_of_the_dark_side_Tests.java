package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Beware Of The Dark Side (beware-of-the-dark-side), Plays group, 3 points, Generic.
 * Catalog wording: "You make a player re-circulate during a turn (not the normal re-circulation at the end of a turn)."
 * <p>
 * Light: Descent Into The Dark (4_20, Immediate Effect: "During your turn, if either player just placed a card in a
 * Used Pile, deploy on table. All Used Piles are immediately re-circulated."), deployed just after Light uses Force
 * to deploy a Rebel Trooper. Dark: General Tagge (221_20, "Once per game, if with two troopers, may re-circulate").
 * The two re-circulations at the end of every turn do not count.
 */
public class Achievement_beware_of_the_dark_side_Tests {
    private static final String ID = "beware-of-the-dark-side";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("descent", "4_20");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tagge", "221_20");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void BewareOfTheDarkSideCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Beware Of The Dark Side", row.name());
        assertEquals("You make a player re-circulate during a turn (not the normal re-circulation at the end of a turn).", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DescentIntoTheDarkEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var descent = scn.GetLSCard("descent");
        var rebel = scn.GetLSCard("rebel");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(descent, rebel);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);

        // Deploying the Rebel Trooper uses Force: cards go to Light's Used Pile.
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.DSPass();
        scn.LSPass();
        scn.LSExpectDecision("Force used");
        scn.LSPlayCard(descent);
        scn.PassAllResponses();

        assertTrue(descent.getZone().isInPlay());
        // Both Used Piles went under the Reserve Decks.
        assertEquals(0, scn.GetDSUsedPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GeneralTaggeEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var tagge = scn.GetDSCard("tagge");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tagge, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSUseCardAction(tagge, "Re-circulate");
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSUsedPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheEndOfTurnReCirculationDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1), scn.GetLSFiller(2));

        // Dark's turn ends: both players re-circulate (one response window each).
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());

        assertEquals(0, scn.GetDSUsedPileCount());
        assertEquals(0, scn.GetLSUsedPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
