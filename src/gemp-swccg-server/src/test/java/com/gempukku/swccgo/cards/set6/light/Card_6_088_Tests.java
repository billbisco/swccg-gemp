package com.gempukku.swccgo.cards.set6.light;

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
public class Card_6_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_88"); // Skiff
                    put("cloudtrooper", "5_3"); // Cloud City Trooper
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                    put("driver", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Skiff", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        var card = scn.GetLSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3, Cost(scn, card, lsSite), scn.epsilon);
        assertEquals(3 - 1, Cost(scn, card, dsSite), scn.epsilon);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
        assertEquals(force - (3 - 1), scn.GetLSForcePileCount());
    }

    @Test
    public void SkiffHoldsOneDriverAndFivePassengers() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        assertEquals(1, card.getBlueprint().getPilotCapacity());
        assertEquals(5, card.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void SkiffMayMoveAsReact() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cloudtrooper = scn.GetLSCard("cloudtrooper");
        var mosEisley = scn.GetLSCard("mosEisley");
        var driver = scn.GetLSCard("driver");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        scn.BoardAsPilot(card, driver);
        scn.MoveCardsToLocation(mosEisley, cloudtrooper, vader);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(mosEisley);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(card, "react");
        scn.LSChooseCard(mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, card);
    }

    @Test
    public void SkiffLetsCharactersAboardJumpOffWhenLost() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cloudtrooper = scn.GetLSCard("cloudtrooper");
        var driver = scn.GetLSCard("driver");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, vader);
        scn.BoardAsPilot(card, driver);
        scn.BoardAsPassenger(card, cloudtrooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(card);
        scn.LSChooseAction("Jump off");
        scn.PassResponses("DISEMBARKING");
        scn.PassResponses("DISEMBARKED");
        scn.LSChooseAction("Jump off");
        scn.PassAllResponses();
        assertAtLocation(dsSite, driver, cloudtrooper);
        assertTrue(scn.GetLSLostPile().contains(card));
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site, false, null, false, 0, null, false);
    }
}
