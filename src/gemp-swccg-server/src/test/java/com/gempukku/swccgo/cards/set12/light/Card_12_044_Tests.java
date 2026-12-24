package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "12_44");
                    put("bay", "1_124");
                    put("system", "1_122");
                    put("wedge", "2_23");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("nabrun", "1_97");
                }},
                new HashMap<>() {{
                    put("retrieve", "11_91");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                    put("lost3", "1_194");
                    put("lost4", "1_194");
                    put("elis", "1_243");
                    put("vader", "1_168");
                    put("jungle", "1_298");
                    put("alter", "1_234");
                }}
        );
    }

    @Test
    public void InsurrectionAndAimHighStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals("Insurrection & Aim High", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void InsurrectionAndAimHighAddsOneToForfeitOfUniqueWeakCharacters() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var wedge = scn.GetLSCard("wedge");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, wedge, rebel, luke);
        int unique = scn.GetForfeit(wedge);
        int nonunique = scn.GetForfeit(rebel);
        int strong = scn.GetForfeit(luke);
        scn.MoveCardsToLSSideOfTable(combo);
        assertEquals(unique + 1, scn.GetForfeit(wedge));
        assertEquals(nonunique, scn.GetForfeit(rebel));
        assertEquals(strong, scn.GetForfeit(luke));
    }

    @Test
    public void InsurrectionAndAimHighDeploysOneDockingBayFromReserveDeckEachDeployPhase() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var bay = scn.GetLSCard("bay");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        //test1: only a docking bay
        //test2: once per deploy phase
        //test3: again in your next deploy phase
        scn.MoveCardsToLSSideOfTable(combo);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(bay, system);
        scn.LSUseCardAction(combo);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(combo)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(combo)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(combo)); //test3
    }

    @Test
    public void InsurrectionAndAimHighMakesOpponentUseForceToRetrieve() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var retrieve = scn.GetDSCard("retrieve");
        var lost1 = scn.GetDSCard("lost1");
        var lost2 = scn.GetDSCard("lost2");
        var lost3 = scn.GetDSCard("lost3");
        var lost4 = scn.GetDSCard("lost4");

        scn.StartGame();
        //test1: opponent may use X Force
        //test2: and then retrieves
        scn.MoveCardsToLSSideOfTable(combo);
        scn.MoveCardsToDSHand(retrieve);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.DSActivateForceCheat(3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.LSChoose("retrieve");
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to use 3 Force");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test1
        assertEquals(4 - 3 + 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void InsurrectionAndAimHighCancelsRetrievalWhenOpponentDoesNotUseForce() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var retrieve = scn.GetDSCard("retrieve");
        var lost1 = scn.GetDSCard("lost1");
        var lost2 = scn.GetDSCard("lost2");
        var lost3 = scn.GetDSCard("lost3");
        var lost4 = scn.GetDSCard("lost4");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(combo);
        scn.MoveCardsToDSHand(retrieve);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.DSActivateForceCheat(3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.LSChoose("retrieve");
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(4 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void InsurrectionAndAimHighCancelsRetrievalWhenOpponentCannotUseEnoughForce() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var retrieve = scn.GetDSCard("retrieve");
        var lost1 = scn.GetDSCard("lost1");
        var lost2 = scn.GetDSCard("lost2");
        var lost3 = scn.GetDSCard("lost3");
        var lost4 = scn.GetDSCard("lost4");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(combo);
        scn.MoveCardsToDSHand(retrieve);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.DSActivateForceCheat(3);
        scn.DrainDSForcePileTo(2);
        scn.DSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.LSChoose("retrieve");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertEquals(4 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void InsurrectionAndAimHighLimitsElisHelrotToOwnersMovePhaseAndExteriorSites() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var elis = scn.GetDSCard("elis");
        var vader = scn.GetDSCard("vader");
        var jungle = scn.GetDSCard("jungle");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not in owner's control phase
        //test2: only to an exterior site, in owner's move phase
        //test3: not in the other player's move phase
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToDSHand(elis);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(elis));
        scn.MoveCardsToLSSideOfTable(combo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(elis)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(elis);
        scn.DSChooseCard(dsSite);
        assertTrue(scn.DSHasCardChoiceAvailable(jungle)); //test2
        assertFalse(scn.DSHasCardChoiceAvailable(lsSite)); //test2
    }

    @Test
    public void InsurrectionAndAimHighKeepsElisHelrotFromOpponentsMovePhase() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var elis = scn.GetDSCard("elis");
        var vader = scn.GetDSCard("vader");
        var jungle = scn.GetDSCard("jungle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToDSHand(elis);
        scn.MoveCardsToLSSideOfTable(combo);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(elis));
    }

    @Test
    public void InsurrectionAndAimHighLimitsNabrunLeidsToOwnersMovePhaseAndExteriorSites() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");
        var nabrun = scn.GetLSCard("nabrun");
        var jungle = scn.GetDSCard("jungle");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not in owner's control phase
        //test2: only to an exterior site, in owner's move phase
        //test3: not in the other player's move phase
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToLSHand(nabrun);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(nabrun));
        scn.MoveCardsToLSSideOfTable(combo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(nabrun)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(dsSite);
        assertTrue(scn.LSHasCardChoiceAvailable(jungle)); //test2
        assertFalse(scn.LSHasCardChoiceAvailable(lsSite)); //test2
    }

    @Test
    public void InsurrectionAndAimHighKeepsNabrunLeidsFromOpponentsMovePhase() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");
        var nabrun = scn.GetLSCard("nabrun");
        var jungle = scn.GetDSCard("jungle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToLSSideOfTable(combo);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(nabrun));
    }
}
