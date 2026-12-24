package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_010_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29"); // Agents Of Black Sun ([Reflections II] objective)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("alter", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("observing", "211_10");
                    put("dengar", "205_23"); // Dengar (assassin)
                    put("puhr", "1_171"); // Djas Puhr (unique alien)
                    put("baba", "1_190"); // Ponda Baba (unique alien)
                    put("evazan", "1_172"); // Dr. Evazan (unique alien)
                    put("rodian", "2_104"); // Rodian (not unique)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void QuietlyObservingStatsAreCorrect() {
        /**
         * Title: Quietly Observing
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Tatooine, Episode I, Virtual Set 11
         * Set: Virtual Set 11
         * Lore: On her assignment to kill Sharad Hett, Aurra used her patience and cunning to help track down the Jedi Master.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("observing").getBlueprint();

        assertEquals("Quietly Observing", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("On her assignment to kill Sharad Hett, Aurra used her patience and cunning to help track down the Jedi Master.", card.getLore());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void QuietlyObservingDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("observing"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("observing"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("observing"));
    }

    @Test
    public void QuietlyObservingMakesAssassinPowerPlusOneWhileAlone() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("observing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("puhr"));
        int alone = scn.GetPower(scn.GetDSCard("dengar")), puhr = scn.GetPower(scn.GetDSCard("puhr"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        assertEquals(alone - 1, scn.GetPower(scn.GetDSCard("dengar")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        assertEquals(puhr, scn.GetPower(scn.GetDSCard("puhr")));
        assertEquals(alone, scn.GetPower(scn.GetDSCard("dengar")));
    }

    private VirtualTableScenario Reveal(boolean objective, String... hand) {
        var scn = Start();
        if (objective) {
            scn.GetDSCard("agents").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetDSCard("agents"));
        }
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("observing"));
        for (String name : hand) scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("evazan"), scn.GetDSCard("rodian"), scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("observing"), "Reveal");
        scn.PassAllResponses();
        return scn;
    }

    private void Finish(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("eveal")) DBG(scn);
            Step(scn);
        }
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void QuietlyObservingMakesTwoUniqueAliensRevealedFromHandAssassinsOncePerGame() {
        //test1: both are assassins; test2: not Black Sun agents without the objective; test3: they stay in hand; test4: once per game
        var scn = Reveal(false, "puhr", "baba", "rodian");
        scn.DSChoose("2");
        scn.DSChooseCards(scn.GetDSCard("puhr"), scn.GetDSCard("baba"));
        Finish(scn);
        assertTrue(scn.HasKeyword(scn.GetDSCard("puhr"), Keyword.ASSASSIN)); //test1
        assertTrue(scn.HasKeyword(scn.GetDSCard("baba"), Keyword.ASSASSIN));
        assertFalse(scn.HasKeyword(scn.GetDSCard("evazan"), Keyword.ASSASSIN));
        assertFalse(scn.HasKeyword(scn.GetDSCard("puhr"), Keyword.BLACK_SUN_AGENT)); //test2
        assertInHand(scn.GetDSCard("puhr"), scn.GetDSCard("baba")); //test3
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("observing"), "Reveal")); //test4
        assertTrue(scn.HasKeyword(scn.GetDSCard("puhr"), Keyword.ASSASSIN));
    }

    @Test
    public void QuietlyObservingMakesUniqueAlienRevealedFromReserveDeckAssassinAndBlackSunAgentWithObjective() {
        //test1: only unique aliens; test2: assassin and, with the objective, Black Sun agent
        var scn = Reveal(true);
        assertTrue(DSMayChoose(scn, "evazan")); //test1
        assertTrue(DSOnlySees(scn, "rodian"));
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCards(scn.GetDSCard("evazan"));
        Finish(scn);
        assertTrue(scn.HasKeyword(scn.GetDSCard("evazan"), Keyword.ASSASSIN)); //test2
        assertTrue(scn.HasKeyword(scn.GetDSCard("evazan"), Keyword.BLACK_SUN_AGENT));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("evazan"));
    }

    @Test
    public void QuietlyObservingMayRevealOneFromHandAndOneFromReserveDeck() {
        var scn = Reveal(false, "puhr");
        scn.DSChoose("1");
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("another alien"); i++) scn.PassAllResponses();
        scn.DSChooseYes();
        for (int i = 0; i < 6 && !DSMayChoose(scn, "evazan"); i++) scn.PassAllResponses();
        scn.DSChooseCards(scn.GetDSCard("evazan"));
        Finish(scn);
        assertTrue(scn.HasKeyword(scn.GetDSCard("puhr"), Keyword.ASSASSIN));
        assertTrue(scn.HasKeyword(scn.GetDSCard("evazan"), Keyword.ASSASSIN));
    }

    @Test
    public void QuietlyObservingIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("observing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private static void DBG(VirtualTableScenario scn) {
        var m = scn.gameState().getLastMessages().stream().filter(x -> !x.contains("activated 1 Force")).toList();
        System.out.println("DBG L" + new Throwable().getStackTrace()[1].getLineNumber() + " LS:" + scn.DescribeDecision(VirtualTableScenario.LS) + scn.GetLSAvailableActions() + " DS:" + scn.DescribeDecision(VirtualTableScenario.DS) + scn.GetDSAvailableActions() + " MSG:" + m.subList(Math.max(0, m.size() - 3), m.size()));
    }
}
