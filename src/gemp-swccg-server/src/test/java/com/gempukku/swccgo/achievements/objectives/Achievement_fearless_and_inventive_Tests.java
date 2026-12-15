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
 * Fearless And Inventive (fearless-and-inventive), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your My Kind Of Scum flips."
 * <p>
 * My Kind Of Scum is deployed by its own startup text: Tatooine: Desert Heart (Dark places it left of Light's
 * Tatooine: Mos Espa), Jabba's Palace: Audience Chamber (next to Desert Heart), and Bib Fortuna (the only unique
 * alien in the deck) revealed as the Rep. Its text: "Flip this card if you occupy two battleground sites (must
 * occupy a third ... if a non-Tatooine location is on table)." Only Tatooine sites are on table; Desert Heart and
 * the Audience Chamber each have Light and Dark icons.
 */
public class Achievement_fearless_and_inventive_Tests {
    private static final String ID = "fearless-and-inventive";

    private static final HashMap<String, String> OBJECTIVE = new HashMap<>() {{
        put("objective", "112_15"); // My Kind Of Scum / Fearless And Inventive
        put("heart", "112_20"); // Tatooine: Desert Heart
        put("audience", "6_162"); // Jabba's Palace: Audience Chamber
        put("bib", "6_98"); // Bib Fortuna
    }};

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                20,
                20,
                StartingSetup.LSStartingLocation("11_43"), // Tatooine: Mos Espa
                startup(OBJECTIVE, scn -> {
                    scn.DSChoose("Left");
                    scn.DSChooseCard(scn.GetDSCard("heart"));
                }),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** A Stormtrooper at Desert Heart; {@code complete} adds one at the Audience Chamber. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSFiller(1));
        if (complete)
            scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSFiller(2));
    }

    @Test
    public void FearlessAndInventiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fearless And Inventive", row.name());
        assertEquals("Your My Kind Of Scum flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void OccupyingTwoBattlegroundSitesFlipsItAndEarnsItForDarkOnly() {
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

    /** Dark occupies one battleground site, one short of two. */
    @Test
    public void OccupyingOneBattlegroundSiteDoesNotFlipIt() {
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
