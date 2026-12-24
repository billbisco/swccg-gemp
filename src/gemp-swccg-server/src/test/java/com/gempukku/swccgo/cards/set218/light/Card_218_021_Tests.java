package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blues", "218_21");
                    put("step", "10_26"); // Watch Your Step
                    put("corran", "10_5"); // Corran Horn
                    put("mirax", "10_12"); // Mirax Terrik
                    put("talon", "10_24"); // Talon Karrde
                    put("mara", "217_40"); // Mara Jade
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("eisley", "218_30"); // Tatooine: Mos Eisley ([Reflections II])
                    put("bay", "1_129");
                    put("card1", "1_72");
                    put("card2", "1_146");
                }},
                new HashMap<>() {{
                    put("ephant", "6_101"); // Ephant Mon (a smuggler)
                    put("vader", "1_168");
                    put("alterDS", "1_234");
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesStatsAreCorrect() {
        /**
         * Title: I Must Be Allowed To Speak & Smuggler's Blues
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("blues").getBlueprint();

        assertEquals("I Must Be Allowed To Speak & Smuggler's Blues", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("step"));
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("step"));
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("blues"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesRequiresWatchYourStep() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("step"));
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("blues"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("blues")));
        scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("blues"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("blues"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("blues"));
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesMakesCorranSmuggler() {
        var scn = Start();
        assertFalse(scn.HasKeyword(scn.GetLSCard("corran"), Keyword.SMUGGLER));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("blues"));
        assertTrue(scn.HasKeyword(scn.GetLSCard("corran"), Keyword.SMUGGLER));
        assertFalse(scn.HasKeyword(scn.GetLSCard("luke"), Keyword.SMUGGLER));
    }

    private boolean TakeCardOfferedWhenDeploying(String character, boolean toTatooine) {
        var scn = StartWithEffect();
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("card1"));
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(toTatooine ? scn.GetLSCard("dunes") : scn.GetLSStartingLocation());
        boolean offered = false;
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("blues"), "Used Pile");
            Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card1"));
        return offered;
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesTakesCardWhenNamedCharacterDeploysToTatooine() {
        for (String character : List.of("corran", "mara", "mirax", "talon"))
            assertTrue(TakeCardOfferedWhenDeploying(character, true));
        assertFalse(TakeCardOfferedWhenDeploying("han", true));
        assertFalse(TakeCardOfferedWhenDeploying("mirax", false));
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesTakesCardOncePerCharacter() {
        //test1: any one card from Used Pile, chosen by you
        //test2: not again for the same character
        //test3: but for another one
        var scn = StartWithEffect();
        var blues = scn.GetLSCard("blues");
        scn.MoveCardsToLSHand(scn.GetLSCard("mirax"), scn.GetLSCard("corran"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        scn.LSDeployCard(scn.GetLSCard("mirax"));
        scn.LSChooseCard(scn.GetLSCard("dunes"));
        PassUntil(scn, VirtualTableScenario.LS, blues, "Used Pile");
        scn.LSUseCardAction(blues, "Used Pile");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("card1"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("card2")));
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mirax"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("mirax"));
        scn.LSChooseCard(scn.GetLSCard("dunes"));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, blues, "Used Pile")); //test2
            Step(scn);
        }
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("corran"));
        scn.LSChooseCard(scn.GetLSCard("dunes"));
        PassUntil(scn, VirtualTableScenario.LS, blues, "Used Pile"); //test3
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesDeploysReflectionsIILocationOncePerGame() {
        var scn = StartWithEffect();
        var blues = scn.GetLSCard("blues");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("eisley"), scn.GetLSCard("bay"), scn.GetLSCard("corran"));
        scn.LSUseCardAction(blues, "Deploy location");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("eisley")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("bay")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("corran")));
        scn.LSChooseCard(scn.GetLSCard("eisley"));
        scn.LSChooseCard(scn.GetLSCard("dunes"));

        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("eisley"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(blues, "Deploy location"));
    }

    private boolean DrainMayBeCanceled(boolean battleground, String light, String second) {
        var scn = StartWithEffect();
        var site = battleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains");
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(light));
        if (second.equals("ephant")) scn.MoveCardsToLocation(site, scn.GetDSCard("ephant"));
        else scn.MoveCardsToLocation(site, scn.GetLSCard(second));
        return !scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), site, scn.GetDSCard("vader"), VirtualTableScenario.DS, VirtualTableScenario.LS);
    }

    private boolean DrainMayBeModified(boolean battleground, String light, String second) {
        var scn = StartWithEffect();
        var site = battleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains");
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(light));
        if (second.equals("ephant")) scn.MoveCardsToLocation(site, scn.GetDSCard("ephant"));
        else scn.MoveCardsToLocation(site, scn.GetLSCard(second));
        return !scn.game().getModifiersQuerying().cantModifyForceDrainAtLocation(scn.gameState(), site, scn.GetDSCard("vader"), VirtualTableScenario.DS, VirtualTableScenario.LS);
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesProtectsForceDrainsWhereYouHaveTwoSmugglers() {
        //test1: two of your smugglers at a battleground; test2: only one; test3: at a non-battleground
        //test4: opponent's smuggler does not count as yours
        assertFalse(DrainMayBeCanceled(true, "han", "mirax")); //test1
        assertFalse(DrainMayBeModified(true, "corran", "mirax"));
        assertTrue(DrainMayBeCanceled(true, "han", "luke")); //test2
        assertTrue(DrainMayBeModified(true, "han", "luke"));
        assertTrue(DrainMayBeCanceled(false, "han", "mirax")); //test3
        assertTrue(DrainMayBeModified(false, "han", "mirax"));
        assertTrue(DrainMayBeCanceled(true, "han", "ephant")); //test4
        assertTrue(DrainMayBeModified(true, "han", "ephant"));
    }

    @Test
    public void IMustBeAllowedToSpeakSmugglersBluesIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alterDS"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alterDS")));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
