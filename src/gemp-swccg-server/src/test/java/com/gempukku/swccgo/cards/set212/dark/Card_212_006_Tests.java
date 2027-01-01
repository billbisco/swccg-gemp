package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_212_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("finn", "204_6"); // Finn (Resistance)
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("pryde", "212_6");
                    put("hux", "204_41"); // General Hux
                    put("snoke", "209_39"); // Supreme Leader Snoke
                    put("trooper", "204_39"); // FN-2003
                    put("trooper2", "204_39");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AllegiantGeneralPrydeStatsAreCorrect() {
        /**
         * Title: Allegiant General Pryde
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: First Order, Episode Vii, Pilot, Warrior, Virtual Set 12
         * Keywords: Leader, General
         * Persona: Pryde
         * Set: Virtual Set 12
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pryde").getBlueprint();

        assertEquals("Allegiant General Pryde", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.PRYDE));
        assertEquals(ExpansionSet.SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_12);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GENERAL);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AllegiantGeneralPrydeAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int before = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("pryde"));
        assertEquals(before + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void AllegiantGeneralPrydeMakesHuxForfeitMinusThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hux"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("hux")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("pryde"));
        assertEquals(5 - 3, scn.GetForfeit(scn.GetDSCard("hux")));
    }

    private VirtualTableScenario Battle(String opponent, boolean emperor, String... friends) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("pryde"), scn.GetLSCard(opponent));
        for (String friend : friends) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(friend));
        if (emperor) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void AllegiantGeneralPrydeAddsOneBattleDestinyWhileWithResistanceCharacter() {
        assertEquals(1, Battle("finn", false).GetDSBattleDestinyCount());
        assertEquals(0, Battle("luke", false).GetDSBattleDestinyCount());
    }

    private int Attrition(boolean emperor, String... friends) {
        var scn = Battle("obiwan", emperor, friends);
        scn.PrepareDSDestiny(3);
        int attrition = 0;
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) {
            if (scn.IsAttritionCalculated()) attrition = Math.max(attrition, scn.GetUnpaidLSAttrition());
            Step(scn);
        }
        return attrition;
    }

    @Test
    public void AllegiantGeneralPrydeAddsToAttritionForEachFirstOrderCharacterHereWhileEmperorOnTable() {
        //test1: no Emperor; test2: one more First Order character makes one more; test3: at most 3
        int none = Attrition(false, "vader");
        assertTrue(none > 0);
        assertEquals(none + 1, Attrition(true, "vader")); //test1
        assertEquals(none + 2, Attrition(true, "vader", "trooper")); //test2
        assertEquals(none + 3, Attrition(true, "vader", "trooper", "trooper2", "hux")); //test3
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
