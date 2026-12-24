package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stay", "12_70");
                    put("amidala", "12_22");
                    put("guard", "12_3");
                    put("senate", "12_75");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("aks", "12_97");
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
    public void StayHereWhereItsSafeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("stay").getBlueprint();

        assertEquals("Stay Here, Where It's Safe", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int Politics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Math.round(scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card));
    }

    @Test
    public void StayHereWhereItsSafeAddsDestinyToPowerAndImmunityToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a character with a peace or order agenda
        //test2: power +4 and immune to attrition < 4, politics unchanged
        //test3: until the end of the turn
        var stay = scn.GetLSCard("stay");
        var amidala = scn.GetLSCard("amidala");
        var guard = scn.GetLSCard("guard");
        var aks = scn.GetDSCard("aks");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(stay);
        scn.MoveCardsToLocation(dsLocation, amidala, guard, aks);
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(amidala);
        int politics = Politics(scn, amidala);
        float immunity = scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), amidala);
        assertFalse(immunity >= 4);
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(stay);
        assertEquals(1, scn.LSGetCardChoiceCount()); //test1
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertEquals(power + 4, scn.GetPower(amidala)); //test2
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), amidala), scn.epsilon);
        assertEquals(politics, Politics(scn, amidala));
        assertInZone(Zone.USED_PILE, stay);
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(amidala)); //test3
        assertEquals(immunity, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), amidala), scn.epsilon);
    }

    @Test
    public void StayHereWhereItsSafeAddsDestinyToPoliticsAtGalacticSenate() {
        var scn = GetScenario();
        var stay = scn.GetLSCard("stay");
        var amidala = scn.GetLSCard("amidala");
        var senate = scn.GetLSCard("senate");

        scn.StartGame();
        scn.MoveCardsToLSHand(stay);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, amidala);
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(amidala);
        int politics = Politics(scn, amidala);
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(stay);
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertEquals(politics + 4, Politics(scn, amidala));
        assertEquals(power, scn.GetPower(amidala));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), amidala), scn.epsilon);
    }

    @Test
    public void StayHereWhereItsSafeIsImmuneToSense() {
        var scn = GetScenario();
        var stay = scn.GetLSCard("stay");
        var amidala = scn.GetLSCard("amidala");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(stay);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLocation(dsLocation, amidala, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(stay);
        scn.LSChooseCard(amidala);
        assertFalse(scn.DSCardPlayAvailable(sense));
    }
}
