package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "219_47");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WeatherVaneStatsAreCorrect() {
        /**
         * Title: Weather Vane
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Cloud City, Virtual Set 19
         * Set: Virtual Set 19
         * Lore: The metal rods extending from the bottom of Cloud City are part of the city's flotation system. Sensors detect the velocity of wind and the content of local clouds.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("vane").getBlueprint();

        assertEquals("Weather Vane", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The metal rods extending from the bottom of Cloud City are part of the city's flotation system. Sensors detect the velocity of wind and the content of local clouds.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        return scn;
    }

    private int Position(VirtualTableScenario scn) {
        return scn.GetLSCard("vane").getWhileInPlayData() == null ? 0 : scn.GetLSCard("vane").getWhileInPlayData().getIntValue();
    }

    @Test
    public void WeatherVaneDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("vane"));
        LSReady(scn, 4);
        scn.LSDeployCard(scn.GetLSCard("vane"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("vane"));
    }

    private void Drain(VirtualTableScenario scn) {
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        Settle(scn);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
    }

    @Test
    public void WeatherVaneTurnsClockwiseWhenYouForceDrainAndRetrievesAnyCardWhenUprightAgain() {
        //test1: a quarter turn each time; test2: any card is retrieved at the fourth
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("momaw"), scn.GetLSCard("trooper"));
        for (int turn = 1; turn <= 3; turn++) {
            Drain(scn);
            assertEquals(turn, Position(scn)); //test1
            assertEquals(turn % 2 == 1, scn.GetLSCard("vane").isSideways());
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("momaw"), scn.GetLSCard("trooper"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !LSMayChoose(scn, "momaw"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "trooper"));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        Settle(scn);
        assertEquals(0, Position(scn));
        assertFalse(scn.GetLSCard("vane").isSideways());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("momaw")); //test2
    }

    @Test
    public void WeatherVaneDoesNotTurnWhenOpponentForceDrains() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        Settle(scn);
        assertEquals(0, Position(scn));
    }

    private void Battle(VirtualTableScenario scn, String player) {
        StepTo(scn, player, Phase.BATTLE);
        scn.InitiateBattle(player, scn.GetLSStartingLocation());
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
    }

    @Test
    public void WeatherVaneTurnsClockwiseWhenYouInitiateBattleAndBackWhenOpponentDoes() {
        //test1: yours; test2: the opponent's turns it back, nothing retrieved; test3: the opponent's does not turn it while upright
        var scn = Table();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("momaw"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        Battle(scn, VirtualTableScenario.DS);
        assertEquals(0, Position(scn)); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        Battle(scn, VirtualTableScenario.LS);
        assertEquals(1, Position(scn)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        Battle(scn, VirtualTableScenario.DS);
        assertEquals(0, Position(scn)); //test2
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("momaw"));
    }

    private VirtualTableScenario HitAtChasmWalkway(VirtualTableScenario scn, String initiator) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        StepTo(scn, initiator, Phase.BATTLE);
        scn.InitiateBattle(initiator, scn.GetLSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Fire");
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("trooper"));
        Settle(scn);
        return scn;
    }

    @Test
    public void WeatherVaneKeepsCharactersHereWhileUprightAndLosesThemOnceTurned() {
        //test1: relocated here and kept while upright; test2: lost once turned
        var scn = HitAtChasmWalkway(Table(), VirtualTableScenario.DS);
        assertTrue(scn.IsStackedOn(scn.GetLSCard("vane"), scn.GetLSCard("trooper"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        Settle(scn);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(1, Position(scn));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper")); //test2
    }

    @Test
    public void WeatherVaneLosesCharacterRelocatedHereWhileNotUpright() {
        var scn = HitAtChasmWalkway(Table(), VirtualTableScenario.LS);
        assertEquals(1, Position(scn));
        for (int i = 0; i < 20 && scn.IsStackedOn(scn.GetLSCard("vane"), scn.GetLSCard("trooper")); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
