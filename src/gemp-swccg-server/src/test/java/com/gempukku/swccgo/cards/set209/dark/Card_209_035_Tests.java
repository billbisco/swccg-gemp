package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_209_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("aphra", "209_35");
                    put("droid", "1_192"); // R1-G4 (droid, deploy cost 1)
                    put("probe", "1_163"); // 5D6-RA-7 (droid)
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("dantooine", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DrChelliLonaAphraStatsAreCorrect() {
        /**
         * Title: Dr. Chelli Lona Aphra
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 3
         * Icons: Alien, Pilot, Warrior, Virtual Set 9
         * Keywords: Female, Information Broker, Spy, Thief
         * Persona: Aphra
         * Set: Virtual Set 9
         * Lore: Female information broker, spy, and thief. Trade Federation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("aphra").getBlueprint();

        assertEquals("Dr. Chelli Lona Aphra", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Female information broker, spy, and thief. Trade Federation.", card.getLore());
        assertTrue(card.hasPersona(Persona.APHRA));
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SPY);
            add(Keyword.THIEF);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DrChelliLonaAphraAddsOneToPowerOfAnythingShePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("aphra"));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int Cost(String occupant) {
        var scn = Start();
        if (occupant != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), occupant.equals("luke") ? scn.GetLSCard("luke") : scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("aphra"));
        DSReady(scn, 5);
        return DSPays(scn, "aphra", scn.GetDSStartingLocation());
    }

    @Test
    public void DrChelliLonaAphraDeploysFreeToUnoccupiedSite() {
        //test1: unoccupied; test2: occupied by either player
        assertEquals(0, Cost(null)); //test1
        assertEquals(3, Cost("luke")); //test2
        assertEquals(3, Cost("vader"));
    }

    private int CostWithAphra(String card, boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aphra"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 6);
        return DSPays(scn, card, here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
    }

    @Test
    public void DrChelliLonaAphraMakesYourDroidsDeployMinusOneHere() {
        assertEquals(3, CostWithAphra("probe", true));
        assertEquals(4, CostWithAphra("probe", false));
        assertEquals(1, CostWithAphra("storm", true));
    }

    private VirtualTableScenario DeployWithLostPile(boolean search) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("aphra"));
        DSReady(scn, 5);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("probe"), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        scn.DSDeployCard(scn.GetDSCard("aphra"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("aphra"), "Lost Pile");
        if (search) {
            scn.DSUseCardAction(scn.GetDSCard("aphra"), "Lost Pile");
            scn.PassAllResponses();
        }
        return scn;
    }

    @Test
    public void DrChelliLonaAphraMovesCardToTopOfLostPileWhenDeployed() {
        //test1: any card; test2: to the top, no retrieval of a card that is no droid
        var scn = DeployWithLostPile(true);
        assertTrue(DSMayChoose(scn, "probe")); //test1
        assertTrue(DSMayChoose(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("storm"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("storm"), scn.GetTopOfDSLostPile()); //test2
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void DrChelliLonaAphraMayRetrieveChosenDroidIntoHand() {
        var scn = DeployWithLostPile(true);
        scn.DSChooseCard(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("probe"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("storm"), scn.GetDSCard("vader"));
    }

    @Test
    public void DrChelliLonaAphraMayLeaveChosenDroidOnTopOfLostPile() {
        var scn = DeployWithLostPile(true);
        scn.DSChooseCard(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("probe"), scn.GetTopOfDSLostPile());
    }

    @Test
    public void DrChelliLonaAphraMayDeclineToSearchLostPile() {
        var scn = DeployWithLostPile(false);
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("probe"), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
