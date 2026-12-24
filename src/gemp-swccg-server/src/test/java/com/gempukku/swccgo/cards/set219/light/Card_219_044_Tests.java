package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("steady", "219_44");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("wolfman1", "1_30"); // Shistavanen Wolfman
                    put("wolfman2", "1_30");
                    put("han", "1_11");
                    put("luke", "1_19"); // Luke Skywalker (immune to attrition < 3)
                    put("momaw", "1_20");
                    put("trooper1", "1_28");
                    put("gungan", "14_32"); // Gungan Energy Shield
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (immune to attrition < 5)
                    put("st1", "1_194");
                    put("alter", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SteadySteadyBargainingTableStatsAreCorrect() {
        /**
         * Title: Steady, Steady & Bargaining Table
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Episode I, Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("steady").getBlueprint();

        assertEquals("Steady, Steady & Bargaining Table", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        //each player has one battleground on table
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("steady"));
        return scn;
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void SteadySteadyBargainingTableYouInitiateBattlesForFreeAtYourBattlegroundsOnly() {
        for (boolean yours : new boolean[]{true, false}) {
            var scn = Start();
            var site = yours ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper1"), scn.GetDSCard("st1"));
            scn.SkipToLSTurn(Phase.BATTLE);
            int force = scn.GetLSForcePileCount();
            scn.LSInitiateBattle(site);
            assertEquals(yours ? force : force - 1, scn.GetLSForcePileCount());
        }
    }

    @Test
    public void SteadySteadyBargainingTableOpponentStillPaysToInitiateBattle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper1"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void SteadySteadyBargainingTableCancelsAllImmunityToAttritionWithTwoAliensOfTheSameSpecies() {
        //test1: with one Shistavanen and another alien nothing changes; test2: with two of them both players' immunity is canceled there
        //test3: not at another site
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wolfman1"), scn.GetLSCard("momaw"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertEquals(5, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon); //test1
        assertEquals(3, ImmunityOf(scn, scn.GetLSCard("luke")), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("wolfman2"));
        assertEquals(0, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon); //test2
        assertEquals(0, ImmunityOf(scn, scn.GetLSCard("luke")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(5, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon); //test3
    }

    private int CostToDeploy(VirtualTableScenario scn, String character) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.DSPass();
        return force - scn.GetLSForcePileCount();
    }

    private VirtualTableScenario AtYourDeployPhase() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("wolfman1"), scn.GetLSCard("wolfman2"), scn.GetLSCard("momaw"), scn.GetLSCard("han"), scn.GetLSCard("dunes"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(14);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void SteadySteadyBargainingTableReducesDeployCostOfOneAlienPerTurn() {
        //test1: a Rebel is not cheaper and does not use it up; test2: the first alien is; test3: the second is not
        var scn = AtYourDeployPhase();
        scn.LSDeployLocation(scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(3, CostToDeploy(scn, "han")); //test1
        assertEquals(2, CostToDeploy(scn, "wolfman1")); //test2
        assertEquals(3, CostToDeploy(scn, "wolfman2")); //test3
    }

    @Test
    public void SteadySteadyBargainingTableNeedsMoreBattlegroundsThanOpponent() {
        //test1: equal numbers: full cost; test2: with more battlegrounds later that turn, the next alien is cheaper
        var scn = AtYourDeployPhase();
        assertEquals(3, CostToDeploy(scn, "wolfman1")); //test1
        scn.LSDeployLocation(scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(2, CostToDeploy(scn, "wolfman2")); //test2
        assertEquals(2, CostToDeploy(scn, "momaw"));
    }

    @Test
    public void SteadySteadyBargainingTableOpponentMayUseThreeForceToCancelGunganEnergyShield() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("gungan"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(2);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("steady"), "Cancel Gungan"));
        scn.LSPass();
        scn.DSActivateForceCheat(2);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("steady"), "Cancel Gungan Energy Shield");
        scn.DSChooseCard(scn.GetLSCard("gungan"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("gungan"));
    }

    @Test
    public void SteadySteadyBargainingTableIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }
}
