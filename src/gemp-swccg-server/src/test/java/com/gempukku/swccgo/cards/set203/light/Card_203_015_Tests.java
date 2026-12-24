package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_015_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "8_78"); // Rebel Strike Team
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "203_15");
                    put("backdoor", "8_69"); // Endor: Back Door
                    put("bunker", "8_70"); // Endor: Bunker
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("great", "8_74"); // Endor: Great Forest
                    put("pyre", "217_34"); // Endor: Anakin's Funeral Pyre (no Dark Side Force icon)
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut (interior)
                    put("beezer", "8_4"); // Corporal Beezer (scout)
                    put("trooper", "1_28");
                    put("charge", "8_90"); // Explosive Charge
                }},
                new HashMap<>() {{
                    put("biker", "8_92");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("alter", "1_234");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheShieldIsDownStatsAreCorrect() {
        /**
         * Title: The Shield Is Down!
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Tatooine, Virtual Set 3
         * Set: Virtual Set 3
         * Lore: Lando's confidence in the Rebel strike team on the forest moon was rewarded, and proved to be a decisive factor at the Battle of Endor.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("The Shield Is Down!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Lando's confidence in the Rebel strike team on the forest moon was rewarded, and proved to be a decisive factor at the Battle of Endor.", card.getLore());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("dense", "great", "backdoor", "bunker")) scn.MoveLocationToTable(scn.GetLSCard(site));
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    private VirtualTableScenario StartWithObjective(boolean flipped, boolean withEffect) {
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        objective.setFlipped(flipped);
        if (withEffect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    @Test
    public void TheShieldIsDownDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("shield"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("shield"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("shield"));
    }

    private int CostToMove(VirtualTableScenario scn, String player, PhysicalCardImpl card, PhysicalCardImpl from, PhysicalCardImpl to) {
        assertTrue(scn.IsAdjacentTo(from, to));
        scn.MoveCardsToLocation(from, card);
        StepTo(scn, player, Phase.MOVE);
        boolean light = player.equals(VirtualTableScenario.LS);
        int before = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) scn.LSMoveCard(card, to);
        else scn.DSMoveCard(card, to);
        scn.PassAllResponses();
        assertAtLocation(to, card);
        return before - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void TheShieldIsDownScoutsMoveFreeToAndFromBackDoor() {
        //test1: from Back Door; test2: to Back Door; test3: not between other sites
        //test4: not without the Effect; test5: not a non-scout
        var scn = StartWithEffect();
        var backdoor = scn.GetLSCard("backdoor");
        var great = scn.GetLSCard("great");
        assertEquals(0, CostToMove(scn, VirtualTableScenario.LS, scn.GetLSCard("beezer"), backdoor, great)); //test1
        scn = StartWithEffect();
        assertEquals(0, CostToMove(scn, VirtualTableScenario.LS, scn.GetLSCard("beezer"), scn.GetLSCard("great"), scn.GetLSCard("backdoor"))); //test2
        scn = StartWithEffect();
        assertEquals(1, CostToMove(scn, VirtualTableScenario.LS, scn.GetLSCard("beezer"), scn.GetLSCard("dense"), scn.GetLSCard("great"))); //test3
        scn = Start();
        assertEquals(1, CostToMove(scn, VirtualTableScenario.LS, scn.GetLSCard("beezer"), scn.GetLSCard("backdoor"), scn.GetLSCard("great"))); //test4
        scn = StartWithEffect();
        assertEquals(1, CostToMove(scn, VirtualTableScenario.LS, scn.GetLSCard("trooper"), scn.GetLSCard("backdoor"), scn.GetLSCard("great"))); //test5
    }

    @Test
    public void TheShieldIsDownDoesNotHelpOpponentsScouts() {
        var scn = StartWithEffect();
        assertEquals(1, CostToMove(scn, VirtualTableScenario.DS, scn.GetDSCard("biker"), scn.GetLSCard("backdoor"), scn.GetLSCard("great")));
    }

    @Test
    public void TheShieldIsDownDeploysEndorBattlegroundSiteOncePerTurn() {
        //test1: only a battleground site on Endor
        //test2: once per turn; test3: also during opponent's turn is not offered outside your deploy phase
        var scn = GetScenario();
        scn.StartGame();
        var shield = scn.GetLSCard("shield");
        scn.MoveCardsToLSSideOfTable(shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(shield, "Deploy Endor battleground site");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dense"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("pyre")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dunes")));
        scn.LSChooseCard(scn.GetLSCard("dense"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("dense"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(shield, "Deploy")); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(shield, "Deploy"));
    }

    private boolean FlipsWhenChargeDeploysAt(String site, boolean withEffect) {
        var scn = StartWithObjective(false, withEffect);
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("beezer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("charge"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("charge"));
        scn.LSChooseCard(scn.GetLSCard(site));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(site), scn.GetLSCard("charge")));
        return scn.GetLSCard("objective").isFlipped();
    }

    @Test
    public void TheShieldIsDownFlipsRebelStrikeTeamWithExplosiveChargeAtBunker() {
        assertTrue(FlipsWhenChargeDeploysAt("bunker", true));
        assertFalse(FlipsWhenChargeDeploysAt("hut", true));
        assertFalse(FlipsWhenChargeDeploysAt("bunker", false));
    }

    private boolean StaysFlippedWhenOpponentControlsThreeSites(String chargeSite) {
        var scn = StartWithObjective(true, true);
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.AttachCardsTo(scn.GetLSCard(chargeSite), scn.GetLSCard("charge"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetDSCard("st3"));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        scn.SkipToLSTurn();
        return scn.GetLSCard("objective").isFlipped();
    }

    @Test
    public void TheShieldIsDownKeepsGarrisonDestroyedWithExplosiveChargeAtBunker() {
        assertTrue(StaysFlippedWhenOpponentControlsThreeSites("bunker"));
        assertFalse(StaysFlippedWhenOpponentControlsThreeSites("hut"));
    }

    @Test
    public void TheShieldIsDownIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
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
}
