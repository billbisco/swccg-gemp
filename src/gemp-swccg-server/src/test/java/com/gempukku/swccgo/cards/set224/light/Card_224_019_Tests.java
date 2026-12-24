package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_224_019_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("ops", "7_300"); // Ralltiir Operations / In The Hands Of The Empire
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("liberator", "224_19");
                    put("ezra", "219_33"); // Ezra, Hero Of Phoenix Squadron (deploy 5)
                    put("xwing", "1_146"); // X-wing
                    put("tibrin", "6_87"); // Tibrin (your system)
                    put("pilot", "2_21"); // Tiree (not Phoenix Squadron, deploy 2)
                }},
                new HashMap<>() {{
                    put("kessel", "1_288"); // Kessel (opponent's battleground system)
                    put("counter", "1_238"); // Counter Assault
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void LiberatorStatsAreCorrect() {
        /**
         * Title: Liberator
         * Side: Light
         * Type: Starship
         * Subtype: CAPITAL
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 5
         * Armor: 4
         * Hyperspeed: 3
         * Forfeit: 7
         * Icons: Starship, Nav Computer, Scomp Link, Pilot, Virtual Set 24
         * Keywords: Phoenix Squadron, Ship Docking Capability
         * Set: Virtual Set 24
         * Lore: Phoenix Squadron.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("liberator").getBlueprint();

        assertEquals("Liberator", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Phoenix Squadron.", card.getLore());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PHOENIX_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LiberatorAddsPilotsAndPassengersAndHasPermanentPilotOfAbilityTwo() {
        var bp = Start().GetLSCard("liberator").getBlueprint();
        assertEquals(3, bp.getPilotCapacity());
        assertEquals(4, bp.getPassengerCapacity());
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("liberator"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("tibrin")));
        assertEquals(5, scn.GetPower(scn.GetLSCard("liberator")));
    }

    private int CostAboard(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("liberator"));
        scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(pilot));
        scn.LSChooseCard(scn.GetLSCard("liberator"));
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("liberator"), scn.GetLSCard(pilot)));
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void LiberatorMakesPhoenixSquadronPilotsDeployMinusOneAboard() {
        assertEquals(4, CostAboard("ezra"));
        assertEquals(2, CostAboard("pilot"));
    }

    private int DrainWithRalltiirOperationsFlipped(String ship, boolean opponentsSystem) {
        var scn = Start();
        scn.GetDSCard("ops").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("ops"));
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("ops"), true);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        var system = opponentsSystem ? scn.GetDSCard("kessel") : scn.GetLSCard("tibrin");
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSCard("ops").isFlipped());
        if (!scn.LSForceDrainAvailable(system)) return 0;
        return LSDrain(scn, system);
    }

    @Test
    public void LiberatorAtOpponentsBattlegroundSystemStopsForceDrainBeingReduced() {
        //test1: with Liberator; test2: another starship; test3: Liberator at your own system
        int full = DrainWithRalltiirOperationsFlipped("liberator", true); //test1
        assertEquals(full - 1, DrainWithRalltiirOperationsFlipped("xwing", true)); //test2
        assertEquals(DrainWithRalltiirOperationsFlipped("xwing", false), DrainWithRalltiirOperationsFlipped("liberator", false)); //test3
    }

    @Test
    public void LiberatorAtOpponentsBattlegroundSystemStopsForceDrainBeingCanceled() {
        for (String ship : new String[]{"liberator", "xwing"}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard(ship));
            scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            scn.LSForceDrainAt(scn.GetDSCard("kessel"));
            boolean offered = false;
            for (int i = 0; i < 20 && scn.IsActiveForceDrain(); i++) {
                if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("counter"), "Cancel")) offered = true;
                Step(scn);
            }
            assertEquals(ship.equals("xwing"), offered);
        }
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
