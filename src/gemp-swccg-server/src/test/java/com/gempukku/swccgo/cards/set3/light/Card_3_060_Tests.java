package com.gempukku.swccgo.cards.set3.light;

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

/** Hoth: Echo Med Lab */
public class Card_3_060_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fx", "3_9"); // FX-7 (Effex-Seven)
                    put("fx2", "3_9"); // FX-7 (Effex-Seven)
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "3_60"); // Hoth: Echo Med Lab
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("boba", "5_91"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothEchoMedLabStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth: Echo Med Lab", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.UNDERGROUND);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void HothEchoMedLabFirstMedicalDroidEachTurnDeploysForTwoLess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fx"), scn.GetLSCard("fx2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("fx"), scn.GetLSCard("card"));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("fx2"), scn.GetLSCard("card"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void HothEchoMedLabDarkForceDrainIsPlusOneWithAnImperialPresent() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSCard("card");
        scn.MoveLocationToTable(site);
        var querying = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"));
        float drain = querying.getForceDrainAmount(scn.gameState(), site, scn.DS);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        assertEquals(drain + 1, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
    }
}
