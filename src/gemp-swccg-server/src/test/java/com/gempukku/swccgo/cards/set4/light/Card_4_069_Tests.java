package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("outmaneuver", "4_69");
                    put("collision", "1_74");
                    put("egregious", "4_50");
                    put("luke", "1_19");
                    put("xwing1", "1_146");
                    put("xwing2", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("vsd1", "2_155");
                    put("vsd2", "2_155");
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
    public void WeCanStillOutmaneuverThemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("outmaneuver").getBlueprint();

        assertEquals("We Can Still Outmaneuver Them", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WeCanStillOutmaneuverThemUsedTakesCollisionOrEgregiousPilotErrorIntoHand() {
        var scn = GetScenario();
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var collision = scn.GetLSCard("collision");
        var egregious = scn.GetLSCard("egregious");
        var luke = scn.GetLSCard("luke");
        //test1: only those two cards
        scn.StartGame();
        scn.MoveCardsToLSHand(outmaneuver);
        scn.MoveCardsToBottomOfLSReserveDeck(collision, egregious, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(outmaneuver);
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(collision, egregious));
        scn.LSChooseCard(egregious);
        scn.PassAllResponses();
        assertInHand(egregious);
        assertInZone(Zone.TOP_OF_USED_PILE, outmaneuver);
    }

    /** The given player initiates a battle at the Tatooine system. */
    private void Battle(VirtualTableScenario scn, String player, PhysicalCardImpl... cards) {
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, cards);
        scn.MoveCardsToLSHand(outmaneuver);
        if (player.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn(Phase.BATTLE);
        else scn.SkipToPhase(Phase.BATTLE);
        if (player.equals(VirtualTableScenario.LS)) scn.LSUseCardAction(tatooine, "Initiate battle");
        else scn.DSUseCardAction(tatooine, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void WeCanStillOutmaneuverThemLostAddsTwoBattleDestinyWhenOpponentInitiatesWithTwoCapitalStarshipsAgainstLoneStarfighter() {
        var scn = GetScenario();
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var xwing1 = scn.GetLSCard("xwing1");
        var vsd1 = scn.GetDSCard("vsd1");
        var vsd2 = scn.GetDSCard("vsd2");
        //test1: the X-wing alone would draw none
        Battle(scn, VirtualTableScenario.DS, xwing1, vsd1, vsd2);
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test1
        scn.LSPlayLostInterrupt(outmaneuver);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertEquals(0, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, outmaneuver);
    }

    @Test
    public void WeCanStillOutmaneuverThemLostNeedsTwoOpposingCapitalStarships() {
        var scn = GetScenario();
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var xwing1 = scn.GetLSCard("xwing1");
        var vsd1 = scn.GetDSCard("vsd1");
        var tie = scn.GetDSCard("tie");

        Battle(scn, VirtualTableScenario.DS, xwing1, vsd1, tie);
        assertFalse(Offered(scn, VirtualTableScenario.LS, outmaneuver));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void WeCanStillOutmaneuverThemLostNeedsLoneStarfighter() {
        var scn = GetScenario();
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var vsd1 = scn.GetDSCard("vsd1");
        var vsd2 = scn.GetDSCard("vsd2");

        Battle(scn, VirtualTableScenario.DS, xwing1, xwing2, vsd1, vsd2);
        assertFalse(Offered(scn, VirtualTableScenario.LS, outmaneuver));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void WeCanStillOutmaneuverThemLostIsNotPlayableWhenYouInitiate() {
        var scn = GetScenario();
        var outmaneuver = scn.GetLSCard("outmaneuver");
        var xwing1 = scn.GetLSCard("xwing1");
        var vsd1 = scn.GetDSCard("vsd1");
        var vsd2 = scn.GetDSCard("vsd2");

        Battle(scn, VirtualTableScenario.LS, xwing1, vsd1, vsd2);
        assertFalse(Offered(scn, VirtualTableScenario.LS, outmaneuver));
        assertTrue(scn.IsActiveBattle());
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
