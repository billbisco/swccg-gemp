package com.gempukku.swccgo.cards.set7.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jabba's Space Cruiser */
public class Card_7_304_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "7_304"); // Jabba's Space Cruiser
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("zuckuss", "4_107"); // Zuckuss
                    put("pilot", "1_180"); // Imperial Pilot
                    put("battery", "1_323"); // Turbolaser Battery
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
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
    public void JabbasSpaceCruiserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Space Cruiser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRUISER);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void JabbasSpaceCruiserDeploysToDockingBayAndTakesOffLikeStarfighter() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var tatooine = scn.GetDSCard("tatooine");
        var bay = scn.GetDSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        scn.DSDeployCard(card);
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, card);
        scn.BoardAsPilot(card, zuckuss);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(card, "Take off");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, card);
    }

    @Test
    public void JabbasSpaceCruiserHoldsTwoAlienPilotsAndSixPassengers() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var pilot = scn.GetDSCard("pilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToDSHand(zuckuss, pilot);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        assertEquals(6, scn.GetPassengerCapacity(card));
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(card, pilot));
        scn.LSPass();
        scn.DSDeployCard(zuckuss);
        scn.DSChooseCard(card);
        scn.DSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(card, zuckuss));
    }

    @Test
    public void JabbasSpaceCruiserTurbolaserBatteryDeploysAboardAsReact() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var zuckuss = scn.GetDSCard("zuckuss");
        var battery = scn.GetDSCard("battery");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, falcon);
        scn.BoardAsPilot(card, zuckuss);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToDSHand(battery);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(card, "react");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, battery));
    }

    @Test
    public void JabbasSpaceCruiserMovesForFreeAndIsImmuneToAttritionOnlyWithJabbaAboard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var jabba = scn.GetDSCard("jabba");
        var zuckuss = scn.GetDSCard("zuckuss");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(dsSite, card);
        scn.BoardAsPilot(card, zuckuss);
        assertFalse(scn.IsImmuneToAttrition(card));
        scn.BoardAsPassenger(card, jabba);
        assertTrue(scn.IsImmuneToAttrition(card));
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(card, tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, card);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void JabbasSpaceCruiserPaysToMoveWithoutJabbaAboard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(dsSite, card);
        scn.BoardAsPilot(card, zuckuss);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(card, tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, card);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
