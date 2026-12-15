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
 * Liberation (liberation), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Local Uprising flips."
 * <p>
 * Local Uprising is deployed by its own startup text: Ralltiir (the only planet system in the deck) becomes the
 * Subjugated planet and Light picks the Desert as its ◇ site. Its text: "Flip this card if your matching operatives
 * control at least three battleground sites related to the Subjugated planet." The ◇ sites each have one Light
 * and one Dark icon, so they are battlegrounds; Ralltiir Operatives match Ralltiir.
 */
public class Achievement_liberation_Tests {
    private static final String ID = "liberation";

    /** The objective, Ralltiir and three ◇ sites; the startup text deploys Ralltiir and the Desert. */
    private static final HashMap<String, String> OBJECTIVE = new HashMap<>() {{
        put("objective", "7_137"); // Local Uprising / Liberation
        put("ralltiir", "2_65"); // Ralltiir
        put("desert", "7_119"); // Desert
        put("forest", "7_121"); // Forest
        put("jungle", "7_122"); // Jungle
    }};

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("op1", "7_39");
                    put("op2", "7_39");
                    put("op3", "7_39");
                }},
                new HashMap<>(),
                20,
                20,
                startup(OBJECTIVE, scn -> scn.LSChooseCard(scn.GetLSCard("desert"))),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * The Forest and Jungle join the Desert on Ralltiir. Under the operative rule an operative on its matching planet
     * adds no ability toward control, so each site also gets a Rebel Trooper (ability 1). The Desert and the Forest each
     * get a Ralltiir Operative; the Jungle gets a third one only when {@code complete}.
     */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeSite(scn, scn.GetLSCard("forest"), "Ralltiir");
        placeSite(scn, scn.GetLSCard("jungle"), "Ralltiir");
        scn.MoveCardsToLocation(scn.GetLSCard("desert"), scn.GetLSCard("op1"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("op2"), scn.GetLSFiller(2));
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSFiller(3));
        if (complete)
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("op3"));
    }

    @Test
    public void LiberationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Liberation", row.name());
        assertEquals("Your Local Uprising flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ThreeMatchingOperativesControllingThreeBattlegroundSitesFlipItAndEarnItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);
        setUp(scn, true);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** All three sites controlled, but the Jungle has no matching operative (only a Rebel Trooper). */
    @Test
    public void TwoMatchingOperativesDoNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("objective");
        setUp(scn, false);

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
