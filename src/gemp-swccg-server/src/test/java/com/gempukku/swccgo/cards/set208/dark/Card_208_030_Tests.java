package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // (ability 4)
                    put("han", "1_11"); // (ability 3)
                    put("leia", "1_17"); // (ability 3)
                    put("farhan", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "208_30");
                    put("tie", "1_303"); // TIE Advanced x1
                    put("naboo", "12_169");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarthVaderEmperorsEnforcerStatsAreCorrect() {
        /**
         * Title: Darth Vader, Emperor's Enforcer
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 8
         * Icons: Imperial, Death Star Ii, Pilot, Warrior, Virtual Set 8
         * Keywords: Leader
         * Persona: Vader
         * Set: Virtual Set 8
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Darth Vader, Emperor's Enforcer", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADER));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DarthVaderEmperorsEnforcerAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"));
        int power = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("tie")));
    }

    private boolean MayInitiateBattleForFree(String fighter, boolean darkInitiates) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(fighter), scn.GetLSCard("luke"));
        if (darkInitiates) scn.SkipToPhase(Phase.BATTLE);
        else scn.SkipToLSTurn(Phase.BATTLE);
        String player = darkInitiates ? VirtualTableScenario.DS : VirtualTableScenario.LS;
        assertTrue(scn.ActionAvailable(player, site, "Initiate battle"));
        return scn.ActionAvailable(player, site, "Initiate battle for free");
    }

    @Test
    public void DarthVaderEmperorsEnforcerYouMayInitiateBattlesHereForFree() {
        //test1: you may; test2: not without him; test3: opponent may not
        assertTrue(MayInitiateBattleForFree("vader", true)); //test1
        assertFalse(MayInitiateBattleForFree("storm", true)); //test2
        assertFalse(MayInitiateBattleForFree("vader", false)); //test3
    }

    @Test
    public void DarthVaderEmperorsEnforcerInitiatesBattleForFree() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(site, "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthVaderEmperorsEnforcerCancelsGameTextOfCharacterOfAbilityLessThanFourUntilEndOfTurn() {
        //test1: ability < 4 at same site; test2: once per turn; test3: until end of turn
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("storm"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("farhan"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("vader"), "Cancel a character's game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("farhan"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("storm")));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("han").isGameTextCanceled());
        assertFalse(scn.GetLSCard("farhan").isGameTextCanceled());
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Cancel a character's game text")); //test2
        assertTrue(scn.GetLSCard("han").isGameTextCanceled());
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.GetLSCard("han").isGameTextCanceled()); //test3
    }

    @Test
    public void DarthVaderEmperorsEnforcerIsImmuneToClashOfSabersSorryAboutTheMessAndAttritionLessThanSix() {
        var scn = Start();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertTrue(ImmuneTo(scn, vader, Title.Clash_Of_Sabers));
        assertTrue(ImmuneTo(scn, vader, Title.Sorry_About_The_Mess));
        assertFalse(ImmuneTo(scn, vader, Title.Dark_Approach));
        assertEquals(6, AttritionImmunity(scn, vader), scn.epsilon);
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else scn.PlayerPass(decider);
    }
}
