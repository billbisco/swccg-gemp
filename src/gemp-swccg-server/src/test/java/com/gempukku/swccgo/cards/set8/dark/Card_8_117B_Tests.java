package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Aratech Corporation */
public class Card_8_117B_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("alter", "1_71"); // Alter
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                }},
                new HashMap<>() {{
                    put("aratech", "8_117"); // Aratech Corporation
                    put("carida", "8_156"); // Carida
                    put("forest", "8_162"); // Endor: Dense Forest
                    put("clearing", "8_164"); // Endor: Forest Clearing
                    put("endor", "8_157"); // Endor
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("bike3", "8_169"); // Speeder Bike
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("scout2", "8_92"); // Biker Scout Trooper
                    put("pilot", "1_180"); // Imperial Pilot
                    put("tie", "1_304"); // TIE Fighter
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AratechCorporationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aratech").getBlueprint();

        assertEquals("Aratech Corporation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** A biker scout on a speeder bike and Luke at the Dense Forest. */
    private VirtualTableScenario GetEndorScenario() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(scn.GetDSCard("clearing"));
        scn.AttachCardsTo(scn.GetDSCard("carida"), scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bike"), scn.GetDSCard("bike2"), scn.GetDSCard("bike3"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("bike2"), scn.GetDSCard("pilot"));
        return scn;
    }

    /** Passes until the player may respond to the move; false if the action is over first. */
    private boolean mayFollow(VirtualTableScenario scn) {
        boolean offered = false;
        for (int i = 0; i < 10 && !offered && !scn.AwaitingDSMovePhaseActions(); ++i) {
            offered = scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("aratech"), "follow");
            if (!offered)
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    @Test
    public void AratechCorporationDeploysOnlyOnCarida() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(aratech);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(aratech);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("carida")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tatooine")));
        scn.DSChooseCard(scn.GetDSCard("carida"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("carida"), aratech));
    }

    @Test
    public void AratechCorporationAddsOneToPowerAndForfeitOfBikesPilotedByBikerScouts() {
        var scn = GetEndorScenario();
        // Speeder Bike prints forfeit 3
        assertEquals(3 + 1, scn.GetForfeit(scn.GetDSCard("bike")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("bike2")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("bike3")));
        int power = scn.GetPower(scn.GetDSCard("bike"));
        scn.MoveCardsToDSHand(scn.GetDSCard("aratech"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("bike")));
        assertEquals(power - 1, scn.GetPower(scn.GetDSCard("bike")));
    }

    @Test
    public void AratechCorporationBikeMayFollowForFreeOpponentsCharacterThatMoved() {
        var scn = GetEndorScenario();
        var bike = scn.GetDSCard("bike");
        var clearing = scn.GetDSCard("clearing");
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.DrainDSForcePileTo(0);
        scn.LSMoveCard(scn.GetLSCard("luke"), clearing);
        assertTrue(mayFollow(scn));
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "follow");
        assertTrue(scn.DSHasCardChoiceAvailable(bike));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bike2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bike3")));
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertAtLocation(clearing, bike, scn.GetLSCard("luke"));
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("bike2"), scn.GetDSCard("bike3"));
    }

    @Test
    public void AratechCorporationBikeMayStayBehind() {
        var scn = GetEndorScenario();
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetDSCard("clearing"));
        assertTrue(mayFollow(scn));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("clearing"), scn.GetLSCard("luke"));
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationBikeDoesNotFollowFromAnotherSiteOrYourOwnCard() {
        var scn = GetEndorScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("clearing"), scn.GetDSCard("bike"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetDSCard("clearing"));
        assertFalse(mayFollow(scn));

        var own = GetEndorScenario();
        own.MoveCardsToLocation(own.GetDSCard("forest"), own.GetDSFiller(1));
        own.DSActivateForceCheat(2);
        own.SkipToPhase(Phase.MOVE);
        own.DSMoveCard(own.GetDSFiller(1), own.GetDSCard("clearing"));
        assertFalse(own.DSAnyDecisionsAvailable() && own.DSCardActionAvailable(own.GetDSCard("aratech")));
    }

    @Test
    public void AratechCorporationBikeDoesNotFollowWhereItCannotMove() {
        var scn = GetEndorScenario();
        var cruiser = scn.GetLSCard("cruiser");
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), cruiser);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luke"), "Shuttle");
        scn.LSChooseCard(cruiser);
        scn.LSChoose("Passenger");
        assertFalse(mayFollow(scn));
        assertTrue(scn.IsAboard(cruiser, scn.GetLSCard("luke")));
    }

    @Test
    public void AratechCorporationIsImmuneToAlterOnlyWhileYouOccupyCarida() {
        for (boolean occupied : new boolean[]{false, true}) {
            var scn = GetEndorScenario();
            if (occupied)
                scn.MoveCardsToLocation(scn.GetDSCard("carida"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
            scn.LSActivateForceCheat(2);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!occupied, scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        }
    }
}
