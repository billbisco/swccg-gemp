package com.gempukku.swccgo.cards.set225.dark;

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

public class Card_225_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("fulminatrix", "225_20");
                    put("fleet", "225_34"); // Tracked Fleet
                    put("dqar", "211_19"); // D'Qar
                    put("dantooine", "1_282"); // (parsec 5)
                    put("sftie", "209_52"); // First Order Special Forces TIE
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FulminatrixStatsAreCorrect() {
        /**
         * Title: Fulminatrix
         * Side: Dark
         * Type: Starship
         * Subtype: CAPITAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 9
         * Power: 10
         * Armor: 8
         * Hyperspeed: 3
         * Forfeit: 9
         * Icons: Starship, Pilot, Nav Computer, Scomp Link, Episode Vii, First Order, Virtual Set 25
         * Keywords: Ship Docking Capability
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("fulminatrix").getBlueprint();

        assertEquals("Fulminatrix", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getDeployCost(), scn.epsilon);
        assertEquals(10, card.getPower(), scn.epsilon);
        assertEquals(8, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.FIRST_ORDER);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MANDATOR_IV_CLASS_DREADNAUGHT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Here() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dqar"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("fulminatrix"));
        return scn;
    }

    @Test
    public void FulminatrixCarriesFivePilotsFourPassengersThreeFirstOrderTIEsAndTwoVehicles() {
        var scn = Here();
        var card = scn.GetDSCard("fulminatrix").getBlueprint();
        assertEquals(5, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(3, card.getStarfighterOrTIECapacity());
        assertTrue(card.getStarfighterOrTIECapacityFilter().accepts(scn.game(), scn.GetDSCard("sftie")));
        assertFalse(card.getStarfighterOrTIECapacityFilter().accepts(scn.game(), scn.GetDSCard("tie")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("dantooine")));
    }

    private int LostByMoving(String from, String player) {
        var scn = Here();
        boolean light = player.equals(VirtualTableScenario.LS);
        var ship = light ? scn.GetLSCard("xwing") : scn.GetDSCard("destroyer");
        var other = from.equals("dantooine") ? scn.GetDSCard("dqar") : scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(scn.GetDSCard(from), ship);
        StepTo(scn, player, Phase.CONTROL);
        if (light) scn.LSActivateForceCheat(4);
        else scn.DSActivateForceCheat(4);
        StepTo(scn, player, Phase.MOVE);
        int lost = scn.GetLSLostPileCount() + scn.GetDSLostPileCount();
        if (light) scn.LSMoveCard(ship, other);
        else scn.DSMoveCard(ship, other);
        Settle(scn);
        assertAtLocation(other, ship);
        assertEquals(light ? 0 : lost, light ? scn.GetDSLostPileCount() : lost);
        return scn.GetLSLostPileCount() + scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void FulminatrixMakesOpponentLoseOneForceWhenAboutToMoveStarshipFromHere() {
        //test1: from here; test2: to here; test3: your own starship
        assertEquals(1, LostByMoving("dantooine", VirtualTableScenario.LS)); //test1
        assertEquals(0, LostByMoving("dqar", VirtualTableScenario.LS)); //test2
        assertEquals(0, LostByMoving("dantooine", VirtualTableScenario.DS)); //test3
    }

    @Test
    public void FulminatrixDeploysForTwoLessIfTrackedFleetOnTable() {
        for (boolean fleet : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("dqar"));
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            if (fleet) scn.AttachCardsTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet"));
            scn.MoveCardsToDSHand(scn.GetDSCard("fulminatrix"));
            DSReady(scn, 10);
            assertEquals(fleet ? 9 - 2 : 9, DSPays(scn, "fulminatrix", scn.GetDSCard("dantooine")));
        }
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
