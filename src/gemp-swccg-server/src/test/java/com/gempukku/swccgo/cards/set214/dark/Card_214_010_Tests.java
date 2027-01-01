package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_214_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("client", "214_10");
                    put("djas", "1_171"); // Djas Puhr (bounty hunter)
                    put("trevagg", "1_176"); // Feltipern Trevagg (bounty hunter)
                    put("bossk", "4_92"); // Bossk (bounty hunter)
                    put("st1", "1_194");
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                    put("tie", "1_304");
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheClientStatsAreCorrect() {
        /**
         * Title: The Client
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Deploy: 1
         * Power: 1
         * Ability: 3
         * Forfeit: 2
         * Icons: Imperial, Virtual Set 14
         * Set: Virtual Set 14
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("client").getBlueprint();

        assertEquals("The Client", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(String client, String hunter, String hunterSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(client));
        scn.MoveCardsToLocation(hunterSite.equals("dunes") ? scn.GetLSCard("dunes") : scn.GetDSCard(hunterSite), scn.GetDSCard(hunter));
        return scn;
    }

    private int LostInControlPhase(VirtualTableScenario scn, boolean useAction) {
        scn.SkipToPhase(Phase.CONTROL);
        var client = scn.GetDSCard("client");
        int before = scn.GetLSLifeForceRemaining();
        if (useAction) {
            scn.DSUseCardAction(client, "Make opponent lose 1 Force");
            for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(client));
        }
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        return before - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void TheClientMakesOpponentLoseForceWithBountyHunterAtBattleground() {
        //test1: once, by using the action; test2: also at the end of the phase when it was not used
        assertEquals(1, LostInControlPhase(Start("client", "djas", "dunes"), true)); //test1
        assertEquals(1, LostInControlPhase(Start("client", "djas", "dunes"), false)); //test2
    }

    @Test
    public void TheClientNeedsBountyHunterOccupyingBattleground() {
        //test1: at a non-battleground; test2: no bounty hunter; test3: The Client not present at a site
        assertEquals(0, LostInControlPhase(Start("client", "djas", "plains"), false)); //test1
        assertEquals(0, LostInControlPhase(Start("client", "st1", "dunes"), false)); //test2
        var scn = Start("client", "djas", "dunes");
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("tie"));
        scn.BoardAsPassenger(scn.GetDSCard("tie"), scn.GetDSCard("client"));
        assertEquals(0, LostInControlPhase(scn, false)); //test3
    }

    @Test
    public void TheClientDoesNothingInOpponentsControlPhase() {
        var scn = Start("client", "djas", "dunes");
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("client")));
    }

    private boolean TakeOfferedWhenLost(VirtualTableScenario scn, String lost) {
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bossk"), scn.GetDSCard("yavin4"));
        scn.DSExecuteAdHocEffect(scn.GetLSCard("luke"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetLSCard("luke"), 1), scn.GetDSCard(lost)));
        for (int i = 0; i < 6 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("client"), "Take bounty hunter into hand")) return true;
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(lost));
        return false;
    }

    @Test
    public void TheClientTakesBountyHunterWhenBountyHunterLostOncePerGame() {
        //test1: lost at another site; only a bounty hunter may be taken; test2: once per game
        var scn = Start("client", "djas", "dunes");
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("trevagg"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(TakeOfferedWhenLost(scn, "djas"));
        scn.DSUseCardAction(scn.GetDSCard("client"), "Take bounty hunter into hand");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bossk"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("yavin4")));
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("bossk"));
        scn.LSPass();
        assertFalse(TakeOfferedWhenLost(scn, "trevagg")); //test2
    }

    @Test
    public void TheClientTakesNothingWhenAnotherCharacterIsLost() {
        var scn = Start("client", "st1", "dunes");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(TakeOfferedWhenLost(scn, "st1"));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
