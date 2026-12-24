package com.gempukku.swccgo.cards.set211.light;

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

public class Card_211_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("where", "211_50");
                    put("where2", "211_50");
                    put("falcon", "205_7"); // Han, Chewie, And The Falcon (V) (not [Maintenance])
                    put("dice", "1_84"); // Han's Dice
                    put("han", "1_11"); // Han Solo (gambler)
                    put("maintenance", "13_21"); // Han, Chewie, And The Falcon ([Maintenance])
                    put("luke", "1_19"); // Luke Skywalker (no [Episode VII])
                    put("agent", "216_35"); // Lando, Hero of the Rebellion (Resistance Agent)
                    put("last", "210_20"); // Luke Skywalker, The Last Jedi ([Episode VII] Skywalker)
                    put("rey", "204_9"); // Rey ([Episode VII], no Skywalker)
                    put("stew", "1_72"); // Beru Stew
                    put("other", "1_90"); // It Could Be Worse
                    put("wedge", "2_23"); // Wedge Antilles (no gambler)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "105_4");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WheresHanStatsAreCorrect() {
        /**
         * Title: Where's Han?
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Episode Vii, Virtual Set 11
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("where").getBlueprint();

        assertEquals("Where's Han?", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void WheresHanTakesHansDiceOrNonMaintenanceHanIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("where"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dice"), scn.GetLSCard("han"), scn.GetLSCard("falcon"), scn.GetLSCard("maintenance"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("where"), "Upload");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "dice"));
        assertTrue(LSMayChoose(scn, "han"));
        assertTrue(LSMayChoose(scn, "falcon"));
        assertTrue(LSOnlySees(scn, "maintenance"));
        assertTrue(LSOnlySees(scn, "luke"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("han"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("where"));
    }

    private VirtualTableScenario Losing(String character) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("where"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("fett"), scn.GetLSCard(character));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("where"), "into hand"); i++) Step(scn);
        return scn;
    }

    @Test
    public void WheresHanTakesYourJustLostGamblerIntoHand() {
        var scn = Losing("han");
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
        scn.LSPlayCard(scn.GetLSCard("where"), "into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("han"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("where"));
    }

    @Test
    public void WheresHanDoesNotTakeOtherLostCharacterIntoHand() {
        var scn = Losing("wedge");
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("wedge"));
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("where"), "into hand"));
    }

    @Test
    public void WheresHanExchangesCardInHandWithResistanceAgentOrEpisodeVIISkywalkerInLostPileOncePerGame() {
        //test1: which cards; test2: exchanged; test3: once per game
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("where"), scn.GetLSCard("where2"), scn.GetLSCard("stew"), scn.GetLSCard("other"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("agent"), scn.GetLSCard("last"), scn.GetLSCard("luke"), scn.GetLSCard("rey"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("where"), "Exchange");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "agent"));
        assertTrue(LSMayChoose(scn, "last"));
        assertTrue(LSOnlySees(scn, "luke"));
        assertTrue(LSOnlySees(scn, "rey")); //test1
        scn.LSChooseCard(scn.GetLSCard("last"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("stew"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("last"), scn.GetLSCard("other"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("stew"), scn.GetLSCard("where")); //test2
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("where2"), "Exchange")); //test3
    }

    @Test
    public void WheresHanNeedsAnotherCardInHandToExchange() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("where"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("last"));
        while (scn.GetLSHandCount() > 1) scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) scn.GetLSHand().stream().filter(x -> x != scn.GetLSCard("where")).findFirst().get());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetLSHandCount());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("where"), "Exchange"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
