package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_233_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("revolution", "1_62");
                    put("alter", "1_71");
                    put("yoda", "4_2");
                    put("spearman", "8_12");
                }},
                new HashMap<>() {{
                    put("bargain", "7_233");
                    put("cavern", "6_165");
                    put("guard", "6_105");
                    put("labria", "1_184");
                    put("trooper", "1_194");
                    put("palace", "6_171");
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
    public void NoBargainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bargain").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void NoBargainDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var bargain = scn.GetDSCard("bargain");

        scn.StartGame();
        scn.MoveCardsToDSHand(bargain);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(bargain);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, bargain);
    }

    @Test
    public void NoBargainMakesRebelsDeployPlusTwoToJabbasPalaceSitesOnly() {
        var scn = GetScenario();
        //test1: four Force pays Luke's 3 elsewhere, but not 5 at a Jabba's Palace site
        //test2: five Force does
        var luke = scn.GetLSCard("luke");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(5);
        scn.DrainLSForcePileTo(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DrainLSForcePileTo(4);
        scn.LSDeployCard(luke);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(cavern)); //test1
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSForcePileCount());

        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.DrainLSForcePileTo(5);
        scn.LSDeployCardAndPassResponses(luke, cavern);
        assertAtLocation(cavern, luke); //test2
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void NoBargainDoesNotChangeRebelDeployCostWhileAnImperialIsAtAJabbasPalaceSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, trooper, scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.LSDeployCardAndPassResponses(luke, cavern);

        assertAtLocation(cavern, luke);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void NoBargainAddsOneToForfeitOfYourNonUniqueAliensAtJabbasPalaceSites() {
        var scn = GetScenario();
        //test1: your non-unique alien at the site
        //test2: your unique alien, opponent's non-unique alien and your non-unique alien elsewhere are unchanged
        //test3: the bonus ends when an Imperial arrives and returns when the Imperial leaves
        var spearman = scn.GetLSCard("spearman");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");
        var guard = scn.GetDSCard("guard");
        var labria = scn.GetDSCard("labria");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, guard, labria, spearman);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(2, scn.GetForfeit(guard)); //test1
        assertEquals(3, scn.GetForfeit(labria)); //test2
        assertEquals(1, scn.GetForfeit(spearman)); //test2

        scn.MoveCardsToLocation(cavern, trooper);
        assertEquals(1, scn.GetForfeit(guard)); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        assertEquals(2, scn.GetForfeit(guard)); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), guard);
        assertEquals(1, scn.GetForfeit(guard)); //test2
    }

    @Test
    public void NoBargainCancelsRevolutionPlayedOnJabbasPalaceSite() {
        var scn = GetScenario();
        var revolution = scn.GetLSCard("revolution");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(revolution);
        scn.LSChooseCard(cavern);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, revolution);
        assertFalse(cavern.isInverted());
    }

    @Test
    public void NoBargainDoesNotCancelRevolutionAtOtherSites() {
        var scn = GetScenario();
        var revolution = scn.GetLSCard("revolution");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(revolution);
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(site, revolution));
        assertTrue(site.isInverted());
    }

    @Test
    public void NoBargainCancelsRevolutionOnceTheLastImperialLeavesTheJabbasPalaceSites() {
        var scn = GetScenario();
        //test1: Revolution deploys and stays while an Imperial is at any Jabba's Palace site
        //test2: it is canceled once no Imperial is left there
        var revolution = scn.GetLSCard("revolution");
        var bargain = scn.GetDSCard("bargain");
        var cavern = scn.GetDSCard("cavern");
        var palace = scn.GetDSCard("palace");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveLocationToTable(palace);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(palace, trooper);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(revolution);
        scn.LSChooseCard(cavern);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(cavern, revolution)); //test1
        assertTrue(cavern.isInverted());

        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.IsAttachedTo(cavern, revolution)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.SkipToPhase(Phase.DRAW);

        assertInZone(Zone.LOST_PILE, revolution); //test2
        assertFalse(cavern.isInverted());
    }

    @Test
    public void NoBargainIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var yoda = scn.GetLSCard("yoda");
        var bargain = scn.GetDSCard("bargain");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoda);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
