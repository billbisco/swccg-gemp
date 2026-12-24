package com.gempukku.swccgo.cards.set218.light;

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
import static org.junit.Assert.assertTrue;

public class Card_218_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("polis", "218_28");
                    put("epic", "217_50"); // The Force Is Strong In My Family ([Skywalker] Epic Event)
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tie", "1_305"); // TIE Scout
                    put("dantooine", "1_282"); // parsec 5
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PolisMassaStatsAreCorrect() {
        /**
         * Title: Polis Massa
         * Side: Light
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Light Force, Dark Force, Episode I, Planet, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("polis").getBlueprint();

        assertEquals("Polis Massa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_18);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("polis"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("polis"), Icon.DARK_FORCE));
        assertEquals("If your Skywalker here, opponent may not draw more than two battle destiny here.", card.getLocationLightSideGameText());
        assertEquals("If a [Skywalker] Epic Event on table, Force drain -1 here. To move or deploy your starship to here requires +1 Force.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int BattleDestinyLimit(String character) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("polis"));
        scn.MoveCardsToLocation(scn.GetLSCard("polis"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard(character));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("polis"));
        assertTrue(scn.GetLSBattleDestinyLimit() > 2);
        return scn.GetDSBattleDestinyLimit();
    }
    @Test
    public void PolisMassaLimitsOpponentToTwoBattleDestinyWhileYourSkywalkerHere() {
        assertEquals(2, BattleDestinyLimit("luke"));
        assertTrue(BattleDestinyLimit("han") > 2);
    }
    private int DarkDrain(boolean epic) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("polis"));
        scn.MoveCardsToLocation(scn.GetLSCard("polis"), scn.GetDSCard("tie"));
        if (epic) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("epic"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetLSCard("polis"));
    }
    @Test
    public void PolisMassaDarkSideForceDrainIsReducedByOneWhileSkywalkerEpicEventOnTable() {
        assertEquals(2, DarkDrain(false));
        assertEquals(1, DarkDrain(true));
    }
    @Test
    public void PolisMassaDarkSideStarshipsDeployHereForOneMore() {
        //test1: the Dark Side; test2: not the Light Side
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("polis"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        DSReady(scn, 4);
        assertEquals(2 + 1, DSPays(scn, "tie", scn.GetLSCard("polis"))); //test1
        scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("polis"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        LSReady(scn, 4);
        assertEquals(2, LSPays(scn, "xwing", scn.GetLSCard("polis"))); //test2
    }
    private int MoveCost(boolean toPolis) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("polis"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var from = toPolis ? scn.GetDSCard("dantooine") : scn.GetLSCard("polis");
        var to = toPolis ? scn.GetLSCard("polis") : scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(from, scn.GetDSCard("tie"));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("tie"), to);
        Settle(scn);
        assertAtLocation(to, scn.GetDSCard("tie"));
        return force - scn.GetDSForcePileCount();
    }
    @Test
    public void PolisMassaDarkSideStarshipsMoveHereForOneMore() {
        assertEquals(1 + 1, MoveCost(true));
        assertEquals(1, MoveCost(false));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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
