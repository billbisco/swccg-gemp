package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tanks", "1_36");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("kessel", "1_126");
                    put("tatooine", "1_127");
                    put("dock", "1_129");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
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
    public void FusionGeneratorSupplyTanksStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tanks").getBlueprint();

        assertEquals("Fusion Generator Supply Tanks", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    private float Hyperspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), card);
    }

    @Test
    public void FusionGeneratorSupplyTanksDeployOnlyWhereARelatedDockingBayIsOnTableAndAddOneToHyperspeedPowerAndManeuver() {
        var scn = GetScenario();
        var tanks = scn.GetLSCard("tanks");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var kessel = scn.GetLSCard("kessel");
        var tatooine = scn.GetLSCard("tatooine");
        var dock = scn.GetLSCard("dock");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(dock);
        scn.MoveCardsToLocation(tatooine, xwing, tie);
        scn.MoveCardsToLocation(kessel, ywing);
        scn.MoveCardsToLSHand(tanks);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(tanks);
        assertTrue(scn.LSHasCardChoicesNotAvailable(ywing, tie));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(xwing, tanks));
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(4, scn.GetPower(xwing));
        assertEquals(5, Maneuver(scn, xwing), scn.epsilon);
        assertEquals(6, Hyperspeed(scn, xwing), scn.epsilon);
    }

    @Test
    public void FusionGeneratorSupplyTanksMayNotDeployWithoutRelatedDockingBay() {
        var scn = GetScenario();
        var tanks = scn.GetLSCard("tanks");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.MoveCardsToLSHand(tanks);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(tanks));
    }
}
