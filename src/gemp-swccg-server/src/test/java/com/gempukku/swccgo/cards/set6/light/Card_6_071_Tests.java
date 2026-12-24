package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Mandalorian Mishap */
public class Card_6_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mandalorianMishap", "6_71");
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("trooper3", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("fett", "5_91"); // Boba Fett
                    put("motti", "1_164"); // Admiral Motti
                    put("jetpack", "6_140"); // Jet Pack
                    put("repeater", "1_320"); // Light Repeating Blaster Rifle
                    put("rifle", "1_312"); // Blaster Rifle
                    put("storm", "1_194"); // Stormtrooper
                    put("klaatu", "6_112"); // Klaatu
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
    public void MandalorianMishapStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mandalorianMishap").getBlueprint();
        
        assertEquals("Mandalorian Mishap", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Boba Fett and Admiral Motti battle Rebel Troopers; Dark Side draws a battle destiny of 5, then Light Side plays the Interrupt with a destiny draw. Returns Dark Side's total power before that. */
    private int PlayAfterAttritionIsCalculated(VirtualTableScenario scn, int destiny) {
        var mandalorianMishap = scn.GetLSCard("mandalorianMishap");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var fett = scn.GetDSCard("fett");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(mandalorianMishap);
        scn.MoveCardsToLocation(dstart, fett, motti, trooper, trooper2, trooper3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseYes();
        while (scn.LSGetDecision() == null || !scn.LSCardPlayAvailable(mandalorianMishap)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(destiny);
        int power = scn.GetDSTotalPower();
        scn.LSPlayCard(mandalorianMishap);
        scn.PassAllResponses();
        return power;
    }

    @Test
    public void MandalorianMishapSubtractsDestinyFromOpponentsAttritionAndTotalPowerIfBobaFettIsDefending() {
        var scn = GetScenario();
        //test1: attrition 5 - 3
        //test2: battle damage: total power - 3 against 3
        //test3: Used Interrupt
        var mandalorianMishap = scn.GetLSCard("mandalorianMishap");
        scn.StartGame();
        int power = PlayAfterAttritionIsCalculated(scn, 3);
        assertEquals(5 - 3, scn.GetUnpaidLSAttrition()); //test1
        assertEquals(power - 3 - 3, scn.GetUnpaidLSBattleDamage()); //test2
        assertInZone(Zone.USED_PILE, mandalorianMishap); //test3
    }

    @Test
    public void MandalorianMishapCannotReduceAttritionBelowZero() {
        var scn = GetScenario();
        scn.StartGame();
        int power = PlayAfterAttritionIsCalculated(scn, 7);
        assertEquals(0, scn.GetUnpaidLSAttrition());
        assertEquals(power - 7 - 3, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void MandalorianMishapMayNotReduceAttritionWhenBobaFettIsNotDefending() {
        var scn = GetScenario();
        var mandalorianMishap = scn.GetLSCard("mandalorianMishap");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var fett = scn.GetDSCard("fett");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(mandalorianMishap);
        scn.MoveCardsToLocation(dstart, fett, motti, trooper, trooper2, trooper3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseYes();
        while (!scn.AwaitingLSAttritionPayment() && !scn.AwaitingDSDamageSegmentActions() && !scn.AwaitingLSDamageSegmentActions()) {
            assertFalse(scn.LSGetDecision() != null && scn.LSCardPlayAvailable(mandalorianMishap));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(mandalorianMishap);
    }

    @Test
    public void MandalorianMishapCancelsGameTextOfJetPackOrWeaponThatMayFireRepeatedlyForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only Jet Pack and the repeating weapon may be chosen
        //test2: canceled until end of turn
        var mandalorianMishap = scn.GetLSCard("mandalorianMishap");
        var jetpack = scn.GetDSCard("jetpack");
        var repeater = scn.GetDSCard("repeater");
        var rifle = scn.GetDSCard("rifle");
        var storm = scn.GetDSCard("storm");
        var klaatu = scn.GetDSCard("klaatu");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(mandalorianMishap);
        scn.MoveCardsToLocation(dstart, storm, klaatu);
        scn.AttachCardsTo(klaatu, repeater, jetpack);
        scn.AttachCardsTo(storm, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(mandalorianMishap, "Cancel game text");
        assertTrue(scn.LSHasCardChoicesAvailable(jetpack, repeater)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(rifle));
        scn.LSChooseCard(jetpack);
        scn.PassAllResponses();
        assertTrue(jetpack.isGameTextCanceled()); //test2
        assertFalse(repeater.isGameTextCanceled());
        assertInZone(Zone.USED_PILE, mandalorianMishap);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertFalse(jetpack.isGameTextCanceled());
    }
}
