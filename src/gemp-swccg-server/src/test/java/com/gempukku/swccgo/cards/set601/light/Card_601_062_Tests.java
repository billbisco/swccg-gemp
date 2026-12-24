package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "601_62");
                    put("control", "1_123"); // Death Star: Detention Block Control Room (not a battleground)
                    put("chewie", "2_3"); // Chewbacca (Wookiee)
                    put("luke", "1_19");
                    put("quigon", "11_10"); // Qui-Gon Jinn ([Episode I] Jedi)
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (Jedi)
                    put("padawan", "200_2"); // Anakin Skywalker, Padawan Learner ([Episode I], not a Jedi)
                }},
                new HashMap<>() {{
                    put("crew", "1_266"); // Scanning Crew
                    put("crew2", "1_266");
                    put("st1", "1_194");
                    put("sacrifice", "7_261"); // Sacrifice (Immune to Sense)
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.LSStartingLocation("1_137"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YodaGreatWarriorStatsAreCorrect() {
        /**
         * Title: Yoda, Great Warrior
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 3
         * Ability: 7
         * Forfeit: 7
         * Icons: Jedi Master, Special Edition, Warrior, Legacy Block 5
         * Persona: Yoda
         * Set: Virtual Block 5
         * Lore: "You must feel the Force around you. Here, between you, me, the tree, the rock, everywhere! Yes, even between the land and the ship."
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("yoda").getBlueprint();

        assertEquals("Yoda, Great Warrior", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("\"You must feel the Force around you. Here, between you, me, the tree, the rock, everywhere! Yes, even between the land and the ship.\"", card.getLore());
        assertTrue(card.hasPersona(Persona.YODA));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void YodaGreatWarriorDeploysOnlyToBattlegrounds() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        scn.MoveCardsToLSHand(scn.GetLSCard("yoda"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(9);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(Filters.battleground.accepts(scn.game(), scn.GetLSCard("control")));
        scn.LSDeployCard(scn.GetLSCard("yoda"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("control")));
    }

    @Test
    public void YodaGreatWarriorIsPowerPlusThreeWhileDefendingBattle() {
        for (boolean defending : new boolean[]{true, false}) {
            var scn = Start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("yoda"), scn.GetDSCard("st1"));
            assertEquals(3, scn.GetPower(scn.GetLSCard("yoda")));
            if (defending) {
                scn.SkipToDSTurn(Phase.BATTLE);
                scn.DSStartBattleAndSkipToWeaponsSegment(site);
            } else {
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSStartBattleAndSkipToWeaponsSegment(site);
            }
            assertEquals(defending ? 6 : 3, scn.GetPower(scn.GetLSCard("yoda")));
        }
    }

    @Test
    public void YodaGreatWarriorStopsYouFromDeployingEpisodeIJedi() {
        //test1: an [Episode I] Jedi; test2: another Jedi, and an [Episode I] character who is no Jedi, may
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quigon"), scn.GetLSCard("obiwan"), scn.GetLSCard("padawan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("quigon"))); //test1
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("obiwan"))); //test2
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("padawan")));
    }

    private int BattleDestinyDrawsWith(String companion) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yoda"), scn.GetLSCard(companion), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void YodaGreatWarriorWithWookieeAddsOneBattleDestiny() {
        assertEquals(2, BattleDestinyDrawsWith("chewie"));
        assertEquals(1, BattleDestinyDrawsWith("luke"));
    }

    @Test
    public void YodaGreatWarriorMayLoseTwoForceFromForcePileToCancelInterruptOncePerGame() {
        //test1: 2 Force from the Force Pile lost, Interrupt canceled; test2: once per game
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"), scn.GetDSCard("crew2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("padawan"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("yoda"), "Cancel");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("yoda"), "Cancel");
        for (int paid = 0; paid < 2; paid++) {
            for (int i = 0; i < 20 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
            scn.LSPayForceLossFromForcePile();
        }
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("crew").getZone());
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("crew2"));
        for (int i = 0; i < 20 && scn.GetDSCard("crew2").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("yoda"), "Cancel")); //test2
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("crew2").getZone());
    }

    @Test
    public void YodaGreatWarriorNeedsTwoForceInForcePileToCancelInterrupt() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("padawan"));
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        for (int i = 0; i < 20 && scn.GetDSCard("crew").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("yoda"), "Cancel"));
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("crew").getZone());
    }

    @Test
    public void YodaGreatWarriorMayNotCancelInterruptImmuneToSense() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yoda"), scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"), scn.GetDSCard("tie"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrifice"), "");
        int damage = scn.GetUnpaidDSBattleDamage();
        scn.DSPlayCard(scn.GetDSCard("sacrifice"));
        for (int i = 0; i < 10 && scn.GetUnpaidDSBattleDamage() == damage; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("yoda"), "Cancel"));
            Step(scn);
        }
        assertTrue(scn.GetUnpaidDSBattleDamage() < damage);
    }

    @Test
    public void YodaGreatWarriorIsImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yoda"));
        assertEquals(Float.MAX_VALUE, AttritionImmunity(scn, scn.GetLSCard("yoda")), scn.epsilon);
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
