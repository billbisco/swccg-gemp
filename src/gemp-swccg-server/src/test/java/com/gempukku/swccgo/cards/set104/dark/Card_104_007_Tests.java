package com.gempukku.swccgo.cards.set104.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Walker Garrison */
public class Card_104_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("veers", "104_6"); // Veers
                    put("a1", "3_155"); // Blizzard 2
                    put("a2", "3_157"); // Blizzard Walker
                    put("a3", "3_154"); // Blizzard 1
                    put("mountains", "104_4"); // Hoth: Mountains (6th Marker)
                    put("atst", "3_156"); // Blizzard Scout 1
                    put("card", "104_7"); // Walker Garrison
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WalkerGarrisonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Walker Garrison", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mountains"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void WalkerGarrisonTakesAnAtAtIntoHandIfVeersIsAtAnExteriorHothSite() {
        var scn = GetHoth();
        scn.MoveCardsToLocation(scn.GetDSCard("mountains"), scn.GetDSCard("veers"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Take an AT-AT");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); // the AT-ATs, not the AT-ST
        scn.DSChooseCard(scn.GetDSCard("a1"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("a1"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void WalkerGarrisonNeedsVeersAtHoth() {
        var scn = GetHoth();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("veers"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void WalkerGarrisonAddsTwoToForceDrainsAtHothWithAtAtsAtThreeSites() {
        var scn = GetHoth();
        scn.MoveCardsToLocation(scn.GetDSCard("mountains"), scn.GetDSCard("a1"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("a2"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("a3"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Force drains"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("a3"));
        scn.DSPass();
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        var site = scn.GetLSCard("ridge");
        float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS);
        scn.DSPlayCard(scn.GetDSCard("card"), "Force drains");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        scn.SkipToLSTurn();
        assertEquals(before, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
    }
}
