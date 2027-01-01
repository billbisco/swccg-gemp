package com.gempukku.swccgo.cards.set4.dark;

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
import static org.junit.Assert.assertTrue;

/** Comm Chief */
public class Card_4_094o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "4_94o"); // Comm Chief
                    put("avenger", "4_172"); // TIE Avenger
                    put("atst", "8_171"); // Tempest Scout
                    put("tatooine", "1_289"); // Tatooine
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CommChiefStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Comm Chief", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CommChiefAddsTwoToPowerOfStarshipThatMovesForFree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var avenger = scn.GetDSCard("avenger");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(dsSite, avenger);
        scn.BoardAsPilot(avenger, card);
        assertEquals(2 + 2, scn.GetPower(avenger));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(avenger, tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, avenger);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void CommChiefCombatVehicleGetsNoPowerButMovesForFree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var atst = scn.GetDSCard("atst");
        var tatooine = scn.GetDSCard("tatooine");
        var mosEisley = scn.GetDSCard("mosEisley");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, atst);
        int power = scn.GetPower(atst);
        scn.BoardAsPilot(atst, card);
        assertEquals(power, scn.GetPower(atst));
        assertTrue(scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), atst, mosEisley, mosEisley, false, 0) == 0);
    }
}
