package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lose", "11_35");
                    put("luke", "1_19");
                    put("top", "1_28");
                }},
                new HashMap<>() {{
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("st1", "1_180");
                    put("st2", "1_180");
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
    public void EventuallyYoullLoseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lose").getBlueprint();

        assertEquals("Eventually You'll Lose", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EventuallyYoullLoseUsedPlacesTopCardOfYourUsedPileOnReserveDeckWhenBattleWasJustInitiated() {
        var scn = GetScenario();
        var lose = scn.GetLSCard("lose");
        var luke = scn.GetLSCard("luke");
        var top = scn.GetLSCard("top");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.MoveCardsToLSHand(lose);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1), top);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        assertTrue(Offered(scn, VirtualTableScenario.LS, lose));
        scn.LSPlayUsedInterrupt(lose);
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfLSReserveDeck());
        assertInZone(Zone.TOP_OF_USED_PILE, lose);
    }

    @Test
    public void EventuallyYoullLoseLostRevealsOpponentsHandAndCardsTheyHaveThreeOrMoreOfAreLost() {
        var scn = GetScenario();
        var lose = scn.GetLSCard("lose");
        var jawa1 = scn.GetDSCard("jawa1");
        var jawa2 = scn.GetDSCard("jawa2");
        var jawa3 = scn.GetDSCard("jawa3");
        var st1 = scn.GetDSCard("st1");
        var st2 = scn.GetDSCard("st2");
        var vader = scn.GetDSCard("vader");
        //test1: 3 Jawas are lost
        //test2: 2 pilots and Vader stay
        //test3: 3 Force
        scn.StartGame();
        scn.MoveCardsToLSHand(lose);
        scn.MoveCardsToDSHand(jawa1, jawa2, jawa3, st1, st2, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(lose);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(jawa1);
        scn.DSChooseCard(jawa2);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().containsAll(java.util.List.of(jawa1, jawa2, jawa3))); //test1
        assertInHand(st1, st2, vader); //test2
        assertEquals(3, force - scn.GetLSForcePileCount()); //test3
    }

    @Test
    public void EventuallyYoullLoseLostNeedsThreeForce() {
        var scn = GetScenario();
        var lose = scn.GetLSCard("lose");
        var jawa1 = scn.GetDSCard("jawa1");
        var jawa2 = scn.GetDSCard("jawa2");
        var jawa3 = scn.GetDSCard("jawa3");

        scn.StartGame();
        scn.MoveCardsToLSHand(lose);
        scn.MoveCardsToDSHand(jawa1, jawa2, jawa3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(lose));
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
