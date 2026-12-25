package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Special Modifications (1_65; Players Committee errata of 2017 to 2023: "your starship") and its printed text 1_65o
 * ("any starship"; docs/legacy-versions.md "Text states").
 */
public class Card_1_065_TextStates_Tests extends TextStateTestBase {
    @Test
    public void SpecialModificationsPrintedTextAndBareErrataTextAreCorrect() {
        var scn = space(Map.of("printed", "1_65o", "bare", "1_65"), Map.of());
        assertTextState(scn.GetLSCard("printed"), "1_65", "Printed",
                "Use 1 Force to deploy on any starship to add 2 to its armor or maneuver. If on Millenium Falcon with Han, Lando or Chewie piloting, also adds 2 to power and forfeit.",
                LocalDate.of(1995, 12, 1), LocalDate.of(2017, 5, 31));
        assertEquals("Use 1 Force to deploy on your starship to add 2 to its armor or maneuver. If on Falcon with Han, Lando or Chewie piloting, also adds 2 to power and forfeit.",
                scn.GetLSCard("bare").getBlueprint().getGameText());
    }

    private static float maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    /** Deploys it on the chosen starship; returns the maneuver added to the X-wing and to the opponent's TIE. */
    private static float[] deployed(String id, boolean onOpponents) {
        var scn = space(Map.of("mods", id, "xwing", "1_146", "yavin", "1_135"), Map.of("tie", "1_304"));
        var mods = scn.GetLSCard("mods");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), xwing, tie);
        scn.MoveCardsToLSHand(mods);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        float mine = maneuver(scn, xwing);
        float theirs = maneuver(scn, tie);
        scn.LSDeployCard(mods);
        assertTrue(scn.LSHasCardChoiceAvailable(xwing));
        assertEquals(id, id.equals("1_65o"), scn.LSHasCardChoiceAvailable(tie));
        scn.LSChooseCard(onOpponents ? tie : xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(onOpponents ? tie : xwing, mods));
        return new float[]{maneuver(scn, xwing) - mine, maneuver(scn, tie) - theirs};
    }

    @Test
    public void SpecialModificationsDeploysOnlyOnYourStarship() {
        assertEquals(2, deployed("1_65", false)[0], 0.01f);
    }

    @Test
    public void SpecialModificationsPrintedAlsoDeploysOnOpponentsStarship() {
        assertEquals(2, deployed("1_65o", false)[0], 0.01f);
        assertEquals(2, deployed("1_65o", true)[1], 0.01f);
    }
}
