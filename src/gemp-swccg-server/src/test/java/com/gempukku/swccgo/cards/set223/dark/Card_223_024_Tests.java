package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("hand", "223_24");
                    put("mara", "110_10"); // Mara Jade, The Emperor's Hand ([Premium])
                    put("maraSaber", "200_86"); // Mara Jade With Lightsaber ([Premium])
                    put("saber", "110_11"); // Mara Jade's Lightsaber
                    put("vaderSaber", "1_324"); // Vader's Lightsaber
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("throne", "9_147"); // Death Star II: Throne Room
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheEmperorsHandStatsAreCorrect() {
        /**
         * Title: The Emperor's Hand
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 23
         * Set: Virtual Set 23
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("hand").getBlueprint();

        assertEquals("The Emperor's Hand", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hand"));
        return scn;
    }

    @Test
    public void TheEmperorsHandTakesMaraJadeIntoHand() {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("mara"), scn.GetDSCard("maraSaber"), scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("hand"), "Take Mara into hand");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("mara")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("maraSaber")));
        scn.DSChooseCard(scn.GetDSCard("mara"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("mara"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("hand"));
    }

    @Test
    public void TheEmperorsHandRetrievesMaraJadesLightsaber() {
        var scn = Start();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("saber"), scn.GetDSCard("vaderSaber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("hand"), "Retrieve Mara Jade's Lightsaber");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"))) {
                assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("vaderSaber")));
                scn.DSChooseCard(scn.GetDSCard("saber"));
            } else Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetDSCard("saber"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vaderSaber"), scn.GetDSCard("hand"));
    }

    private VirtualTableScenario AfterBattle(String dark, String light, boolean emperor) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(dark), scn.GetLSCard(light));
        if (emperor) scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 60 && !scn.AwaitingLSBattlePhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("hand"), "Cause Force loss")) return scn;
            Step(scn);
        }
        return scn;
    }

    private boolean ForceLossOffered(VirtualTableScenario scn, String text) {
        return Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("hand"), text);
    }

    @Test
    public void TheEmperorsHandMakesOpponentLoseForceAfterMaraWinsBattle() {
        //test1: without the Emperor only the Force loss; test2: opponent loses 1 Force; test3: Used Interrupt
        var scn = AfterBattle("mara", "trooper", false);
        assertTrue(ForceLossOffered(scn, "Cause Force loss"));
        assertFalse(ForceLossOffered(scn, "relocate Mara")); //test1
        int before = scn.GetLSLifeForceRemaining();
        scn.DSPlayCard(scn.GetDSCard("hand"), "Cause Force loss");
        for (int i = 0; i < 12 && !scn.AwaitingLSBattlePhaseActions(); i++) Step(scn);
        assertEquals(before - 1, scn.GetLSLifeForceRemaining()); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("hand")); //test3
    }

    @Test
    public void TheEmperorsHandRelocatesMaraToBattlegroundSiteWithEmperorOnTable() {
        var scn = AfterBattle("mara", "trooper", true);
        assertTrue(ForceLossOffered(scn, "relocate Mara"));
        int before = scn.GetLSLifeForceRemaining();
        scn.DSPlayCard(scn.GetDSCard("hand"), "relocate Mara");
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("mara"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("throne")));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetLSCard("dunes"));
        for (int i = 0; i < 20 && !scn.AwaitingLSBattlePhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetLSCard("dunes"), scn.GetDSCard("mara"));
        assertEquals(before - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void TheEmperorsHandDoesNothingAfterOtherBattles() {
        //test1: Mara lost; test2: won without Mara
        assertFalse(ForceLossOffered(AfterBattle("mara", "obiwan", false), "Cause Force loss")); //test1
        assertFalse(ForceLossOffered(AfterBattle("vader", "trooper", false), "Cause Force loss")); //test2
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
