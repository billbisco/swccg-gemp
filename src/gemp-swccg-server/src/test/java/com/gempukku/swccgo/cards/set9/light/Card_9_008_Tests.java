package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cracken", "9_8");
                    put("tala1", "9_84");
                    put("tala2", "9_85");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("spy", "6_103");
                    put("scout", "8_92");
                    put("trooper", "1_194");
                    put("tie", "1_304");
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
    public void ColonelCrackenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cracken").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CRACKEN);
        }});
    }

    @Test
    public void ColonelCrackenDeploysForTwoLessAboardTala1Only() {
        var scn = GetScenario();
        //test1: aboard Tala 1 he costs 1
        //test2: aboard Tala 2 he costs 3
        var cracken = scn.GetLSCard("cracken");
        var tala1 = scn.GetLSCard("tala1");
        var tala2 = scn.GetLSCard("tala2");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala1, tala2);
        scn.MoveCardsToLSHand(cracken);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(cracken, tala1);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void ColonelCrackenDeploysForFullCostAboardTala2() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var tala2 = scn.GetLSCard("tala2");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala2);
        scn.MoveCardsToLSHand(cracken);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(cracken, tala2);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void ColonelCrackenAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var tala1 = scn.GetLSCard("tala1");
        var tala2 = scn.GetLSCard("tala2");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala1, tala2);
        scn.BoardAsPilot(tala2, cracken);
        assertEquals(2 + 2, scn.GetPower(tala2));
    }

    @Test
    public void ColonelCrackenDrawsOneBattleDestinyWhilePilotingTala1() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var tala1 = scn.GetLSCard("tala1");
        var yavin = scn.GetLSCard("yavin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala1, tie);
        scn.BoardAsPilot(tala1, cracken);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ColonelCrackenDrawsNoBattleDestinyWhilePilotingTala2() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var tala2 = scn.GetLSCard("tala2");
        var yavin = scn.GetLSCard("yavin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala2, tie);
        scn.BoardAsPilot(tala2, cracken);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ColonelCrackenDoesNotAddABattleDestinyWhenAlreadyAbleToDraw() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var tala1 = scn.GetLSCard("tala1");
        var yavin = scn.GetLSCard("yavin");
        var luke = scn.GetLSCard("luke");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tala1, tie);
        scn.BoardAsPilot(tala1, cracken, luke);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    /** Dark Side deploys the card to the site. */
    private void DSDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(card, site);
    }

    private void AssertDSLosesExactlyOneForce(VirtualTableScenario scn) {
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void ColonelCrackenOpponentLosesOneForceWhenDeployingScoutToSameExteriorSite() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cracken);
        DSDeploys(scn, scout, scn.GetDSStartingLocation());
        AssertDSLosesExactlyOneForce(scn);
    }

    @Test
    public void ColonelCrackenOpponentLosesOneForceWhenDeployingSpyToRelatedExteriorSite() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var cantina = scn.GetLSCard("cantina");
        var spy = scn.GetDSCard("spy");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, cracken);
        DSDeploys(scn, spy, scn.GetDSStartingLocation());
        AssertDSLosesExactlyOneForce(scn);
    }

    @Test
    public void ColonelCrackenOpponentLosesNoForceWhenDeployingAnotherCharacter() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cracken);
        DSDeploys(scn, trooper, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), trooper);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void ColonelCrackenOpponentLosesNoForceWhenDeployingScoutToInteriorSite() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var cantina = scn.GetLSCard("cantina");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, cracken);
        DSDeploys(scn, scout, cantina);
        assertAtLocation(cantina, scout);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void ColonelCrackenOpponentLosesNoForceWhenDeployingScoutToUnrelatedSite() {
        var scn = GetScenario();
        var cracken = scn.GetLSCard("cracken");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), cracken);
        DSDeploys(scn, scout, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), scout);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }
}
