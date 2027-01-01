package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_203_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("collision", "1_74"); // Collision!
                    put("cocky", "1_76"); // Don't Get Cocky
                    put("xwing", "1_146");
                    put("frigate", "9_80"); // Nebulon-B Frigate
                }},
                new HashMap<>() {{
                    put("black5", "601_203");
                    put("pilot", "200_77"); // DS-61-5
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("watch", "7_268"); // Watch Your Back!
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Black5StatsAreCorrect() {
        /**
         * Title: Black 5
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Maneuver: 4
         * Forfeit: 5
         * Icons: Starship, Special Edition, Legacy Block 7
         * Keywords: No Hyperdrive, Black Squadron
         * Set: Virtual Block 7
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("black5").getBlueprint();

        assertEquals("Black 5", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String lightInterrupt) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("black5"), scn.GetDSCard("pilot"));
        if (lightInterrupt != null) scn.MoveCardsToLSHand(scn.GetLSCard(lightInterrupt));
        else scn.MoveCardsToDSHand(scn.GetDSCard("watch"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void Black5MayAddOnlyDS615AsPilot() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"));
        var filter = scn.GetDSCard("black5").getBlueprint().getValidPilotFilter(VirtualTableScenario.DS, scn.game(), scn.GetDSCard("black5"), true);
        assertEquals(1, scn.GetDSCard("black5").getBlueprint().getPilotCapacity());
        assertTrue(filter.accepts(scn.game(), scn.GetDSCard("pilot")));
        assertFalse(filter.accepts(scn.game(), scn.GetDSCard("vader")));
    }

    private void CollisionWith(VirtualTableScenario scn, PhysicalCardImpl starship) {
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("collision"), "");
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(scn.GetLSCard("collision"));
        for (int i = 0; i < 5 && !scn.LSHasCardChoicesAvailable(scn.GetDSCard("black5"), scn.GetDSCard("tie")); i++) Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("dantooine"));
        scn.LSChooseCards(scn.GetDSCard("black5"), scn.GetDSCard("tie"));
        Pick(scn, VirtualTableScenario.DS, starship);
        for (int i = 0; i < 20 && !starship.isHit() && starship.getZone() == Zone.AT_LOCATION; i++) Step(scn);
    }

    @Test
    public void Black5IsHitInsteadOfLostDuringBattleBeforeDamageSegment() {
        var scn = Battle("collision");
        CollisionWith(scn, scn.GetDSCard("black5"));
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"));
        assertTrue(scn.GetDSCard("black5").isHit());
    }

    @Test
    public void Black5DoesNotSaveAnotherStarship() {
        var scn = Battle("collision");
        CollisionWith(scn, scn.GetDSCard("tie"));
        assertNotAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        assertFalse(scn.GetDSCard("black5").isHit());
    }

    @Test
    public void Black5IsLostWhenForfeitedInDamageSegment() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"), scn.GetLSCard("xwing"), scn.GetLSCard("frigate"));
        scn.BoardAsPilot(scn.GetDSCard("black5"), scn.GetDSCard("pilot"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        for (int i = 0; i < 30 && scn.IsActiveBattle() && !DSMayChoose(scn, "black5"); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("black5"));
        Settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("black5"));
    }

    @Test
    public void Black5IsImmuneToDontGetCocky() {
        var scn = Battle("cocky");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("cocky"), "");
        scn.LSPlayCard(scn.GetLSCard("cocky"));
        for (int i = 0; i < 10 && scn.GetDSCard("tie").getZone() == Zone.AT_LOCATION; i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("black5")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("tie"))) scn.LSChooseCard(scn.GetDSCard("tie"));
            else Step(scn);
        }
        assertNotAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"));
    }

    private Zone WatchYourBackPlayedFor(String starship) {
        var scn = Battle(null);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("watch"), "");
        scn.DSPlayCard(scn.GetDSCard("watch"));
        for (int i = 0; i < 20 && scn.GetDSCard("watch").getZone() != Zone.TOP_OF_LOST_PILE && scn.GetDSCard("watch").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            if (DSMayChoose(scn, starship)) scn.DSChooseCard(scn.GetDSCard(starship));
            else Step(scn);
        }
        return scn.GetDSCard("watch").getZone();
    }

    @Test
    public void Black5MakesWatchYourBackTargetingItUsedInterrupt() {
        assertEquals(Zone.TOP_OF_USED_PILE, WatchYourBackPlayedFor("black5"));
        assertEquals(Zone.TOP_OF_LOST_PILE, WatchYourBackPlayedFor("tie"));
    }

    @Test
    public void Black5ImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black5"));
        scn.BoardAsPilot(scn.GetDSCard("black5"), scn.GetDSCard("pilot"));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("black5")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
