package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tibrin", "6_87");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("pilot", "200_77");
                    put("black5", "200_128"); // Black 5
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("tiex", "4_172"); // TIE Avenger
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DS615StatsAreCorrect() {
        /**
         * Title: DS-61-5
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Imperial, Pilot, Death Star Ii, Virtual Set 0
         * Keywords: Black Squadron
         * Set: Virtual Set 0
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pilot").getBlueprint();

        assertEquals("DS-61-5", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloting(String ship, boolean opponentsSystem) {
        var scn = Start();
        var system = opponentsSystem ? scn.GetLSCard("tibrin") : scn.GetDSCard("dantooine");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("pilot"));
        return scn;
    }

    @Test
    public void DS615AddsThreeToPowerAndOneToManeuverOfBlack5() {
        var scn = Piloting("black5", false);
        assertEquals(2 + 3, scn.GetPower(scn.GetDSCard("black5")));
        assertEquals(4 + 1, scn.GetManeuver(scn.GetDSCard("black5")));
    }

    @Test
    public void DS615AddsTwoToPowerOfAnotherStarship() {
        var scn = Piloting("destroyer", false);
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int BattleDestinies(String ship) {
        var scn = Piloting(ship, false);
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void DS615DrawsOneBattleDestinyIfUnableToOtherwiseWhilePilotingBlack5() {
        assertEquals(1, BattleDestinies("black5"));
        assertEquals(0, BattleDestinies("tiex"));
    }

    @Test
    public void DS615TakesAnyCardIntoHandFromForcePileInsteadOfForceDrainingAtOpponentsSystem() {
        //test1: any one card; test2: instead of the Force drain there
        var scn = Piloting("black5", true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSCard("tibrin")));
        scn.DSUseCardAction(scn.GetDSCard("pilot"), "Force Pile");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "storm"); i++) Step(scn);
        assertTrue(DSMayChoose(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("storm"));
        Settle(scn);
        assertInHand(scn.GetDSCard("storm")); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(scn.GetLSCard("tibrin"))); //test2
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("pilot"), "Force Pile"));
    }

    @Test
    public void DS615DoesNotTakeCardFromForcePileAtYourSystem() {
        var scn = Piloting("black5", false);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSCard("dantooine")));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("pilot"), "Force Pile"));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
