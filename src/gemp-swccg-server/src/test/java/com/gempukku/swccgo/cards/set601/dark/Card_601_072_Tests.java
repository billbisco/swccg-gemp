package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("velken", "601_72");
                    put("tie", "1_304");
                    put("yavin4", "1_296");
                    put("rifle", "1_312"); // Blaster Rifle
                    put("pit", "6_170"); // Tatooine: Great Pit Of Carkoon
                    put("sarlacc", "7_214"); // Sarlacc
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VelkenTezeriStatsAreCorrect() {
        /**
         * Title: Velken Tezeri
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Jabbas Palace, Pilot, Warrior, Legacy Block 7
         * Keywords: Smuggler
         * Set: Virtual Block 7
         * Lore: Assigned by Jabba to work with Hermi Odle. Former technician for the Empire. Developed a method to remotely control seekers. Plotting to kill Jabba.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("velken").getBlueprint();

        assertEquals("Velken Tezeri", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Assigned by Jabba to work with Hermi Odle. Former technician for the Empire. Developed a method to remotely control seekers. Plotting to kill Jabba.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("pit"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    @Test
    public void VelkenTezeriAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("tie"));
        int before = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("velken"));
        assertEquals(before + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void VelkenTezeriMayNotBeAttacked() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("pit"), scn.GetDSCard("velken"), scn.GetDSCard("sarlacc"), scn.GetDSCard("st1"));
        var sarlacc = scn.GetDSCard("sarlacc");
        var querying = scn.game().getModifiersQuerying();
        assertTrue(querying.isProhibitedFromAttackingTarget(scn.gameState(), sarlacc, scn.GetDSCard("velken")));
        assertFalse(querying.isProhibitedFromAttackingTarget(scn.gameState(), sarlacc, scn.GetDSCard("st1")));
    }

    @Test
    public void VelkenTezeriMayNotTargetLukeWithWeapons() {
        //test1: Velken may target Han, not Luke; test2: another warrior may target Luke
        for (String shooter : List.of("velken", "st1")) {
            var scn = Start();
            var pit = scn.GetDSCard("pit");
            scn.MoveCardsToLocation(pit, scn.GetDSCard(shooter), scn.GetLSCard("luke"), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("rifle"));
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(pit);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle"), "Fire");
            scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")) || shooter.equals("velken")); //test1
            assertEquals(shooter.equals("st1"), scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))); //test2
        }
    }

    private VirtualTableScenario Deploy(String site) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("velken"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("velken"));
        scn.DSChooseCard(scn.GetDSCard(site));
        return scn;
    }

    @Test
    public void VelkenTezeriMakesOpponentUseOrLoseTwoForceWhenDeployedToBattlegroundOncePerGame() {
        //test1: opponent chooses to use; test2: or to lose; test3: once per game
        for (boolean use : new boolean[]{true, false}) {
            var scn = Deploy("pit");
            for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Use or lose 2 Force"); i++) Step(scn);
            int force = scn.GetLSForcePileCount();
            int lost = scn.GetLSLostPileCount();
            scn.LSChoose(use ? "Use 2 Force" : "Lose 2 Force");
            for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
            assertEquals(use ? force - 2 : force, scn.GetLSForcePileCount()); //test1
            assertEquals(use ? lost : lost + 2, scn.GetLSLostPileCount()); //test2
            scn.MoveCardsToDSHand(scn.GetDSCard("velken"));
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("velken"));
            scn.DSChooseCard(scn.GetDSCard("pit"));
            for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) {
                assertFalse(scn.LSDecisionAvailable("Use or lose 2 Force")); //test3
                Step(scn);
            }
        }
    }

    @Test
    public void VelkenTezeriMakesOpponentWithoutForceLoseTwo() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("velken"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSForcePileCount());
        int lost = scn.GetLSLostPileCount();
        scn.DSDeployCard(scn.GetDSCard("velken"));
        scn.DSChooseCard(scn.GetDSCard("pit"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void VelkenTezeriCostsOpponentNothingWhenDeployedToNonBattleground() {
        var scn = Deploy("plains");
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            assertFalse(scn.LSDecisionAvailable("Use or lose"));
            Step(scn);
        }
        assertAtLocation(scn.GetDSCard("plains"), scn.GetDSCard("velken"));
    }

    @Test
    public void VelkenTezeriMayAddOneToForceDrainWhilePresentAtPit() {
        //test1: at a pit; test2: may be declined; test3: not at another site
        var scn = Start();
        var pit = scn.GetDSCard("pit");
        scn.MoveCardsToLocation(pit, scn.GetDSCard("velken"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(pit);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("velken"), "Add 1 to Force drain");
        scn.DSUseCardAction(scn.GetDSCard("velken"), "Add 1 to Force drain");
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("pit"), scn.GetDSCard("velken"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(scn.GetDSCard("pit"));
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertEquals(before - 1, scn.GetLSLifeForceRemaining()); //test2
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("velken"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("velken"), "Add 1")); //test3
            Step(scn);
        }
    }

    @Test
    public void VelkenTezeriMakesSarlaccFerocityPlusOneWhilePresentAtPit() {
        var scn = Start();
        var querying = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetDSCard("pit"), scn.GetDSCard("sarlacc"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("velken"));
        float before = querying.getFerocity(scn.gameState(), scn.GetDSCard("sarlacc"), 0f);
        scn.MoveCardsToLocation(scn.GetDSCard("pit"), scn.GetDSCard("velken"));
        assertEquals(before + 1, querying.getFerocity(scn.gameState(), scn.GetDSCard("sarlacc"), 0f), scn.epsilon);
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
