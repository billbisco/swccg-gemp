package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("taria", "12_27");
                    put("amidala", "12_22");
                    put("yarua", "12_34");
                    put("senate", "12_75");
                }},
                new HashMap<>() {{
                    put("payroll", "12_156");
                    put("taa", "12_113");
                    put("moe", "12_97");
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
    public void OnThePayrollOfTheTradeFederationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("payroll").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Politics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card);
    }

    @Test
    public void OnThePayrollOfTheTradeFederationMovesTargetsPoliticsToYourSenatorForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only the opponent's characters with a matching agenda, senator or not
        //test2: your senator with that agenda gains the target's 3 politics and the target has none
        //test3: until the end of the turn
        var taria = scn.GetLSCard("taria");
        var amidala = scn.GetLSCard("amidala");
        var yarua = scn.GetLSCard("yarua");
        var senate = scn.GetLSCard("senate");
        var payroll = scn.GetDSCard("payroll");
        var taa = scn.GetDSCard("taa");
        var moe = scn.GetDSCard("moe");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, taria, amidala, yarua, taa, moe);
        scn.MoveCardsToDSHand(payroll);
        assertEquals(3, Politics(scn, taria), scn.epsilon);
        assertEquals(2, Politics(scn, taa), scn.epsilon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(payroll);
        assertTrue(scn.DSHasCardChoicesAvailable(taria, yarua)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(amidala));
        scn.DSChooseCard(taria);
        assertTrue(scn.DSHasCardChoiceAvailable(taa));
        assertFalse(scn.DSHasCardChoiceAvailable(moe));
        scn.DSChooseCard(taa);
        scn.PassAllResponses();
        assertEquals(2 + 3, Politics(scn, taa), scn.epsilon); //test2
        assertEquals(0, Politics(scn, taria), scn.epsilon);
        assertEquals(2, Politics(scn, yarua), scn.epsilon);
        assertInZone(Zone.USED_PILE, payroll);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(5, Politics(scn, taa), scn.epsilon);
        scn.SkipToLSTurn();
        assertEquals(2, Politics(scn, taa), scn.epsilon); //test3
        assertEquals(3, Politics(scn, taria), scn.epsilon);
    }

    private void CheckCannotPlay(VirtualTableScenario scn) {
        var payroll = scn.GetDSCard("payroll");
        scn.MoveCardsToDSHand(payroll);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(payroll));
    }

    @Test
    public void OnThePayrollOfTheTradeFederationCannotBePlayedWithoutMatchingAgendaAtSenate() {
        var scn = GetScenario();
        var taria = scn.GetLSCard("taria");
        var senate = scn.GetLSCard("senate");
        var taa = scn.GetDSCard("taa");
        var moe = scn.GetDSCard("moe");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, taria, moe);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), taa);
        CheckCannotPlay(scn);
    }

    @Test
    public void OnThePayrollOfTheTradeFederationCannotTargetCharacterAwayFromSenate() {
        var scn = GetScenario();
        var taria = scn.GetLSCard("taria");
        var senate = scn.GetLSCard("senate");
        var taa = scn.GetDSCard("taa");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, taa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), taria);
        CheckCannotPlay(scn);
    }

    @Test
    public void OnThePayrollOfTheTradeFederationCannotTargetCharacterAtOtherSiteWithYourSenator() {
        var scn = GetScenario();
        var taria = scn.GetLSCard("taria");
        var senate = scn.GetLSCard("senate");
        var taa = scn.GetDSCard("taa");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), taa, taria);
        CheckCannotPlay(scn);
    }
}
