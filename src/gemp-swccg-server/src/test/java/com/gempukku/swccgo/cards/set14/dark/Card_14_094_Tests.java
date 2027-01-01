package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** After Her! */
public class Card_14_094_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("afterHer", "14_94");
                    put("vader", "1_164"); // Admiral Motti
                    put("a", "1_194"); // Stormtrooper
                    put("b", "1_194"); // Stormtrooper
                    put("c", "1_194"); // Stormtrooper
                    put("d", "1_194"); // Stormtrooper
                    put("e", "1_194"); // Stormtrooper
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
    public void AfterHerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("afterHer").getBlueprint();
        
        assertEquals("After Her!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Control));
        assertFalse(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Opponent Force drains with luke; the drained player deploys the Effect on the location. */
    private void DeployAfterForceDrain(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var afterHer = scn.GetDSCard("afterHer");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dstart, luke);
        scn.MoveCardsToDSHand(afterHer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dstart);
        scn.PassForceDrainStartResponses();
        scn.PassForceDrainPendingResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.DSPlayCard(afterHer);
        scn.DSChooseCard(dstart);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dstart, afterHer));
    }

    @Test
    public void AfterHerDeploysOnTheLocationWhereOpponentJustForceDrainedYou() {
        var scn = GetScenario();
        scn.StartGame();
        DeployAfterForceDrain(scn);
    }

    @Test
    public void AfterHerMayNotDeployAfterYourOwnForceDrain() {
        var scn = GetScenario();
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, vader);
        scn.MoveCardsToDSHand(afterHer);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(dstart);
        scn.PassForceDrainStartResponses();
        scn.PassForceDrainPendingResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Control action");
        scn.LSExpectDecision("Choose Control action");
        assertInHand(afterHer);
    }

    @Test
    public void AfterHerAddsOneToOpponentsForceDrainsHereOnly() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var afterHer = scn.GetDSCard("afterHer");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, afterHer);
        scn.MoveCardsToLocation(dstart, luke);
        scn.MoveCardsToLocation(lstart, han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
        scn.PassForceDrainPendingResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Control action");
        scn.DSPass();
        scn.LSForceDrainAt(lstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void AfterHerDoesNotAddToYourForceDrains() {
        var scn = GetScenario();
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, afterHer);
        scn.MoveCardsToLocation(dstart, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(dstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void AfterHerAddsOneToEachOfYourBattleDestinyDrawsHereNotOpponents() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var a = scn.GetDSCard("a");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, afterHer);
        scn.MoveCardsToLocation(dstart, vader, a, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(dstart);
        scn.PassBattleStartResponses();
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void AfterHerDoesNotAddToBattleDestinyDrawsElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var a = scn.GetDSCard("a");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, afterHer);
        scn.MoveCardsToLocation(dstart, vader, a, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(dstart);
        scn.PassBattleStartResponses();
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void AfterHerMayBePlacedInUsedPileToRetrieveFourForceIfYouControlTheLocation() {
        var scn = GetScenario();
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var a = scn.GetDSCard("a");
        var b = scn.GetDSCard("b");
        var c = scn.GetDSCard("c");
        var d = scn.GetDSCard("d");
        var e = scn.GetDSCard("e");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, afterHer);
        scn.MoveCardsToLocation(dstart, vader);
        scn.MoveCardsToTopOfDSLostPile(a, b, c, d, e);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(afterHer);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, afterHer);
        assertEquals(lost - 4, scn.GetDSLostPileCount());
    }

    @Test
    public void AfterHerMayNotRetrieveForceWithoutControl() {
        var scn = GetScenario();
        //test1: nobody here
        //test2: opponent also here
        var luke = scn.GetLSCard("luke");
        var afterHer = scn.GetDSCard("afterHer");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, afterHer);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(afterHer)); //test1
        scn.MoveCardsToLocation(dstart, vader, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(afterHer)); //test2
    }
}
