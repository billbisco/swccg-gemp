package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_255_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corps", "601_255");
                    put("farm", "7_120");
                    put("trooper", "1_28");
                    put("xwings", "7_150");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                DantooineBase(),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void DantooineEngineeringCorpsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corps").getBlueprint();

        assertEquals("Dantooine Engineering Corps", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup DantooineBase() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "7_135"); // Dantooine Base Operations
                    put("dantooine", "1_122"); // Dantooine
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private int LightSideActivation(boolean corpsOnTable, boolean objectiveOnTable) {
        var scn = GetScenario();
        var corps = scn.GetLSCard("corps");
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        if (corpsOnTable) scn.MoveCardsToLSSideOfTable(corps);
        if (!objectiveOnTable) scn.MoveOutOfPlay(objective);
        scn.SkipToLSTurn();
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void DantooineEngineeringCorpsAddsOneToForceGenerationWithDantooineBaseOperationsOnTable() {
        assertEquals(LightSideActivation(false, true) + 1, LightSideActivation(true, true));
        assertEquals(LightSideActivation(false, false), LightSideActivation(true, false));
    }

    @Test
    public void DantooineEngineeringCorpsSquadronsDeployForPowerMinusThreeWhileControllingDantooineSite() {
        var scn = GetScenario();
        var corps = scn.GetLSCard("corps");
        var farm = scn.GetLSCard("farm");
        var trooper = scn.GetLSCard("trooper");
        var xwings = scn.GetLSCard("xwings");
        var dantooine = scn.GetLSCard("dantooine");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(corps);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLSHand(xwings);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(xwings));

        scn.MoveCardsToLocation(farm, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(xwings, dantooine);
        assertAtLocation(dantooine, xwings);
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }
}
