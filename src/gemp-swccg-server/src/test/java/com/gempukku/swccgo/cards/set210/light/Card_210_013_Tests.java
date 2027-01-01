package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_210_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dutch", "210_13");
                    put("gold1", "1_141"); // Gold 1 (Y-wing)
                    put("ywing", "1_147"); // Y-wing
                    put("lukeship", "1_145"); // Red 3
                    put("xwing", "1_146");
                    put("red1", "1_144");
                    put("tibrin", "6_87");
                    put("yavin4", "1_135");
                    put("biggs", "1_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "1_302");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DutchStatsAreCorrect() {
        /**
         * Title: Dutch
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Rebel, Pilot, Warrior, Virtual Set 10
         * Keywords: Leader, Gold Squadron
         * Persona: Dutch
         * Set: Virtual Set 10
         * Lore: Jon 'Dutch' Vander. Gold Squadron leader at Battle of Yavin. Prefers Y-wing fighters. Previously led squadron at Renforra Base. Emblem of Specter Squadron on his helmet.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("dutch").getBlueprint();

        assertEquals("Dutch", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Jon 'Dutch' Vander. Gold Squadron leader at Battle of Yavin. Prefers Y-wing fighters. Previously led squadron at Renforra Base. Emblem of Specter Squadron on his helmet.", card.getLore());
        assertTrue(card.hasPersona(Persona.DUTCH));
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloting(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("dutch"));
        return scn;
    }

    @Test
    public void DutchAddsTwoToPowerOfAnythingHePilotsOrThreeIfGold1() {
        var scn = Piloting("red1");
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red1")));
        scn = Piloting("gold1");
        assertEquals(2 + 3, scn.GetPower(scn.GetLSCard("gold1")));
    }

    private int[] Attrition(String dutchShip, String dutchAt, String wingman) {
        var scn = Piloting(dutchShip);
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveCardsToLocation(scn.GetLSCard(dutchAt), scn.GetLSCard(dutchShip));
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard(wingman), scn.GetLSCard("lukeship"), scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
        scn.BoardAsPilot(scn.GetLSCard("lukeship"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(tibrin);
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(6);
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsAttritionCalculated(); i++) Step(scn);
        assertTrue(scn.IsAttritionCalculated());
        return new int[]{scn.GetUnpaidDSAttrition(), scn.GetUnpaidLSAttrition()};
    }

    @Test
    public void DutchPilotingYWingChangesAttritionByOneForEachYWingYouHaveInBattle() {
        //test1: his own Y-wing; test2: two Y-wings; test3: not while he pilots something else
        int[] none = Attrition("red1", "tibrin", "xwing");
        int[] one = Attrition("gold1", "tibrin", "xwing");
        int[] two = Attrition("gold1", "tibrin", "ywing");
        int[] otherShip = Attrition("red1", "tibrin", "ywing");
        assertEquals(none[0] + 1, one[0]); //test1
        assertEquals(none[1] - 1, one[1]);
        assertEquals(none[0] + 2, two[0]); //test2
        assertEquals(none[1] - 2, two[1]);
        assertEquals(none[0], otherShip[0]); //test3
        assertEquals(none[1], otherShip[1]);
    }

    @Test
    public void DutchPilotingYWingElsewhereCountsYWingInAnyBattle() {
        int[] none = Attrition("red1", "yavin4", "ywing");
        int[] elsewhere = Attrition("gold1", "yavin4", "ywing");
        assertEquals(none[0] + 1, elsewhere[0]);
        assertEquals(none[1] - 1, elsewhere[1]);
    }

    @Test
    public void DutchMakesYWingPilotsHereForfeitPlusOne() {
        //test1: Dutch and another Y-wing pilot; test2: not the pilot of another starfighter; test3: not at another system
        var scn = Piloting("gold1");
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("ywing"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("biggs"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("luke"));
        assertEquals(scn.GetLSCard("dutch").getBlueprint().getForfeit() + 1, scn.GetForfeit(scn.GetLSCard("dutch")), scn.epsilon); //test1
        assertEquals(scn.GetLSCard("biggs").getBlueprint().getForfeit() + 1, scn.GetForfeit(scn.GetLSCard("biggs")), scn.epsilon);
        assertEquals(scn.GetLSCard("luke").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard("luke")), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSCard("yavin4"), scn.GetLSCard("ywing"));
        assertEquals(scn.GetLSCard("biggs").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard("biggs")), scn.epsilon); //test3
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
