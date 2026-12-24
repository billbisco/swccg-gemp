package com.gempukku.swccgo.cards.set1112.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1112_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stinger", "1112_41");
                    put("guri", "10_41");
                    put("other", "1_174");
                    put("dantooine", "1_282");
                    put("tie", "1_304");
                }},
                40, 40,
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
    public void StingerStatsIconsAndModelAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stinger").getBlueprint();

        assertEquals("Stinger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SURRONIAN_CONQUEROR);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private float attritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }


    @Test
    public void StingerGivesGuriMinusThreeDeployAboard() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.MoveCardsToDSHand(guri);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(guri);
        scn.DSChooseCard(stinger);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stinger, guri));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void StingerDoesNotReduceGuriDeployCostToASite() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.MoveCardsToDSHand(guri);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(guri);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), guri);
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void StingerDeploysSimultaneouslyWithGuriForThreeLess() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(guri, stinger);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(stinger);
        scn.DSChooseCard(guri);
        scn.DSChooseCard(dantooine);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stinger, guri));
        assertAtLocation(dantooine, stinger);
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    @Test
    public void StingerPilotedByGuriDrawsTopCardOfReserveDeckOncePerControlPhase() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.BoardAsPilot(stinger, guri);
        scn.SkipToPhase(Phase.CONTROL);
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(stinger, "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(top);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(stinger));
    }

    @Test
    public void StingerPilotedByGuriDrawsDuringOpponentsControlPhaseToo() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.BoardAsPilot(stinger, guri);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(stinger, "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(top);
    }

    @Test
    public void StingerPilotedByGuriDoesNotDrawOutsideTheControlPhase() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.BoardAsPilot(stinger, guri);
        assertFalse(scn.DSCardActionAvailable(stinger));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(stinger));
    }

    @Test
    public void StingerPilotedBySomeoneElseHasNoDrawOrImmunity() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var other = scn.GetDSCard("other");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.BoardAsPilot(stinger, other);
        assertEquals(0, attritionImmunity(scn, stinger), scn.epsilon);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(stinger));
    }

    @Test
    public void StingerPilotedByGuriIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger, tie);
        scn.BoardAsPilot(stinger, guri);
        assertEquals(5, attritionImmunity(scn, stinger), scn.epsilon);
        assertEquals(0, attritionImmunity(scn, tie), scn.epsilon);
    }

    @Test
    public void StingerDrawsTopCardOfForcePileInsteadWhileLeiaOnTable() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.BoardAsPilot(stinger, guri);
        scn.SkipToPhase(Phase.CONTROL);
        var top = scn.GetTopOfDSForcePile();
        assertFalse(scn.DSCardActionAvailable(stinger, "Reserve Deck"));
        scn.DSUseCardAction(stinger, "Draw top card of Force Pile");
        scn.PassAllResponses();
        assertInHand(top);
    }

    @Test
    public void StingerDrawsTopCardOfForcePileInsteadWhileChewieOnTable() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");
        var chewie = scn.GetLSCard("chewie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        scn.BoardAsPilot(stinger, guri);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(stinger, "Reserve Deck"));
        assertTrue(scn.DSCardActionAvailable(stinger, "Draw top card of Force Pile"));
    }

    @Test
    public void StingerDrawsFromReserveDeckWhileAnotherRebelOnTable() {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        var dantooine = scn.GetDSCard("dantooine");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, stinger);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.BoardAsPilot(stinger, guri);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(stinger, "Reserve Deck"));
    }
}
