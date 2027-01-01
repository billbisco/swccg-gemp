package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tagge", "221_20");
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("garrison", "13_87"); // Stormtrooper Garrison ([Maintenance], printed armor 3)
                    put("scout", "8_92"); // Biker Scout Trooper (pilot)
                    put("vader", "1_168");
                    put("cantina", "1_290");
                    put("corridor", "5_171"); // Cloud City: Lower Corridor
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralTaggeStatsAreCorrect() {
        /**
         * Title: General Tagge
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Warrior, Virtual Set 21
         * Keywords: General, Leader
         * Set: Virtual Set 21
         * Lore: Oversees defense operations of Death Star. Outstanding tactician. No-nonsense leader. Member of House of Tagge, a powerful noble family and corporate conglomerate.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("tagge").getBlueprint();

        assertEquals("General Tagge", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Oversees defense operations of Death Star. Outstanding tactician. No-nonsense leader. Member of House of Tagge, a powerful noble family and corporate conglomerate.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralTaggeGivesYourNonMaintenanceTroopersArmorFour() {
        //test1: your troopers anywhere; test2: not a [Maintenance] trooper, another character or the opponent's trooper
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("garrison"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        assertEquals(4, scn.GetArmor(scn.GetDSCard("storm"))); //test1
        assertTrue(scn.game().getModifiersQuerying().hasArmor(scn.gameState(), scn.GetDSCard("storm")));
        assertEquals(3, scn.GetArmor(scn.GetDSCard("garrison"))); //test2
        assertFalse(scn.game().getModifiersQuerying().hasArmor(scn.gameState(), scn.GetDSCard("vader")));
        assertFalse(scn.game().getModifiersQuerying().hasArmor(scn.gameState(), scn.GetLSCard("trooper")));
    }

    private int PowerBonus(String character, String taggeAt) {
        int[] power = new int[2];
        for (int tagge = 0; tagge < 2; tagge++) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("corridor"));
            scn.MoveLocationToTable(scn.GetDSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("luke"));
            if (tagge == 1) scn.MoveCardsToLocation(taggeAt.equals("adjacent") ? scn.GetDSCard("corridor") : scn.GetDSCard("cantina"), scn.GetDSCard("tagge"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSStartingLocation());
            power[tagge] = scn.GetDSTotalPower();
        }
        return power[1] - power[0];
    }

    @Test
    public void GeneralTaggeAddsThreeToTotalPowerAtAdjacentSitesWhereYouHaveNonPilotTrooper() {
        //test1: an adjacent site; test2: a pilot trooper; test3: not a trooper; test4: not adjacent
        assertEquals(3, PowerBonus("storm", "adjacent")); //test1
        assertEquals(0, PowerBonus("scout", "adjacent")); //test2
        assertEquals(0, PowerBonus("vader", "adjacent")); //test3
        assertEquals(0, PowerBonus("storm", "elsewhere")); //test4
    }

    @Test
    public void GeneralTaggeAddsThreeToTotalPowerAtSameSiteWithNonPilotTrooper() {
        for (String character : List.of("storm", "scout")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tagge"), scn.GetDSCard(character), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            int printed = scn.GetPower(scn.GetDSCard("tagge")) + scn.GetPower(scn.GetDSCard(character));
            assertEquals(printed + (character.equals("storm") ? 3 : 0), scn.GetDSTotalPower());
        }
    }

    private VirtualTableScenario WithTroopers(boolean two) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tagge"), scn.GetDSCard("storm"));
        if (two) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void GeneralTaggeRecirculatesOncePerGameIfWithTwoTroopers() {
        var scn = WithTroopers(true);
        scn.DSUseCardAction(scn.GetDSCard("tagge"), "circulate");
        Settle(scn);
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("vader"));
        assertEquals(0, scn.GetDSUsedPileCount());
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tagge"), "circulate"));
        scn = WithTroopers(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tagge"), "circulate"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
