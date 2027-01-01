package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_186_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("maarek", "601_186");
                    put("tie", "1_304"); // TIE Fighter
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("devastator", "1_301");
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MaarekSteleTheEmperorsReachStatsAreCorrect() {
        /**
         * Title: Maarek Stele, The Emperor's Reach
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Death Star Ii, Pilot, Warrior, Legacy Block 6
         * Keywords: Leader
         * Persona: Maarek Stele
         * Set: Virtual Block 6
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("maarek").getBlueprint();

        assertEquals("Maarek Stele, The Emperor's Reach", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.MAAREK_STELE));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start(String ship, boolean pilot) {
        var scn = GetScenario();
        scn.StartGame();
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveLocationToTable(yavin4);
        scn.MoveCardsToLocation(yavin4, scn.GetDSCard(ship));
        if (pilot) scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("maarek"));
        return scn;
    }

    @Test
    public void MaarekSteleAddsPowerAndManeuverToWhatHePilots() {
        //test1: power +3 on any starship; test2: maneuver +2 on an Imperial starfighter
        assertEquals(Start("tie", false).GetPower(Start("tie", false).GetDSCard("tie")) + 3, PowerOf("tie")); //test1
        assertEquals(Start("devastator", false).GetPower(Start("devastator", false).GetDSCard("devastator")) + 3, PowerOf("devastator"));
        for (boolean pilot : new boolean[]{true, false}) {
            var scn = Start("tie", pilot);
            assertEquals(pilot ? 5 : 3, scn.game().getModifiersQuerying().getManeuver(scn.gameState(), scn.GetDSCard("tie")), scn.epsilon); //test2
        }
    }

    private int PowerOf(String ship) {
        var scn = Start(ship, true);
        return scn.GetPower(scn.GetDSCard(ship));
    }

    @Test
    public void MaarekSteleTakesTIEDefenderOncePerGame() {
        var scn = Start("tie", true);
        var maarek = scn.GetDSCard("maarek");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("defender"), scn.GetDSCard("devastator"));
        scn.DSUseCardAction(maarek, "Take TIE Defender");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("defender")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("devastator")));
        scn.DSChooseCard(scn.GetDSCard("defender"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("defender"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(maarek, "Take TIE Defender"));
    }

    private VirtualTableScenario Battle(String ship) {
        var scn = Start(ship, true);
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveCardsToLocation(yavin4, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin4);
        return scn;
    }

    @Test
    public void MaarekSteleDrawsBattleDestinyOnlyWhilePilotingImperialStarfighter() {
        //test1: he draws one with ability 3; test2: not at a site
        var scn = Battle("tie");
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertTrue(scn.GetDSTotalDestiny() > 0); //test1
        scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maarek"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(scn.DSDecisionAvailable("battle destiny?"));
            Step(scn);
        }
        assertEquals(0, scn.GetDSTotalDestiny()); //test2
    }

    @Test
    public void MaarekSteleStopsOpponentFromCancelingOrSubstitutingBattleDestinyWhilePiloting() {
        //test1: neither player's draws may be canceled by opponent; test2: nor substituted; test3: you still may; test4: not when he is not piloting
        var scn = Battle("tie");
        var querying = scn.game().getModifiersQuerying();
        for (String drawing : List.of(VirtualTableScenario.DS, VirtualTableScenario.LS)) {
            assertTrue(querying.mayNotCancelBattleDestinyDraws(scn.gameState(), drawing, VirtualTableScenario.LS, false)); //test1
            assertFalse(querying.mayNotCancelBattleDestinyDraws(scn.gameState(), drawing, VirtualTableScenario.DS, false)); //test3
        }
        assertTrue(querying.mayNotSubstituteBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS)); //test2
        assertFalse(querying.mayNotSubstituteBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS));
        scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maarek"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS, VirtualTableScenario.LS, false)); //test4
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
}
