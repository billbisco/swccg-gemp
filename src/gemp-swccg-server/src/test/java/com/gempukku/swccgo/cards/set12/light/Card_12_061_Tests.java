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

public class Card_12_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("might", "12_61");
                    put("bendon", "12_32");
                    put("yarua", "12_34");
                    put("ryyder", "12_8");
                    put("sache", "12_26");
                    put("senate", "12_75");
                    put("guard", "12_3");
                    put("mas", "12_15");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("tikkes", "12_122");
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
    public void MightOfTheRepublicStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("might").getBlueprint();

        assertEquals("Might Of The Republic", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Two of your senators, Sache and an opposing senator are at the Galactic Senate, a third senator is elsewhere. */
    private void Retrieve(VirtualTableScenario scn) {
        var might = scn.GetLSCard("might");
        var bendon = scn.GetLSCard("bendon");
        var yarua = scn.GetLSCard("yarua");
        var ryyder = scn.GetLSCard("ryyder");
        var sache = scn.GetLSCard("sache");
        var senate = scn.GetLSCard("senate");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var tikkes = scn.GetDSCard("tikkes");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, bendon, yarua, sache, tikkes);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ryyder, vader);
        scn.MoveCardsToLSHand(might);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(might, "Retrieve 2 Force");
        assertFalse(scn.DSCardPlayAvailable(sense));
        scn.PassAllResponses();
    }

    @Test
    public void MightOfTheRepublicRetrievesOneForceForEachOfYourSenatorsAtGalacticSenateAndIsImmuneToSense() {
        var scn = GetScenario();
        var might = scn.GetLSCard("might");

        Retrieve(scn);
        assertEquals(6 - 2, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, might);
    }

    @Test
    public void MightOfTheRepublicRetrievesForceOnlyOncePerGame() {
        var scn = GetScenario();
        var might = scn.GetLSCard("might");

        Retrieve(scn);
        scn.MoveCardsToLSHand(might);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(might, "Take card into hand"));
        assertFalse(scn.LSCardPlayAvailable(might, "Retrieve"));
    }

    @Test
    public void MightOfTheRepublicTakesSenatorCoruscantGuardOrMasAmeddaIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var might = scn.GetLSCard("might");
        var bendon = scn.GetLSCard("bendon");
        var sache = scn.GetLSCard("sache");
        var guard = scn.GetLSCard("guard");
        var mas = scn.GetLSCard("mas");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        //test1: a senator, a Coruscant Guard or Mas Amedda
        //test2: no other Republic character
        //test3: this function can be canceled by Sense
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(might);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToBottomOfLSReserveDeck(bendon, guard, mas, sache);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(might, "Take card into hand");
        assertTrue(scn.DSCardPlayAvailable(sense)); //test3
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, bendon)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, guard));
        assertTrue(Selectable(scn, VirtualTableScenario.LS, mas));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, sache)); //test2
        scn.LSChooseCard(mas);
        scn.PassAllResponses();
        assertInHand(mas);
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
