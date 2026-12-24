package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("celebration", "7_57");
                    put("system", "12_73");
                    put("bay", "12_74");
                    put("senate", "12_75");
                    put("street", "7_127");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("traffic", "1_66");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("square", "7_278");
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
    public void CoruscantCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("celebration").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** Coruscant with two battleground sites and one that is not. */
    private void PutCoruscantOnTable(VirtualTableScenario scn) {
        var system = scn.GetLSCard("system");
        var bay = scn.GetLSCard("bay");
        var street = scn.GetLSCard("street");
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(street, scn.gameState().getLocationPlacement(scn.game(), street, "Coruscant", null).getFirst());
        scn.MoveLocationToTable(senate);
    }

    @Test
    public void CoruscantCelebrationDeploysOnCoruscantSystemWhenYouOccupyTwoCoruscantBattlegroundSites() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");
        var system = scn.GetLSCard("system");
        var bay = scn.GetLSCard("bay");
        var street = scn.GetLSCard("street");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        PutCoruscantOnTable(scn);
        scn.MoveCardsToLocation(bay, luke);
        scn.MoveCardsToLocation(street, leia);
        scn.MoveCardsToLSHand(celebration);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(celebration);
        assertTrue(scn.LSHasCardChoicesNotAvailable(bay, street));
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(system, celebration));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void CoruscantCelebrationCannotDeployWhenOneOccupiedSiteIsNotABattleground() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");
        var bay = scn.GetLSCard("bay");
        var senate = scn.GetLSCard("senate");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        PutCoruscantOnTable(scn);
        scn.MoveCardsToLocation(bay, luke);
        scn.MoveCardsToLocation(senate, leia);
        scn.MoveCardsToLSHand(celebration);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(celebration));
    }

    /** Characters also stand at a site that is not a battleground and on another planet. */
    private void OccupyBothSitesWithCelebrationOnTable(VirtualTableScenario scn) {
        var celebration = scn.GetLSCard("celebration");
        var system = scn.GetLSCard("system");
        var bay = scn.GetLSCard("bay");
        var street = scn.GetLSCard("street");
        var senate = scn.GetLSCard("senate");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        PutCoruscantOnTable(scn);
        scn.AttachCardsTo(system, celebration);
        scn.MoveCardsToLocation(bay, luke, vader);
        scn.MoveCardsToLocation(street, leia);
        scn.MoveCardsToLocation(senate, han);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(5));
    }

    @Test
    public void CoruscantCelebrationRetrievesOneForceForEachCoruscantBattlegroundSiteYouOccupyInYourControlPhase() {
        var scn = GetScenario();
        //test1: 2 Force for two battleground sites, even when the opponent is there too
        //test2: only once per control phase
        var celebration = scn.GetLSCard("celebration");

        scn.StartGame();
        OccupyBothSitesWithCelebrationOnTable(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(celebration);
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetLSLostPileCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(celebration)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost - 2, scn.GetLSLostPileCount());
    }

    @Test
    public void CoruscantCelebrationRetrievesAtEndOfControlPhaseWhenNotDoneBefore() {
        var scn = GetScenario();

        scn.StartGame();
        OccupyBothSitesWithCelebrationOnTable(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost - 2, scn.GetLSLostPileCount());
    }

    @Test
    public void CoruscantCelebrationDoesNotRetrieveInOpponentsControlPhase() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");

        scn.StartGame();
        OccupyBothSitesWithCelebrationOnTable(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(celebration));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void CoruscantCelebrationIsCanceledWhenOpponentControlsCoruscantSystem() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");
        var system = scn.GetLSCard("system");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        OccupyBothSitesWithCelebrationOnTable(scn);
        scn.MoveCardsToLocation(system, tie);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, celebration);
    }

    @Test
    public void CoruscantCelebrationIsNotCanceledWhenOpponentControlsACoruscantSite() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");
        var system = scn.GetLSCard("system");
        var vader = scn.GetDSCard("vader");
        var square = scn.GetDSCard("square");

        scn.StartGame();
        PutCoruscantOnTable(scn);
        scn.MoveLocationToTable(square);
        scn.AttachCardsTo(system, celebration);
        scn.MoveCardsToLocation(square, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(system, celebration));
    }

    @Test
    public void CoruscantCelebrationIsImmuneToAlter() {
        var scn = GetScenario();
        var celebration = scn.GetLSCard("celebration");
        var traffic = scn.GetLSCard("traffic");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        OccupyBothSitesWithCelebrationOnTable(scn);
        scn.MoveCardsToLSSideOfTable(traffic);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(traffic));
        assertFalse(scn.DSHasCardChoiceAvailable(celebration));
    }
}
