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

public class Card_12_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bendon", "12_32");
                    put("amidala", "12_22");
                    put("guard", "12_3");
                }},
                new HashMap<>() {{
                    put("little", "12_151");
                    put("aks", "12_97");
                    put("senate", "12_167");
                    put("vader", "1_168");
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
    public void LittleRealPowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("little").getBlueprint();

        assertEquals("Little Real Power", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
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
    public void LittleRealPowerCancelsGameTextAndResetsPoliticsForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a character with politics
        //test2: politics 0, game text canceled, until the end of the turn
        var bendon = scn.GetLSCard("bendon");
        var guard = scn.GetLSCard("guard");
        var little = scn.GetDSCard("little");
        var aks = scn.GetDSCard("aks");
        var senate = scn.GetDSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToDSHand(little);
        scn.MoveCardsToLocation(senate, bendon, guard, aks);
        scn.SkipToPhase(Phase.CONTROL);
        int politics = Politics(scn, bendon);
        assertTrue(politics > 0);
        scn.DSPlayCard(little);
        assertEquals(1, scn.DSGetCardChoiceCount()); //test1
        scn.DSChooseCard(bendon);
        scn.PassAllResponses();
        assertEquals(0, Politics(scn, bendon)); //test2
        assertTrue(bendon.isGameTextCanceled());
        assertInZone(Zone.LOST_PILE, little);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(politics, Politics(scn, bendon));
        assertFalse(bendon.isGameTextCanceled());
    }

    @Test
    public void LittleRealPowerMayAlsoBePlayedDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var bendon = scn.GetLSCard("bendon");
        var little = scn.GetDSCard("little");
        var aks = scn.GetDSCard("aks");
        var senate = scn.GetDSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToDSHand(little);
        scn.MoveCardsToLocation(senate, bendon, aks);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(little));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(little));
    }

    @Test
    public void LittleRealPowerRequiresYourSenatorAtGalacticSenate() {
        var scn = GetScenario();
        var bendon = scn.GetLSCard("bendon");
        var amidala = scn.GetLSCard("amidala");
        var little = scn.GetDSCard("little");
        var aks = scn.GetDSCard("aks");
        var senate = scn.GetDSCard("senate");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToDSHand(little);
        scn.MoveCardsToLocation(senate, bendon, vader);
        scn.MoveCardsToLocation(dsLocation, amidala, aks);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(little));
    }
}
