package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * Imperial Occupation (imperial-occupation), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Imperial Occupation flips."
 * <p>
 * Imperial Occupation is deployed by its own startup text: Dantooine (the only planet system in the deck) becomes
 * the Renegade planet and Dark picks the Desert as its ◇ site. Its text: "Flip this card if your matching
 * operatives control at least three battleground sites related to the Renegade planet." The ◇ sites each have one
 * Light and one Dark icon, so they are battlegrounds; Dantooine Operatives match Dantooine.
 */
public class Achievement_imperial_occupation_Tests {
    private static final String ID = "imperial-occupation";

    /** The objective, Dantooine and three ◇ sites; the startup text deploys Dantooine and the Desert. */
    private static final HashMap<String, String> OBJECTIVE = new HashMap<>() {{
        put("objective", "7_298"); // Imperial Occupation / Imperial Control
        put("dantooine", "1_282"); // Dantooine
        put("desert", "7_281"); // Desert
        put("forest", "7_284"); // Forest
        put("jungle", "7_285"); // Jungle
    }};

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("op1", "7_174");
                    put("op2", "7_174");
                    put("op3", "7_174");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                startup(OBJECTIVE, scn -> scn.DSChooseCard(scn.GetDSCard("desert"))),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * The Forest and Jungle join the Desert on Dantooine. Under the operative rule an operative on its matching planet
     * adds no ability toward control, so each site also gets a Stormtrooper (ability 1). The Desert and the Forest each
     * get a Dantooine Operative; the Jungle gets a third one only when {@code complete}.
     */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeSite(scn, scn.GetDSCard("forest"), "Dantooine");
        placeSite(scn, scn.GetDSCard("jungle"), "Dantooine");
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetDSCard("op1"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("op2"), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSFiller(3));
        if (complete)
            scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("op3"));
    }

    @Test
    public void ImperialOccupationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Occupation", row.name());
        assertEquals("Your Imperial Occupation flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeMatchingOperativesControllingThreeBattlegroundSitesFlipItAndEarnItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("objective");
        assertNotFlipped(objective);
        setUp(scn, true);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** All three sites controlled, but the Jungle has no matching operative (only a Stormtrooper). */
    @Test
    public void TwoMatchingOperativesDoNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("objective");
        setUp(scn, false);

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
