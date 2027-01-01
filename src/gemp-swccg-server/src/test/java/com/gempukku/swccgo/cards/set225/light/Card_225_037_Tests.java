package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("friend", "225_37");
                    put("family", "217_50"); // The Force Is Strong In My Family ([Skywalker] Epic Event)
                    put("beWithMe", "217_29"); // Be With Me
                    put("village", "211_45"); // Ahch-To: Jedi Village
                    put("leiaSaber", "225_50"); // Leia's Lightsaber
                    put("jediSaber", "1_155"); // Jedi Lightsaber
                    put("saber", "210_3"); // Anakin's Lightsaber
                    put("rey", "204_9"); // Rey
                    put("luke", "1_19");
                    put("leia", "8_8"); // Daughter Of Skywalker
                    put("hut", "211_44"); // Ahch-To: Luke's Hut
                    put("han", "1_11");
                    put("ben", "224_11"); // Ben Solo
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AGoodFriendStatsAreCorrect() {
        /**
         * Title: A Good Friend
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Episode Vii, Skywalker, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("friend").getBlueprint();

        assertEquals("A Good Friend", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.SKYWALKER);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean onTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (onTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("friend"));
        return scn;
    }

    @Test
    public void AGoodFriendDeploysOnTableOnlyWithSkywalkerEpicEvent() {
        //test1: no Epic Event; test2: with one
        var scn = Start(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("friend"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("friend"))); //test1
        scn = Start(false);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
        scn.MoveCardsToLSHand(scn.GetLSCard("friend"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("friend"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("friend")); //test2
    }

    @Test
    public void AGoodFriendDeploysBeWithMeJediVillageOrLeiasLightsaber() {
        var scn = Start(true);
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        for (String card : new String[]{"beWithMe", "village", "leiaSaber", "jediSaber", "han"}) scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(card));
        scn.LSUseCardAction(scn.GetLSCard("friend"), "Deploy card");
        scn.PassAllResponses();
        for (String card : new String[]{"beWithMe", "village", "leiaSaber"}) assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card)));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("jediSaber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("leiaSaber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("leiaSaber")));
    }

    @Test
    public void AGoodFriendRelocatesAnakinsLightsaberBetweenReyAndSkywalkerOncePerTurn() {
        //test1: from Rey to Luke, not to Han; test2: once per turn; test3: back to Rey only, on the next turn
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rey"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("rey"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("friend"), "Relocate");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"))); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("friend"), "Relocate")); //test2
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("friend"), "Relocate");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("leia")));
        scn.LSChooseCard(scn.GetLSCard("rey"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("rey"), scn.GetLSCard("saber"))); //test3
    }

    @Test
    public void AGoodFriendDoesNotRelocateAnakinsLightsaberWithoutRey() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("friend"), "Relocate"));
    }

    @Test
    public void AGoodFriendExchangesSkywalkerFromHandWithBenSoloOncePerGame() {
        var scn = Start(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("ben"), scn.GetLSCard("jediSaber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("friend"), "Exchange");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("jediSaber")));
        scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ben"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("friend"), "Exchange"));
    }

    @Test
    public void AGoodFriendNeedsSkywalkerInHandToExchange() {
        var scn = Start(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("ben"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("friend"), "Exchange"));
    }

    @Test
    public void AGoodFriendIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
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
        else scn.PlayerPass(decider);
    }
}
