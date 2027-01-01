package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("report", "7_82"); // All Wings Report In
                    put("attack", "7_97"); // Organized Attack
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("black2", "200_127");
                    put("pilot2", "1_173"); // DS-61-2
                    put("pilot3", "1_174"); // DS-61-3
                    put("pride", "7_236"); // Pride Of The Empire
                    put("other", "1_208");
                    put("dantooine", "1_282"); // Dantooine
                    put("tie", "1_304");
                    put("kessel", "1_288"); // Kessel
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Black2StatsAreCorrect() {
        /**
         * Title: Black 2
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 1
         * Power: 1
         * Maneuver: 4
         * Forfeit: 3
         * Icons: Starship, Virtual Set 0
         * Keywords: Black Squadron, No Hyperdrive
         * Persona: Black 2
         * Set: Virtual Set 0
         * Lore: TIE/ln assigned to pilot DS-61-2. Has 27 'flames' on cockpit, one for each Rebel kill. Control yoke has a holo of Mithel's young son, Rejlii.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("black2").getBlueprint();

        assertEquals("Black 2", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("TIE/ln assigned to pilot DS-61-2. Has 27 'flames' on cockpit, one for each Rebel kill. Control yoke has a holo of Mithel's young son, Rejlii.", card.getLore());
        assertTrue(card.hasPersona(Persona.BLACK_2));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        return scn;
    }

    @Test
    public void Black2HasRoomForOnePilotAndMatchesDS612() {
        var scn = Start();
        var bp = scn.GetDSCard("black2").getBlueprint();
        assertEquals(1, bp.getPilotCapacity());
        assertEquals(0, bp.getPassengerCapacity());
        assertTrue(scn.IsMatchingPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot2")));
        assertFalse(scn.IsMatchingPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot3")));
    }

    @Test
    public void Black2TakesPrideOfTheEmpireDuringYourDeployPhase() {
        //test1: only in your deploy phase; test2: Pride Of The Empire only; test3: once
        var scn = Start();
        var black2 = scn.GetDSCard("black2");
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), black2);
        scn.BoardAsPilot(black2, scn.GetDSCard("pilot3"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(black2, "Take card into hand")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("pride"), scn.GetDSCard("other"));
        scn.DSUseCardAction(black2, "Take card into hand");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("other"))); //test2
        scn.DSChooseCard(scn.GetDSCard("pride"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("pride"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(black2, "Take card into hand")); //test3
    }

    private boolean Canceled(String interrupt, boolean black2InBattle) {
        var scn = Start();
        var system = scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(black2InBattle ? system : scn.GetDSCard("kessel"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot3"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(interrupt), "");
        int power = scn.GetPower(scn.GetLSCard("xwing"));
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        for (int i = 0; i < 20 && !scn.GetLSUsedPile().contains(scn.GetLSCard(interrupt)) && !scn.GetLSLostPile().contains(scn.GetLSCard(interrupt)); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing2"))) scn.LSChooseCard(scn.GetLSCard("xwing2"));
            else Step(scn);
        }
        if (interrupt.equals("attack")) assertEquals(scn.GetLSLostPile().contains(scn.GetLSCard("attack")) ? power : power + 1, scn.GetPower(scn.GetLSCard("xwing")));
        return scn.GetLSLostPile().contains(scn.GetLSCard(interrupt));
    }

    @Test
    public void Black2CancelsAllWingsReportInAndOrganizedAttackDuringItsBattle() {
        for (String interrupt : List.of("report", "attack")) {
            assertTrue(Canceled(interrupt, true));
            assertFalse(Canceled(interrupt, false));
        }
    }

    @Test
    public void Black2IsImmuneToAttritionLessThanFiveOnlyWhileDS612Piloting() {
        var scn = Start();
        var black2 = scn.GetDSCard("black2");
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), black2);
        scn.BoardAsPilot(black2, scn.GetDSCard("pilot2"));
        assertEquals(5, ImmunityOf(scn, black2), scn.epsilon);
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot3"));
        assertEquals(0, ImmunityOf(scn, scn.GetDSCard("black2")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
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
