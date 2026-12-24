package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("barrier", "1_105");
                    put("portal", "6_66");
                    put("han", "1_11");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("bay", "1_129");
                    put("smoke", "5_69");
                    put("trap", "5_55");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
                    put("through", "12_161");
                }},
                30, 30,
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
    public void TheyreStillComingThroughStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("through").getBlueprint();

        assertEquals("They're Still Coming Through!", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void TheyreStillComingThroughCancelsRebelBarrier() {
        var scn = GetScenario();
        var barrier = scn.GetLSCard("barrier");
        var rebel = scn.GetLSCard("rebel");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        //test1: Rebel Barrier has no effect; test2: Used Interrupt
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rebel);
        scn.MoveCardsToDSHand(through, stormtrooper);
        scn.MoveCardsToLSHand(barrier);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(site);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(barrier);
    }

    @Test
    public void TheyreStillComingThroughCancelsItsATrap() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var trap = scn.GetLSCard("trap");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rebel, stormtrooper);
        scn.MoveCardsToDSHand(through);
        scn.MoveCardsToLSHand(trap);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.LSPlayCard(trap);
        scn.PassForceUseResponses();
        scn.DSPlayCard(through);
        scn.PassAllResponses();
        assertFalse(scn.IsBattleCanceled());
        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.USED_PILE, through);
    }

    @Test
    public void TheyreStillComingThroughRetargetsFallenPortalToUpToTwoOfOpponentsCharactersThere() {
        var scn = GetScenario();
        var portal = scn.GetLSCard("portal");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var bay = scn.GetLSCard("bay");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        //test1: only opponent's characters there, up to two; test2: they are lost instead of yours
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, stormtrooper, rebel, han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToDSHand(through);
        scn.MoveCardsToLSHand(portal);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bay);
        scn.PassForceUseResponses();
        scn.LSPlayCard(portal);
        scn.LSChooseCard(stormtrooper);
        scn.PrepareLSDestiny(7);
        scn.DSPlayCard(through, "Re-target");
        assertEquals(2, scn.DSGetChoiceMax()); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(rebel, han));
        assertTrue(scn.DSHasCardChoicesNotAvailable(luke, stormtrooper));
        scn.DSChooseCards(rebel, han);
        scn.PassAllResponses();
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rebel, han); //test2
        assertAtLocation(bay, stormtrooper);
    }

    private void Peek(VirtualTableScenario scn, PhysicalCardImpl through) {
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToDSHand(through);
        scn.DSActivateForceCheat(3);
        scn.MoveCardsToTopOfDSForcePile(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(vader);
        scn.DSPlayCard(through, "Peek");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void TheyreStillComingThroughPeeksAtTopCardOfForcePileAndReturnsIt() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        Peek(scn, through);
        scn.DSChoose("Return it");
        scn.PassAllResponses();
        assertEquals(vader, scn.GetTopOfDSForcePile());
    }

    @Test
    public void TheyreStillComingThroughPeeksAtTopCardOfForcePileAndPlacesItUnderForcePile() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        Peek(scn, through);
        int size = scn.GetDSForcePileCount();
        scn.DSChoose("Place it under Force Pile");
        scn.PassAllResponses();
        assertEquals(size, scn.GetDSForcePileCount());
        assertEquals(vader, scn.GetDSForcePile().getLast());
    }

    @Test
    public void TheyreStillComingThroughPeeksAtTopCardOfForcePileAndPlacesItUnderReserveDeck() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var through = scn.GetDSCard("through");

        scn.StartGame();
        Peek(scn, through);
        int size = scn.GetDSForcePileCount();
        scn.DSChoose("Place it under Reserve Deck");
        scn.PassAllResponses();
        assertEquals(size - 1, scn.GetDSForcePileCount());
        assertEquals(vader, scn.GetDSReserveDeck().getLast());
    }
}
