package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("barriers", "12_59");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("barrier", "1_249");
                    put("none", "6_157");
                    put("stun", "1_268");
                    put("vader", "1_168");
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
    public void InconsequentialBarriersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("barriers").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side, with 3 Force, peeks at the top card of their Force Pile. */
    private void LSPeeks(VirtualTableScenario scn) {
        var barriers = scn.GetLSCard("barriers");
        scn.MoveCardsToLSHand(barriers);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.LSPlayCard(barriers, "Peek");
        scn.PassAllResponsesUntil("");
        scn.LSDismissRevealedCards();
        scn.PassAllResponsesUntil("Choose where");
    }

    @Test
    public void InconsequentialBarriersPeeksAtTopCardOfForcePileAndReturnsIt() {
        var scn = GetScenario();
        var barriers = scn.GetLSCard("barriers");

        scn.StartGame();
        LSPeeks(scn);
        var top = scn.GetTopOfLSForcePile();
        scn.LSChooseOption("Return it");
        scn.PassAllResponses();
        assertSame(top, scn.GetTopOfLSForcePile());
        assertInZone(Zone.USED_PILE, barriers);
    }

    @Test
    public void InconsequentialBarriersPlacesTopCardOfForcePileUnderForcePile() {
        var scn = GetScenario();

        scn.StartGame();
        LSPeeks(scn);
        var top = scn.GetTopOfLSForcePile();
        int force = scn.GetLSForcePileCount();
        scn.LSChooseOption("Place it under Force Pile");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertSame(top, scn.GetLSForcePile().getLast());
    }

    @Test
    public void InconsequentialBarriersPlacesTopCardOfForcePileUnderReserveDeck() {
        var scn = GetScenario();

        scn.StartGame();
        LSPeeks(scn);
        var top = scn.GetTopOfLSForcePile();
        int force = scn.GetLSForcePileCount();
        scn.LSChooseOption("Place it under Reserve Deck");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertSame(top, scn.GetLSReserveDeck().getLast());
    }

    @Test
    public void InconsequentialBarriersCannotPeekWithoutForce() {
        var scn = GetScenario();
        var barriers = scn.GetLSCard("barriers");

        scn.StartGame();
        scn.MoveCardsToLSHand(barriers);
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardPlayAvailable(barriers));
    }

    private void PassUntilDarkSideMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void InconsequentialBarriersCancelsImperialBarrier() {
        var scn = GetScenario();
        //test1: Leia may battle and move
        var barriers = scn.GetLSCard("barriers");
        var leia = scn.GetLSCard("leia");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(barriers, leia);
        scn.MoveCardsToDSHand(barrier);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(leia);
        scn.LSChooseCard(site);
        PassUntilDarkSideMayPlay(scn, barrier);
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(barriers, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barrier);
        assertInZone(Zone.USED_PILE, barriers);
    }

    @Test
    public void InconsequentialBarriersCancelsNoneShallPass() {
        var scn = GetScenario();
        var barriers = scn.GetLSCard("barriers");
        var leia = scn.GetLSCard("leia");
        var chamber = scn.GetLSCard("chamber");
        var none = scn.GetDSCard("none");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(barriers, leia);
        scn.MoveCardsToDSHand(none);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(leia);
        scn.LSChooseCard(chamber);
        PassUntilDarkSideMayPlay(scn, none);
        scn.DSPlayCard(none);
        scn.DSChooseCard(leia);
        scn.LSPlayCard(barriers, "Cancel");
        scn.PassAllResponses();
        assertAtLocation(chamber, leia);
        assertInZone(Zone.LOST_PILE, none);
        assertInZone(Zone.USED_PILE, barriers);
    }

    @Test
    public void InconsequentialBarriersCancelsSetForStun() {
        var scn = GetScenario();
        var barriers = scn.GetLSCard("barriers");
        var luke = scn.GetLSCard("luke");
        var stun = scn.GetDSCard("stun");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(barriers);
        scn.MoveCardsToDSHand(stun);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(stun);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.LSPlayCard(barriers, "Cancel");
        scn.PassAllResponses();
        assertAtLocation(site, luke);
        assertInZone(Zone.LOST_PILE, stun);
        assertInZone(Zone.USED_PILE, barriers);
    }
}
