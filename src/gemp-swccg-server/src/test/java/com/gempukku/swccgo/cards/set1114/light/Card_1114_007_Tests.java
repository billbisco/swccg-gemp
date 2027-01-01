package com.gempukku.swccgo.cards.set1114.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1114_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1114_7");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("biggs", "1_3");
                    put("tatooine", "1_127");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                }},
                30, 30,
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
    public void MillenniumFalconVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("falcon").getBlueprint();
        assertEquals("Millennium Falcon", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(3, bp.getPower(), scn.epsilon);
        assertEquals(5, bp.getManeuver(), scn.epsilon);
        assertEquals(6, bp.getHyperspeed(), scn.epsilon);
        assertEquals(3, bp.getDeployCost(), scn.epsilon);
        assertEquals(7, bp.getForfeit(), scn.epsilon);
        assertEquals(2, bp.getPilotCapacity());
        assertEquals(0, bp.getPassengerCapacity());
        assertTrue(bp.hasPersona(Persona.FALCON));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario falconAtTatooine(String... pilots) {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), falcon);
        for (String pilot : pilots) {
            scn.BoardAsPilot(falcon, scn.GetLSCard(pilot));
        }
        return scn;
    }

    private float immunity(String... pilots) {
        var scn = falconAtTatooine(pilots);
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon"));
    }

    @Test
    public void MillenniumFalconVImmunityDependsOnHanAndChewiePiloting() {
        assertEquals(4, immunity("han"), 0.001);
        assertEquals(4, immunity("chewie"), 0.001);
        assertEquals(9, immunity("han", "chewie"), 0.001);
        assertEquals(0, immunity("biggs"), 0.001);
    }

    private int costAboard(String character) {
        var scn = falconAtTatooine();
        var card = scn.GetLSCard(character);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("falcon"), card));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void MillenniumFalconVReducesDeployCostOfChewieAboardByThree() {
        assertEquals(1, costAboard("chewie")); // printed 4
        assertEquals(3, costAboard("han")); // printed 3
    }

    /** Moves the Falcon toward Kessel with the given card as the hyperspeed destiny. */
    private VirtualTableScenario hyperspeedToKessel(int destiny) {
        var scn = falconAtTatooine("han");
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MillenniumFalconVHyperspeedIsZeroThisTurnWhenDestinyIsTwo() {
        var scn = hyperspeedToKessel(2);
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon")));
        scn.SkipToDSTurn();
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconVMovesUsingHyperspeedWhenDestinyIsThree() {
        var scn = hyperspeedToKessel(3);
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void MillenniumFalconVHyperspeedIsZeroThisTurnWhenDestinyDrawFails() {
        var scn = falconAtTatooine("han");
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }
}
