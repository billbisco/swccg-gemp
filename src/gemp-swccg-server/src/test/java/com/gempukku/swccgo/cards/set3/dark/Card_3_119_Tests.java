package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_119_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(

                new HashMap<>() {{
                    put("arcona", "2_001");
                    put("evram", "2_004"); //commander evram lajaie (allow starships to move to related sys as react)
                    put("xwing","1_146");
                    put("ywing","1_147");
                    put("wolfman","1_030");
                    put("snowspeeder","3_069"); //Rogue 1
                }},
                new HashMap<>() {{
                    put("comscan", "3_119"); //ComScan Detection
                    put("walker","104_005"); //imperial walker (piloted vehicle with landspeed)
                    put("walker2","104_005");
                    put("scout","8_175"); //Tempest Scout 4
                    put("bomber","4_173");
                    put("bombing_run","4_117");
                    put("spaceport_db","7_289");
                    put("devastator","1_302"); //(piloted starship with hyperspeed)
                    put("tie","1_304");
                    put("yav_par4","1_296");
                    put("yav_db","1_297");
                    put("jungle","1_298");
                    put("hoth_par5","3_143");
                    put("hoth_db","3_147");
                    put("tat_par7","1_289");
                    put("tat_db","1_291");
                    put("kess_par8","1_288");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void passUntilJustMoved(VirtualTableScenario scn) {
        for (int i = 0; i < 10 && !scn.GetCurrentDecision().getText().toUpperCase().startsWith("MOVED"); ++i) {
            scn.PassResponses("optional");
        }
        assertTrue(scn.GetCurrentDecision().getText().toUpperCase().startsWith("MOVED"));
    }

    @Test
    public void ComScanDetectionStatsAndKeywordsAreCorrect() {
        /**
         * Title: ComScan Detection
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used
         * Destiny: 4
         * Icons: Hoth
         * Game Text: If opponent just moved a character, vehicle, or starship as a 'react' to a location, you may
         *         immediately move one of your vehicles or starships, if within range, to that location (as a regular move).
         * Lore: The Imperial Navy boasts the best communications network in the galaxy. Sophisticated control technology allows the Empire to dispatch armed forces without delay.
         * Set: Hoth
         * Rarity: C2
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("comscan").getBlueprint();

        assertEquals("ComScan Detection", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.HOTH,card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    @Test
    public void ComScanDetectionCanMoveVehicleToReactDestination() {
        //basic test confirming able to move a vehicle in landspeed range to a location that opponent's card 'react' moved to
        //test1: able to play interrupt from hand
        //test2: able to choose a vehicle in range
        //test3: paid force to perform landspeed move
        //test4: successfully moved to destination
        //tets5: card went to used pile
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var tat_db = scn.GetDSCard("tat_db");
        var marketplace = scn.GetDSStartingLocation();

        var arcona = scn.GetLSCard("arcona");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);

        scn.MoveLocationToTable(tat_db);

        scn.MoveCardsToLocation(tat_db,walker,arcona);

        scn.LSActivateForceCheat(1); //to let arcona react away

        scn.SkipToPhase(Phase.BATTLE);

        assertEquals(3,scn.GetDSForcePileCount()); //and enough force to battle and pay move cost
        scn.DSInitiateBattle(tat_db);

        scn.LSUseCardAction(arcona,"away");
        scn.LSChooseCard(marketplace);

        scn.DSPass(); //Use 1 Force - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //Moving away
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //MOVING_USING_LANDSPEED - Optional responses
        scn.LSPass();

        assertTrue(scn.DSCardPlayAvailable(comscan)); //test1: Moved ... optional response
        scn.DSPlayCard(comscan);

        assertTrue(scn.DSDecisionAvailable("Choose vehicle or starship"));
        assertTrue(scn.DSHasCardChoiceAvailable(walker)); //test2
        scn.DSChooseCard(walker);

        scn.LSPass(); //Playing <div class='cardHint' value='3_119'>ComScan Detection</div> - Optional responses
        scn.DSPass();

        scn.LSPass(); //Use 1 Force - Optional responses
        scn.DSPass();

        scn.LSPass(); //MOVING_USING_LANDSPEED - Optional responses
        scn.DSPass();

        scn.LSPass(); //MOVED_USING_LANDSPEED - Optional responses
        scn.DSPass();

        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertEquals(1,scn.GetDSForcePileCount()); //test3: 1 to battle, 1 to move
        assertTrue(scn.CardsAtLocation(marketplace,arcona,walker)); //test4
        assertEquals(3,scn.GetDSUsedPileCount()); //test5: 1 to battle, 1 to move, ComScan to Used
    }

    @Test
    public void ComScanDetectionCanMoveStarshipToReactDestination() {
        //basic test confirming able to move a starship in hyperspace range to a location that opponent's card 'react' moved to
        //test1: able to play interrupt from hand
        //test2: able to choose a starship in range
        //test3: paid force to perform hyperspeed move
        //test4: successfully moved to destination
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var devastator = scn.GetDSCard("devastator");
        var tie = scn.GetDSCard("tie");
        var kess_par8 = scn.GetDSCard("kess_par8");
        var tat_par7 = scn.GetDSCard("tat_par7");
        var hoth_par5 = scn.GetDSCard("hoth_par5");
        var hoth_db = scn.GetDSCard("hoth_db");

        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var evram = scn.GetLSCard("evram");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);

        scn.MoveLocationToTable(kess_par8);
        scn.MoveLocationToTable(tat_par7);
        scn.MoveLocationToTable(hoth_par5);
        scn.MoveLocationToTable(hoth_db);

        scn.MoveCardsToLocation(hoth_db,evram);
        scn.MoveCardsToLocation(hoth_par5, ywing, tie);
        scn.MoveCardsToLocation(tat_par7, xwing);
        scn.MoveCardsToLocation(kess_par8, devastator);

        scn.LSActivateForceCheat(1); //to let xwing react

        scn.SkipToPhase(Phase.BATTLE);

        assertEquals(3,scn.GetDSForcePileCount()); //and enough force to battle and pay move cost
        scn.DSInitiateBattle(hoth_par5);

        scn.LSUseCardAction(evram,"react");
        scn.LSChooseCard(xwing);

        scn.DSPass(); //Use 1 Force - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //Moving X-wing ... as a 'react' - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //MOVING_USING_HYPERSPEED - Optional responses
        scn.LSPass();

        assertTrue(scn.DSCardPlayAvailable(comscan)); //test1: Moved ... optional response
        scn.DSPlayCard(comscan);

        assertTrue(scn.DSDecisionAvailable("Choose vehicle or starship"));
        assertTrue(scn.DSHasCardChoiceAvailable(devastator)); //test2
        scn.DSChooseCard(devastator);

        scn.LSPass(); //Playing <div class='cardHint' value='3_119'>ComScan Detection</div> - Optional responses
        scn.DSPass();

        scn.LSPass(); //Use 1 Force - Optional responses
        scn.DSPass();

        scn.LSPass(); //MOVING_USING_HYPERSPEED - Optional responses
        scn.DSPass();

        scn.LSPass(); //MOVED_USING_HYPERSPEED - Optional responses
        scn.DSPass();

        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(1,scn.GetDSForcePileCount()); //test3: 1 to battle, 1 to move
        assertTrue(scn.CardsAtLocation(hoth_par5, devastator, xwing)); //test4
    }

    @Test
    public void ComScanDetectionCannotMoveStarshipOutOfRange() {
        //test1: not able to play to move a starship out of range
        //(devastator hyperspeed 3 can't make a 4 parsec hyperspeed move)
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var devastator = scn.GetDSCard("devastator");
        var tie = scn.GetDSCard("tie");
        var kess_par8 = scn.GetDSCard("kess_par8");
        var tat_par7 = scn.GetDSCard("tat_par7");
        var yav_par4 = scn.GetDSCard("yav_par4");
        var yav_db = scn.GetDSCard("yav_db");

        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var evram = scn.GetLSCard("evram");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);

        scn.MoveLocationToTable(kess_par8);
        scn.MoveLocationToTable(tat_par7);
        scn.MoveLocationToTable(yav_par4);
        scn.MoveLocationToTable(yav_db);

        scn.MoveCardsToLocation(yav_db,evram);
        scn.MoveCardsToLocation(yav_par4, ywing, tie);
        scn.MoveCardsToLocation(tat_par7, xwing);
        scn.MoveCardsToLocation(kess_par8, devastator);

        scn.LSActivateForceCheat(1); //to let xwing react

        scn.SkipToPhase(Phase.BATTLE);

        assertEquals(3,scn.GetDSForcePileCount()); //and enough force to battle and pay move cost
        scn.DSInitiateBattle(yav_par4);

        scn.LSUseCardAction(evram,"react");
        scn.LSChooseCard(xwing);

        scn.DSPass(); //Use 1 Force - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //Moving X-wing ... as a 'react' - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //MOVING_USING_HYPERSPEED - Optional responses
        scn.LSPass();

        assertTrue(scn.DSDecisionAvailable("MOVED")); //MOVED_USING_HYPERSPEED - Optional responses
        assertFalse(scn.DSCardPlayAvailable(comscan)); //test1
    }

    @Test
    public void ComScanDetectionCannotMoveVehicleIfCannotPayMoveCost() {
        //test1: not able to play if 0 force available to pay move 1 cost
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var tat_db = scn.GetDSCard("tat_db");
        var marketplace = scn.GetDSStartingLocation();

        var arcona = scn.GetLSCard("arcona");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);

        scn.MoveLocationToTable(tat_db);

        scn.MoveCardsToLocation(tat_db,walker,arcona);

        scn.LSActivateForceCheat(1); //to let arcona react away

        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSForcePile());
        scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSForcePile());

        assertEquals(1,scn.GetDSForcePileCount()); //enough force to battle, but not enough to pay move cost
        scn.DSInitiateBattle(tat_db);

        scn.LSUseCardAction(arcona,"away");
        scn.LSChooseCard(marketplace);

        scn.DSPass(); //Use 1 Force - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //Moving away
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan));
        scn.DSPass(); //MOVING_USING_LANDSPEED - Optional responses
        scn.LSPass();

        assertFalse(scn.DSCardPlayAvailable(comscan)); //test1
    }

    @Test
    public void ComScanDetectionCanUseDockingBayTransitWhenLandspeedIsNotEnough() {
        //test1: walker at another planet's docking bay may be chosen
        //test2: transit is the only way, so nothing to choose; costs the 1 Force printed on Yavin 4: Docking Bay
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var stormtrooper = scn.GetDSFiller(1);
        var tat_db = scn.GetDSCard("tat_db");
        var yav_db = scn.GetDSCard("yav_db");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(tat_db);
        scn.MoveLocationToTable(yav_db);
        scn.MoveCardsToLocation(tat_db, stormtrooper);
        scn.MoveCardsToLocation(marketplace, wolfman);
        scn.MoveCardsToLocation(yav_db, walker);
        scn.LSActivateForceCheat(1);

        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(tat_db);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(tat_db);
        passUntilJustMoved(scn);

        scn.DSPlayCard(comscan);
        scn.DSChooseCard(walker); //test1
        scn.PassAllResponses();

        assertAtLocation(tat_db, walker, wolfman, stormtrooper); //test2
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ComScanDetectionOffersChoiceBetweenLandspeedAndDockingBayTransit() {
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var scout = scn.GetDSCard("scout");
        var stormtrooper = scn.GetDSFiller(1);
        var tat_db = scn.GetDSCard("tat_db");
        var spaceport_db = scn.GetDSCard("spaceport_db");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(tat_db);
        scn.MoveLocationToTable(spaceport_db, new LocationPlacement(Title.Tatooine, null, null, tat_db, LocationPlacementDirection.LEFT_OF));
        scn.MoveCardsToLocation(tat_db, stormtrooper);
        scn.MoveCardsToLocation(marketplace, wolfman);
        scn.MoveCardsToLocation(spaceport_db, scout);
        scn.LSActivateForceCheat(1);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tat_db);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(tat_db);
        passUntilJustMoved(scn);

        scn.DSPlayCard(comscan);
        scn.DSChooseCard(scout);
        scn.PassAllResponsesUntil("Choose regular move action");
        assertEquals(2, scn.DSGetChoiceCount());
        scn.DSChooseOption("Docking bay transit");
        scn.PassAllResponses();

        assertAtLocation(tat_db, scout, wolfman);
    }

    @Test
    public void ComScanDetectionUsesUpTheRegularMoveAndIgnoresOpponentsVehicles() {
        //test1: opponent's vehicle in range is not a choice
        //test2: the vehicle moved has no regular move left in the move phase
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var otherWalker = scn.GetDSCard("walker2");
        var stormtrooper = scn.GetDSFiller(1);
        var tat_db = scn.GetDSCard("tat_db");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");
        var snowspeeder = scn.GetLSCard("snowspeeder");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(tat_db);
        scn.MoveCardsToLocation(tat_db, stormtrooper);
        scn.MoveCardsToLocation(marketplace, wolfman, snowspeeder, walker, otherWalker);
        scn.LSActivateForceCheat(3);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tat_db);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(tat_db);
        passUntilJustMoved(scn);

        scn.DSPlayCard(comscan);
        assertTrue(scn.DSHasCardChoicesAvailable(walker, otherWalker));
        assertTrue(scn.DSHasCardChoiceNotAvailable(snowspeeder)); //test1
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertAtLocation(tat_db, walker);

        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(otherWalker));
        assertFalse(scn.DSMoveAvailable(walker)); //test2
    }

    @Test
    public void ComScanDetectionNotPlayableAfterAMoveThatIsNotAReact() {
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var walker = scn.GetDSCard("walker");
        var tat_db = scn.GetDSCard("tat_db");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(tat_db);
        scn.MoveCardsToLocation(marketplace, wolfman, walker);

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(wolfman, tat_db);
        passUntilJustMoved(scn);
        assertAtLocation(tat_db, wolfman);
        assertFalse(scn.DSCardPlayAvailable(comscan));
    }

    @Test
    public void ComScanDetectionNotPlayableForABomberThatCouldOnlyStartABombingRunElsewhere() {
        var scn = GetScenario();

        var comscan = scn.GetDSCard("comscan");
        var bomber = scn.GetDSCard("bomber");
        var bombingRun = scn.GetDSCard("bombing_run");
        var stormtrooper = scn.GetDSFiller(1);
        var tat_par7 = scn.GetDSCard("tat_par7");
        var jungle = scn.GetDSCard("jungle");
        var yav_db = scn.GetDSCard("yav_db");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");

        scn.StartGame();

        scn.MoveCardsToDSHand(comscan);
        scn.MoveLocationToTable(tat_par7);
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(yav_db);
        scn.MoveCardsToLocation(tat_par7, bomber);
        scn.AttachCardsTo(marketplace, bombingRun);
        scn.MoveCardsToLocation(yav_db, stormtrooper);
        scn.MoveCardsToLocation(jungle, wolfman);
        scn.LSActivateForceCheat(1);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(yav_db);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(yav_db);
        passUntilJustMoved(scn);

        assertFalse(scn.DSCardPlayAvailable(comscan));
    }

    @Test
    public void ComScanDetectionCanShuttleVehicleDownToReactDestination() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var devastator = scn.GetDSCard("devastator");
        var tat_db = scn.GetDSCard("tat_db");
        var wolfman = scn.GetLSCard("wolfman");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("comscan"));
        scn.MoveLocationToTable(scn.GetDSCard("tat_par7"));
        scn.MoveLocationToTable(tat_db);
        scn.MoveCardsToLocation(scn.GetDSCard("tat_par7"), devastator);
        scn.BoardAsVehicle(devastator, walker);
        scn.MoveCardsToLocation(tat_db, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wolfman);
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(tat_db);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(tat_db);
        passUntilJustMoved(scn);
        scn.DSPlayCard(scn.GetDSCard("comscan"));
        assertTrue(scn.DSHasCardChoiceAvailable(walker));
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertAtLocation(tat_db, walker, wolfman);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ComScanDetectionCanShuttleVehicleUpToStarshipAtReactDestination() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var devastator = scn.GetDSCard("devastator");
        var hoth = scn.GetDSCard("hoth_par5");
        var hoth_db = scn.GetDSCard("hoth_db");
        var evram = scn.GetLSCard("evram");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("comscan"));
        scn.MoveLocationToTable(scn.GetDSCard("tat_par7"));
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(hoth_db);
        scn.MoveCardsToLocation(hoth_db, evram, walker);
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("ywing"), devastator);
        scn.MoveCardsToLocation(scn.GetDSCard("tat_par7"), xwing);
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(hoth);
        scn.LSUseCardAction(evram, "react");
        scn.LSChooseCard(xwing);
        passUntilJustMoved(scn);
        scn.DSPlayCard(scn.GetDSCard("comscan"));
        assertTrue(scn.DSHasCardChoiceAvailable(walker));
        scn.DSChooseCard(walker);
        for (int i = 0; i < 12 && !scn.IsAttachedTo(devastator, walker); i++) {
            if (scn.DSHasCardChoiceAvailable(devastator))
                scn.DSChooseCard(devastator);
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.IsAttachedTo(devastator, walker));
    }
}
