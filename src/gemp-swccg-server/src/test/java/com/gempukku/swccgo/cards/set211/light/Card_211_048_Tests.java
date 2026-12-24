package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ahchTo", "211_48");
                    put("saddle", "210_1"); // Ahch-To: Saddle
                    put("hut", "211_44"); // Ahch-To: Luke's Hut
                    put("village", "211_45"); // Ahch-To: Jedi Village
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AhchToStatsAreCorrect() {
        /**
         * Title: Ahch-To
         * Side: Light
         * Type: Location
         * Subtype: System
         * Uniqueness: UNIQUE
         * Parsec: 9
         * Dark Side icons: 1
         * Light Side icons: 2
         * Icons: Planet, Episode Vii, Virtual Set 11
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ahchTo").getBlueprint();

        assertEquals("Ahch-To", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(9, card.getParsec());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : List.of("ahchTo", "saddle", "hut", "village")) scn.MoveLocationToTable(scn.GetLSCard(name));
        return scn;
    }

    @Test
    public void AhchToHasOneDarkSideAndTwoLightSideForceIcons() {
        var scn = Start();
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("ahchTo")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("ahchTo")));
    }

    @Test
    public void AhchToRelocatesLukeForOneForceOncePerDeployPhase() {
        //test1: Luke only, to another Ahch-To site; test2: 1 Force; test3: once per deploy phase
        var scn = Start();
        var system = scn.GetLSCard("ahchTo");
        scn.MoveCardsToLocation(scn.GetLSCard("saddle"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(system));
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(system, "Relocate Luke");
        for (int i = 0; i < 12 && !scn.CardsAtLocation(scn.GetLSCard("village"), scn.GetLSCard("luke")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("han"))); //test1
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation()));
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("saddle")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("village"))) scn.LSChooseCard(scn.GetLSCard("village"));
            else Step(scn);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("village"), scn.GetLSCard("luke"));
        assertEquals(pile - 1, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(system)); //test3
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(system, "Relocate Luke"));
    }

    private boolean RelocateOffered(String lukeAt, int force) {
        var scn = Start();
        scn.MoveCardsToLocation(lukeAt == null ? scn.GetDSStartingLocation() : scn.GetLSCard(lukeAt), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.LSCardActionAvailable(scn.GetLSCard("ahchTo"), "Relocate Luke");
    }

    @Test
    public void AhchToNeedsLukeAtAhchToSiteAndOneForce() {
        assertTrue(RelocateOffered("hut", 1));
        assertFalse(RelocateOffered("hut", 0));
        assertFalse(RelocateOffered(null, 1));
    }

    @Test
    public void AhchToCancelsGameTextOfAhchToSitesDarkSideOccupies() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSCard("saddle"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("village").isGameTextCanceled());
        assertFalse(scn.GetLSCard("saddle").isGameTextCanceled());
        assertFalse(scn.GetLSCard("hut").isGameTextCanceled());
    }

    @Test
    public void AhchToStopsForceDrainsByEitherPlayerHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("ahchTo"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(scn.GetLSCard("ahchTo")));
        assertTrue(scn.DSForceDrainAvailable(scn.GetLSStartingLocation()));
        scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("ahchTo"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("ahchTo")));
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSStartingLocation()));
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
