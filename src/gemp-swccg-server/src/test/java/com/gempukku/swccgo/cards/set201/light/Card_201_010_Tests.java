package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_010_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("plan", "14_52"); // We Have A Plan
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("longway", "201_10");
                    put("wokling", "8_42"); // Wokling
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("ewok", "8_24"); // Romba
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("naboo", "12_78"); // Naboo ([Episode I] system)
                    put("yavin", "1_135"); // Yavin 4 (not [Episode I])
                    put("panaka", "14_23"); // Panaka, Protector Of The Queen ([Theed Palace] leader)
                    put("panaka2", "14_16"); // Lieutenant Chamberlyn ([Theed Palace] leader)
                    put("jannick", "14_14"); // Jerus Jannick ([Theed Palace], not a leader)
                    put("leia", "1_17"); // Leia Organa (a leader, not [Theed Palace])
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WellTakeTheLongWayStatsAreCorrect() {
        /**
         * Title: We'll Take The Long Way
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("longway").getBlueprint();

        assertEquals("We'll Take The Long Way", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithPlan() {
        var scn = Start();
        scn.GetLSCard("plan").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("plan"));
        return scn;
    }

    @Test
    public void WellTakeTheLongWayDeploysOnTableOnlyIfWeHaveAPlanOnTable() {
        for (boolean plan : new boolean[]{true, false}) {
            var scn = plan ? StartWithPlan() : Start();
            scn.MoveCardsToLSHand(scn.GetLSCard("longway"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(plan, scn.LSDeployAvailable(scn.GetLSCard("longway")));
            if (plan) {
                scn.LSDeployCard(scn.GetLSCard("longway"));
                scn.PassAllResponses();
                assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("longway"));
            }
        }
    }

    private VirtualTableScenario ReadyToDeployWokling(boolean effectOnTable) {
        var scn = StartWithPlan();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("ewok"));
        scn.MoveCardsToLSHand(scn.GetLSCard("longway"), scn.GetLSCard("wokling"));
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("longway"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("wokling"));
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WellTakeTheLongWayCancelsWoklingOnTable() {
        var scn = ReadyToDeployWokling(false);
        assertTrue(scn.GetLSCard("wokling").getZone().isInPlay());
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("longway"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("wokling"));
    }

    @Test
    public void WellTakeTheLongWayCancelsWoklingWhenDeployed() {
        var scn = ReadyToDeployWokling(true);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("wokling"));
    }

    private boolean MayDeployToThroneRoom(boolean effect, String occupant) {
        var scn = StartWithPlan();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        if (effect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("longway"));
        if (occupant != null) scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard(occupant));
        scn.MoveCardsToLSHand(scn.GetLSCard("panaka2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("panaka2"));
        return scn.LSHasCardChoiceAvailable(scn.GetLSCard("throne"));
    }

    @Test
    public void WellTakeTheLongWayIgnoresObjectivesLocationRestrictionsWhileYouOccupyThroneRoom() {
        assertTrue(MayDeployToThroneRoom(true, "panaka"));
        assertFalse(MayDeployToThroneRoom(true, null));
        assertFalse(MayDeployToThroneRoom(false, "panaka"));
    }

    private VirtualTableScenario Upload() {
        var scn = StartWithPlan();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("longway"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("naboo"), scn.GetLSCard("yavin"), scn.GetLSCard("panaka"), scn.GetLSCard("jannick"), scn.GetLSCard("leia"));
        scn.LSUseCardAction(scn.GetLSCard("longway"), "Take cards into hand");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WellTakeTheLongWayTakesEpisodeISystemAndTheedPalaceLeaderIntoHandOncePerGame() {
        //test1: only such cards; test2: both; test3: once per game
        var scn = Upload();
        assertTrue(LSMayChoose(scn, "naboo")); //test1
        assertTrue(LSMayChoose(scn, "panaka"));
        assertTrue(LSOnlySees(scn, "yavin"));
        assertTrue(LSOnlySees(scn, "jannick"));
        assertTrue(LSOnlySees(scn, "leia"));
        scn.LSChooseCards(scn.GetLSCard("naboo"), scn.GetLSCard("panaka"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("naboo"), scn.GetLSCard("panaka")); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("longway"), "Take cards into hand")); //test3
    }

    @Test
    public void WellTakeTheLongWayMayTakeOnlyOneOfTheTwo() {
        var scn = Upload();
        scn.LSChooseCards(scn.GetLSCard("panaka"));
        scn.LSChooseCards(scn.GetLSCard("panaka")); //the same selection again means done
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("panaka"));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("naboo"));
    }

    @Test
    public void WellTakeTheLongWayIsImmuneToAlter() {
        var scn = StartWithPlan();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("longway"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }
}
