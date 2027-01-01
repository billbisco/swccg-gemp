package com.gempukku.swccgo.cards.set5.light;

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
import static org.junit.Assert.assertTrue;

/** Beldon's Eye */
public class Card_5_018o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_18o"); // Beldon's Eye
                    put("city", "5_77"); // Bespin: Cloud City
                    put("bespin", "5_76"); // Bespin
                    put("miner", "5_8"); // Tibanna Gas Miner
                    put("trooper", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BeldonsEyePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Beldon's Eye", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void BeldonsEyePrintedDeploysOnBespinCloudCity() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("city"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("bespin"), scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("city"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("city"), scn.GetLSCard("card")));
    }

    @Test
    public void BeldonsEyePrintedMakesTibannaGasMinersDeployFreeToCloudCitySites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("city"));
        scn.AttachCardsTo(scn.GetLSCard("city"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("miner"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("miner"), scn.GetLSStartingLocation());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("miner"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** The Tibanna Gas Miner is at Chasm Walkway and Light Side controls Bespin: Cloud City. */
    private int GetForceActivatedByMiner(boolean withEye) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("city"));
        if (withEye) scn.AttachCardsTo(scn.GetLSCard("city"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("miner"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("miner"));
        scn.PassAllResponses();
        return scn.GetLSForcePileCount() - force;
    }

    @Test
    public void BeldonsEyePrintedDoublesForceActivatedByTibannaGasMiners() {
        assertEquals(1, GetForceActivatedByMiner(false));
        assertEquals(2, GetForceActivatedByMiner(true));
    }
}
