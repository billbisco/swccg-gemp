package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("interrupt", "207_15");
                    put("ghost", "207_17"); // Ghost
                    put("hera", "204_3"); // Captain Hera Syndulla
                    put("kanan", "203_6"); // Kanan Jarrus
                    put("ezra", "210_14"); // Ezra Bridger
                    put("sabine", "207_9"); // Sabine Wren
                    put("zeb", "208_13"); // Zeb Orrelios
                    put("chopper", "208_2"); // C1-10P (Chopper)
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("dantooine", "1_282"); // Dantooine
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("fett", "105_4");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ThisIsMYShipStatsAreCorrect() {
        /**
         * Title: This Is MY Ship!
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 7
         * Set: Virtual Set 7
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("interrupt").getBlueprint();

        assertEquals("This Is MY Ship!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario SpaceBattle(String ship, String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"), scn.GetLSCard(ship));
        if (ship.equals("ghost")) scn.BoardAsPilot(scn.GetLSCard("ghost"), scn.GetLSCard(pilot));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 40 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("interrupt"), "attrition") && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn;
    }

    private float AttritionAgainstLight(VirtualTableScenario scn) {
        return scn.gameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS);
    }

    @Test
    public void ThisIsMyShipSubtractsDestinyFromAttritionAgainstYouIfHeraPilotsGhostInBattle() {
        var scn = SpaceBattle("ghost", "hera");
        float attrition = AttritionAgainstLight(scn);
        assertTrue(attrition > 3);
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("interrupt"), "attrition");
        for (int i = 0; i < 14 && scn.GetLSCard("interrupt").getZone() != Zone.USED_PILE && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("interrupt"));
        assertEquals(attrition - 3, AttritionAgainstLight(scn), scn.epsilon);
    }

    @Test
    public void ThisIsMyShipDoesNotReduceAttritionWithAnotherPilotOrShip() {
        var scn = SpaceBattle("ghost", "kanan");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("interrupt"), "attrition"));
        scn = SpaceBattle("xwing", null);
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("interrupt"), "attrition"));
    }

    private int TotalWith(boolean play, String... light) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("fett"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("zeb"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        if (play) {
            scn.LSPlayCard(scn.GetLSCard("interrupt"), "total battle destiny");
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("interrupt"));
        }
        scn.SkipToPowerSegment();
        int best = 0;
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            scn.PrepareLSDestiny(3);
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, scn.GetLSTotalDestiny());
        }
        return best;
    }

    @Test
    public void ThisIsMyShipAddsOneToTotalBattleDestinyForEachCrewMemberInBattle() {
        assertEquals(TotalWith(false, "ezra") + 1, TotalWith(true, "ezra"));
        assertEquals(TotalWith(false, "sabine", "chopper") + 2, TotalWith(true, "sabine", "chopper"));
        assertEquals(TotalWith(false, "hera", "kanan", "zeb") + 3, TotalWith(true, "hera", "kanan", "zeb"));
    }

    @Test
    public void ThisIsMyShipNeedsCrewMemberInBattle() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ezra"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("interrupt")));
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
