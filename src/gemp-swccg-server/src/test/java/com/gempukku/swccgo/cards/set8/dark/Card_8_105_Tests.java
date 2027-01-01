package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_105_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rtrooper", "1_28");
                    put("deactivate", "8_43");
                }},
                new HashMap<>() {{
                    put("hewex", "8_105");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("tarkin", "1_180");
                    put("bib", "6_98");
                    put("bunker", "8_160");
                    put("forest", "8_158");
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
    public void MajorHewexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hewex").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void MajorHewexAddsOneToTotalPowerForEachOfYourTroopersPresentAtSameSite() {
        var scn = GetScenario();
        //test1: two stormtroopers present add 2 to the total
        //test2: the opponent's trooper, a non-trooper and a trooper at another site add nothing
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        var rtrooper = scn.GetLSCard("rtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hewex, trooper1, trooper2, tarkin, luke, rtrooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int powers = scn.GetPower(hewex) + scn.GetPower(trooper1) + scn.GetPower(trooper2) + scn.GetPower(tarkin);
        assertEquals(powers + 2, scn.GetDSTotalPower()); //test1, test2
    }

    @Test
    public void MajorHewexAddsNothingToTotalPowerWithoutTroopers() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hewex, tarkin, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(scn.GetPower(hewex) + scn.GetPower(tarkin), scn.GetDSTotalPower());
    }

    @Test
    public void MajorHewexAddsOneToForfeitOfYourTroopersOnEndorWhileOnEndor() {
        var scn = GetScenario();
        //test1: your troopers at any Endor site
        //test2: your trooper on another planet, your non-trooper and the opponent's trooper get nothing
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var tarkin = scn.GetDSCard("tarkin");
        var bunker = scn.GetDSCard("bunker");
        var forest = scn.GetDSCard("forest");
        var rtrooper = scn.GetLSCard("rtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        int forfeit = trooper1.getBlueprint().getForfeit().intValue();
        int tarkinForfeit = scn.GetForfeit(tarkin);
        int opponentForfeit = scn.GetForfeit(rtrooper);
        scn.MoveCardsToLocation(bunker, hewex, trooper1, tarkin, rtrooper);
        scn.MoveCardsToLocation(forest, trooper2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper3);
        assertEquals(forfeit + 1, scn.GetForfeit(trooper1)); //test1
        assertEquals(forfeit + 1, scn.GetForfeit(trooper2));
        assertEquals(forfeit, scn.GetForfeit(trooper3)); //test2
        assertEquals(tarkinForfeit, scn.GetForfeit(tarkin));
        assertEquals(opponentForfeit, scn.GetForfeit(rtrooper));
    }

    @Test
    public void MajorHewexDoesNotAddToForfeitWhileNotOnEndor() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var forest = scn.GetDSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        int forfeit = trooper1.getBlueprint().getForfeit().intValue();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hewex, trooper1);
        scn.MoveCardsToLocation(forest, trooper2);
        assertEquals(forfeit, scn.GetForfeit(trooper1));
        assertEquals(forfeit, scn.GetForfeit(trooper2));
    }

    /** Light Side attempts to 'blow away' Bunker with 7 + 6. */
    private void AttemptDeactivateWithTotalOf13(VirtualTableScenario scn) {
        var deactivate = scn.GetLSCard("deactivate");
        var luke = scn.GetLSCard("luke");
        var bunker = scn.GetDSCard("bunker");
        scn.MoveCardsToLocation(bunker, luke);
        scn.AttachCardsTo(bunker, deactivate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(deactivate);
        scn.PassAllResponses();
    }

    @Test
    public void MajorHewexSubtractsOneFromDeactivateTheShieldGeneratorTotalWhileOnEndor() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var bunker = scn.GetDSCard("bunker");
        var forest = scn.GetDSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, hewex);
        AttemptDeactivateWithTotalOf13(scn);
        assertFalse(bunker.isBlownAway());
    }

    @Test
    public void MajorHewexDoesNotSubtractFromDeactivateTheShieldGeneratorWhileNotOnEndor() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hewex);
        AttemptDeactivateWithTotalOf13(scn);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(bunker.isBlownAway());
    }

    @Test
    public void MajorHewexAllowsImperialToDeployToBunkerAsReactWhileAtBunker() {
        var scn = GetScenario();
        //test1: the Imperial joins the battle
        //test2: its deploy cost is paid
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var bunker = scn.GetDSCard("bunker");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, hewex, luke);
        scn.MoveCardsToDSHand(trooper1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.LSUseCardAction(bunker, "Initiate battle");
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(hewex, "Deploy an Imperial as a 'react'");
        scn.PassAllResponses();
        assertAtLocation(bunker, trooper1); //test1
        assertTrue(scn.IsParticipatingInBattle(trooper1));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void MajorHewexDoesNotAllowAlienToDeployToBunkerAsReact() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var bib = scn.GetDSCard("bib");
        var bunker = scn.GetDSCard("bunker");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, hewex, luke);
        scn.MoveCardsToDSHand(bib);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.LSUseCardAction(bunker, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSCardActionAvailable(hewex));
    }

    @Test
    public void MajorHewexDoesNotAllowReactToAnotherSiteWhileAtBunker() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var bunker = scn.GetDSCard("bunker");
        var forest = scn.GetDSCard("forest");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(bunker, hewex);
        scn.MoveCardsToLocation(forest, trooper2, luke);
        scn.MoveCardsToDSHand(trooper1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.LSUseCardAction(forest, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSCardActionAvailable(hewex));
    }

    @Test
    public void MajorHewexDoesNotAllowReactToBunkerWhileAtAnotherSite() {
        var scn = GetScenario();
        var hewex = scn.GetDSCard("hewex");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var bunker = scn.GetDSCard("bunker");
        var forest = scn.GetDSCard("forest");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, hewex);
        scn.MoveCardsToLocation(bunker, trooper2, luke);
        scn.MoveCardsToDSHand(trooper1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.LSUseCardAction(bunker, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSCardActionAvailable(hewex));
    }
}
