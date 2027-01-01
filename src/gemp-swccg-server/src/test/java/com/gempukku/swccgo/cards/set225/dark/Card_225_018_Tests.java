package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_225_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("homeOne", "9_74"); // Home One (immune to attrition < 8)
                    put("red5", "209_31"); // Red 5 (immune to attrition while Luke piloting)
                    put("backLS", "1_95"); // Luke's Back
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ds613", "225_18");
                    put("black3", "1_300"); // Black 3
                    put("black2", "1_299"); // Black 2
                    put("dreadnaught", "106_13"); // Dreadnaught-Class Heavy Cruiser
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("dantooine", "1_282"); // Dantooine
                    put("back", "1_272"); // The Empire's Back
                    put("schedule", "15_172"); // Back On Schedule (Effect)
                    put("combo", "12_158"); // Short Range Fighters & Watch Your Back! ([Coruscant])
                    put("other", "1_249");
                    put("executor", "4_167"); // Executor
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DS613StatsAreCorrect() {
        /**
         * Title: DS-61-3
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Ability: 2
         * Forfeit: 4
         * Icons: Imperial, Pilot, Warrior, Virtual Set 25
         * Keywords: Black Squadron
         * Species: Corellian
         * Persona: Ds 61 3
         * Set: Virtual Set 25
         * Lore: Pilot DS-61-3. Vader's right wingman. Flies Black 3. Reputation for ferocity in combat. Corellian pilot with excellent skills. Nicknamed 'Backstabber.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ds613").getBlueprint();

        assertEquals("DS-61-3", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Pilot DS-61-3. Vader's right wingman. Flies Black 3. Reputation for ferocity in combat. Corellian pilot with excellent skills. Nicknamed 'Backstabber.'", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.DS_61_3));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    private void Board(VirtualTableScenario scn, String ship) {
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("ds613"));
    }

    @Test
    public void DS613AddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("ds613"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int BattleDestinies(String ship) {
        var scn = Start();
        Board(scn, ship);
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetDSAbilityAtLocation(scn.GetDSCard("dantooine")) < 4 || ship.equals("dreadnaught"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DS613DrawsOneBattleDestinyIfUnableToOtherwiseWhilePilotingStarfighter() {
        assertEquals(1, BattleDestinies("black3"));
        assertEquals(1, BattleDestinies("dreadnaught"));
        assertEquals(0, BattleDestinies("destroyer"));
    }

    private float OpponentsImmunity(String ship, boolean withVader, String opponent) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard(opponent));
        if (opponent.equals("red5")) scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        else assertEquals(8, ImmunityOf(scn, scn.GetLSCard("homeOne")), scn.epsilon);
        Board(scn, ship);
        if (withVader) {
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        }
        return ImmunityOf(scn, scn.GetLSCard(opponent));
    }

    @Test
    public void DS613LimitsOpponentsImmunityToAttritionHere() {
        //test1: < 7 piloting a dreadnaught or starfighter; test2: < 5 piloting Black 3; test3: < 5 with Vader; test4: piloting another starship; test5: total immunity
        assertEquals(7, OpponentsImmunity("dreadnaught", false, "homeOne"), 0.001); //test1
        assertEquals(7, OpponentsImmunity("black2", false, "homeOne"), 0.001);
        assertEquals(5, OpponentsImmunity("black3", false, "homeOne"), 0.001); //test2
        assertEquals(5, OpponentsImmunity("dreadnaught", true, "homeOne"), 0.001); //test3
        assertEquals(8, OpponentsImmunity("destroyer", false, "homeOne"), 0.001); //test4
        assertEquals(7, OpponentsImmunity("dreadnaught", false, "red5"), 0.001); //test5
    }

    @Test
    public void DS613DoesNotLimitYourOwnImmunity() {
        var scn = Start();
        Board(scn, "dreadnaught");
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("executor"));
        assertEquals(12, ImmunityOf(scn, scn.GetDSCard("executor")), scn.epsilon);
    }

    @Test
    public void DS613AddsTwoToDestinyOfYourBackInterrupts() {
        //test1: Interrupt with "back" in title; test2: [Coruscant] one; test3: not an Interrupt; test4: no "back"; test5: opponent's
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("ds613"));
        assertEquals(3 + 2, scn.GetDestiny(scn.GetDSCard("back"))); //test1
        assertEquals(5, scn.GetDestiny(scn.GetDSCard("combo"))); //test2
        assertEquals(5, scn.GetDestiny(scn.GetDSCard("schedule"))); //test3
        assertEquals(4, scn.GetDestiny(scn.GetDSCard("other"))); //test4
        var watch = scn.GetLSCard("backLS");
        assertEquals(watch.getBlueprint().getDestiny(), scn.GetDestiny(watch), scn.epsilon); //test5
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }
}
