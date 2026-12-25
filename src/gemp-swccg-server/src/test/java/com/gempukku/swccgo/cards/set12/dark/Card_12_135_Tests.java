package com.gempukku.swccgo.cards.set12.dark;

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

public class Card_12_135_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("retrieve", "11_32");
                    put("lost1", "1_28");
                    put("lost2", "1_28");
                    put("lost3", "1_28");
                    put("lost4", "1_28");
                    put("nabrun", "1_97");
                    put("luke", "1_19");
                    put("jungle", "1_137");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("combo", "12_135");
                    put("bay", "1_285");
                    put("system", "1_282");
                    put("praji", "1_167");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("elis", "1_243");
                }}
        );
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Imperial Arrest Order & Secret Plans", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void ImperialArrestOrderAndSecretPlansAddsOneToForfeitOfUniqueWeakCharacters() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var praji = scn.GetDSCard("praji");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, praji, trooper, vader);
        int unique = scn.GetForfeit(praji);
        int nonunique = scn.GetForfeit(trooper);
        int strong = scn.GetForfeit(vader);
        scn.MoveCardsToDSSideOfTable(combo);
        assertEquals(unique + 1, scn.GetForfeit(praji));
        assertEquals(nonunique, scn.GetForfeit(trooper));
        assertEquals(strong, scn.GetForfeit(vader));
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansDeploysOneDockingBayFromReserveDeckEachDeployPhase() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var bay = scn.GetDSCard("bay");
        var system = scn.GetDSCard("system");

        scn.StartGame();
        //test1: only a docking bay
        //test2: once per deploy phase
        //test3: again in your next deploy phase
        scn.MoveCardsToDSSideOfTable(combo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(bay, system);
        scn.DSUseCardAction(combo);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(combo)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(combo)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(combo)); //test3
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansMakesOpponentUseForceToRetrieve() {
        var scn = GetScenario();
        var retrieve = scn.GetLSCard("retrieve");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        //test1: opponent may use X Force
        //test2: and then retrieves
        scn.MoveCardsToDSSideOfTable(combo);
        scn.MoveCardsToLSHand(retrieve);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.LSActivateForceCheat(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.DSChoose("retrieve");
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to use 3 Force");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test1
        assertEquals(4 - 3 + 1, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansCancelsRetrievalWhenOpponentDoesNotUseForce() {
        var scn = GetScenario();
        var retrieve = scn.GetLSCard("retrieve");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(combo);
        scn.MoveCardsToLSHand(retrieve);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.LSActivateForceCheat(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.DSChoose("retrieve");
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(4 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansCancelsRetrievalWhenOpponentCannotUseEnoughForce() {
        var scn = GetScenario();
        var retrieve = scn.GetLSCard("retrieve");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(combo);
        scn.MoveCardsToLSHand(retrieve);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4);
        scn.LSActivateForceCheat(3);
        scn.DrainLSForcePileTo(2);
        scn.LSPlayCard(retrieve);
        scn.PassAllResponses();
        scn.DSChoose("retrieve");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(4 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansLimitsElisHelrotToOwnersMovePhaseAndExteriorSites() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");
        var elis = scn.GetDSCard("elis");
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
        scn.MoveCardsToDSSideOfTable(combo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(elis)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(elis);
        scn.DSChooseCard(dsSite);
        assertTrue(scn.DSHasCardChoiceAvailable(jungle)); //test2
        assertFalse(scn.DSHasCardChoiceAvailable(lsSite)); //test2
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansKeepsElisHelrotFromOpponentsMovePhase() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");
        var elis = scn.GetDSCard("elis");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToDSHand(elis);
        scn.MoveCardsToDSSideOfTable(combo);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(elis));
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansLimitsNabrunLeidsToOwnersMovePhaseAndExteriorSites() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");
        var luke = scn.GetLSCard("luke");
        var jungle = scn.GetLSCard("jungle");
        var combo = scn.GetDSCard("combo");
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
        scn.MoveCardsToDSSideOfTable(combo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(nabrun)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(dsSite);
        assertTrue(scn.LSHasCardChoiceAvailable(jungle)); //test2
        assertFalse(scn.LSHasCardChoiceAvailable(lsSite)); //test2
    }

    @Test
    public void ImperialArrestOrderAndSecretPlansKeepsNabrunLeidsFromOpponentsMovePhase() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");
        var luke = scn.GetLSCard("luke");
        var jungle = scn.GetLSCard("jungle");
        var combo = scn.GetDSCard("combo");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToDSSideOfTable(combo);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(nabrun));
    }
}
