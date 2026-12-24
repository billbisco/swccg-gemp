package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71"); // Alter
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("sisters", "10_12"); // Mirax Terrik (an information broker)
                }},
                new HashMap<>() {{
                    put("exchange", "226_7");
                    put("vigo", "10_53"); // Vigo (a Black Sun agent)
                    put("lathe", "11_59"); // Lathe (an information broker)
                    put("lathe2", "109_6"); // 4-LOM With Concussion Rifle (an information broker)
                    put("emperor2", "10_51"); // The Emperor ([Reflections II])
                    put("emperor", "9_109"); // Emperor Palpatine (not [Reflections II])
                    put("top", "1_304");
                    put("swap", "1_194");
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void InformationExchangeStatsAreCorrect() {
        /**
         * Title: Information Exchange
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Jabbas Palace, Reflections Ii, Virtual Set 26
         * Set: Virtual Set 26
         * Lore: 'Chisa nyooda ishaley. Kun Jabba neguda len malta.' 'Ikkit ui! Yobbit, yobbit. Nelan tui ke bada.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("exchange").getBlueprint();

        assertEquals("Information Exchange", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Chisa nyooda ishaley. Kun Jabba neguda len malta.' 'Ikkit ui! Yobbit, yobbit. Nelan tui ke bada.'", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.REFLECTIONS_II);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
        return scn;
    }

    @Test
    public void InformationExchangeAddsOneToForfeitAndDefenseValueOfBlackSunAgents() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = effect ? Table() : Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vigo"), scn.GetDSCard("trooper"));
            assertEquals(effect ? 5 : 4, scn.GetForfeit(scn.GetDSCard("vigo")));
            assertEquals(effect ? 3 : 2, scn.GetDefense(scn.GetDSCard("vigo")));
            assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
            assertEquals(1, scn.GetDefense(scn.GetDSCard("trooper")));
        }
    }

    private VirtualTableScenario AfterDeploying(String card) {
        var scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("lathe"), scn.GetDSCard("lathe2"), scn.GetDSCard("vigo"), scn.GetDSCard("swap"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("top"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void InformationExchangeAfterDeployingInformationBrokerExchangesTopOfForcePileOncePerTurn() {
        //test1: any one card in hand for the top card of Force Pile; test2: once per turn
        var scn = AfterDeploying("lathe");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("exchange"), "Exchange");
        var top = scn.GetTopOfDSForcePile();
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("exchange"), "Exchange");
        scn.DSChooseCard(scn.GetDSCard("swap"));
        scn.PassAllResponses();
        assertInHand(top); //test1
        assertEquals(scn.GetDSCard("swap"), scn.GetTopOfDSForcePile());
        assertEquals(hand, scn.GetDSHandCount());
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("lathe2"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("exchange"), "Exchange")); //test2
            Step(scn);
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lathe2"));
    }

    @Test
    public void InformationExchangeNotOfferedAfterDeployingAnotherCard() {
        var scn = AfterDeploying("vigo");
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("exchange"), "Exchange"));
            Step(scn);
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vigo"));
    }

    @Test
    public void InformationExchangeMakesReflectionsIIEmperorDeployMinusOneAndMoveForFree() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = effect ? Table() : Start();
            scn.MoveCardsToDSHand(scn.GetDSCard("emperor2"), scn.GetDSCard("emperor"));
            assertEquals(effect ? 5 : 6, scn.GetDeployCost(scn.GetDSCard("emperor2")));
            assertEquals(5, scn.GetDeployCost(scn.GetDSCard("emperor")));
            var next = scn.GetDSCard("trooper");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor2"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(effect, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), scn.GetDSCard("emperor2"), scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), false, 0) == 0);
        }
    }

    @Test
    public void InformationExchangeIsImmuneToAlter() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
