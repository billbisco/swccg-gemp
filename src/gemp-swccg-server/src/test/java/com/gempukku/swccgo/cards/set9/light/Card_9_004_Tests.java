package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "9_4");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("red3", "1_145");
                    put("xwing", "1_146");
                    put("biggs", "1_3");
                    put("leader", "103_1");
                    put("bay", "1_129");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IllTakeTheLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("I'll Take The Leader", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void IllTakeTheLeaderUniqueStarfightersWithoutPermanentPilotsGainImmunity() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var red3 = scn.GetLSCard("red3");
        var xwing = scn.GetLSCard("xwing");
        var leader = scn.GetLSCard("leader");

        //test1: unique without permanent pilot
        //test2: already immune adds 2
        //test3: not unique, or with permanent pilot
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon, red3, xwing, leader);
        scn.BoardAsPilot(falcon, han);
        assertEquals(0, Immunity(scn, red3), scn.epsilon);
        assertEquals(5, Immunity(scn, falcon), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(order);
        assertEquals(4, Immunity(scn, red3), scn.epsilon); //test1
        assertEquals(7, Immunity(scn, falcon), scn.epsilon); //test2
        assertEquals(0, Immunity(scn, xwing), scn.epsilon); //test3
        assertEquals(0, Immunity(scn, leader), scn.epsilon);
    }

    @Test
    public void IllTakeTheLeaderStarshipsOfBothPlayersWithoutPilotCharactersLoseTwoPower() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var red3 = scn.GetLSCard("red3");
        var biggs = scn.GetLSCard("biggs");
        var leader = scn.GetLSCard("leader");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");

        //test1: permanent pilots are not characters aboard
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, red3, leader, destroyer);
        scn.BoardAsPilot(red3, biggs);
        int piloted = scn.GetPower(red3);
        int leaderPower = scn.GetPower(leader);
        int destroyerPower = scn.GetPower(destroyer);
        scn.MoveCardsToLSSideOfTable(order);
        assertEquals(piloted, scn.GetPower(red3));
        assertEquals(leaderPower - 2, scn.GetPower(leader)); //test1
        assertEquals(destroyerPower - 2, scn.GetPower(destroyer));
    }

    @Test
    public void IllTakeTheLeaderForceDrainPlusOneAtDockingBayRelatedToOccupiedSystem() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var bay = scn.GetLSCard("bay");
        var tatooine = scn.GetLSCard("tatooine");
        var leader = scn.GetLSCard("leader");
        var luke = scn.GetLSCard("luke");

        //test1: no bonus without occupying the related system
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSSideOfTable(order);
        scn.MoveCardsToLocation(bay, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        float base = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), bay, VirtualTableScenario.LS);
        scn.MoveCardsToLocation(tatooine, leader);
        assertEquals(base + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), bay, VirtualTableScenario.LS), scn.epsilon); //test1
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(bay);
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + (int) base + 1, scn.GetDSLostPileCount());
    }

    private void LoseXWingAtTatooine(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.DSPass();
    }

    @Test
    public void IllTakeTheLeaderRelocatesJustLostStarfighterToRelatedDockingBay() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        LoseXWingAtTatooine(scn);
        scn.LSUseCardAction(order);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();

        assertAtLocation(bay, xwing);
    }

    @Test
    public void IllTakeTheLeaderRelocationIsOptional() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        LoseXWingAtTatooine(scn);
        assertTrue(scn.LSCardActionAvailable(order));
        scn.LSPass();

        assertInZone(Zone.TOP_OF_LOST_PILE, xwing);
    }
}
