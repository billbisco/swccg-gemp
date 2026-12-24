package com.gempukku.swccgo.cards.set200.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("jawa", "200_89");
                    put("blaster", "2_159"); // Jawa Blaster
                    put("crawler", "1_309"); // Sandcrawler
                    put("pit", "2_149"); // Sandcrawler: Droid Junkheap
                    put("other", "1_314");
                    put("barrier", "1_249"); // Imperial Barrier (uses 1 Force)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RticHweeiStatsAreCorrect() {
        /**
         * Title: R'tic H'weei
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Tatooine, Virtual Set 0
         * Species: Jawa
         * Set: Virtual Set 0
         * Lore: Jawa.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("jawa").getBlueprint();

        assertEquals("R'tic H'weei", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Jawa.", card.getLore());
        assertEquals(Species.JAWA, card.getSpecies());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void RticHweeiTakesJawaBlasterOrSandcrawlerCardIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("blaster"), scn.GetDSCard("crawler"), scn.GetDSCard("pit"), scn.GetDSCard("other"));
        scn.DSUseCardAction(scn.GetDSCard("jawa"), "Take card");
        assertTrue(DSMayChoose(scn, "blaster"));
        assertTrue(DSMayChoose(scn, "crawler"));
        assertTrue(DSMayChoose(scn, "pit"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("blaster"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("jawa"), "Take card"));
    }

    private VirtualTableScenario LightTurn(boolean tatooine, int lightForce) {
        var scn = Start();
        scn.MoveCardsToLocation(tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("jawa"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.EnsureLSForcePile(8);
        scn.DrainLSForcePileTo(lightForce + 3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "battling") && !scn.AwaitingDSDeployPhaseActions(); i++) {
            Step(scn);
        }
        return scn;
    }

    @Test
    public void RticHweeiAtTatooineBattlegroundUsesOneForceInOpponentsForcePileDuringOpponentsTurn() {
        var scn = LightTurn(true, 2);
        scn.DSPlayCard(scn.GetDSCard("barrier"), "battling");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("jawa"), "opponent's Force Pile");
        scn.DSUseCardAction(scn.GetDSCard("jawa"), "opponent's Force Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("barrier"));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void RticHweeiUsesNoForceIfOpponentHasOnlyOneOrElsewhereOrInYourTurn() {
        var scn = LightTurn(true, 1);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "battling"));
        scn = LightTurn(false, 2);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "battling"));
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        assertEquals(0, scn.game().getModifiersQuerying().getOpponentsForceAvailableToUse(scn.gameState(), VirtualTableScenario.DS));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        assertEquals(1, scn.game().getModifiersQuerying().getOpponentsForceAvailableToUse(scn.gameState(), VirtualTableScenario.DS));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
