package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_057_Tests {
    /** Mind What You Have Learned and the cards it deploys, Patience! among them. */
    private static final StartingSetup MIND_WHAT_YOU_HAVE_LEARNED = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "225_53"); // Mind What You Have Learned
                put("corridor", "225_40"); // Cloud City: Beldon's Corridor
                put("hut", "4_89"); // Dagobah: Yoda's Hut
                put("yoda", "4_2"); // Yoda
                put("disintegrations", "225_55"); // No Disintegrations!, [Cloud City]
                put("patience", "225_57"); // Patience!
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else
                    scn.PassResponses();
            }
        }
    };

    private static final StartingSetup JEDI_TESTS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("test1", "4_77"); // Great Warrior
                put("test2", "4_75"); // A Jedi's Strength
                put("test3", "4_76"); // Domain Of Evil
                put("test4", "4_79"); // Size Matters Not
                put("test5", "225_48"); // It Is The Future You See (V)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "4_1"); // Son Of Skywalker
                    put("corran", "10_5"); // Corran Horn, ability 4
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("fett", "15_157"); // Boba Fett
                    put("guard", "15_161"); // Emperor's Royal Guard
                }},
                20, 20,
                lightSideStart, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                JEDI_TESTS_OUTSIDE_DECK, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario GetStartedScenario() {
        var scn = GetScenario(MIND_WHAT_YOU_HAVE_LEARNED);
        scn.StartGame();
        return scn;
    }

    @Test
    public void PatienceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario(MIND_WHAT_YOU_HAVE_LEARNED);
        var card = scn.GetLSCard("patience").getBlueprint();
        assertEquals("Patience!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PatienceStacksFiveJediTestsFromOutsideTheGameFaceUp() {
        var scn = GetStartedScenario();
        var patience = scn.GetLSCard("patience");
        assertInZone(Zone.SIDE_OF_TABLE, patience);
        for (String name : new String[] {"test1", "test2", "test3", "test4", "test5"}) {
            assertTrue(scn.IsStackedOn(patience, scn.GetLSCard(name)));
            assertInZone(Zone.STACKED, scn.GetLSCard(name));
        }
    }

    /** May the first Jedi Test be deployed with Yoda and this character at Yoda's Hut? */
    private boolean MayDeployTestWithApprentice(VirtualTableScenario scn, String apprentice) {
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard(apprentice));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSCardPlayAvailable(scn.GetLSCard("test1"));
    }

    @Test
    public void PatienceLetsYouDeployJediTestFromHereWithLukeAsApprentice() {
        var scn = GetStartedScenario();
        var test = scn.GetLSCard("test1");
        assertTrue(MayDeployTestWithApprentice(scn, "luke"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("test2"))); // needs a completed Jedi Test #1
        scn.LSPlayCard(test);
        for (int i = 0; i < 5 && scn.LSAnyDecisionsAvailable() && !scn.AwaitingLSDeployPhaseActions(); ++i) {
            if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("hut")))
                scn.LSChooseCard(scn.GetLSCard("hut"));
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("yoda")))
                scn.LSChooseCard(scn.GetLSCard("yoda"));
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")))
                scn.LSChooseCard(scn.GetLSCard("luke"));
            else
                break;
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("hut"), test));
    }

    @Test
    public void PatienceAllowsNoApprenticeExceptLuke() {
        assertFalse(MayDeployTestWithApprentice(GetStartedScenario(), "corran"));
    }

    /** Marks this Jedi Test as deployed for Luke at Yoda's Hut, completed or not. */
    private void PlaceTest(VirtualTableScenario scn, String name, boolean completed) {
        var test = scn.GetLSCard(name);
        var luke = scn.GetLSCard("luke");
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("yoda"), Filters.sameCardId(scn.GetLSCard("yoda")));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        if (completed) {
            scn.MoveCardsToLSSideOfTable(test);
            test.setJediTestStatus(JediTestStatus.COMPLETED);
        }
        else
            scn.AttachCardsTo(scn.GetLSCard("hut"), test);
    }

    @Test
    public void PatienceSuspendsJediTestsWhileLukeIsNotOnTable() {
        var scn = GetStartedScenario();
        var test1 = scn.GetLSCard("test1");
        var test2 = scn.GetLSCard("test2");
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        PlaceTest(scn, "test1", true);
        PlaceTest(scn, "test2", false);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(test1.isSuspended());
        assertFalse(test2.isSuspended());
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.PassControlActions();
        scn.DSChooseAction("Suspend Great Warrior");
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(test1.isSuspended());
        assertTrue(test2.isSuspended());
        assertInZone(Zone.SIDE_OF_TABLE, test1);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("hut"), test2));
    }

    /** Dark Side drains at this site and Light Side pays; up to a choice by Light Side, if any. */
    private void DrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
    }

    @Test
    public void PatienceTurnsJediTestFaceDownOncePerTurnAfterForceDrainWithoutBattleground() {
        var scn = GetStartedScenario();
        //test1: you choose a face up Jedi Test here
        //test2: once per turn
        //test3: a face down Jedi Test may not be deployed from here
        var test1 = scn.GetLSCard("test1");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("fett"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.CONTROL);
        DrainAt(scn, scn.GetDSStartingLocation());
        assertTrue(scn.LSHasCardChoicesAvailable(test1, scn.GetLSCard("test5"))); //test1
        scn.LSChooseCard(test1);
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, test1); //test1
        scn.LSPass();
        DrainAt(scn, scn.GetDSCard("cantina"));
        assertTrue(scn.AwaitingLSControlPhaseActions()); //test2
        assertInZone(Zone.STACKED, scn.GetLSCard("test2"), scn.GetLSCard("test3"), scn.GetLSCard("test4"), scn.GetLSCard("test5")); //test2
        scn.MoveCardsToDSHand(scn.GetDSCard("fett"), scn.GetDSCard("guard"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(test1)); //test3
    }

    @Test
    public void PatienceDoesNotTurnJediTestFaceDownWhileYouOccupyBattleground() {
        var scn = GetStartedScenario();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("wedge"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.CONTROL);
        DrainAt(scn, scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertInZone(Zone.STACKED, scn.GetLSCard("test1"), scn.GetLSCard("test5"));
    }

    /** Is the completed third Jedi Test suspended in a battle at the Cantina with these Light Side characters? */
    private boolean IsThirdTestSuspendedInBattle(String... characters) {
        var scn = GetStartedScenario();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("luke"));
        for (String character : characters)
            scn.MoveCardsToLocation(cantina, scn.GetLSCard(character));
        PlaceTest(scn, "test3", true);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("fett"), scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.GetLSCard("test3").isSuspended());
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        return scn.GetLSCard("test3").isSuspended();
    }

    @Test
    public void PatienceSuspendsThirdJediTestDuringBattleUnlessLukeIsBattlingAlone() {
        assertFalse(IsThirdTestSuspendedInBattle("luke"));
        assertTrue(IsThirdTestSuspendedInBattle("luke", "wedge"));
        assertTrue(IsThirdTestSuspendedInBattle("wedge"));
    }

    @Test
    public void PatiencePlacesCompletedJediTestOnTable() {
        var scn = GetStartedScenario();
        var test5 = scn.GetLSCard("test5");
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        PlaceTest(scn, "test4", true);
        PlaceTest(scn, "test5", false);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateMaxForceAndPass();
        scn.LSUseCardAction(test5, "Attempt Jedi Test #5");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        for (int i = 0; i < 6 && !scn.LSDecisionAvailable("Choose destiny card to stack"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(JediTestStatus.COMPLETED, test5.getJediTestStatus());
        assertInZone(Zone.SIDE_OF_TABLE, test5);
    }
}
