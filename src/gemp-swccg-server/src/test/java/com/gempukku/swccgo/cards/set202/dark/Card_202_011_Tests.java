package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pote", "202_11");
                    put("skiff", "6_173"); // Skiff
                    put("skiff2", "6_173");
                    put("skrilling", "6_123"); // Skrilling
                    put("bike", "8_169"); // Speeder Bike
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("jundland", "1_293"); // Tatooine: Jundland Wastes
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PoteSnitkinStatsAreCorrect() {
        /**
         * Title: Pote Snitkin
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Warrior, Virtual Set 2
         * Keywords: Smuggler
         * Species: Skrilling
         * Set: Virtual Set 2
         * Lore: Skrilling smuggler. Supplied Jabba's henchmen with weapons when he was Hermi Odle's predecessor. An excellent driver.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pote").getBlueprint();

        assertEquals("Pote Snitkin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Skrilling smuggler. Supplied Jabba's henchmen with weapons when he was Hermi Odle's predecessor. An excellent driver.", card.getLore());
        assertEquals(Species.SKRILLING, card.getSpecies());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        return scn;
    }

    private int Destinies(boolean driving) {
        var scn = Start();
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetDSCard("skiff"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (driving) scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("pote"));
        else scn.MoveCardsToLocation(dunes, scn.GetDSCard("pote"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dunes);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void PoteSnitkinAddsOneBattleDestinyWhileDrivingVehicle() {
        assertEquals(Destinies(false) + 1, Destinies(true));
    }

    private boolean AbilityMayBeReduced(boolean driving) {
        var scn = Start();
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetDSCard("skiff"));
        if (driving) scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("pote"));
        else scn.MoveCardsToLocation(dunes, scn.GetDSCard("pote"));
        return !scn.game().getModifiersQuerying().isProhibitedFromHavingTotalAbilityReduced(scn.gameState(), dunes, VirtualTableScenario.DS);
    }

    @Test
    public void PoteSnitkinKeepsYourTotalAbilityHereFromBeingReducedWhileDriving() {
        assertFalse(AbilityMayBeReduced(true));
        assertTrue(AbilityMayBeReduced(false));
    }

    @Test
    public void PoteSnitkinMakesSkrillingsAtSameAndRelatedSitesPowerAndForfeitPlusTwo() {
        //test1: himself and another Skrilling at the same site; test2: at a related site; test3: at an unrelated site; test4: no other alien
        var scn = Start();
        var pote = scn.GetDSCard("pote");
        var skrilling = scn.GetDSCard("skrilling");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), pote, skrilling, scn.GetDSCard("st1"));
        assertEquals(4, scn.GetPower(pote)); //test1
        assertEquals(5, scn.GetForfeit(pote));
        assertEquals(4, scn.GetPower(skrilling));
        assertEquals(4, scn.GetForfeit(skrilling));
        assertEquals(1, scn.GetPower(scn.GetDSCard("st1"))); //test4
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), skrilling);
        assertEquals(4, scn.GetPower(skrilling)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), skrilling);
        assertEquals(2, scn.GetPower(skrilling)); //test3
        assertEquals(2, scn.GetForfeit(skrilling));
    }

    private boolean RecycleOffered(VirtualTableScenario scn, String vehicle) {
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), 1), scn.GetDSCard(vehicle)));
        for (int i = 0; i < 8 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("pote"), "Used Pile")) return true;
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(vehicle));
        return false;
    }

    private VirtualTableScenario WithVehicleAt(PhysicalCardImpl site, VirtualTableScenario scn, String vehicle) {
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("pote"), scn.GetDSCard("skiff2"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(vehicle));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void PoteSnitkinRecyclesJustLostTransportVehicleOncePerGame() {
        //test1: from a related site to the Used Pile; test2: once per game
        var scn = Start();
        WithVehicleAt(scn.GetDSCard("jundland"), scn, "skiff");
        assertTrue(RecycleOffered(scn, "skiff"));
        scn.DSUseCardAction(scn.GetDSCard("pote"), "Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("skiff")); //test1
        scn.LSPass();
        assertFalse(RecycleOffered(scn, "skiff2")); //test2
    }

    @Test
    public void PoteSnitkinDoesNotRecycleOtherVehicles() {
        //test1: a combat vehicle; test2: from an unrelated site
        var scn = Start();
        assertFalse(RecycleOffered(WithVehicleAt(scn.GetLSCard("dunes"), scn, "bike"), "bike")); //test1
        scn = Start();
        assertFalse(RecycleOffered(WithVehicleAt(scn.GetLSStartingLocation(), scn, "skiff"), "skiff")); //test2
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
