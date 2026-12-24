package com.gempukku.swccgo.cards.set221.dark;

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

public class Card_221_025_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "7_299"); // ISB Operations (makes Imperials with "ISB" in lore ISB agents)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("webb", "3_11"); // Jeroen Webb (spy)
                    put("leia", "1_17"); // Leia Organa (spy)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("meero", "221_25");
                    put("yularen", "201_22"); // Colonel Wullf Yularen (ISB agent)
                    put("kallus", "203_22"); // Agent Kallus (ISB agent)
                    put("treidum", "201_26"); // Lt. Pol Treidum (ISB agent)
                    put("veers", "3_87"); // General Veers (not an ISB agent)
                    put("card1", "1_244");
                    put("card2", "1_243");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void LieutenantDedraMeeroStatsAreCorrect() {
        /**
         * Title: Lieutenant Dedra Meero
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Warrior, Virtual Set 21
         * Keywords: Female, Leader
         * Set: Virtual Set 21
         * Lore: Female ISB leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("meero").getBlueprint();

        assertEquals("Lieutenant Dedra Meero", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female ISB leader.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithObjective() {
        var scn = Start();
        scn.GetDSCard("operations").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("operations"));
        return scn;
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("webb"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("meero"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("meero"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("meero"), "power = 0");
        return scn;
    }

    @Test
    public void LieutenantDedraMeeroWhenDeployedMakesOpponentsSpyPresentPowerZeroUntilEndOfTurn() {
        //test1: a spy present, not one elsewhere, not another character; test2: power = 0; test3: until end of turn
        var scn = Deploy();
        scn.DSUseCardAction(scn.GetDSCard("meero"), "power = 0");
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia"))); //test1
        scn.DSChooseCard(scn.GetLSCard("webb"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(scn.GetLSCard("webb"))); //test2
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetPower(scn.GetLSCard("webb"))); //test3
    }

    @Test
    public void LieutenantDedraMeeroWhenDeployedMayDecline() {
        var scn = Deploy();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(1, scn.GetPower(scn.GetLSCard("webb")));
    }

    private int CostOf(VirtualTableScenario scn, String card) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        scn.LSPass();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        return force - scn.GetDSForcePileCount();
    }

    private VirtualTableScenario PlaceCard(boolean agentOnTable) {
        var scn = agentOnTable ? StartWithObjective() : Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("meero"), scn.GetDSCard("yularen"));
        scn.MoveCardsToDSHand(scn.GetDSCard("kallus"), scn.GetDSCard("treidum"), scn.GetDSCard("veers"), scn.GetDSCard("card1"), scn.GetDSCard("card2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void LieutenantDedraMeeroPlacesCardFromHandOnUsedPileToMakeNextIsbAgentDeployMinusOne() {
        //test1: a card from hand goes to Used Pile; test2: once per turn; test3: an Imperial who is no ISB agent is not cheaper
        //test4: the next ISB agent is; test5: the one after that is not
        var scn = PlaceCard(true);
        scn.DSUseCardAction(scn.GetDSCard("meero"), "Place card from hand");
        scn.DSChooseCard(scn.GetDSCard("card1"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card1")); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("meero"), "Place card from hand")); //test2
        assertEquals(3, CostOf(scn, "veers")); //test3
        assertEquals(3, CostOf(scn, "kallus")); //test4
        assertEquals(2, CostOf(scn, "treidum")); //test5
    }

    @Test
    public void LieutenantDedraMeeroReductionLastsOnlyThisTurn() {
        var scn = PlaceCard(true);
        scn.DSUseCardAction(scn.GetDSCard("meero"), "Place card from hand");
        scn.DSChooseCard(scn.GetDSCard("card1"));
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(4, CostOf(scn, "kallus"));
    }

    @Test
    public void LieutenantDedraMeeroNeedsIsbAgentOnTable() {
        var scn = PlaceCard(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("meero"), "Place card from hand"));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
