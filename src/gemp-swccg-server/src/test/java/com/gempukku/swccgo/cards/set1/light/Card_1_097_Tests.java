package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("transport", "1_97");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("leader", "1_19");
                }},
                new HashMap<>() {{
                    put("opposing", "1_194");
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
    public void NabrunLeidsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("transport").getBlueprint();

        assertEquals("Nabrun Leids", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void NabrunLeidsUsesDestinyInForceToRelocateChosenCharacters() {
        var scn = GetScenario();
        var transport = scn.GetLSCard("transport");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var leader = scn.GetLSCard("leader");
        var opposing = scn.GetDSCard("opposing");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, trooper2, leader, opposing);
        scn.MoveCardsToLSHand(transport);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(transport);
        scn.LSChooseCard(dsSite);
        scn.LSChooseCard(lsSite);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2, leader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(opposing));
        scn.LSChooseCards(trooper, leader);
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to use 3 Force");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(lsSite, trooper, leader);
        assertAtLocation(dsSite, trooper2);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, transport);
    }

    @Test
    public void NabrunLeidsIsLostIfYouChooseNotToPay() {
        var scn = GetScenario();
        var transport = scn.GetLSCard("transport");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var leader = scn.GetLSCard("leader");
        var opposing = scn.GetDSCard("opposing");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, trooper2, leader, opposing);
        scn.MoveCardsToLSHand(transport);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(transport);
        scn.LSChooseCard(dsSite);
        scn.LSChooseCard(lsSite);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2, leader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(opposing));
        scn.LSChooseCards(trooper, leader);
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to use 3 Force");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper, leader);
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, transport);
    }

    @Test
    public void NabrunLeidsIsLostIfYouCannotPay() {
        var scn = GetScenario();
        var transport = scn.GetLSCard("transport");
        var trooper = scn.GetLSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLSHand(transport);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(transport);
        scn.LSChooseCard(dsSite);
        scn.LSChooseCard(lsSite);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper);
        assertEquals(1, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, transport);
    }

    @Test
    public void NabrunLeidsMayBePlayedDuringOpponentsTurnButNotDuringBattle() {
        var scn = GetScenario();
        var transport = scn.GetLSCard("transport");
        var trooper = scn.GetLSCard("trooper");
        var opposing = scn.GetDSCard("opposing");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, opposing);
        scn.MoveCardsToLSHand(transport);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(transport));
        scn.LSPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(transport));
    }
}
