package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("prep", "11_39");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                    put("podrace", "11_24");
                    put("freeEffect", "7_73");
                    put("paidEffect", "4_22");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("podracer", "11_97");
                    put("raced", "1_194");
                    put("justDrawn", "2_122");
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
    public void PodracePrepStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("prep").getBlueprint();

        assertEquals("Podrace Prep", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Plays the interrupt at the start of the game; stops when Dark Side is asked for a Podracer. */
    private VirtualTableScenario startingPodracePrep() {
        var scn = GetScenario();
        scn.DSDecided("0");
        scn.LSDecided("0");
        scn.DSChooseCard(scn.GetDSCard("starting-location"));
        scn.LSChooseCard(scn.GetLSCard("starting-location"));
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSChooseCard(scn.GetLSCard("prep"));
        scn.LSExpectDecision("On which side");
        scn.LSChoose("Right");
        scn.DSExpectDecision("Choose Podracer");
        return scn;
    }

    @Test
    public void PodracePrepStartingDeploysArenaPodracersPodraceAndFreeEffect() {
        var scn = startingPodracePrep();
        var arena = scn.GetLSCard("arena");
        scn.DSChooseCard(scn.GetDSCard("podracer"));
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertInZone(Zone.LOCATIONS, arena);
        assertAtLocation(arena, scn.GetLSCard("podracer"), scn.GetDSCard("podracer"));
        assertTrue(scn.IsAttachedTo(arena, scn.GetLSCard("podrace")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("freeEffect"));
        assertFalse(scn.GetLSCard("paidEffect").getZone().isInPlay());
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSCard("prep")) || scn.GetLSHand().contains(scn.GetLSCard("prep")));
    }

    @Test
    public void PodracePrepStartingOpponentMayDeclineToDeployPodracer() {
        var scn = startingPodracePrep();
        scn.DSPass();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertFalse(scn.GetDSCard("podracer").getZone().isInPlay());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("arena"), scn.GetLSCard("podrace")));
    }

    /** Both players have a Podracer in a Podrace that was just initiated in Dark Side's control phase. */
    private VirtualTableScenario podraceInitiated() {
        var scn = GetScenario();
        var arena = scn.GetLSCard("arena");
        scn.MoveCardsToLSHand(scn.GetLSCard("prep"), scn.GetLSCard("blaster"));
        scn.DSDecided("0");
        scn.LSDecided("0");
        scn.DSChooseCard(scn.GetDSCard("starting-location"));
        scn.LSChooseCard(scn.GetLSCard("starting-location"));
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, scn.GetLSCard("podracer"), scn.GetDSCard("podracer"));
        scn.AttachCardsTo(arena, scn.GetLSCard("podrace"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("podrace"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.DSPass();
        return scn;
    }

    /** Light Side starts to draw race destiny (6 on top of Reserve Deck, then 5) with the interrupt in hand. */
    private void beginDrawingRaceDestiny(VirtualTableScenario scn) {
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("podrace"), "Draw race destiny");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("About to draw race destiny");
    }

    private VirtualTableScenario aboutToDrawRaceDestiny() {
        var scn = podraceInitiated();
        beginDrawingRaceDestiny(scn);
        return scn;
    }

    /** Anakin's Podracer was behind in Light Side's draw phase, so it is about to draw 3 race destiny and choose 2. */
    private VirtualTableScenario aboutToDrawThreeAndChooseTwo() {
        var scn = podraceInitiated();
        scn.StackCardsOn(scn.GetDSCard("podracer"), scn.GetDSCard("raced"));
        scn.GetDSCard("raced").setRaceDestinyForPlayer(VirtualTableScenario.DS);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        beginDrawingRaceDestiny(scn);
        return scn;
    }

    /** Light Side plays the interrupt and uses the blaster (destiny 3) for the race destiny it was about to draw. */
    private void useBlasterFromHand(VirtualTableScenario scn) {
        scn.LSPlayLostInterrupt(scn.GetLSCard("prep"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card from hand");
        scn.LSChooseCard(scn.GetLSCard("blaster"));
    }

    @Test
    public void PodracePrepLostUsesCardFromHandInsteadOfOneRaceDestinyDraw() {
        var scn = aboutToDrawRaceDestiny();
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Do you want to stack");
        assertInZone(Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW, scn.GetLSCard("blaster"));
        scn.LSChooseYes();
        scn.PassAllResponses();
        //the other race destiny of Anakin's Podracer is drawn as usual
        scn.LSExpectDecision("Do you want to stack");
        scn.LSChooseYes();
        scn.PassAllResponses();

        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("blaster")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSDestiny(6)));
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSDestiny(5)));
        assertEquals(3 + 6, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS), scn.epsilon);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("prep"));
    }

    @Test
    public void PodracePrepLostIsOptional() {
        var scn = aboutToDrawRaceDestiny();
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to stack");
        assertInHand(scn.GetLSCard("prep"), scn.GetLSCard("blaster"));
    }

    @Test
    public void PodracePrepCardFromHandGoesToUsedPileIfNotStacked() {
        var scn = aboutToDrawRaceDestiny();
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Do you want to stack");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Do you want to stack");

        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("blaster"));
        assertFalse(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("blaster")));
        assertInZone(Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW, scn.GetLSDestiny(6));
    }

    @Test
    public void PodracePrepCardFromHandCostsOneForceToStackOnDamagedPodracer() {
        var scn = aboutToDrawRaceDestiny();
        scn.GetLSCard("podracer").setDamaged(true);
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("lose 1 Force to stack");
        assertEquals(1, scn.GetLSLostPileCount()); //the interrupt
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Do you want to");
        assertEquals(2, scn.GetLSLostPileCount());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("blaster")));
    }

    @Test
    public void PodracePrepWorksWhenDrawingThreeAndChoosingTwo() {
        var scn = aboutToDrawThreeAndChooseTwo();
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertEquals(3, scn.LSGetCardChoiceCount());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("blaster"), scn.GetLSDestiny(6), scn.GetLSDestiny(5)));
        scn.LSChooseCards(scn.GetLSCard("blaster"), scn.GetLSDestiny(6));
        scn.LSExpectDecision("Do you want to stack");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Do you want to stack");
        scn.LSChooseYes();
        scn.PassAllResponses();

        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("blaster")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSDestiny(6)));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSDestiny(5));
        assertEquals(3 + 6, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void PodracePrepUnchosenCardFromHandGoesToUsedPile() {
        var scn = aboutToDrawThreeAndChooseTwo();
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Choose 2 destiny");
        scn.LSChooseCards(scn.GetLSDestiny(5), scn.GetLSDestiny(6));
        scn.LSExpectDecision("Do you want to stack");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Do you want to stack");
        scn.LSChooseYes();
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("blaster"));
        assertEquals(5 + 6, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void PodracePrepMayReplaceALaterDrawOfThree() {
        var scn = aboutToDrawThreeAndChooseTwo();
        scn.LSPass();
        scn.DSPass();
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("About to draw race destiny");
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertEquals(3, scn.LSGetCardChoiceCount());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("blaster"), scn.GetLSDestiny(6), scn.GetLSDestiny(5)));
    }

    @Test
    public void PodracePrepDeclinedWhenDrawingThreeDrawsAllFromReserveDeck() {
        var scn = aboutToDrawThreeAndChooseTwo();
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertEquals(3, scn.LSGetCardChoiceCount());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSDestiny(6), scn.GetLSDestiny(5)));
        assertInHand(scn.GetLSCard("prep"), scn.GetLSCard("blaster"));
    }

    @Test
    public void PodracePrepCardFromHandIsNotJustDrawn() {
        var scn = podraceInitiated();
        var bones = scn.GetDSCard("justDrawn");
        scn.MoveCardsToSideOfTable(bones);
        beginDrawingRaceDestiny(scn);
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Do you want to stack");
        assertInZone(Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW, scn.GetLSCard("blaster"));
        assertInZone(Zone.SIDE_OF_TABLE, bones); //it would be lost if a destiny of 3 was just drawn
    }

    @Test
    public void PodracePrepCardFromHandIsNotJustDrawnWhenDrawingThreeAndChoosingTwo() {
        var scn = aboutToDrawThreeAndChooseTwo();
        var bones = scn.GetDSCard("justDrawn");
        scn.MoveCardsToSideOfTable(bones);
        scn.PrepareLSDestiny(7); //the two destinies that are drawn (7 and 6) do nothing
        useBlasterFromHand(scn);
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertInZone(Zone.SIDE_OF_TABLE, bones);
    }

    @Test
    public void PodracePrepDeclinedDestinyOfThreeIsJustDrawn() {
        var scn = podraceInitiated();
        var bones = scn.GetDSCard("justDrawn");
        scn.MoveCardsToSideOfTable(bones);
        beginDrawingRaceDestiny(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("blaster"));
        scn.PassAllResponsesUntil("Do you want to stack");
        assertInZone(Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW, scn.GetLSCard("blaster"));
        assertInZone(Zone.TOP_OF_LOST_PILE, bones);
    }
}
