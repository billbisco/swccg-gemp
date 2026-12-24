package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_44");
                    put("luke", "1_19"); // Luke Skywalker
                    put("tatooine", "1_127"); // Tatooine
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("sun", "10_29"); // Agents Of Black Sun ([Reflections II] objective)
                    put("xizor", "10_45"); // Xizor
                    put("knowledge", "200_110"); // Knowledge And Defense (Starting Effect)
                    put("order", "13_54"); // Battle Order (Defensive Shield)
                    put("storm", "1_194"); // Stormtrooper (no Defensive Shield)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AhchToLukesHutStatsAreCorrect() {
        /**
         * Title: Ahch-To: Luke's Hut
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Light Force, Exterior Site, Planet, Episode VII, Virtual Set 11
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ahch-To: Luke's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(boolean hut, String luke) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("sun"));
        scn.MoveOutOfPlay(scn.GetDSCard("knowledge"));
        scn.StartGame();
        if (hut) scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (luke.equals("here")) scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        if (luke.equals("elsewhere")) {
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        }
        if (luke.equals("out of play")) scn.MoveOutOfPlay(scn.GetLSCard("luke"));
        return scn;
    }

    private int LostToObjective(boolean hut, String luke) {
        var scn = Table(hut, luke);
        scn.GetDSCard("sun").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("sun"));
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("sun"), true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("sun"), "lose 1 Force");
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Control action"); i++) Step(scn);
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void AhchToLukesHutMakesYouLoseNoForceToReflectionsIIObjectivesWhileLukeHereOrOutOfPlay() {
        //test1: here or out of play; test2: not with Luke elsewhere or in the deck; test3: not without this site
        assertEquals(0, LostToObjective(true, "here")); //test1
        assertEquals(0, LostToObjective(true, "out of play"));
        assertEquals(1, LostToObjective(true, "in deck")); //test2
        assertEquals(1, LostToObjective(true, "elsewhere"));
        assertEquals(1, LostToObjective(false, "out of play")); //test3
    }

    @Test
    public void AhchToLukesHutDoesNotPreventForceLossToOtherCards() {
        var scn = Table(true, "out of play");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        for (int i = 0; i < 30 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Control action"); i++) Step(scn);
        assertTrue(scn.GetLSLostPileCount() > before);
    }

    private VirtualTableScenario Deploy(String stacked) {
        var scn = Table(false, "in deck");
        scn.MoveCardsToSideOfTable(scn.GetDSCard("knowledge"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("knowledge"), scn.GetDSCard(stacked));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("card"));
        return scn;
    }

    private boolean ShieldOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetLSCard("card"), "Defensive Shield", () -> scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Deploy action"));
    }

    @Test
    public void AhchToLukesHutLetsDarkSidePlayDefensiveShieldFromUnderStartingEffectWhenDeployed() {
        //test1: taken; test2: declined, it stays under there and is not offered again; test3: not offered without a Defensive Shield there
        var scn = Deploy("order");
        assertTrue(ShieldOffered(scn));
        scn.DSUseCardAction(scn.GetLSCard("card"), "Defensive Shield");
        for (int i = 0; i < 20 && scn.GetDSCard("order").getZone() != Zone.SIDE_OF_TABLE; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("order"))) scn.DSChooseCard(scn.GetDSCard("order"));
            else Step(scn);
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order")); //test1

        scn = Deploy("order");
        assertTrue(ShieldOffered(scn));
        scn.DSPass();
        assertFalse(ShieldOffered(scn));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("knowledge"), scn.GetDSCard("order"))); //test2
        assertFalse(ShieldOffered(Deploy("storm"))); //test3
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
