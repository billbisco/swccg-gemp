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

    /** Both players have a Podracer in a Podrace; Light Side is about to draw race destiny with the interrupt in hand. */
    private VirtualTableScenario aboutToDrawRaceDestiny() {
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
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("podrace"), "Draw race destiny");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("About to draw race destiny");
        return scn;
    }

    @Test
    public void PodracePrepLostUsesCardFromHandInsteadOfOneRaceDestinyDraw() {
        var scn = aboutToDrawRaceDestiny();
        scn.LSPlayLostInterrupt(scn.GetLSCard("prep"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card from hand");
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        //the other race destiny of Anakin's Podracer is drawn as usual
        scn.LSExpectDecision("Do you want to stack Arc Welder");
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
        scn.LSExpectDecision("Do you want to stack Arc Welder");
        assertInHand(scn.GetLSCard("prep"), scn.GetLSCard("blaster"));
    }
}
