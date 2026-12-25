package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_7_295_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("wakeelmui", "7_295");
                    put("kuat", "7_286");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void WakeelmuiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wakeelmui").getBlueprint();

        assertEquals("Wakeelmui", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("wakeelmui")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("wakeelmui")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int DarkSideActivation(boolean kuatOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wakeelmui"));
        if (kuatOnTable) scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.SkipToDSTurn();
        return scn.DSActivateMaxForceAndPass();
    }

    @Test
    public void WakeelmuiAddsTwoToDarkSideForceGenerationWithKuatOnTable() {
        // 1 for Kuat's own Force icon, 2 for Wakeelmui
        assertEquals(DarkSideActivation(false) + 3, DarkSideActivation(true));
    }

    /** What TIE Fighter (deploy 1) costs to deploy to Dantooine. */
    private int TieDeployCost(boolean lightAtWakeelmui, boolean darkAtWakeelmui) {
        var scn = GetScenario();
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(wakeelmui);
        if (lightAtWakeelmui) scn.MoveCardsToLocation(wakeelmui, xwing);
        if (darkAtWakeelmui) scn.MoveCardsToLocation(wakeelmui, tie2);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(tie, dantooine);
        assertAtLocation(dantooine, tie);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void WakeelmuiRaisesTIEDeployCostByOneWhenLightSideOccupiesAndTwoWhenLightSideControls() {
        assertEquals(1, TieDeployCost(false, false));
        assertEquals(1, TieDeployCost(false, true));
        assertEquals(2, TieDeployCost(true, true));
        assertEquals(3, TieDeployCost(true, false));
    }

    @Test
    public void WakeelmuiLightSideMovementToHereRequiresOneMoreForce() {
        var scn = GetScenario();
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var dantooine = scn.GetDSStartingLocation();
        var tibrin = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(wakeelmui);
        scn.MoveCardsToLocation(dantooine, xwing, xwing2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(xwing, wakeelmui);
        scn.PassAllResponses();
        assertAtLocation(wakeelmui, xwing);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
