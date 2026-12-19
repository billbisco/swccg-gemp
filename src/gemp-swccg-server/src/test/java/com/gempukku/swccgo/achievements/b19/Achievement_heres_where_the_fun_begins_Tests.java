package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Here's Where The Fun Begins (heres-where-the-fun-begins), Plays group, 3 points, Light Side.
 * Catalog wording: "You play an Interrupt from your Lost Pile with This Place Can Be A Little Rough."
 * <p>
 * Watch Your Step (10_26) is put on the table; Han Solo and a Corellian (both smugglers) occupy the two default
 * battleground sites, so it flips to This Place Can Be A Little Rough at the next table change. Its back: "Once during
 * each turn, may play one interrupt from Lost Pile as if from hand (then place that card out of play)." Light plays
 * The Bith Shuffle (1_115) from its Lost Pile that way. The same Interrupt played from hand does not count.
 */
public class Achievement_heres_where_the_fun_begins_Tests {
    private static final String ID = "heres-where-the-fun-begins";

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("corellian", "2_6");
                    put("bith", "1_115");
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outsideTheDeck("10_26"), StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Watch Your Step starts outside the deck, so the pregame does not offer it as a starting objective. */
    private static StartingSetup outsideTheDeck(String objective) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", objective);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void HeresWhereTheFunBeginsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Here's Where The Fun Begins", row.name());
        assertEquals("You play an Interrupt from your Lost Pile with This Place Can Be A Little Rough.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheBithShuffleFromTheLostPileEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = flippedThisPlace(scn);
        var bith = scn.GetLSCard("bith");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToTopOfLSLostPile(bith);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.LSUseCardAction(objective, "Play an Interrupt from Lost Pile");
        scn.LSChooseCard(bith);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();

        // "then place that card out of play"
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("bith").getZone());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("The Bith Shuffle", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheBithShuffleFromHandDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        flippedThisPlace(scn);
        var bith = scn.GetLSCard("bith");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(bith);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.LSPlayCard(bith);
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();

        assertNotEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("bith").getZone());
        awards.AssertNobodyEarned(ID);
    }

    /** Watch Your Step on table, Han and the Corellian at the two battleground sites; it flips at the next phase. */
    private static PhysicalCardImpl flippedThisPlace(VirtualTableScenario scn) {
        var objective = scn.GetLSCard("objective");
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corellian"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        return objective;
    }
}
