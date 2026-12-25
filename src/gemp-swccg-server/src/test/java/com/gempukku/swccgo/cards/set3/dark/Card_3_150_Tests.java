package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

public class Card_3_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("generators", "3_61");
                }},
                new HashMap<>() {{
                    put("cave", "3_150");
                    put("wampa", "3_93");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HothWampaCave7thMarkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cave").getBlueprint();

        assertEquals("Hoth: Wampa Cave (7th Marker)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_7);
        }});
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void HothWampaCave7thMarkerWampaDeploysFreeHere() {
        var scn = GetScenario();
        var cave = scn.GetDSCard("cave");
        var wampa = scn.GetDSCard("wampa");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToDSHand(wampa);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(wampa);
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        assertAtLocation(cave, wampa);
        assertEquals(1, scn.GetDSForcePileCount());
    }

    private int LightSideDrain(boolean generatorsOnTable) {
        var scn = GetScenario();
        var cave = scn.GetDSCard("cave");
        scn.StartGame();
        scn.MoveLocationToTable(cave);
        if (generatorsOnTable) {
            scn.MoveLocationToTable(scn.GetLSCard("generators"));
        }
        scn.MoveCardsToLocation(cave, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cave);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void HothWampaCave7thMarkerLightSideForceDrainMinusOneIfMainPowerGeneratorsOnTable() {
        assertEquals(2, LightSideDrain(false));
        assertEquals(1, LightSideDrain(true));
    }
}
