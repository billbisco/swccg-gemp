package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "221_46");
                    put("credits", "221_56");
                    put("hut", "217_47");
                    put("junkyard", "12_87");
                    put("obiwan", "1_21");
                    put("quigon", "11_10");
                    put("shmi", "11_12");
                    put("xwing", "2_71");
                }},
                new HashMap<>() {{
                    put("credit", "1_194");
                    put("credit2", "1_194");
                    put("vader", "1_168");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnakinSkywalkerJunkyardSlaveStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("anakin").getBlueprint();

        assertEquals("Anakin Skywalker, Junkyard Slave", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertTrue(card.hasPersona(Persona.ANAKIN));
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Mechanic.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SLAVE);
        }});
    }

    @Test
    public void AnakinSkywalkerJunkyardSlaveAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("anakin"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void AnakinSkywalkerJunkyardSlaveDeploysOnlyToSkywalkerHutOrWattosJunkyard() {
        //test1: neither on table; test2: both, and nowhere else
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("anakin"));
        scn.SkipToLSTurn();
        LSReady(scn, 6);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("anakin"))); //test1
        scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        scn.MoveCardsToLSHand(scn.GetLSCard("anakin"));
        scn.SkipToLSTurn();
        LSReady(scn, 6);
        scn.LSDeployCard(scn.GetLSCard("anakin"));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("hut"))); //test2
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("junkyard")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation()));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation()));
    }

    private VirtualTableScenario Battle(int credits, String... friends) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        if (credits > 0) scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetDSCard("credit"));
        if (credits > 1) scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetDSCard("credit2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("anakin"), scn.GetDSCard("vader"));
        for (String friend : friends) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(friend));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        scn.DSPass();
        return scn;
    }

    private void UseCredit(VirtualTableScenario scn, String option) {
        scn.LSUseCardAction(scn.GetLSCard("anakin"), "credit");
        scn.LSChooseCard(scn.GetDSCard("credit"));
        for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Choose option"); i++) Step(scn);
        scn.LSChooseOption(option);
        Settle(scn);
    }

    private int[] Added(VirtualTableScenario scn) {
        var querying = scn.game().getModifiersQuerying();
        return new int[]{querying.getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.LS, false, false),
                scn.GetLSBattleDestinyCount(),
                querying.getNumDestinyDrawsToAttritionOnly(scn.gameState(), VirtualTableScenario.LS, false, false)};
    }

    @Test
    public void AnakinSkywalkerJunkyardSlaveLosesACreditToAddDestiny() {
        //test1: with Obi-Wan one to total power; test2: with Qui-Gon one battle destiny; test3: with Shmi one to attrition
        String[] friends = {"obiwan", "quigon", "shmi"};
        String[] options = {"Add one destiny to total power", "Add one battle destiny", "Add one destiny to attrition"};
        for (int i = 0; i < 3; i++) {
            var scn = Battle(2, friends);
            int[] before = Added(scn);
            UseCredit(scn, options[i]);
            int[] after = Added(scn);
            for (int j = 0; j < 3; j++) assertEquals(before[j] + (i == j ? 1 : 0), after[j]); //test1, test2, test3
            assertEquals(1, scn.GetStackedCards(scn.GetLSCard("credits")).size());
            assertEquals(1, scn.GetDSLostPileCount());
        }
    }

    @Test
    public void AnakinSkywalkerJunkyardSlaveNeedsACreditAndOneOfTheThree() {
        //test1: no credit; test2: alone; test3: with one of them
        var scn = Battle(0, "obiwan");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("anakin"), "credit")); //test1
        scn = Battle(1);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("anakin"), "credit")); //test2
        for (String friend : new String[]{"obiwan", "quigon", "shmi"}) {
            scn = Battle(1, friend);
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("anakin"), "credit")); //test3
        }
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
