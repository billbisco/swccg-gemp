package com.gempukku.swccgo.cards.set200.light;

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

public class Card_200_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "200_18");
                    put("senate", "12_75"); // Coruscant: Galactic Senate (your side of table)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("darksenate", "12_167"); // Coruscant: Galactic Senate
                    put("tarkin", "1_179"); // Grand Moff Tarkin (leader, ability 3)
                    put("storm", "1_194");
                    put("sidious", "14_78");
                    put("kylo", "204_43"); // Kylo Ren
                    put("freeze", "204_49"); // Force Freeze (cancels game text)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LeiaStatsAreCorrect() {
        /**
         * Title: Leia
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 5
         * Icons: Rebel, Premium, Warrior, Virtual Set 0
         * Keywords: Leader, Female
         * Species: Alderaanian
         * Persona: Leia
         * Set: Virtual Set 0
         * Lore: Adopted daughter of the Viceroy and First Chairman of Alderaan. Became a political leader at a young age. The injustices of the New Order led her to join the Rebellion.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Leia", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Adopted daughter of the Viceroy and First Chairman of Alderaan. Became a political leader at a young age. The injustices of the New Order led her to join the Rebellion.", card.getLore());
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.LEIA));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario AtSenate(boolean opponents) {
        var scn = Start();
        var senate = opponents ? scn.GetDSCard("darksenate") : scn.GetLSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetLSCard("leia"), scn.GetDSCard("tarkin"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void LeiaAtOpponentsGalacticSenateLosesOneForceToPlaceHerselfAndCharacterPresentOutOfPlay() {
        //test1: any character present, not one elsewhere; test2: 1 Force lost; test3: both out of play
        var scn = AtSenate(true);
        scn.LSUseCardAction(scn.GetLSCard("leia"), "out of play");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tarkin"), scn.GetLSCard("trooper"))); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetLSCard("leia")));
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        assertEquals(1, scn.GetLSLostPileCount()); //test2
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("leia"), scn.GetDSCard("tarkin")); //test3
    }

    @Test
    public void LeiaPlacesNobodyOutOfPlayAtYourGalacticSenate() {
        var scn = AtSenate(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "out of play"));
    }

    @Test
    public void LeiasGameTextMayNotBeCanceledAtOpponentsGalacticSenate() {
        for (boolean opponents : new boolean[]{true, false}) {
            var scn = AtSenate(opponents);
            scn.MoveCardsToLocation(opponents ? scn.GetDSCard("darksenate") : scn.GetLSCard("senate"), scn.GetDSCard("kylo"));
            scn.MoveCardsToDSHand(scn.GetDSCard("freeze"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            if (opponents) assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("freeze")));
            scn.DSPlayCard(scn.GetDSCard("freeze"));
            scn.DSChooseCard(scn.GetLSCard("leia"));
            scn.PassAllResponses();
            assertEquals(!opponents, Canceled(scn, scn.GetLSCard("leia")));
        }
    }

    private VirtualTableScenario Battle(String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    private boolean Canceled(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), card);
    }

    @Test
    public void LeiaDuringBattleCancelsGameTextOfLeaderOfAbilityLessThanFiveWithHerForRemainderOfTurn() {
        //test1: a leader of ability < 5, not another character; test2: until end of turn; test3: once per battle
        var scn = Battle("tarkin", "storm", "sidious");
        scn.LSUseCardAction(scn.GetLSCard("leia"), "Cancel a leader");
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sidious"))); //test1
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertTrue(Canceled(scn, scn.GetDSCard("tarkin")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Cancel a leader")); //test3
        scn.PrepareLSDestiny(0); // no attrition, so Grand Moff Tarkin stays on table
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        assertTrue(Canceled(scn, scn.GetDSCard("tarkin"))); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(Canceled(scn, scn.GetDSCard("tarkin")));
    }

    @Test
    public void LeiaCancelsNothingWithoutLeaderOfAbilityLessThanFive() {
        var scn = Battle("storm", "sidious");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Cancel a leader"));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
