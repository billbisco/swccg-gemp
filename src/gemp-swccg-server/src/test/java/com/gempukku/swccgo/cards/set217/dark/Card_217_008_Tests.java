package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_008_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "7_299"); // ISB Operations (makes them ISB agents)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ison", "217_8");
                    put("adjacent", "3_144"); // Hoth: Defensive Perimeter
                    put("yularen", "201_22"); // Colonel Wullf Yularen (ISB agent, ability 2)
                    put("kallus", "203_22"); // Agent Kallus (ISB agent, ability 3)
                    put("treidum", "201_26"); // Lt. Pol Treidum (ISB agent, ability 1)
                    put("tarkin", "204_45"); // Tarkin (ISB agent)
                    put("storm", "1_194"); // Stormtrooper (not unique)
                    put("veers", "3_87"); // General Veers (ability 3)
                    put("ozzel", "3_82"); // Admiral Ozzel (not an ISB agent, ability 2)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_149"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void DeputyDirectorHarusIsonStatsAreCorrect() {
        /**
         * Title: Deputy Director Harus Ison
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 4
         * Icons: Imperial, Pilot, Warrior, Virtual Set 17
         * Keywords: Leader
         * Set: Virtual Set 17
         * Lore: ISB leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ison").getBlueprint();

        assertEquals("Deputy Director Harus Ison", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("ISB leader.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DeputyDirectorHarusIsonLetsUniqueImperialOfAbilityLessThanThreeMoveDuringYourDeployPhase() {
        //test1: unique, ability < 3, here; test2: moves for the usual cost; test3: once
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("ison"), scn.GetDSCard("ozzel"), scn.GetDSCard("treidum"), scn.GetDSCard("storm"), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(scn.GetDSCard("adjacent"), scn.GetDSCard("yularen"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ison"), "Make a regular move"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("ison"), "Make a regular move");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("ozzel"), scn.GetDSCard("treidum"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetDSCard("veers"), scn.GetDSCard("yularen"), scn.GetDSCard("ison")));
        scn.DSChooseCard(scn.GetDSCard("ozzel"));
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("adjacent"), scn.GetDSCard("ozzel"));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ison"), "Make a regular move")); //test3
    }

    private VirtualTableScenario Deploy(String companion) {
        var scn = Start();
        scn.GetDSCard("operations").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("operations"));
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(companion));
        scn.MoveCardsToDSHand(scn.GetDSCard("ison"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("kallus"), scn.GetDSCard("tarkin"), scn.GetDSCard("veers"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("ison"));
        scn.DSChooseCard(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("ison"), "Place ISB agent");
        return scn;
    }

    @Test
    public void DeputyDirectorHarusIsonWhenDeployedExchangesIsbAgentHereWithOneFromUsedPileForFree() {
        //test1: an ISB agent with another title, not Tarkin, not another Imperial; test2: here and for free
        var scn = Deploy("yularen");
        scn.DSUseCardAction(scn.GetDSCard("ison"), "Place ISB agent");
        scn.DSChooseCard(scn.GetDSCard("yularen"));
        int force = scn.GetDSForcePileCount();
        for (int i = 0; i < 6 && !DSMayChoose(scn, "kallus"); i++) scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "kallus")); //test1
        assertTrue(DSOnlySees(scn, "tarkin"));
        assertTrue(DSOnlySees(scn, "veers"));
        assertTrue(DSOnlySees(scn, "yularen"));
        scn.DSChooseCard(scn.GetDSCard("kallus"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kallus")); //test2
        assertEquals(force, scn.GetDSForcePileCount());
        assertNotAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("yularen"));
    }

    @Test
    public void DeputyDirectorHarusIsonWhenDeployedMayDecline() {
        var scn = Deploy("yularen");
        scn.DSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("yularen"), scn.GetDSCard("ison"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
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
