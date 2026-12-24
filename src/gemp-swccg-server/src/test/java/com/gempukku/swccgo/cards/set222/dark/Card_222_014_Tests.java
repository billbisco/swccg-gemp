package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_222_014_Tests {
    /** The Objective and the cards it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "222_14"); // The Shield Will Be Down In Moments
                put("marker5", "3_148"); // Hoth: Ice Plains (5th Marker)
                put("marker4", "217_12"); // Hoth: North Ridge (4th Marker), [Set 17]
                put("marker1", "222_9"); // Hoth: Main Power Generators (1st Marker)
                put("prepare", "209_42"); // Prepare For A Surface Attack, [Set 9]
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.DSDecisionAvailable("On which side"))
                    scn.DSChoose("Left");
                else
                    scn.PassResponses();
            }
        }
    };

    /** Hoth: Main Power Generators (1st Marker) without the Objective. */
    private static final StartingSetup MAIN_POWER_GENERATORS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("starting-location", "12_176"); // Tatooine: Marketplace
                put("marker1", "222_9"); // Hoth: Main Power Generators (1st Marker)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("starting-location"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return GetScenario(OBJECTIVE);
    }

    private VirtualTableScenario GetScenario(StartingSetup darkSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("sensors", "13_17"); // Echo Base Sensors
                    put("leadership", "9_54"); // Rebel Leadership
                    put("doomed", "1_120"); // We're Doomed
                    put("dodonna", "1_10"); // General Dodonna
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("oldPrepare", "13_82"); // Prepare For A Surface Attack, not [Set 9]
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("hoth", "3_143"); // Hoth
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("target", "222_13"); // Target The Main Generator (V), fires at the start of the deploy phase
                    put("oldTarget", "3_115"); // Target The Main Generator, fires during the control phase
                    put("cannon", "222_3"); // AT-AT Cannon
                    put("blizzard2", "3_155"); // Blizzard 2, permanent pilot
                    put("walker", "3_157"); // Blizzard Walker, no permanent pilot
                    put("veers", "3_87"); // General Veers, leader
                    put("ozzel", "3_82"); // Admiral Ozzel, leader
                    put("thrawn", "10_40"); // Grand Admiral Thrawn, leader
                    put("snow", "3_91"); // Snowtrooper
                    put("snow2", "3_91"); // Snowtrooper
                    put("landing", "11_77"); // You May Start Your Landing
                    put("occupation", "7_237"); // Rebel Base Occupation
                    put("sunsdown", "1_230"); // Sunsdown
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, darkSideStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private void PlaceHothLocation(VirtualTableScenario scn, String name) {
        var site = scn.GetDSCard(name);
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Hoth", null).getFirst());
    }

    /** Blizzard 2 'blows away' Main Power Generators at the start of Dark Side's deploy phase. */
    private void Flip(VirtualTableScenario scn) {
        PlaceHothLocation(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard2"), scn.GetDSCard("cannon"));
        scn.AttachCardsTo(scn.GetDSCard("perimeter"), scn.GetDSCard("target"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.PassControlActions();
        scn.DSUseCardAction(scn.GetDSCard("target"));
        if (scn.DSDecisionAvailable("Choose AT-AT Cannon"))
            scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment())
            scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("objective").isFlipped());
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void TheShieldWillBeDownInMomentsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("The Shield Will Be Down In Moments", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheShieldWillBeDownInMomentsDeploysThreeMarkersAndSetNineEffect() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"), scn.GetDSCard("prepare"));
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("marker5"), scn.GetDSCard("marker4"), scn.GetDSCard("marker1"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    /** Which of these cards may Dark Side deploy with plenty of Force, Hoth and two occupied marker sites on table? */
    private List<Boolean> Deployable(VirtualTableScenario scn) {
        var result = new ArrayList<Boolean>();
        for (String name : new String[] {"occupation", "sunsdown", "maul", "vader"})
            result.add(scn.DSDeployAvailable(scn.GetDSCard(name)));
        return result;
    }

    private void PrepareToDeploy(VirtualTableScenario scn) {
        PlaceHothLocation(scn, "hoth");
        PlaceHothLocation(scn, "perimeter");
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge, scn.gameState().getLocationPlacement(scn.game(), ridge, "Hoth", null).getFirst());
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("snow"));
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("snow2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("occupation"), scn.GetDSCard("sunsdown"), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void TheShieldWillBeDownInMomentsForbidsOccupationSunsdownAndDarkJediExceptVader() {
        var control = GetScenario(MAIN_POWER_GENERATORS);
        control.StartGame();
        PrepareToDeploy(control);
        assertEquals(Arrays.asList(true, true, true, true), Deployable(control));

        var scn = GetScenario();
        scn.StartGame();
        PlaceHothLocation(scn, "hoth");
        PlaceHothLocation(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("snow"));
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("snow2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("occupation"), scn.GetDSCard("sunsdown"), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(Arrays.asList(false, false, false, true), Deployable(scn));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseKeepsForbiddingDarkJediExceptVader() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceHothLocation(scn, "hoth");
        scn.MoveCardsToDSHand(scn.GetDSCard("sunsdown"), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        Flip(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("sunsdown")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }

    /** May the original Target The Main Generator fire Blizzard 2's cannon at Main Power Generators in the control phase? */
    private boolean MayFireCannonInControlPhase(VirtualTableScenario scn) {
        PlaceHothLocation(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard2"), scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("oldTarget"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("oldTarget"));
    }

    @Test
    public void TheShieldWillBeDownInMomentsStopsCannonsFromFiringDuringYourControlPhase() {
        var control = GetScenario(MAIN_POWER_GENERATORS);
        control.StartGame();
        PlaceHothLocation(control, "marker1");
        assertTrue(MayFireCannonInControlPhase(control));

        var scn = GetScenario();
        scn.StartGame();
        assertFalse(MayFireCannonInControlPhase(scn));
    }

    @Test
    public void TheShieldWillBeDownInMomentsDoesNotStopCannonsFromFiringInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceHothLocation(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"), scn.GetLSCard("wedge"), scn.GetLSCard("dodonna"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard2"), scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.DSInitiateBattle(scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("cannon")));
    }

    @Test
    public void TheShieldWillBeDownInMomentsCancelsEchoBaseSensors() {
        var scn = GetScenario();
        var sensors = scn.GetLSCard("sensors");
        scn.StartGame();
        scn.MoveCardsToLSHand(sensors);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sensors);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("marker4")))
            scn.LSChooseCard(scn.GetDSCard("marker4"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sensors);
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseKeepsCancelingEchoBaseSensors() {
        var scn = GetScenario();
        var sensors = scn.GetLSCard("sensors");
        scn.StartGame();
        Flip(scn);
        scn.AttachCardsTo(scn.GetDSCard("marker4"), sensors);
        scn.SkipToPhase(Phase.BATTLE);
        scn.SkipToPhase(Phase.MOVE);
        assertInZone(Zone.LOST_PILE, sensors);
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void TheShieldWillBeDownInMomentsDeploysHothLocationOncePerTurnOnlyWhileFrontSideUp() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var hoth = scn.GetDSCard("hoth");
        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(hoth, scn.GetDSCard("perimeter"), scn.GetDSCard("cantina"));
        scn.DSUseCardAction(objective, "Deploy a Hoth location");
        assertTrue(DSMayChoose(scn, hoth));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("perimeter")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("cantina")));
        scn.DSChooseCard(hoth);
        if (scn.DSDecisionAvailable("side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, hoth);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy a Hoth location"));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseDeploysSnowtrooperInsteadOfLocationOncePerTurn() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var snow = scn.GetDSCard("snow");
        scn.StartGame();
        Flip(scn);
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy a Hoth location"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToBottomOfDSReserveDeck(snow, scn.GetDSCard("veers"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(objective, "Deploy a snowtrooper");
        assertTrue(DSMayChoose(scn, snow));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("veers")));
        assertFalse(DSMayChoose(scn, scn.GetDSFiller(1)));
        scn.DSChooseCard(snow);
        scn.DSChooseCard(scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy a snowtrooper"));
    }

    /** The Force that Light Side loses to You May Start Your Landing with AT-ATs at two marker sites. */
    private int ForceLostToLanding(VirtualTableScenario scn, boolean nextTurn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
        if (nextTurn)
            scn.SkipToDSTurn(Phase.CONTROL);
        else
            scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("landing"), "lose");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void TheShieldWillBeDownInMomentsLimitsYouMayStartYourLandingToOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceHothLocation(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        assertEquals(1, ForceLostToLanding(scn, false));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseDoesNotLimitYouMayStartYourLanding() {
        var scn = GetScenario();
        scn.StartGame();
        Flip(scn);
        assertEquals(2, ForceLostToLanding(scn, true));
    }

    /** Attrition against Light Side in a battle at the 3rd Marker in which Dark Side draws a battle destiny of 5. */
    private int AttritionWith(VirtualTableScenario scn, String... imperials) {
        var perimeter = scn.GetDSCard("perimeter");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(perimeter, scn.GetLSCard("wedge"), scn.GetLSCard("dodonna"));
        for (String imperial : imperials)
            scn.MoveCardsToLocation(perimeter, scn.GetDSCard(imperial));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.PrepareDSDestiny(5);
        scn.DSInitiateBattle(perimeter);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseAddsOneToAttritionForEachImperialLeaderInBattle() {
        assertEquals(7, AttritionWith(GetScenario(), "thrawn", "ozzel"));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseDoesNotAddToAttritionWithoutImperialLeader() {
        assertEquals(5, AttritionWith(GetScenario(), "vader"));
    }

    /** Light Side plays We're Doomed in Dark Side's control phase; returns where it ends up. */
    private Zone PlayDoomed(VirtualTableScenario scn) {
        var doomed = scn.GetLSCard("doomed");
        scn.MoveCardsToLSHand(doomed);
        while (scn.GetLSLifeForceRemaining() >= 15)
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(doomed);
        scn.PassAllResponses();
        return doomed.getZone();
    }

    @Test
    public void TheShieldWillBeDownInMomentsLeavesWereDoomedUsed() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(Zone.TOP_OF_USED_PILE, PlayDoomed(scn));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseMakesWereDoomedLost() {
        var scn = GetScenario();
        scn.StartGame();
        Flip(scn);
        assertEquals(Zone.TOP_OF_LOST_PILE, PlayDoomed(scn));
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseMakesRebelLeadershipLost() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLSHand(leadership);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("dodonna"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(leadership);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, leadership);
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseRetrievesBottomCardOfLostPileIntoHandOnceDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: the bottom card of your Lost Pile goes into hand
        //test2: once, whichever choice is used
        //test3: not in another phase
        var objective = scn.GetDSCard("objective");
        var bottom = scn.GetDSFiller(1);
        scn.StartGame();
        Flip(scn);
        assertFalse(scn.DSCardActionAvailable(objective, "Retrieve")); //test3
        scn.MoveCardsToTopOfDSLostPile(bottom);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("veers"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(objective, "Peek"));
        scn.DSUseCardAction(objective, "Retrieve");
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(bottom))
            scn.DSChooseCard(bottom);
        scn.PassAllResponses();
        assertInHand(bottom); //test1
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("veers")); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Retrieve")); //test2
        assertFalse(scn.DSCardActionAvailable(objective, "Peek")); //test2
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBasePeeksAtOneCardPerHothLocationYouControl() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        Flip(scn);
        // Dark Side controls the 3rd and 4th Markers and only occupies the 5th
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("snow"));
        scn.MoveCardsToLocation(scn.GetDSCard("marker5"), scn.GetDSCard("snow2"), scn.GetLSCard("wedge"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dodonna"));
        scn.DSUseCardAction(objective, "Peek at top 2 cards");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("dodonna"), scn.GetLSFiller(1)));
        scn.DSChooseCard(scn.GetLSCard("dodonna"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSFiller(1)))
            scn.DSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertEquals(scn.GetLSFiller(1), scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void ImperialTroopsHaveEnteredTheBaseIsPlacedOutOfPlayWithoutWalkerLeaderOrSnowtrooperAtHothSite() {
        var scn = GetScenario();
        //test1: stays with an Imperial leader, then with a snowtrooper
        //test2: placed out of play with only another Imperial there and a leader elsewhere
        var objective = scn.GetDSCard("objective");
        var perimeter = scn.GetDSCard("perimeter");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("blizzard2"), scn.GetDSCard("cannon"));
        scn.MoveCardsToLocation(perimeter, scn.GetDSCard("thrawn"));
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.SIDE_OF_TABLE, objective); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("thrawn"));
        scn.MoveCardsToLocation(perimeter, scn.GetDSCard("snow"));
        scn.SkipToPhase(Phase.MOVE);
        assertInZone(Zone.SIDE_OF_TABLE, objective); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("snow"));
        scn.MoveCardsToLocation(perimeter, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DRAW);
        assertInZone(Zone.OUT_OF_PLAY, objective); //test2
    }
}
