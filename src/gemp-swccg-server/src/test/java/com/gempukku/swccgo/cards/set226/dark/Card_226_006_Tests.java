package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_006_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "226_12"); // This Deal Is Getting Worse All The Time ([Cloud City])
                put("other", "109_12"); // This Deal Is Getting Worse All The Time ([Premium])
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("obiwan", "1_21");
                    put("glance", "5_71"); // Surreptitious Glance
                    put("threepio", "1_5"); // See-Threepio
                }},
                new HashMap<>() {{
                    put("sorry", "226_6");
                    put("helrot", "1_243"); // Elis Helrot
                    put("stunning", "2_140"); // Stunning Leader
                    put("incinerator", "5_170"); // Cloud City: Incinerator (interior)
                    put("bay", "5_169"); // Cloud City: East Platform (Docking Bay) (exterior)
                    put("square", "7_278"); // Coruscant: Imperial Square
                    put("yularen", "1_166"); // Colonel Wullf Yularen (printed forfeit 5)
                    put("pote", "202_11"); // Pote Snitkin
                    put("bespin", "5_164"); // Bespin
                    put("deal", "5_115"); // Dark Deal
                    put("djas", "1_171"); // Djas Puhr (unique, printed forfeit 4)
                    put("st1", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void ImSorryStatsAreCorrect() {
        /**
         * Title: I'm Sorry
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Tatooine, Cloud City, Virtual Set 26
         * Set: Virtual Set 26
         * Lore: 'I'm sorry, too.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sorry").getBlueprint();

        assertEquals("I'm Sorry", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'I'm sorry, too.'", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("sorry"));
        return scn;
    }

    private boolean MayDeployWith(String objective) {
        var scn = Start(false);
        if (objective != null) scn.MoveCardsToDSSideOfTable(scn.GetDSCard(objective));
        scn.MoveCardsToDSHand(scn.GetDSCard("sorry"));
        scn.SkipToPhase(Phase.DEPLOY);
        boolean offered = scn.DSCardPlayAvailable(scn.GetDSCard("sorry"));
        if (!offered) return false;
        scn.DSDeployCard(scn.GetDSCard("sorry"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("sorry"));
        return true;
    }

    @Test
    public void ImSorryDeploysOnlyWithYourCloudCityObjective() {
        assertTrue(MayDeployWith("objective"));
        assertFalse(MayDeployWith("other"));
        assertFalse(MayDeployWith(null));
    }

    @Test
    public void ImSorryStopsElisHelrotStunningLeaderAndSurreptitiousGlance() {
        //test1: Elis Helrot; test2: Stunning Leader; test3: Surreptitious Glance
        for (boolean effect : new boolean[]{true, false}) {
            var scn = Start(effect);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("helrot"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!effect, scn.DSCardPlayAvailable(scn.GetDSCard("helrot"))); //test1

            scn = Start(effect);
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obiwan"));
            scn.MoveCardsToDSHand(scn.GetDSCard("stunning"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            boolean offered = false;
            for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
                offered |= Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("stunning"), "");
                Step(scn);
            }
            assertEquals(!effect, offered); //test2

            scn = Start(effect);
            scn.MoveLocationToTable(scn.GetDSCard("bespin"));
            scn.AttachCardsTo(scn.GetDSCard("bespin"), scn.GetDSCard("deal"));
            scn.MoveCardsToLSHand(scn.GetLSCard("glance"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!effect, scn.LSCardPlayAvailable(scn.GetLSCard("glance"))); //test3
        }
    }

    @Test
    public void ImSorryDeploysInteriorCloudCitySiteOncePerTurn() {
        //test1: interior and Cloud City; test2: once per turn
        var scn = Start(true);
        var sorry = scn.GetDSCard("sorry");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("incinerator"), scn.GetDSCard("bay"), scn.GetDSCard("square"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(sorry, "Deploy site from Reserve Deck");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("incinerator"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bay")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("square")));
        scn.DSChooseCard(scn.GetDSCard("incinerator"));
        for (int i = 0; i < 6 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("incinerator"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sorry, "Deploy")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(sorry, "Deploy"));
    }

    @Test
    public void ImSorryMakesYourUniqueCharactersWithLowForfeitPlusTwo() {
        //test1: unique, printed forfeit less than 5; test2: printed 5; test3: not unique; test4: opponent's
        var scn = Start(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("djas"), scn.GetDSCard("yularen"), scn.GetDSCard("st1"), scn.GetLSCard("threepio"));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("djas"))); //test1
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("yularen"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("st1"))); //test3
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("threepio"))); //test4
    }

    @Test
    public void ImSorryLimitsForfeitBonusToTwo() {
        //Pote Snitkin (printed forfeit 3) adds 2 to his own forfeit: together with this Effect it is still +2
        for (boolean effect : new boolean[]{true, false}) {
            var scn = Start(effect);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("pote"));
            assertEquals(5, scn.GetForfeit(scn.GetDSCard("pote")));
        }
    }

    @Test
    public void ImSorryIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
