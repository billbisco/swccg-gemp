package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Nudj */
public class Card_4_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("second", "4_5"); // Nudj
                    put("hoth", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("card", "4_5"); // Nudj
                }},
                new HashMap<>() {{
                    put("site", "12_172"); // Naboo: Theed Palace Courtyard
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NudjStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Nudj", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.DAGOBAH);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Each one absorbs one icon while present; the drain of the player whose opponent loses the icon goes down. */
    @Test
    public void NudjAbsorbsOneIconEachWhilePresent() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSCard("site");
        scn.MoveLocationToTable(site);
        var querying = scn.game().getModifiersQuerying();
        float drain = querying.getForceDrainAmount(scn.gameState(), site, scn.LS);
        float other = querying.getForceDrainAmount(scn.gameState(), site, scn.DS);
        assertEquals(2, drain, VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("second"));
        assertEquals(0, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
        assertEquals(other, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("second"));
        assertEquals(drain, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
    }

    @Test
    public void NudjDeploysToPlanetSitesButNotToTatooineOrHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("site")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("hoth")));
    }
}
