package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sagwa", "218_29");
                    put("chewie", "10_3"); // Chewbacca, Protector (Wookiee)
                    put("wookiee", "1116_18"); // Wookiee
                    put("luke", "1_19");
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("homestead", "216_46"); // Wookiee Homestead
                }},
                new HashMap<>() {{
                    put("spy", "1_163"); // 5D6-RA-7 (spy)
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("snoova", "10_48"); // Snoova (Wookiee)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SagwaStatsAreCorrect() {
        /**
         * Title: Sagwa
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Warrior, Virtual Set 18
         * Keywords: Slave
         * Species: Wookiee
         * Set: Virtual Set 18
         * Lore: Wookiee slave.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("sagwa").getBlueprint();

        assertEquals("Sagwa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Wookiee slave.", card.getLore());
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SLAVE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void SagwaMakesYourWookieesForfeitPlusOneForRemainderOfTurnIfDrawnForDestiny() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("luke"), scn.GetDSCard("storm"), scn.GetDSCard("snoova"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sagwa"));
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(6 + 1, scn.GetForfeit(scn.GetLSCard("chewie")));
        assertEquals(4 + 1, scn.GetForfeit(scn.GetLSCard("wookiee")));
        assertEquals(scn.GetDSCard("snoova").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("snoova")), scn.epsilon);
        assertEquals(scn.GetLSCard("luke").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard("luke")), scn.epsilon);
        for (int i = 0; i < 80 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) Step(scn);
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("wookiee")));
    }

    private VirtualTableScenario Kachirho(boolean homestead) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        if (homestead) scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("homestead"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("sagwa"));
        return scn;
    }

    private boolean MayDeployHere(boolean homestead, String card) {
        var scn = Kachirho(homestead);
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 6);
        scn.DSDeployCard(scn.GetDSCard(card));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        return scn.DSHasCardChoiceAvailable(scn.GetLSCard("kachirho"));
    }

    @Test
    public void SagwaPreventsOpponentsSpiesFromDeployingHereWhileWookieeHomesteadHere() {
        assertFalse(MayDeployHere(true, "spy"));
        assertTrue(MayDeployHere(true, "storm"));
        assertTrue(MayDeployHere(false, "spy"));
    }

    private VirtualTableScenario WonBattle(boolean homestead, String light, String dark) {
        var scn = Kachirho(homestead);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sagwa"), "Retrieve"); i++) Step(scn);
        return scn;
    }

    @Test
    public void SagwaRetrievesWookieeWhenYourWookieeWinsBattle() {
        //the battle may be anywhere
        var scn = WonBattle(true, "chewie", "storm");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("sagwa"), "Retrieve");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "wookiee"));
        assertTrue(LSOnlySees(scn, "luke"));
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("wookiee"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void SagwaRetrievesNothingWithoutHomesteadOrWinningWookiee() {
        for (var battle : List.of(WonBattle(false, "chewie", "storm"), WonBattle(true, "luke", "storm"), WonBattle(true, "chewie", "vader"))) {
            assertFalse(Offered(battle, VirtualTableScenario.LS, battle.GetLSCard("sagwa"), "Retrieve"));
        }
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
}
