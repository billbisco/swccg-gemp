package com.gempukku.swccgo.cards.set4.dark;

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

/** Sleen */
public class Card_4_111_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("site", "2_68"); // Yavin 4: Massassi Ruins
                }},
                new HashMap<>() {{
                    put("second", "4_111"); // Sleen
                    put("hoth", "104_4"); // Hoth: Mountains (6th Marker)
                    put("card", "4_111"); // Sleen
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SleenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sleen", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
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
    public void SleenAbsorbsOneIconEachWhilePresent() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(site);
        var querying = scn.game().getModifiersQuerying();
        float drain = querying.getForceDrainAmount(scn.gameState(), site, scn.DS);
        float other = querying.getForceDrainAmount(scn.gameState(), site, scn.LS);
        assertEquals(2, drain, VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"));
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(site, scn.GetDSCard("second"));
        assertEquals(0, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(other, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("second"));
        assertEquals(drain, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
    }

    @Test
    public void SleenDeploysToPlanetSitesButNotToTatooineOrHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("site")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("hoth")));
    }
}
