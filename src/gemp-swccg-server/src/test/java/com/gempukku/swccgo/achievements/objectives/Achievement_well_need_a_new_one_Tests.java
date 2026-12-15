package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * We'll Need A New One (well-need-a-new-one), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your The Hyperdrive Generator's Gone flips."
 * <p>
 * The Hyperdrive Generator's Gone: "Flip this card if there are 4 or more cards beneath Credits Will Do Fine."
 * Credits Will Do Fine: "If you just initiated a Force drain ... at Watto's Junkyard, opponent loses 1 Force (cannot
 * be reduced) and stacks lost card here face down." Light drains at Watto's Junkyard, the drain adds one card
 * beneath Credits Will Do Fine, and the objective checks at the next phase change.
 */
public class Achievement_well_need_a_new_one_Tests {
    private static final String ID = "well-need-a-new-one";

    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("credits", "12_42"); // Credits Will Do Fine
                }},
                new HashMap<>(),
                "12_89", // The Hyperdrive Generator's Gone / We'll Need A New One
                null);
    }

    /** The objective and Credits Will Do Fine on table, {@code beneath} Stormtroopers stacked face down under it. */
    private void setUp(VirtualTableScenario scn, int beneath) {
        placeObjective(scn, scn.GetLSCard("objective"));
        var junkyard = scn.GetLSCard("junkyard");
        var credits = scn.GetLSCard("credits");
        scn.MoveLocationToTable(junkyard);
        scn.MoveCardsToLocation(junkyard, scn.GetLSFiller(1));
        scn.MoveCardsToLSSideOfTable(credits);
        for (int i = 1; i <= beneath; i++)
            scn.StackCardsFaceDownOn(credits, scn.GetDSFiller(i));
    }

    /** Light drains at Watto's Junkyard (1 Dark icon); Credits Will Do Fine takes one more card; then the deploy phase. */
    private void drainAtTheJunkyard(VirtualTableScenario scn, int beneathAfter) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("junkyard"));
        scn.PassAllResponses();
        // Credits Will Do Fine first: Dark loses 1 Force, stacked face down beneath it.
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(beneathAfter, scn.gameState().getStackedCards(scn.GetLSCard("credits")).size());
        // Then the drain itself: Dark loses 1 more.
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void WellNeedANewOneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We'll Need A New One", row.name());
        assertEquals("Your The Hyperdrive Generator's Gone flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AFourthCardBeneathCreditsWillDoFineFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, 3);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // 3 cards beneath + 1 from the drain = 4.
        drainAtTheJunkyard(scn, 4);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeCardsBeneathCreditsWillDoFineDoNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, 2);
        var objective = scn.GetLSCard("objective");

        // 2 cards beneath + 1 from the drain = 3.
        drainAtTheJunkyard(scn, 3);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
