package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * We Have A Visual (we-have-a-visual), Objectives group, 3 points, Dark Side.
 * Catalog wording: "Your probe droid peeks at an opponent's hand, or calls your starship to its system with That's
 * It, The Rebels Are There!."
 * <p>
 * Played on {@link ProbeDroids}. The proposal counts Probe Antennae's peek on any of your droids too, so R4-M9 with
 * Probe Antennae earns it. Light holds 3 Rebel Troopers.
 */
public class Achievement_we_have_a_visual_Tests {
    private static final String ID = "we-have-a-visual";

    @Test
    public void WeHaveAVisualCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Have A Visual", row.name());
        assertEquals("Your probe droid peeks at an opponent's hand, or calls your starship to its system with That's It, The Rebels Are There!.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** The Defensive Perimeter has one [Light Side Force] icon: X = 1, Dark peeks at 1 card. */
    @Test
    public void ProbeDroidPeekingAtLightsHandEarnsItForDarkOnly() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var probe = scn.GetDSCard("probe1");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), probe);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSUseCardAction(probe, "Peek at 1 random cards in opponents hand");
        scn.PassResponses();
        scn.DSExpectDecision("Random card from opponent's hand");
        scn.DSDismissRevealedCards();

        assertEquals(3, scn.GetLSHandCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** R4-M9 with Probe Antennae, with a Stormtrooper so Dark controls the site, peeks at 1 card. */
    @Test
    public void ProbeAntennaePeekEarnsItForDarkOnly() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var antennae = scn.GetDSCard("antennae");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("r4"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSCard("r4"), antennae);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSUseCardAction(antennae, "Peek at one random card in opponents hand");
        scn.PassResponses();
        scn.DSExpectDecision("Random card from opponent's hand");
        scn.DSDismissRevealedCards();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** The Probe Droid is on Hoth: That's It, The Rebels Are There! moves Stalker from Kessel to Hoth by hyperspeed. */
    @Test
    public void ThatsItTheRebelsAreThereMovingStalkerToHothEarnsItForDarkOnly() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var stalker = scn.GetDSCard("stalker");
        var hoth = scn.GetDSCard("hoth");
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("probe1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("thatsIt"));
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSPlayCard(scn.GetDSCard("thatsIt"));
        scn.DSChooseCard(stalker);
        scn.DSChooseCard(hoth);
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(hoth, stalker));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** At the Ice Plains (no [Light Side Force] icon) X = 0: the Probe Droid has no peek. */
    @Test
    public void ProbeDroidAtASiteWithNoLightIconHasNoPeekAndEarnsNothing() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var probe = scn.GetDSCard("probe1");
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), probe);
        scn.SkipToPhase(Phase.CONTROL);

        assertFalse(scn.DSCardActionAvailable(probe, "Peek"));
        scn.SkipToPhase(Phase.DEPLOY);
        awards.AssertNobodyEarned(ID);
    }
}
