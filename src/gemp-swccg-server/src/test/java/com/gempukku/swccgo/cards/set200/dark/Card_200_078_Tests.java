package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_200_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "200_78");
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("ds", "1_174"); // DS-61-3 (Black Squadron pilot)
                    put("piett", "3_85"); // Captain Piett (pilot)
                    put("black2", "1_299"); // Black 2 (Black Squadron starfighter)
                    put("walker", "3_156");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarthVaderStatsAreCorrect() {
        /**
         * Title: Darth Vader
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 8
         * Icons: Imperial, Pilot, Warrior, Virtual Set 0
         * Persona: Vader
         * Set: Virtual Set 0
         * Lore: Dark Lord of the Sith. Servant of Emperor. Encased in armor with cybernetic life support. Student of Obi-Wan Kenobi. Was the best starpilot in the galaxy. Cunning warrior.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Darth Vader", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Dark Lord of the Sith. Servant of Emperor. Encased in armor with cybernetic life support. Student of Obi-Wan Kenobi. Was the best starpilot in the galaxy. Cunning warrior.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADER));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space(String... pilots) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("falcon"));
        for (String pilot : pilots) scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard(pilot));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void DarthVaderAddsThreeToPowerOfAnythingHePilots() {
        int alone = Space().GetPower(Space().GetDSCard("destroyer"));
        var scn = Space("vader");
        assertEquals(alone + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void DarthVaderMakesStarshipHeIsAboardImmuneToAttritionLessThanFive() {
        var scn = Space("piett");
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("destroyer")), scn.epsilon);
        scn = Space("vader");
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("destroyer")), scn.epsilon);
        scn = Space("piett");
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("destroyer")), scn.epsilon);
    }

    @Test
    public void DarthVaderDoesNotMakeVehicleHeIsAboardImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("vader"));
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("walker")), scn.epsilon);
    }

    @Test
    public void DarthVaderIsImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("vader")), scn.epsilon);
    }

    private int[] SubtractedFromBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        scn.PrepareLSDestiny(5);
        //Light Side draws after Dark Side
        int uses = 0;
        int total = 0;
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"), "Subtract 2") && scn.GetDSTotalDestiny() > 0) {
                scn.DSUseCardAction(scn.GetDSCard("vader"), "Subtract 2");
                uses++;
            } else Step(scn);
            if (scn.IsActiveBattle() && scn.GetLSTotalDestiny() > 0) total = scn.GetLSTotalDestiny();
        }
        return new int[]{uses, total};
    }

    @Test
    public void DarthVaderMaySubtractTwoFromJustDrawnDestinyOnceDuringBattleAtSameSystem() {
        var scn = Space("vader", "piett");
        assertArrayEquals(new int[]{1, 3}, SubtractedFromBattleDestiny(scn, scn.GetDSCard("dantooine")));
    }

    @Test
    public void DarthVaderMayCumulativelySubtractTwoTwiceIfWithYourBlackSquadronPilot() {
        var scn = Space("vader", "ds");
        assertArrayEquals(new int[]{2, 1}, SubtractedFromBattleDestiny(scn, scn.GetDSCard("dantooine")));
    }

    @Test
    public void DarthVaderDoesNotSubtractDuringBattleAtSite() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("ds"), scn.GetLSCard("obiwan"));
        assertArrayEquals(new int[]{0, 5}, SubtractedFromBattleDestiny(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void DarthVaderDoesNotSubtractDuringBattleAtSystemWhereHeIsNot() {
        var scn = Space("piett", "ds");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertArrayEquals(new int[]{0, 5}, SubtractedFromBattleDestiny(scn, scn.GetDSCard("dantooine")));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
