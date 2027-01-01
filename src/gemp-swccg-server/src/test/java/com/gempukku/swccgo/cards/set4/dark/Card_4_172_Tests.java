package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** TIE Avenger */
public class Card_4_172_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "4_172"); // TIE Avenger
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                    put("pilot", "1_180"); // Imperial Pilot
                    put("pilot2", "9_116"); // Major Turr Phennir
                    put("cannon", "1_313"); // Boosted TIE Cannon
                    put("tie", "1_304"); // TIE Fighter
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
    public void TIEAvengerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("TIE Avenger", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DAGOBAH);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TIEAvengerDeploysForOneLessToSystemWithImperialCapitalStarship() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");
        var pilot = scn.GetDSCard("pilot");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.MoveCardsToLocation(dsSite, tie);
        scn.MoveCardsToDSHand(card, pilot);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(3 - 1, Cost(scn, card, tatooine), scn.epsilon);
        assertEquals(3, Cost(scn, card, dsSite), scn.epsilon);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseYes();
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, card);
        assertTrue(scn.IsAboardAsPilot(card, pilot));
        assertEquals(force - (3 - 1) - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void TIEAvengerMayAddOnlyOnePilotAndCarryBoostedTIECannon() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var cannon = scn.GetDSCard("cannon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.BoardAsPilot(card, pilot);
        scn.MoveCardsToDSHand(cannon, pilot2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.DSDeployCard(pilot2);
        assertTrue(scn.DSHasCardChoiceNotAvailable(card));
        scn.DSPass();
        scn.DSDeployCard(cannon);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, cannon));
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, system, false, null, false, 0, null, false);
    }
}
