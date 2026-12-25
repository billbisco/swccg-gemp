package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_243_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("opposing", "1_28");
                }},
                new HashMap<>() {{
                    put("transport", "1_243");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("leader", "1_168");
                }},
                10,
                10,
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
    public void ElisHelrotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("transport").getBlueprint();

        assertEquals("Elis Helrot", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ElisHelrotUsesDestinyInForceToRelocateChosenCharacters() {
        var scn = GetScenario();
        var opposing = scn.GetLSCard("opposing");
        var transport = scn.GetDSCard("transport");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var leader = scn.GetDSCard("leader");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, trooper2, leader, opposing);
        scn.MoveCardsToDSHand(transport);
        scn.EnsureDSForcePile(5);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(transport);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(lsSite);
        assertTrue(scn.DSHasCardChoicesAvailable(trooper, trooper2, leader));
        assertTrue(scn.DSHasCardChoiceNotAvailable(opposing));
        scn.DSChooseCards(trooper, leader);
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to use 3 Force");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(lsSite, trooper, leader);
        assertAtLocation(dsSite, trooper2);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, transport);
    }

    @Test
    public void ElisHelrotIsLostIfYouChooseNotToPay() {
        var scn = GetScenario();
        var opposing = scn.GetLSCard("opposing");
        var transport = scn.GetDSCard("transport");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var leader = scn.GetDSCard("leader");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, trooper2, leader, opposing);
        scn.MoveCardsToDSHand(transport);
        scn.EnsureDSForcePile(5);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(transport);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(lsSite);
        assertTrue(scn.DSHasCardChoicesAvailable(trooper, trooper2, leader));
        assertTrue(scn.DSHasCardChoiceNotAvailable(opposing));
        scn.DSChooseCards(trooper, leader);
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to use 3 Force");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper, leader);
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, transport);
    }

    @Test
    public void ElisHelrotIsLostIfYouCannotPay() {
        var scn = GetScenario();
        var transport = scn.GetDSCard("transport");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToDSHand(transport);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(transport);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(lsSite);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper);
        assertEquals(1, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, transport);
    }

    @Test
    public void ElisHelrotMayBePlayedDuringOpponentsTurnButNotDuringBattle() {
        var scn = GetScenario();
        var opposing = scn.GetLSCard("opposing");
        var transport = scn.GetDSCard("transport");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, opposing);
        scn.MoveCardsToDSHand(transport);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(transport));
        scn.DSPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(transport));
    }
}
