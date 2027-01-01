package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146");
                    put("han", "1_11"); // Han Solo (ability 3)
                    put("leia", "1_17"); // Leia Organa (ability 4)
                    put("trooper", "1_28"); // Rebel Trooper (not aboard)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                }},
                new HashMap<>() {{
                    put("custom", "206_14");
                    put("vader", "1_168");
                    put("ds613", "1_173");
                    put("devastator", "1_301");
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VadersCustomTIEStatsAreCorrect() {
        /**
         * Title: Vader's Custom TIE
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Maneuver: 3
         * Hyperspeed: 3
         * Forfeit: 5
         * Icons: Starship, Nav Computer, Virtual Set 6
         * Keywords: Black Squadron
         * Persona: Vaders Custom Tie
         * Set: Virtual Set 6
         * Lore: TIE advanced x1 prototype. First of a limited production run leading to the development of the TIE Interceptor. At Vader's insistence a hyperdrive was installed.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("custom").getBlueprint();

        assertEquals("Vader's Custom TIE", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("TIE advanced x1 prototype. First of a limited production run leading to the development of the TIE Interceptor. At Vader's insistence a hyperdrive was installed.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADERS_CUSTOM_TIE));
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        return scn;
    }

    private int VaderCostAboard(boolean aboardCustomTie) {
        var scn = Start();
        var custom = scn.GetDSCard("custom");
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), custom);
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(aboardCustomTie ? custom : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        if (aboardCustomTie) assertTrue(scn.IsAboardAsPilot(custom, scn.GetDSCard("vader")));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void VadersCustomTIEVaderDeploysMinusTwoAboard() {
        assertEquals(4, VaderCostAboard(true));
        assertEquals(6, VaderCostAboard(false));
    }

    @Test
    public void VadersCustomTIEVaderDeploysMinusTwoWithTheStarfighter() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("custom"), scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("custom"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("yavin4"));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard("vader")));
        assertEquals(before - 6, scn.GetDSForcePileCount());
    }

    private float Immunity(String pilot) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("custom"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard(pilot));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("custom"));
    }

    @Test
    public void VadersCustomTIEIsImmuneToAttritionWhileVaderPiloting() {
        var epsilon = 0.001f;
        assertEquals(5, Immunity("vader"), epsilon);
        assertEquals(0, Immunity("ds613"), epsilon);
    }

    private VirtualTableScenario Battle(String pilot) {
        var scn = Start();
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveCardsToLocation(yavin4, scn.GetDSCard("custom"), scn.GetLSCard("falcon"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard(pilot));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin4);
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void VadersCustomTIECancelsGameTextOfPassengerOrLowAbilityPilotWhileVaderPiloting() {
        //test1: a passenger of any ability, a pilot of ability less than 4; not Luke piloting; test2: until end of battle; test3: once per battle
        for (String target : List.of("leia", "han")) {
            var scn = Battle("vader");
            var custom = scn.GetDSCard("custom");
            scn.DSUseCardAction(custom, "Cancel a character's game text");
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("han"))); //test1
            assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetLSCard("trooper")));
            scn.DSChooseCard(scn.GetLSCard(target));
            scn.PassAllResponses();
            assertTrue(scn.GetLSCard(target).isGameTextCanceled()); //test2
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(custom, "Cancel")); //test3
            for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
            assertFalse(scn.GetLSCard(target).isGameTextCanceled());
        }
    }

    @Test
    public void VadersCustomTIEMayAlsoTargetYourOwnPassenger() {
        var scn = Start();
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveCardsToLocation(yavin4, scn.GetDSCard("custom"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard("vader"));
        scn.BoardAsPassenger(scn.GetDSCard("devastator"), scn.GetDSCard("ds613"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin4);
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        scn.DSUseCardAction(scn.GetDSCard("custom"), "Cancel a character's game text");
        scn.DSChooseCard(scn.GetDSCard("ds613"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("ds613").isGameTextCanceled());
    }

    @Test
    public void VadersCustomTIECancelsGameTextOnlyDuringBattleWithVaderPiloting() {
        //test1: another pilot; test2: outside battle
        var scn = Battle("ds613");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("custom"), "Cancel")); //test1
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("custom"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("custom"), "Cancel")); //test2
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
