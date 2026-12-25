package com.gempukku.swccgo.cards.set106.light;

import static org.junit.Assert.assertTrue;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("faithful", "106_3");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("scomp", "1_108");
                    put("scomp2", "1_108");
                    put("trooper", "1_28");
                    put("ra7", "2_16");
                    put("moseisley", "1_133");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
                    put("r4m9", "1_193");
                    put("cantina", "1_290");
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
    public void FaithfulServiceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("faithful").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void FaithfulServiceDeploysOnlyOnOpponentsLocation() {
        var scn = GetScenario();
        var faithful = scn.GetLSCard("faithful");
        scn.StartGame();
        scn.MoveCardsToLSHand(faithful);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(faithful);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), faithful));
    }

    /** The Effect is on the Marketplace; Vader drains for 2 at Mos Eisley. */
    private void DSDrainsForTwo(VirtualTableScenario scn) {
        var moseisley = scn.GetLSCard("moseisley");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(moseisley, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(moseisley);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Choose Force to lose"));
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void FaithfulServiceLetsDroidFromHandSatisfyForceLossUpToItsForfeit() {
        var scn = GetScenario();
        //test1: a droid of forfeit 3 pays the whole Force drain of 2
        //test2: only the droid is lost
        var faithful = scn.GetLSCard("faithful");
        var ra7 = scn.GetLSCard("ra7");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), faithful);
        scn.MoveCardsToLSHand(ra7);
        DSDrainsForTwo(scn);
        scn.LSChooseCard(ra7);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain()); //test1
        assertInZone(Zone.LOST_PILE, ra7); //test2
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void FaithfulServiceLetsDroidFromReserveDeckSatisfyForceLoss() {
        var scn = GetScenario();
        var faithful = scn.GetLSCard("faithful");
        var ra7 = scn.GetLSCard("ra7");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), faithful);
        scn.MoveCardsToTopOfLSReserveDeck(ra7);
        DSDrainsForTwo(scn);
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertInZone(Zone.LOST_PILE, ra7);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void FaithfulServiceDoesNotHelpOtherCardsSatisfyForceLoss() {
        var scn = GetScenario();
        //test1: Luke, of forfeit 7, pays for 1 Force
        var faithful = scn.GetLSCard("faithful");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), faithful);
        scn.MoveCardsToLSHand(luke);
        DSDrainsForTwo(scn);
        scn.LSChooseCard(luke);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Choose Force to lose"));
        assertEquals(1, scn.GetForceDrainRemaining()); //test1
    }

    @Test
    public void FaithfulServiceMustBeOnTableForDroidToSatisfyMore() {
        var scn = GetScenario();
        var ra7 = scn.GetLSCard("ra7");
        scn.StartGame();
        scn.MoveCardsToLSHand(ra7);
        DSDrainsForTwo(scn);
        scn.LSChooseCard(ra7);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Choose Force to lose"));
        assertEquals(1, scn.GetForceDrainRemaining());
    }

    @Test
    public void FaithfulServiceDoesNotHelpOpponentsDroids() {
        var scn = GetScenario();
        var faithful = scn.GetLSCard("faithful");
        var luke = scn.GetLSCard("luke");
        var r4m9 = scn.GetDSCard("r4m9");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), faithful);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        scn.MoveCardsToDSHand(r4m9);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Choose Force to lose"));
        assertEquals(2, scn.GetForceDrainTotal());
        scn.DSChooseCard(r4m9);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Choose Force to lose"));
        assertEquals(1, scn.GetForceDrainRemaining());
    }

    @Test
    public void FaithfulServiceLetsDroidFromHandSatisfyBattleDamageUpToItsForfeit() {
        var scn = GetScenario();
        //test1: battle damage of 5 less forfeit 3
        var faithful = scn.GetLSCard("faithful");
        var ra7 = scn.GetLSCard("ra7");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, faithful);
        scn.MoveCardsToLSHand(ra7);
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        assertEquals(6 - 1, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(ra7);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Choose Force to lose"));
        assertEquals(5 - 3, scn.GetUnpaidLSBattleDamage()); //test1
    }

    /** Vader drains where R2-D2 is, or not; Light Side holds two Scomp Link Access. */
    private void DSDrainsWithDroidAt(VirtualTableScenario scn, PhysicalCardImpl droidSite) {
        var faithful = scn.GetLSCard("faithful");
        var ra7 = scn.GetLSCard("ra7");
        var scomp = scn.GetLSCard("scomp");
        var scomp2 = scn.GetLSCard("scomp2");
        var moseisley = scn.GetLSCard("moseisley");
        var vader = scn.GetDSCard("vader");
        scn.AttachCardsTo(scn.GetDSStartingLocation(), faithful);
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(moseisley, vader);
        scn.MoveCardsToLocation(droidSite, ra7);
        scn.MoveCardsToLSHand(scomp, scomp2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(moseisley);
    }

    @Test
    public void FaithfulServiceLetsScompLinkAccessCancelForceDrainWhereYouHaveADroid() {
        var scn = GetScenario();
        var scomp = scn.GetLSCard("scomp");
        var moseisley = scn.GetLSCard("moseisley");
        scn.StartGame();
        DSDrainsWithDroidAt(scn, moseisley);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scomp));
        scn.LSPlayCard(scomp);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, scomp);
    }

    @Test
    public void FaithfulServiceDoesNotLetScompLinkAccessCancelForceDrainWhereYouHaveNoDroid() {
        var scn = GetScenario();
        var scomp = scn.GetLSCard("scomp");
        scn.StartGame();
        DSDrainsWithDroidAt(scn, scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(scomp));
            return scn.LSDecisionAvailable("Choose Force to lose");
        });
    }

    @Test
    public void FaithfulServiceLetsScompLinkAccessCancelOneForceDrainPerTurn() {
        var scn = GetScenario();
        var scomp = scn.GetLSCard("scomp");
        var scomp2 = scn.GetLSCard("scomp2");
        var moseisley = scn.GetLSCard("moseisley");
        var threepio = scn.GetLSCard("threepio");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        var otherSite = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(otherSite, tarkin, threepio);
        DSDrainsWithDroidAt(scn, moseisley);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scomp));
        scn.LSPlayCard(scomp);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(otherSite);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(scomp2));
            return scn.LSDecisionAvailable("Choose Force to lose");
        });
    }

    @Test
    public void FaithfulServiceIsCanceledIfOpponentControlsThisLocation() {
        var scn = GetScenario();
        //test1: stays while opponent controls only another site
        //test2: canceled when opponent controls its site
        var faithful = scn.GetLSCard("faithful");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, faithful);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(site, faithful)); //test1
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, faithful); //test2
    }

    @Test
    public void FaithfulServiceIsNotCanceledWhileYouOccupyThisLocation() {
        var scn = GetScenario();
        var faithful = scn.GetLSCard("faithful");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, faithful);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, faithful));
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void FaithfulServiceStillLetsScompLinkAccessCancelAfterItWasPlayedForItsOwnText() {
        var scn = GetScenario();
        var scomp = scn.GetLSCard("scomp");
        var moseisley = scn.GetLSCard("moseisley");
        scn.StartGame();
        // Played this turn, but not to cancel a Force drain
        scn.game().getModifiersQuerying().cardBeingPlayed(scn.GetLSCard("scomp2"));
        DSDrainsWithDroidAt(scn, moseisley);
        assertTrue(scn.game().getModifiersQuerying().getCardsPlayedThisTurn(scn.LS).contains(scn.GetLSCard("scomp2")));
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scomp));
        scn.LSPlayCard(scomp);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
    }
}
