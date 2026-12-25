package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Eventually You'll Lose */
public class Card_221_059_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_59"); // Eventually You'll Lose
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("hut", "217_47"); // Tatooine: Skywalker Hut
                    put("jarjar", "11_4"); // Jar Jar Binks
                    put("padme", "11_8"); // Padme Naberrie
                    put("luke", "1_19"); // Luke Skywalker
                    put("anakin", "221_46"); // Anakin Skywalker, Junkyard Slave
                }},
                new HashMap<>() {{
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EventuallyYoullLoseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Eventually You'll Lose", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_21);
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EventuallyYoullLoseMayNotTakeCardIntoHandWithoutPodraceArenaOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void EventuallyYoullLoseTakesSkywalkerHutAmidalaOrJarJarIntoHandWithPodraceArenaOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("jarjar"), scn.GetLSCard("padme"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("hut"));
    }

    /** Light Side has Anakin at the Cantina, which has two Dark Side icons, and the given player won a Podrace. */
    private void SkipToControlPhase(VirtualTableScenario scn, String winner) {
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("anakin"), scn.GetLSCard("luke"));
        scn.gameState().setPodraceWinner(winner);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    @Test
    public void EventuallyYoullLoseMakesOpponentLoseOneForceForEachDarkSideIconAtAnakinsSiteAfterWinningPodrace() {
        var scn = GetScenario();
        scn.StartGame();
        SkipToControlPhase(scn, scn.LS);
        scn.LSPlayCard(scn.GetLSCard("card"), "Make opponent lose Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void EventuallyYoullLoseMayNotMakeOpponentLoseForceWithoutWinningPodrace() {
        var scn = GetScenario();
        scn.StartGame();
        SkipToControlPhase(scn, scn.DS);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
