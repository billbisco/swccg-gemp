package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("outrider", "10_17");
                    put("dash", "10_6");
                    put("leebo", "10_9");
                    put("han", "1_11");
                    put("yavin", "1_135");
                    put("kesselRun", "1_52");
                    put("kessel", "1_126");
                    put("plans", "1_46");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                }},
                20,
                20,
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
    public void OutriderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("outrider").getBlueprint();

        assertEquals("Outrider", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OutriderIsImmuneToAttritionLessThanFourOnlyWhileDashOrLeeboPiloting() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        var leebo = scn.GetLSCard("leebo");
        var han = scn.GetLSCard("han");
        var yavin = scn.GetLSCard("yavin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: Han; test2: Dash; test3: Leebo
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, outrider);
        scn.BoardAsPilot(outrider, han);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), outrider), scn.epsilon); //test1
        scn.BoardAsPilot(outrider, dash);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), outrider), scn.epsilon); //test2
        scn.MoveCardsToLocation(lsSite, dash);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), outrider), scn.epsilon);
        scn.BoardAsPilot(outrider, leebo);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), outrider), scn.epsilon); //test3
    }

    @Test
    public void OutriderHasRoomForTwoPilotsAndOnePassenger() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");

        scn.StartGame();
        assertEquals(2, outrider.getBlueprint().getPilotCapacity());
        assertEquals(1, scn.GetPassengerCapacity(outrider));
    }

    @Test
    public void OutriderMakesUtinniEffectsWhichRetrieveForceImmuneToAlter() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var han = scn.GetLSCard("han");
        var yavin = scn.GetLSCard("yavin");
        var kesselRun = scn.GetLSCard("kesselRun");
        var kessel = scn.GetLSCard("kessel");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(kessel, kesselRun);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), kesselRun, alter.getBlueprint().getTitle()));
        scn.MoveCardsToLocation(yavin, outrider);
        scn.BoardAsPilot(outrider, han);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), kesselRun, alter.getBlueprint().getTitle()));
    }

    @Test
    public void OutriderPlacesCompletedKesselRunOutOfPlay() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var leebo = scn.GetLSCard("leebo");
        var han = scn.GetLSCard("han");
        var yavin = scn.GetLSCard("yavin");
        var kesselRun = scn.GetLSCard("kesselRun");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(yavin, outrider);
        scn.BoardAsPilot(outrider, han, leebo);
        scn.MoveCardsToLSHand(kesselRun);
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(kesselRun);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(outrider, "hyperspeed");
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        scn.DSPass();
        scn.SkipToPhase(Phase.DRAW);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(outrider, "hyperspeed");
        scn.LSChooseCard(yavin);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, kesselRun);
    }
}
