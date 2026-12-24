package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "213_44");
                    put("obiwan", "1_21");
                    put("depa", "12_4"); // Depa Billaba (Jedi)
                    put("trooper", "1_28");
                    put("badlands", "221_63"); // Geonosis: Badlands Of N'g'zi
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YodaMasterOfTheForceStatsAreCorrect() {
        /**
         * Title: Yoda, Master Of The Force
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 4
         * Power: 3
         * Ability: 7
         * Forfeit: 7
         * Icons: Jedi Master, Reflections Iii, Episode I, Virtual Set 13
         * Keywords: Jedi Council Member
         * Persona: Yoda
         * Set: Virtual Set 13
         * Lore: Jedi Council member. 'More to say have you?'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("yoda").getBlueprint();

        assertEquals("Yoda, Master Of The Force", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Jedi Council member. 'More to say have you?'", card.getLore());
        assertTrue(card.hasPersona(Persona.YODA));
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int PowerInBattle(String initiator) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"), scn.GetDSCard("storm"));
        if (initiator.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(3, scn.GetPower(scn.GetLSCard("yoda")));
        scn.InitiateBattle(initiator, scn.GetDSStartingLocation());
        return scn.GetPower(scn.GetLSCard("yoda"));
    }

    @Test
    public void YodaMasterOfTheForceIsPowerPlusThreeWhileDefendingBattle() {
        assertEquals(3 + 3, PowerInBattle(VirtualTableScenario.DS));
        assertEquals(3, PowerInBattle(VirtualTableScenario.LS));
    }

    @Test
    public void YodaMasterOfTheForceIsPowerPlusThreeWhileExactlyTwoJediOnTable() {
        //test1: one; test2: two, anywhere; test3: three
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"), scn.GetLSCard("trooper"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("yoda"))); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("yoda"))); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("depa"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("yoda"))); //test3
    }

    @Test
    public void YodaMasterOfTheForceAddsThreeOnlyOnceWhenDefendingBattleWithTwoJediOnTable() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("yoda")));
    }

    @Test
    public void YodaMasterOfTheForceRelocatesToEpisodeIBattlegroundSiteForFreeAsRegularMoveOncePerGame() {
        //test1: only [Episode I] battleground sites; test2: free; test3: his regular move; test4: once per game
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("badlands"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("yoda"), "Relocate"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("yoda"), "Relocate");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("badlands"), scn.GetDSStartingLocation())); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("cantina"), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("badlands"));
        Settle(scn);
        assertAtLocation(scn.GetLSCard("badlands"), scn.GetLSCard("yoda"));
        assertEquals(force, scn.GetLSForcePileCount()); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("yoda"))); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("yoda"), "Relocate")); //test4
    }

    @Test
    public void YodaMasterOfTheForceImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("yoda")));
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
