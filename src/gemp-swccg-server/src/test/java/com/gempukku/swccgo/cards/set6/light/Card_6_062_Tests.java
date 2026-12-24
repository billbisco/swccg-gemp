package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Choke */
public class Card_6_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("choke", "6_62");
                    put("talz", "1_31"); // Talz
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("fett", "5_91"); // Boba Fett
                    put("klaatu", "6_112"); // Klaatu
                    put("guard", "6_130"); // Weequay Guard
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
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
    public void ChokeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("choke").getBlueprint();
        
        assertEquals("Choke", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ChokeCancelsGameTextOfOneUniqueAlienForRemainderOfTurnDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: unique aliens only
        //test2: until end of turn
        var choke = scn.GetLSCard("choke");
        var klaatu = scn.GetDSCard("klaatu");
        var guard = scn.GetDSCard("guard");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(choke);
        scn.MoveCardsToLocation(dstart, klaatu, guard, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(choke);
        assertTrue(scn.LSHasCardChoiceAvailable(klaatu)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(guard, vader));
        scn.LSChooseCard(klaatu);
        scn.PassAllResponses();
        assertTrue(klaatu.isGameTextCanceled());
        assertInZone(Zone.LOST_PILE, choke);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertFalse(klaatu.isGameTextCanceled()); //test2
    }

    @Test
    public void ChokeMayNotBePlayedDuringYourDeployPhase() {
        var scn = GetScenario();
        var choke = scn.GetLSCard("choke");
        var klaatu = scn.GetDSCard("klaatu");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(choke);
        scn.MoveCardsToLocation(dstart, klaatu);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(choke));
    }

    /** Dark Side battles at the Marketplace with a battle destiny of 6; Light Side forfeits the character. */
    private void ForfeitsToAttrition(VirtualTableScenario scn, PhysicalCardImpl forfeited) {
        var choke = scn.GetLSCard("choke");
        var talz = scn.GetLSCard("talz");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var motti = scn.GetDSCard("motti");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(choke);
        scn.MoveCardsToLocation(dstart, motti, storm, talz, trooper, trooper2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(6);
        scn.SkipToDamageSegment(true);
        assertEquals(6, scn.GetUnpaidLSAttrition());
        scn.LSChooseCard(forfeited);
    }

    @Test
    public void ChokeCancelsAllRemainingAttritionIfYouJustForfeitedAnAlien() {
        var scn = GetScenario();
        var choke = scn.GetLSCard("choke");
        var talz = scn.GetLSCard("talz");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        ForfeitsToAttrition(scn, talz);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(choke)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetUnpaidLSAttrition() > 0);
        scn.LSPlayCard(choke);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSAttritionPayment());
        assertInZone(Zone.LOST_PILE, choke, talz);
        assertAtLocation(dstart, trooper, trooper2);
    }

    @Test
    public void ChokeMayNotCancelAttritionAfterForfeitingARebel() {
        var scn = GetScenario();
        var choke = scn.GetLSCard("choke");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        ForfeitsToAttrition(scn, trooper);
        while (!(scn.AwaitingLSAttritionPayment())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(choke));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
