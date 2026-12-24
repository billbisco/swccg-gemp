package com.gempukku.swccgo.cards.set601.dark;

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

public class Card_601_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("tarkin", "601_86");
                    put("vader", "1_168");
                    put("veers", "3_87"); // General Veers (Imperial leader)
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("garindan", "1_177"); // Garindan (an alien)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrandMoffTarkinStatsAreCorrect() {
        /**
         * Title: Grand Moff Tarkin
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Forfeit: 6
         * Icons: Imperial, Pilot, Warrior, Legacy Block 7
         * Keywords: Leader, Moff
         * Persona: Tarkin
         * Set: Virtual Block 7
         * Lore: Leader. Governor of Outer Rim Territories. Commanded Death Star. Helped disband Imperial Senate. Defined doctrine of rule by fear. Plotted to use Death Star against Emperor.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("tarkin").getBlueprint();

        assertEquals("Grand Moff Tarkin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Leader. Governor of Outer Rim Territories. Commanded Death Star. Helped disband Imperial Senate. Defined doctrine of rule by fear. Plotted to use Death Star against Emperor.", card.getLore());
        assertTrue(card.hasPersona(Persona.TARKIN));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.MOFF);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GrandMoffTarkinAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("tarkin"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private VirtualTableScenario Battle(String... companions) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetLSCard("ben"));
        for (String name : companions) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void GrandMoffTarkinIsDestinyPlusTwoWhenDrawnForDestiny() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tarkin"));
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        assertEquals(1 + 2 + 1, scn.GetDSTotalDestiny()); //Vader adds 1
    }

    @Test
    public void GrandMoffTarkinDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, Battle().GetDSBattleDestinyCount());
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void GrandMoffTarkinMayAddOneBattleDestinyInsteadWithVaderOrImperialLeader() {
        //test1: with Vader; test2: with an Imperial leader; test3: once
        var scn = Battle("vader");
        scn.DSUseCardAction(scn.GetDSCard("tarkin"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tarkin"), "Add one battle destiny")); //test3
        scn = Battle("veers");
        scn.DSUseCardAction(scn.GetDSCard("tarkin"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test2
    }

    @Test
    public void GrandMoffTarkinAddsNoBattleDestinyWithOtherImperial() {
        var scn = Battle("storm");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tarkin"), "Add one battle destiny"));
    }

    private VirtualTableScenario DrawDestiny(int destiny, String... companions) {
        var scn = Battle(companions);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseYes();
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tarkin"), "re-draw") && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        return scn;
    }

    @Test
    public void GrandMoffTarkinMayCancelAndRedrawDestinyLowerThanNumberOfImperialsHere() {
        //test1: 3 Imperials, destiny 2; test2: redrawn; test3: destiny equal to the number may not; test4: an alien does not count
        var scn = DrawDestiny(2, "storm", "storm2");
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tarkin"), "re-draw")); //test1
        scn.DSUseCardAction(scn.GetDSCard("tarkin"), "re-draw");
        for (int i = 0; i < 40 && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        assertEquals(5, scn.GetDSTotalDestiny()); //test2
        scn = DrawDestiny(3, "storm", "storm2");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tarkin"), "re-draw")); //test3
        scn = DrawDestiny(2, "storm", "garindan");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tarkin"), "re-draw")); //test4
    }

    @Test
    public void GrandMoffTarkinMayKeepLowDestiny() {
        var scn = DrawDestiny(2, "storm", "storm2");
        scn.DSPass();
        for (int i = 0; i < 40 && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        assertEquals(2, scn.GetDSTotalDestiny());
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
