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
 * No Love For The Empire (no-love-for-the-empire), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Agents In The Court flips."
 * <p>
 * Agents In The Court is deployed by its own startup text: Tatooine: Hutt Trade Route (Light places it left of
 * Dark's Tatooine: Marketplace), Jabba's Palace: Audience Chamber (next to the Hutt Trade Route), and Chewbacca
 * (the only unique alien in the deck) revealed as the Rep. Its text: "Flip this card if you occupy two battleground
 * sites (must occupy a third ... if a non-Tatooine location is on table)." Only Tatooine sites are on table; the
 * Hutt Trade Route and Audience Chamber each have Light and Dark icons.
 */
public class Achievement_no_love_for_the_empire_Tests {
    private static final String ID = "no-love-for-the-empire";

    private static final HashMap<String, String> OBJECTIVE = new HashMap<>() {{
        put("objective", "112_1"); // Agents In The Court / No Love For The Empire
        put("route", "112_9"); // Tatooine: Hutt Trade Route (Desert)
        put("audience", "6_81"); // Jabba's Palace: Audience Chamber
        put("chewie", "2_3"); // Chewbacca
    }};

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                20,
                20,
                startup(OBJECTIVE, scn -> {
                    scn.LSChoose("Left");
                    scn.LSChooseCard(scn.GetLSCard("route"));
                }),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** A Rebel Trooper at the Hutt Trade Route; {@code complete} adds one at the Audience Chamber. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        scn.MoveCardsToLocation(scn.GetLSCard("route"), scn.GetLSFiller(1));
        if (complete)
            scn.MoveCardsToLocation(scn.GetLSCard("audience"), scn.GetLSFiller(2));
    }

    @Test
    public void NoLoveForTheEmpireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Love For The Empire", row.name());
        assertEquals("Your Agents In The Court flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void OccupyingTwoBattlegroundSitesFlipsItAndEarnsItForLightOnly() {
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

    /** Light occupies one battleground site, one short of two. */
    @Test
    public void OccupyingOneBattlegroundSiteDoesNotFlipIt() {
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
