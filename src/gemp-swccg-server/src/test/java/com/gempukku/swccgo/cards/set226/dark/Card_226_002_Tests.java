package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("menace", "9_38"); // Menace Fades
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("coruscant", "226_2");
                    put("hand", "211_23"); // Invisible Hand
                    put("ship", "1_302"); // Star Destroyer
                    put("maul", "11_55"); // Darth Maul
                    put("vader", "1_168");
                    put("yavin", "1_296"); // Yavin 4 (parsec 4)
                    put("kessel", "1_288");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantStatsAreCorrect() {
        /**
         * Title: Coruscant
         * Side: Dark
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Planet, Episode I, Virtual Set 26, Light Force, Dark Force
         * Set: Virtual Set 26
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("coruscant").getBlueprint();

        assertEquals("Coruscant", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_26);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("coruscant"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("coruscant"), Icon.DARK_FORCE));
        assertEquals("While Invisible Hand controls this system, Menace Fades is suspended.", card.getLocationLightSideGameText());
        assertEquals("Invisible Hand is hyperspeed +3 when moving to or from here. Your [Episode I] pilots deploy -1 here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CoruscantAddsThreeToHyperspeedOfInvisibleHandMovingToOrFromHere() {
        //test1: to and from here; test2: elsewhere; test3: another starship
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("hand"), scn.GetDSCard("ship"));
        var query = scn.game().getModifiersQuerying();
        float hand = query.getHyperspeed(scn.gameState(), scn.GetDSCard("hand"));
        float ship = query.getHyperspeed(scn.gameState(), scn.GetDSCard("ship"));
        assertEquals(3, hand, scn.epsilon);
        assertEquals(6, query.getHyperspeed(scn.gameState(), scn.GetDSCard("hand"), scn.GetDSCard("yavin"), scn.GetDSCard("coruscant")), scn.epsilon); //test1
        assertEquals(6, query.getHyperspeed(scn.gameState(), scn.GetDSCard("hand"), scn.GetDSCard("coruscant"), scn.GetDSCard("yavin")), scn.epsilon);
        assertEquals(3, query.getHyperspeed(scn.gameState(), scn.GetDSCard("hand"), scn.GetDSCard("yavin"), scn.GetDSCard("kessel")), scn.epsilon); //test2
        assertEquals(ship, query.getHyperspeed(scn.gameState(), scn.GetDSCard("ship"), scn.GetDSCard("yavin"), scn.GetDSCard("coruscant")), scn.epsilon); //test3
    }

    private int CostAboard(String system, String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToLocation(scn.GetDSCard(system), scn.GetDSCard("hand"));
        scn.MoveCardsToDSHand(scn.GetDSCard(pilot));
        DSReady(scn, 10);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(pilot));
        scn.DSChooseCard(scn.GetDSCard("hand"));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("hand"), scn.GetDSCard(pilot)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CoruscantLetsYourEpisodeIPilotsDeployForOneLessHere() {
        int maul = (int) (float) Start().GetDSCard("maul").getBlueprint().getDeployCost();
        assertEquals(maul - 1, CostAboard("coruscant", "maul"));
        assertEquals(maul, CostAboard("yavin", "maul"));
        assertEquals(6, CostAboard("coruscant", "vader"));
    }

    private boolean MenaceFadesSuspended(String ship, boolean contested) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("menace"));
        scn.MoveCardsToLocation(scn.GetDSCard("coruscant"), scn.GetDSCard(ship));
        if (contested) scn.MoveCardsToLocation(scn.GetDSCard("coruscant"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetLSCard("menace").isSuspended();
    }

    @Test
    public void CoruscantSuspendsMenaceFadesWhileInvisibleHandControls() {
        //test1: it controls; test2: another starship controls; test3: not controlled
        assertTrue(MenaceFadesSuspended("hand", false)); //test1
        assertFalse(MenaceFadesSuspended("tie", false)); //test2
        assertFalse(MenaceFadesSuspended("hand", true)); //test3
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
