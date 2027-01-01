package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "219_26");
                    put("parry", "11_83");
                    put("choke", "1_264");
                    put("anger", "11_89");
                    put("barrier", "1_249");
                    put("st1", "1_194");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VaderStatsAreCorrect() {
        /**
         * Title: Vader
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 8
         * Icons: Imperial, Pilot, Warrior, Virtual Set 19
         * Keywords: 
         * Persona: Vader
         * Set: Virtual Set 19
         * Lore: Sought to extinguish all Jedi. Former student of Obi-Wan Kenobi. Seduced by the dark side of the Force.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Vader", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Sought to extinguish all Jedi. Former student of Obi-Wan Kenobi. Seduced by the dark side of the Force.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADER));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean SearchOffered(String companion, boolean vaderInBattle, boolean darkInitiates) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(vaderInBattle ? site : scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        if (!vaderInBattle) scn.MoveCardsToLocation(site, scn.GetDSCard("st1"));
        else if (companion != null) scn.MoveCardsToLocation(site, scn.GetDSCard(companion));
        if (!darkInitiates) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.BATTLE);
        if (darkInitiates) scn.DSInitiateBattle(site); else scn.LSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"), "Take card into hand",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void VaderMaySearchWhenBattleIsInitiatedWhileAlone() {
        //test1: whoever initiates; test2: not alone; test3: battle elsewhere
        assertTrue(SearchOffered(null, true, true)); //test1
        assertTrue(SearchOffered(null, true, false));
        assertFalse(SearchOffered("st1", true, true)); //test2
        assertFalse(SearchOffered(null, false, true)); //test3
    }

    @Test
    public void VaderTakesLightsaberParryPhysicalChokeOrVadersAnger() {
        for (String name : new String[]{"parry", "choke", "anger"}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("parry"), scn.GetDSCard("choke"), scn.GetDSCard("anger"), scn.GetDSCard("barrier"));
            scn.DSInitiateBattle(site);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"), "Take card into hand");
            scn.DSUseCardAction(scn.GetDSCard("vader"), "Take card into hand");
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier")));
            scn.DSChooseCard(scn.GetDSCard(name));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(name));
        }
    }

    @Test
    public void VaderReducesOpponentsNonJediCharactersHere() {
        //test1: non-Jedi here; test2: Jedi here; test3: elsewhere; test4: your own
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        int st = scn.GetPower(scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("st1"), scn.GetLSCard("trooper"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        var trooper = scn.GetLSCard("trooper");
        assertEquals(trooper.getBlueprint().getPower() - 1, scn.GetPower(trooper), scn.epsilon); //test1
        assertEquals(trooper.getBlueprint().getForfeit() - 1, scn.GetForfeit(trooper), scn.epsilon);
        assertEquals(5, scn.GetPower(scn.GetLSCard("obiwan"))); //test2
        assertEquals(9, scn.GetForfeit(scn.GetLSCard("obiwan")));
        var luke = scn.GetLSCard("luke");
        assertEquals(luke.getBlueprint().getPower(), scn.GetPower(luke), scn.epsilon); //test3
        assertEquals(luke.getBlueprint().getForfeit(), scn.GetForfeit(luke), scn.epsilon);
        assertEquals(st, scn.GetPower(scn.GetDSCard("st1"))); //test4
    }

    @Test
    public void VaderImmunityIsHigherWithJedi() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(5, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
        assertEquals(7, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon);
    }

    @Test
    public void VaderAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        int power = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("tie")));
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
