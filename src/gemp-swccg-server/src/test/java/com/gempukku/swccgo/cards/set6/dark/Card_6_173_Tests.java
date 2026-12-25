package com.gempukku.swccgo.cards.set6.dark;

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

/** Skiff */
public class Card_6_173_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                }},
                new HashMap<>() {{
                    put("card", "6_173"); // Skiff
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
                    put("driver", "1_194"); // Stormtrooper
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
    public void SkiffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Skiff", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SKIFF);
        }});
    }

    @Test
    public void SkiffDeploysForOneLessToTatooineSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(3, Cost(scn, card, lsSite), scn.epsilon);
        assertEquals(3 - 1, Cost(scn, card, dsSite), scn.epsilon);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
        assertEquals(force - (3 - 1), scn.GetDSForcePileCount());
    }

    @Test
    public void SkiffHoldsOneDriverAndFivePassengers() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        assertEquals(1, card.getBlueprint().getPilotCapacity());
        assertEquals(5, card.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void SkiffMayMoveAsReact() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var mosEisley = scn.GetDSCard("mosEisley");
        var driver = scn.GetDSCard("driver");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        scn.BoardAsPilot(card, driver);
        scn.MoveCardsToLocation(mosEisley, snowtrooper, quigon);
        scn.EnsureDSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(mosEisley);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(card, "react");
        scn.DSChooseCard(mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, card);
    }

    @Test
    public void SkiffLetsCharactersAboardJumpOffWhenLost() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var driver = scn.GetDSCard("driver");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, quigon);
        scn.BoardAsPilot(card, driver);
        scn.BoardAsPassenger(card, snowtrooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(card);
        scn.DSChooseAction("Jump off");
        scn.PassResponses("DISEMBARKING");
        scn.PassResponses("DISEMBARKED");
        scn.DSChooseAction("Jump off");
        scn.PassAllResponses();
        assertAtLocation(dsSite, driver, snowtrooper);
        assertTrue(scn.GetDSLostPile().contains(card));
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site, false, null, false, 0, null, false);
    }
}
