package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("facilities", "7_58");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vsd", "2_155");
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
    public void DockingAndRepairFacilitiesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("facilities").getBlueprint();

        assertEquals("Docking And Repair Facilities", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DockingAndRepairFacilitiesDeploysForFourForce() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");

        scn.StartGame();
        scn.MoveCardsToLSHand(facilities);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(facilities);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, facilities);
        assertEquals(4, force - scn.GetLSForcePileCount());
    }

    /** The starfighter is forfeited in battle; stops when Light Side may respond, returns whether it may. */
    private boolean LoseStarfighter(VirtualTableScenario scn, PhysicalCardImpl lost) {
        var facilities = scn.GetLSCard("facilities");
        var tatooine = scn.GetLSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, lost, vsd);
        scn.MoveCardsToLSSideOfTable(facilities);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(lost);
        return Offered(scn, VirtualTableScenario.LS, facilities);
    }

    @Test
    public void DockingAndRepairFacilitiesStarshipYouJustLostMayBePlacedHereAndTakenIntoHandForItsDeployCost() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var xwing = scn.GetLSCard("xwing");
        //test1: placed here
        //test2: X = 2 Force
        //test3: only during your deploy phase
        assertTrue(LoseStarfighter(scn, xwing));
        scn.LSUseCardAction(facilities);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(facilities, xwing)); //test1
        scn.PassAllResponses();
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(facilities)); //test3
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(facilities, "Take starship into hand");
        scn.PassAllResponses();
        assertInHand(xwing);
        assertEquals(2, force - scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void DockingAndRepairFacilitiesMayDeclineToPlaceStarshipHere() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");

        assertTrue(LoseStarfighter(scn, xwing));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);
    }

    @Test
    public void DockingAndRepairFacilitiesHoldsOnlyOneStarship() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var tatooine = scn.GetLSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");

        scn.StartGame();
        scn.StackCardsOn(facilities, ywing);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing, vsd);
        scn.MoveCardsToLSSideOfTable(facilities);
        scn.StackCardsOn(facilities, ywing);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(xwing);
        assertFalse(Offered(scn, VirtualTableScenario.LS, facilities));
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);
    }

    @Test
    public void DockingAndRepairFacilitiesDoesNotHoldOpponentsStarship() {
        var scn = GetScenario();
        var facilities = scn.GetLSCard("facilities");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var tatooine = scn.GetLSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing, ywing, tie);
        scn.MoveCardsToLSSideOfTable(facilities);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(tie);
        assertFalse(Offered(scn, VirtualTableScenario.LS, facilities));
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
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
