package com.gempukku.swccgo.cards.set14.dark;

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

public class Card_14_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red5", "2_71");
                    put("red2", "2_70");
                    put("biggs", "1_3");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("dfs", "14_118");
                    put("battleship", "12_184");
                    put("devastator", "1_301");
                    put("vader", "1_168");
                    put("custom", "1_306");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Dfs327StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dfs").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DROID_STARFIGHTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
            add(Icon.TRADE_FEDERATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DFS_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void Dfs327IsPowerPlusThreeWhileAtSameSystemAsYourBattleship() {
        var scn = GetScenario();
        //test1: not with a Star Destroyer, not with a battleship elsewhere
        //test2: +3 with a battleship at the same system
        var dfs = scn.GetDSCard("dfs");
        var battleship = scn.GetDSCard("battleship");
        var devastator = scn.GetDSCard("devastator");
        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, dfs, devastator);
        assertEquals(2, scn.GetPower(dfs)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), battleship);
        assertEquals(2, scn.GetPower(dfs));
        scn.MoveCardsToLocation(system, battleship);
        assertEquals(2 + 3, scn.GetPower(dfs)); //test2
        assertEquals(6, scn.GetPower(battleship));
    }

    /** DFS-327 and a battleship are at Dantooine; Red 5 is there, Red 2 is at Tibrin. */
    private void DfsGuardsBattleship(VirtualTableScenario scn) {
        var red5 = scn.GetLSCard("red5");
        var red2 = scn.GetLSCard("red2");
        var biggs = scn.GetLSCard("biggs");
        var corvette = scn.GetLSCard("corvette");
        var dfs = scn.GetDSCard("dfs");
        var battleship = scn.GetDSCard("battleship");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dfs, battleship, red5, corvette);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red2);
        scn.MoveCardsToLSHand(biggs);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(10);
    }

    private void LSDeploysAboardFor(VirtualTableScenario scn, PhysicalCardImpl pilot, PhysicalCardImpl starship, int cost) {
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pilot);
        scn.LSChooseCard(starship);
        PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
        scn.PassAllResponses();
        assertEquals(force - cost, scn.GetLSForcePileCount());
        assertTrue(scn.IsAttachedTo(starship, pilot));
    }

    @Test
    public void Dfs327MakesOpponentsPilotDeployPlusTwoToStarfighterAtThisSystem() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var red5 = scn.GetLSCard("red5");
        scn.StartGame();
        DfsGuardsBattleship(scn);
        LSDeploysAboardFor(scn, biggs, red5, 2 + 2);
    }

    @Test
    public void Dfs327DoesNotMakePilotsDeployMoreToStarfightersElsewhere() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var red2 = scn.GetLSCard("red2");
        scn.StartGame();
        DfsGuardsBattleship(scn);
        LSDeploysAboardFor(scn, biggs, red2, 2);
    }

    @Test
    public void Dfs327DoesNotMakePilotsDeployMoreToCapitalStarships() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        DfsGuardsBattleship(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(biggs);
        scn.LSChooseCard(corvette);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(corvette, biggs));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void Dfs327DoesNotMakePilotsDeployMoreWithoutYourBattleshipAtSameSystem() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var red5 = scn.GetLSCard("red5");
        var battleship = scn.GetDSCard("battleship");
        scn.StartGame();
        DfsGuardsBattleship(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), battleship);
        LSDeploysAboardFor(scn, biggs, red5, 2);
    }

    @Test
    public void Dfs327DoesNotMakeYourPilotsDeployMore() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var custom = scn.GetDSCard("custom");
        var dfs = scn.GetDSCard("dfs");
        var battleship = scn.GetDSCard("battleship");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dfs, battleship, custom);
        scn.MoveCardsToDSHand(vader);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(vader);
        scn.DSChooseCard(custom);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(custom, vader));
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void Dfs327MakesPilotDeployingSimultaneouslyWithStarfighterCostTwoMoreAtThisSystem() {
        var scn = GetScenario();
        //test1: 3 for Red 5, 2 + 2 for Biggs
        var red5 = scn.GetLSCard("red5");
        var biggs = scn.GetLSCard("biggs");
        scn.StartGame();
        DfsGuardsBattleship(scn);
        scn.MoveCardsToLSHand(red5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(red5);
        scn.LSExpectDecision("simultaneously deploy aboard");
        scn.LSChooseCard(biggs);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(red5, biggs));
        assertEquals(force - (3 + 2 + 2), scn.GetLSForcePileCount()); //test1
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
