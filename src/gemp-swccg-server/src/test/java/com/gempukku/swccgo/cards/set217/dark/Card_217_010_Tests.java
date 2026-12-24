package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // (Jedi Knight)
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("chewie", "1_4");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("fallback", "3_42"); // Fall Back!
                    put("k2so", "206_5");
                    put("badfeeling", "208_19"); // I've Got A Bad Feeling About...
                    put("bokatan", "217_30");
                }},
                new HashMap<>() {{
                    put("saxon", "217_10");
                    put("rifle", "1_312"); // Blaster Rifle
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("hothsite3", "3_149"); // Hoth: North Ridge
                    put("hothsite4", "3_144"); // Hoth: Defensive Perimeter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GarSaxonStatsAreCorrect() {
        /**
         * Title: Gar Saxon
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Armor: 5
         * Forfeit: 5
         * Icons: Alien, Episode I, Pilot, Warrior, Virtual Set 17
         * Keywords: Leader, Assassin
         * Species: Mandalorian
         * Set: Virtual Set 17
         * Lore: Mandalorian leader. Death Watch assassin.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("saxon").getBlueprint();

        assertEquals("Gar Saxon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Mandalorian leader. Death Watch assassin.", card.getLore());
        assertEquals(Species.MANDALORIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int ForceLostWhenDeployedAgainst(String... lightCards) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        for (String card : lightCards) scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        scn.MoveCardsToDSHand(scn.GetDSCard("saxon"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.DSDeployCard(scn.GetDSCard("saxon"));
        scn.DSChooseCard(site);
        for (int i = 0; i < 20 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(site, scn.GetDSCard("saxon"));
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void GarSaxonDeployedToSiteWhereOpponentHasMoreThanFourCharactersCostsOpponentTwoForce() {
        assertEquals(2, ForceLostWhenDeployedAgainst("luke", "han", "leia", "chewie", "trooper1"));
        assertEquals(0, ForceLostWhenDeployedAgainst("luke", "han", "leia", "chewie"));
    }

    @Test
    public void GarSaxonReducesDefenseValueOfJediHereForEachOfYourMandaloriansHere() {
        //test1: 1 for Gar Saxon himself; test2: opponent's Mandalorian does not count
        //test3: only Jedi; test4: only here
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        int obiwan = scn.GetDefense(scn.GetLSCard("obiwan"));
        int luke = scn.GetDefense(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("saxon"));
        assertEquals(obiwan - 1, scn.GetDefense(scn.GetLSCard("obiwan"))); //test1
        scn.MoveCardsToLocation(site, scn.GetLSCard("bokatan"));
        assertEquals(obiwan - 1, scn.GetDefense(scn.GetLSCard("obiwan"))); //test2
        assertEquals(luke, scn.GetDefense(scn.GetLSCard("luke"))); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(obiwan, scn.GetDefense(scn.GetLSCard("obiwan"))); //test4
    }

    private VirtualTableScenario BattleAtHoth(String... companions) {
        var scn = Start();
        var hoth3 = scn.GetDSCard("hothsite3");
        scn.MoveLocationToTable(hoth3);
        scn.MoveLocationToTable(scn.GetDSCard("hothsite4"));
        scn.MoveCardsToLocation(hoth3, scn.GetLSCard("trooper1"), scn.GetDSCard("saxon"), scn.GetDSCard("vader"));
        for (String companion : companions) {
            if (companion.equals("rifle")) scn.AttachCardsTo(scn.GetDSCard("saxon"), scn.GetDSCard("rifle"));
            else scn.MoveCardsToLocation(hoth3, scn.GetLSCard(companion));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("fallback"));
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(hoth3);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("fallback"), "");
        scn.LSPlayCard(scn.GetLSCard("fallback"));
        scn.LSChooseCard(scn.GetDSCard("hothsite4"));
        scn.PassAllResponses();
        if (companions.length == 0) scn.LSChooseCard(scn.GetLSCard("trooper1"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void GarSaxonUnarmedWithoutMandalorianLetsOpponentMoveAwayFromAndCancelBattle() {
        var scn = BattleAtHoth();
        assertAtLocation(scn.GetDSCard("hothsite4"), scn.GetLSCard("trooper1"));
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void GarSaxonArmedStopsOpponentFromMovingAwayFromAndCancelingBattle() {
        var scn = BattleAtHoth("rifle");
        assertAtLocation(scn.GetDSCard("hothsite3"), scn.GetLSCard("trooper1"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void GarSaxonWithMandalorianStopsOpponentFromMovingAwayFromAndCancelingBattle() {
        var scn = BattleAtHoth("bokatan");
        assertAtLocation(scn.GetDSCard("hothsite3"), scn.GetLSCard("trooper1"));
        assertTrue(scn.IsActiveBattle());
    }

    private boolean OpponentMayCancelBattleAt(boolean saxonHere) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("k2so"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(saxonHere ? site : scn.GetLSStartingLocation(), scn.GetDSCard("saxon"));
        scn.AttachCardsTo(scn.GetDSCard("saxon"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("badfeeling"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("badfeeling"), "cancel battle")) {
                scn.LSPlayCard(scn.GetLSCard("badfeeling"), "cancel battle");
                scn.PassAllResponses();
                return !scn.IsActiveBattle();
            }
            Step(scn);
        }
        return false;
    }

    @Test
    public void GarSaxonArmedStopsOpponentFromCancelingBattleOnlyHere() {
        assertFalse(OpponentMayCancelBattleAt(true));
        assertTrue(OpponentMayCancelBattleAt(false));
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
