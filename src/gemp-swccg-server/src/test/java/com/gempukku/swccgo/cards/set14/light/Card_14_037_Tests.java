package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** They Win This Round */
public class Card_14_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("theyWinThisRound", "14_37");
                    put("luke", "1_19"); // Luke Skywalker
                    put("a", "1_28"); // Rebel Trooper
                    put("b", "1_28"); // Rebel Trooper
                    put("c", "1_28"); // Rebel Trooper
                    put("d", "1_28"); // Rebel Trooper
                    put("e", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
                    put("maul", "1_165"); // Chief Bast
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
    public void TheyWinThisRoundStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("theyWinThisRound").getBlueprint();
        
        assertEquals("They Win This Round", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Opponent Force drains with vader; the drained player deploys the Effect on the location. */
    private void DeployAfterForceDrain(VirtualTableScenario scn) {
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var vader = scn.GetDSCard("vader");
        var lstart = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(lstart, vader);
        scn.MoveCardsToLSHand(theyWinThisRound);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(lstart);
        scn.PassForceDrainStartResponses();
        scn.PassForceDrainPendingResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.LSPlayCard(theyWinThisRound);
        scn.LSChooseCard(lstart);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(lstart, theyWinThisRound));
    }

    @Test
    public void TheyWinThisRoundDeploysOnTheLocationWhereOpponentJustForceDrainedYou() {
        var scn = GetScenario();
        scn.StartGame();
        DeployAfterForceDrain(scn);
    }

    @Test
    public void TheyWinThisRoundMayNotDeployAfterYourOwnForceDrain() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lstart, luke);
        scn.MoveCardsToLSHand(theyWinThisRound);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lstart);
        scn.PassForceDrainStartResponses();
        scn.PassForceDrainPendingResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Control action");
        scn.DSExpectDecision("Choose Control action");
        assertInHand(theyWinThisRound);
    }

    @Test
    public void TheyWinThisRoundAddsOneToOpponentsForceDrainsHereOnly() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var vader = scn.GetDSCard("vader");
        var maul = scn.GetDSCard("maul");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, theyWinThisRound);
        scn.MoveCardsToLocation(lstart, vader);
        scn.MoveCardsToLocation(dstart, maul);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(lstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
        scn.PassForceDrainPendingResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Control action");
        scn.LSPass();
        scn.DSForceDrainAt(dstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void TheyWinThisRoundDoesNotAddToYourForceDrains() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, theyWinThisRound);
        scn.MoveCardsToLocation(lstart, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lstart);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void TheyWinThisRoundAddsOneToEachOfYourBattleDestinyDrawsHereNotOpponents() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var a = scn.GetLSCard("a");
        var vader = scn.GetDSCard("vader");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, theyWinThisRound);
        scn.MoveCardsToLocation(lstart, luke, a, vader, storm);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(lstart);
        scn.PassBattleStartResponses();
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetLSTotalDestiny());
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void TheyWinThisRoundDoesNotAddToBattleDestinyDrawsElsewhere() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var a = scn.GetLSCard("a");
        var vader = scn.GetDSCard("vader");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, theyWinThisRound);
        scn.MoveCardsToLocation(lstart, luke, a, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(lstart);
        scn.PassBattleStartResponses();
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void TheyWinThisRoundMayBePlacedInUsedPileToRetrieveFourForceIfYouControlTheLocation() {
        var scn = GetScenario();
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var c = scn.GetLSCard("c");
        var d = scn.GetLSCard("d");
        var e = scn.GetLSCard("e");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, theyWinThisRound);
        scn.MoveCardsToLocation(lstart, luke);
        scn.MoveCardsToTopOfLSLostPile(a, b, c, d, e);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(theyWinThisRound);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, theyWinThisRound);
        assertEquals(lost - 4, scn.GetLSLostPileCount());
    }

    @Test
    public void TheyWinThisRoundMayNotRetrieveForceWithoutControl() {
        var scn = GetScenario();
        //test1: nobody here
        //test2: opponent also here
        var theyWinThisRound = scn.GetLSCard("theyWinThisRound");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(lstart, theyWinThisRound);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(theyWinThisRound)); //test1
        scn.MoveCardsToLocation(lstart, luke, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(theyWinThisRound)); //test2
    }
}
