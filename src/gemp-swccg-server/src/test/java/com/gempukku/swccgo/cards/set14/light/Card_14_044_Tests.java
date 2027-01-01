package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("takethis", "14_44");
                    put("n1", "12_90");
                    put("torpedoes", "14_66");
                    put("bravo", "14_58");
                    put("naboo", "12_78");
                    put("luke", "1_19");
                    put("four", "1_71");
                    put("five", "2_53");
                    put("one", "1_28");
                }},
                new HashMap<>() {{
                    put("flagship", "14_114");
                    put("vsd", "2_155");
                    put("tie", "1_304");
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
    public void TakeThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("takethis").getBlueprint();

        assertEquals("Take This!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TakeThisDrawsThreeAndChoosesOneWhenAboutToDrawWeaponDestinyForProtonTorpedoes() {
        var scn = GetScenario();
        var takethis = scn.GetLSCard("takethis");
        var n1 = scn.GetLSCard("n1");
        var torpedoes = scn.GetLSCard("torpedoes");
        var naboo = scn.GetLSCard("naboo");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var one = scn.GetLSCard("one");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, n1, tie);
        scn.AttachCardsTo(n1, torpedoes);
        scn.MoveCardsToLSHand(takethis);
        scn.LSStartBattleAndSkipToWeaponsSegment(naboo);
        scn.MoveCardsToTopOfLSReserveDeck(four, five, one);
        scn.LSUseCardAction(torpedoes);
        scn.LSChooseCard(tie);
        assertTrue(Offered(scn, VirtualTableScenario.LS, takethis));
        scn.LSPlayCard(takethis);
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(five);
        scn.PassAllResponses();
        assertTrue(tie.isHit());
    }

    @Test
    public void TakeThisAddsTwoToAttemptsToBlowAwayBlockadeFlagshipForRestOfTurn() {
        var scn = GetScenario();
        var takethis = scn.GetLSCard("takethis");
        var naboo = scn.GetLSCard("naboo");
        var flagship = scn.GetDSCard("flagship");
        //test1: 2 for this turn
        //test2: nothing on the next turn
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship);
        scn.MoveCardsToLSHand(takethis);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(takethis, "Add 2 to attempts");
        scn.PassAllResponses();
        assertEquals(5 + 2, scn.game().getModifiersQuerying().getBlowAwayBlockadeFlagshipAttemptTotal(scn.gameState(), 5), scn.epsilon); //test1
        scn.SkipToDSTurn();
        assertEquals(5, scn.game().getModifiersQuerying().getBlowAwayBlockadeFlagshipAttemptTotal(scn.gameState(), 5), scn.epsilon); //test2
    }

    @Test
    public void TakeThisTakesProtonTorpedoesOrBravoFighterIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var takethis = scn.GetLSCard("takethis");
        var n1 = scn.GetLSCard("n1");
        var torpedoes = scn.GetLSCard("torpedoes");
        var bravo = scn.GetLSCard("bravo");
        var luke = scn.GetLSCard("luke");
        //test1: only those two
        scn.StartGame();
        scn.MoveCardsToLSHand(takethis);
        scn.MoveCardsToBottomOfLSReserveDeck(torpedoes, bravo, n1, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(takethis, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, torpedoes));
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(bravo);
        scn.PassAllResponses();
        assertInHand(bravo);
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

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
