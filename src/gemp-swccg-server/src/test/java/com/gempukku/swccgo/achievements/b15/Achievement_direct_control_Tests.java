package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Direct Control (direct-control), Ships and places, 3 points, Generic.
 * Catalog wording: "You control 3 or more battleground systems at once."
 * Light controls Kashyyyk (2_64) and Tatooine (1_127) with a Corellian Corvette (1_140, permanent pilot) at each and deploys
 * a third Corvette to Yavin 4 (1_135); all three are battleground systems (Force icons on both sides). Dark does the same
 * with Imperial-Class Star Destroyers (1_302).
 * Near miss: Light's third Corvette deploys to Alderaan (1_121), which has only a Light Side icon (not a battleground).
 */
public class Achievement_direct_control_Tests {
    private static final String ID = "direct-control";

    private static final Map<String, String> LIGHT = Map.of("kashyyyk", "2_64", "tatooine", "1_127", "yavin", "1_135", "alderaan", "1_121",
            "c1", "1_140", "c2", "1_140", "c3", "1_140");
    private static final Map<String, String> DARK = Map.of("d1", "1_302", "d2", "1_302", "d3", "1_302");

    /** Kashyyyk, Tatooine, Yavin 4 and Alderaan; {@code first} and {@code second} are each at one of the first two. */
    private static VirtualTableScenario ready(String first, String second, String third) {
        var scn = B15Harness.scenario(LIGHT, DARK);
        scn.StartGame();
        for (String system : new String[]{"kashyyyk", "tatooine", "yavin", "alderaan"})
            scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), card(scn, first));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), card(scn, second));
        scn.MoveCardsToHand(card(scn, third));
        assertTrue(Filters.battleground_system.accepts(scn.game(), scn.GetLSCard("yavin")));
        assertFalse(Filters.battleground_system.accepts(scn.game(), scn.GetLSCard("alderaan")));
        return scn;
    }

    private static com.gempukku.swccgo.game.PhysicalCardImpl card(VirtualTableScenario scn, String name) {
        return name.startsWith("c") ? scn.GetLSCard(name) : scn.GetDSCard(name);
    }

    @Test
    public void LightDeployingToAThirdBattlegroundSystemEarnsItForLightOnly() {
        var scn = ready("c1", "c2", "c3");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("c3"));
        scn.LSChooseCard(scn.GetLSCard("yavin"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("yavin"), scn.GetLSCard("c3").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeployingToAThirdBattlegroundSystemEarnsItForDarkOnly() {
        var scn = ready("d1", "d2", "d3");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(8);
        scn.DSDeployCard(scn.GetDSCard("d3"));
        scn.DSChooseCard(scn.GetLSCard("yavin"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("yavin"), scn.GetDSCard("d3").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ControllingAlderaanAsTheThirdSystemEarnsNothing() {
        var scn = ready("c1", "c2", "c3");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("c3"));
        scn.LSChooseCard(scn.GetLSCard("alderaan"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("alderaan"), scn.GetLSCard("c3").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DirectControlCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Direct Control", row.name());
        assertEquals("You control 3 or more battleground systems at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }
}
