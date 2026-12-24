package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("oddball", "208_3");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("droid", "12_181"); // Droid Starfighter
                    put("droid2", "12_181"); // Droid Starfighter
                    put("tie", "1_304");
                    put("tarkin", "1_179");
                    put("ponda", "1_190");
                    put("dantooine", "1_282");
                    put("eriadu", "102_7");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CC2237OddBallStatsAreCorrect() {
        /**
         * Title: CC-2237 (Odd Ball)
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Armor: 4
         * Forfeit: 4
         * Icons: Republic, Pilot, Warrior, Clone Army, Episode I, Virtual Set 8
         * Keywords: Clone Trooper, Commander
         * Persona: Odd Ball
         * Set: Virtual Set 8
         * Lore: Clone trooper commander.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("oddball").getBlueprint();

        assertEquals("CC-2237 (Odd Ball)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Clone trooper commander.", card.getLore());
        assertTrue(card.hasPersona(Persona.ODD_BALL));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLONE_TROOPER);
            add(Keyword.COMMANDER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CC2237OddBallAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("oddball"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    @Test
    public void CC2237OddBallMakesDroidStarfightersPowerAndForfeitMinusOneHere() {
        //test1: here; test2: not elsewhere; test3: not another starfighter
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("eriadu"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("droid"), scn.GetDSCard("tie"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLocation(scn.GetDSCard("eriadu"), scn.GetDSCard("droid2"));
        int power = scn.GetPower(scn.GetDSCard("droid"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("droid")));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("oddball"));
        assertEquals(power - 1, scn.GetPower(scn.GetDSCard("droid"))); //test1
        assertEquals(1, scn.GetForfeit(scn.GetDSCard("droid")));
        assertEquals(power, scn.GetPower(scn.GetDSCard("droid2"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("droid2")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("tie"))); //test3
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("tie")));
    }

    private VirtualTableScenario Drawing(int destiny, boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("ponda"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("oddball"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 3; i++) scn.PrepareDSDestiny(destiny);
        scn.PrepareLSDestiny(1);
        return scn;
    }

    private int DarkTotal(String choice) {
        var scn = Drawing(4, true);
        if (choice != null) {
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("oddball"), choice);
            scn.LSUseCardAction(scn.GetLSCard("oddball"), choice);
        }
        return BattleDestinyTotal(scn, VirtualTableScenario.DS);
    }

    @Test
    public void CC2237OddBallAddsOrSubtractsOneFromJustDrawnEvenDestinyDuringBattle() {
        int declined = DarkTotal(null);
        assertEquals(declined + 1, DarkTotal("Add 1"));
        assertEquals(declined - 1, DarkTotal("Subtract 1"));
    }

    @Test
    public void CC2237OddBallDoesNotModifyOddDestiny() {
        var scn = Drawing(3, true);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("oddball"), "destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
    }

    @Test
    public void CC2237OddBallDoesNotModifyDestinyInBattleElsewhere() {
        var scn = Drawing(4, false);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("oddball"), "destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
