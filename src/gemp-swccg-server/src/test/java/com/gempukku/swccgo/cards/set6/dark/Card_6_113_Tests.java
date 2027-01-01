package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_113_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scurrier", "7_52");
                    put("bantha", "2_76");
                    put("luke", "1_19");
                    put("ronto", "7_155");
                    put("sandcrawler", "7_156");
                }},
                new HashMap<>() {{
                    put("malakili", "6_113");
                    put("trooper", "1_194");
                    put("dewback", "7_312");
                    put("bubo", "6_138");
                    put("pit", "6_170");
                    put("sarlacc", "7_214");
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
    public void MalakiliStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("malakili").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MalakiliDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");
        var trooper = scn.GetDSCard("trooper");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        scn.MoveCardsToDSHand(malakili, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bubo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(malakili);
        scn.DSExpectDecision("Choose where to deploy");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void MalakiliSnaresCreaturePresentDuringYourControlPhaseOnce() {
        var scn = GetScenario();
        //test1: the opponent's creature and unoccupied creature vehicle may be chosen
        //test2: Dark Side owns the creature from now on and it stays here
        //test3: only one per control phase
        var scurrier = scn.GetLSCard("scurrier");
        var bantha = scn.GetLSCard("bantha");
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, scurrier, bantha);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(malakili, "Snare");
        assertTrue(scn.DSHasCardChoicesAvailable(scurrier, bantha)); //test1
        scn.DSChooseCard(scurrier);
        scn.PassAllResponses();
        assertEquals(scn.DS, scurrier.getOwner()); //test2
        assertAtLocation(scn.GetDSStartingLocation(), scurrier);
        assertEquals(scn.LS, bantha.getOwner());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(malakili, "Snare")); //test3
    }

    @Test
    public void MalakiliMayDeclineToSnare() {
        var scn = GetScenario();
        var scurrier = scn.GetLSCard("scurrier");
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, scurrier);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(malakili, "Snare"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(scn.LS, scurrier.getOwner());
        assertFalse(scn.DSCardActionAvailable(malakili, "Snare"));
    }

    @Test
    public void MalakiliSnaresUnoccupiedCreatureVehicle() {
        var scn = GetScenario();
        var bantha = scn.GetLSCard("bantha");
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, bantha);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(malakili, "Snare");
        scn.DSChooseCard(bantha);
        scn.PassAllResponses();
        assertEquals(scn.DS, bantha.getOwner());
        assertAtLocation(scn.GetDSStartingLocation(), bantha);
    }

    @Test
    public void MalakiliCannotSnareOccupiedCreatureVehicle() {
        var scn = GetScenario();
        var bantha = scn.GetLSCard("bantha");
        var luke = scn.GetLSCard("luke");
        var ronto = scn.GetLSCard("ronto");
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, bantha, ronto);
        scn.BoardAsPassenger(bantha, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(malakili, "Snare");
        assertTrue(scn.DSHasCardChoiceAvailable(ronto));
        assertFalse(scn.DSHasCardChoiceAvailable(bantha));
    }

    @Test
    public void MalakiliCannotSnareOtherVehicleYourOwnCreatureOrOneElsewhere() {
        var scn = GetScenario();
        var scurrier = scn.GetLSCard("scurrier");
        var sandcrawler = scn.GetLSCard("sandcrawler");
        var malakili = scn.GetDSCard("malakili");
        var dewback = scn.GetDSCard("dewback");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, sandcrawler, bubo, dewback);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scurrier);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(malakili, "Snare"));
    }

    @Test
    public void MalakiliCannotSnareDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var scurrier = scn.GetLSCard("scurrier");
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, scurrier);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(malakili, "Snare"));
    }

    private void BuboAndLukeOnMarketplaceAndMalakiliAt(VirtualTableScenario scn, PhysicalCardImpl malakilisSite) {
        var luke = scn.GetLSCard("luke");
        var malakili = scn.GetDSCard("malakili");
        var bubo = scn.GetDSCard("bubo");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bubo, luke);
        scn.MoveCardsToLocation(malakilisSite, malakili);
    }

    @Test
    public void MalakiliStopsCreaturesAtSameSiteFromAttacking() {
        var scn = GetScenario();
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        BuboAndLukeOnMarketplaceAndMalakiliAt(scn, scn.GetDSStartingLocation());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(bubo, "Initiate attack"));
    }

    @Test
    public void MalakiliDoesNotStopCreaturesAtOtherSiteFromAttacking() {
        var scn = GetScenario();
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        BuboAndLukeOnMarketplaceAndMalakiliAt(scn, scn.GetLSStartingLocation());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(bubo, "Initiate attack"));
    }

    @Test
    public void MalakiliStopsCreaturesAtSameSiteFromBeingAttacked() {
        var scn = GetScenario();

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        BuboAndLukeOnMarketplaceAndMalakiliAt(scn, scn.GetDSStartingLocation());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetDSStartingLocation(), "Initiate attack"));
    }

    @Test
    public void MalakiliDoesNotStopCreaturesAtOtherSiteFromBeingAttacked() {
        var scn = GetScenario();

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        BuboAndLukeOnMarketplaceAndMalakiliAt(scn, scn.GetLSStartingLocation());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCardActionAvailable(scn.GetDSStartingLocation(), "Initiate attack"));
    }

    @Test
    public void MalakiliDoesNotStopSarlaccFromAttacking() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var malakili = scn.GetDSCard("malakili");
        var pit = scn.GetDSCard("pit");
        var sarlacc = scn.GetDSCard("sarlacc");

        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, malakili, sarlacc, luke);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(sarlacc, "Initiate attack"));
    }

    @Test
    public void MalakiliDoesNotStopSarlaccFromBeingAttacked() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var malakili = scn.GetDSCard("malakili");
        var pit = scn.GetDSCard("pit");
        var sarlacc = scn.GetDSCard("sarlacc");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, malakili, sarlacc, luke);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCardActionAvailable(pit, "Initiate attack"));
    }
}
