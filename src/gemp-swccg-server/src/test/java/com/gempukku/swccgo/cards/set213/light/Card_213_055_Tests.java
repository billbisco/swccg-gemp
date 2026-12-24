package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corellia", "213_55");
                    put("objective", "10_26"); // Watch Your Step / This Place Can Be A Little Rough
                    put("falcon", "1_143"); // Millennium Falcon
                    put("lando", "109_2"); // Lando In Millennium Falcon (freighter)
                    put("xwing", "1_146"); // X-wing (hyperspeed 5)
                    put("han", "1_11"); // Han Solo (Corellian)
                    put("luke", "1_19");
                    put("tatooine", "1_127"); // (parsec 7)
                    put("tibrin", "6_87");
                    put("run", "1_52"); // Kessel Run
                    put("run2", "1_52");
                    put("kirdo", "6_84"); // Kirdo III (parsec 1)
                }},
                new HashMap<>() {{
                    put("scout", "1_305"); // TIE Scout (hyperspeed 5)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorelliaStatsAreCorrect() {
        /**
         * Title: Corellia
         * Side: Light
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Light Force, Dark Force, A New Hope, Planet, Virtual Set 13
         * Set: Virtual Set 13
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("corellia").getBlueprint();

        assertEquals("Corellia", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.A_NEW_HOPE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_13);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("corellia"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("corellia"), Icon.DARK_FORCE));
        assertEquals("Your Corellians and freighters deploy -1 here. Your starships are hyperspeed +1 when moving to or from here.", card.getLocationLightSideGameText());
        assertEquals("If This Place Can Be A Little Rough on table, Force drain -1 here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.StartGame();
        return scn;
    }

    private int Cost(String card, boolean corellia) {
        var scn = Start();
        var system = scn.GetLSCard(corellia ? "corellia" : "tibrin");
        scn.MoveLocationToTable(system);
        if (card.equals("han") || card.equals("luke")) scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        LSReady(scn, 8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        if (scn.GetLSCard(card).getZone() == Zone.HAND) scn.LSChooseCard(card.equals("han") || card.equals("luke") ? scn.GetLSCard("falcon") : system);
        Settle(scn);
        assertTrue(scn.GetLSCard(card).getZone().isInPlay());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CorelliaYourCorelliansAndFreightersDeployForOneLessHere() {
        //test1: a freighter; test2: a Corellian aboard; test3: neither; test4: elsewhere
        assertEquals(4, Cost("lando", true)); //test1
        assertEquals(2, Cost("han", true)); //test2
        assertEquals(2, Cost("xwing", true)); //test3
        assertEquals(3, Cost("luke", true));
        assertEquals(5, Cost("lando", false)); //test4
        assertEquals(3, Cost("han", false));
    }

    private boolean MayMove(boolean dark, String from, String to) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard(from));
        scn.MoveLocationToTable(scn.GetLSCard(to));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("xwing"), scn.GetDSCard("scout"));
        StepTo(scn, dark ? VirtualTableScenario.DS : VirtualTableScenario.LS, Phase.MOVE);
        return dark ? scn.DSMoveAvailable(scn.GetDSCard("scout")) : scn.LSMoveAvailable(scn.GetLSCard("xwing"));
    }

    @Test
    public void CorelliaYourStarshipsAreHyperspeedPlusOneWhenMovingToOrFromHere() {
        //test1: 6 parsecs with hyperspeed 5, from and to; test2: not the opponent's starships; test3: not between other systems
        assertFalse(MayMove(false, "tatooine", "kirdo")); //test3
        assertTrue(MayMove(false, "corellia", "tatooine")); //test1
        assertTrue(MayMove(false, "tatooine", "corellia"));
        assertFalse(MayMove(true, "corellia", "tatooine")); //test2
        assertFalse(MayMove(true, "tatooine", "corellia"));
    }

    private int DarkDrain(boolean rough) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("scout"));
        if (rough) {
            scn.GetLSCard("objective").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetLSCard("objective"));
            scn.game().getModifiersQuerying().completedUtinniEffect(VirtualTableScenario.LS, scn.GetLSCard("run"));
            scn.game().getModifiersQuerying().completedUtinniEffect(VirtualTableScenario.LS, scn.GetLSCard("run2"));
            scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        }
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetLSCard("corellia"));
    }

    @Test
    public void CorelliaOpponentsForceDrainIsReducedByOneWhileThisPlaceCanBeALittleRoughOnTable() {
        assertEquals(2, DarkDrain(false));
        assertEquals(1, DarkDrain(true));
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
