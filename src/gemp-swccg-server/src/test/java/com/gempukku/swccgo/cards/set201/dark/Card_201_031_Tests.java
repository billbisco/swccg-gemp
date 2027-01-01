package com.gempukku.swccgo.cards.set201.dark;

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

public class Card_201_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("camp", "11_21"); // The Camp
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("yavin4", "1_135");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("haven", "201_31");
                    put("desert", "6_169"); // Tatooine: Desert ([Jabba's Palace] site)
                    put("nalHutta", "6_168"); // Nal Hutta
                    put("tatooine", "1_289"); // Tatooine
                    put("kessel", "1_288"); // Kessel
                    put("vader", "1_168"); // Darth Vader (adds 1 to each of your battle destiny draws)
                    put("alien", "1_172"); // Dr. Evazan
                    put("maintenance", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("slave", "5_177"); // Slave I ([Independent])
                    put("tie", "1_304");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbasHavenStatsAreCorrect() {
        /**
         * Title: Jabba's Haven
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: Jabba has won the service of many of his guards and other henchbeings through games of chance.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("haven").getBlueprint();

        assertEquals("Jabba's Haven", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Jabba has won the service of many of his guards and other henchbeings through games of chance.", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithHaven() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("haven"));
        return scn;
    }

    @Test
    public void JabbasHavenRequiresYourJabbasPalaceSite() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("haven"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("haven")));
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("haven"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("haven"));
    }

    @Test
    public void JabbasHavenDeploysNalHuttaFromReserveDeck() {
        var scn = StartWithHaven();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("haven"), "Deploy Nal Hutta"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("nalHutta"), scn.GetDSCard("tatooine"));
        scn.DSUseCardAction(scn.GetDSCard("haven"), "Deploy Nal Hutta");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("nalHutta")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("tatooine")));
        scn.DSChooseCard(scn.GetDSCard("nalHutta"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("nalHutta"));
    }

    @Test
    public void JabbasHavenStopsYouFromDeployingOtherSystems() {
        var scn = StartWithHaven();
        scn.MoveCardsToDSHand(scn.GetDSCard("nalHutta"), scn.GetDSCard("tatooine"), scn.GetDSCard("kessel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("yavin4"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("nalHutta")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("tatooine")));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("kessel")));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("yavin4")));
    }

    @Test
    public void JabbasHavenCancelsTheCamp() {
        var scn = StartWithHaven();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("camp"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("camp"));
        scn = StartWithHaven();
        scn.MoveCardsToLSHand(scn.GetLSCard("camp"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("camp"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("camp"));
    }

    private int TotalBattleDestiny(boolean useHaven) {
        var scn = StartWithHaven();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("haven"), "battle destiny modifiers"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (useHaven) {
            int lost = scn.GetDSLostPileCount();
            scn.DSUseCardAction(scn.GetDSCard("haven"), "battle destiny modifiers");
            scn.PassAllResponses();
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + 1, scn.GetDSLostPileCount());
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("haven"), "battle destiny modifiers"));
        }
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        String draw = " as a " + (useHaven ? "3" : "4") + " for battle destiny";
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(x -> x.startsWith("Dark Side Player draws") && x.contains(draw)));
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void JabbasHavenMovesBattleDestinyModifiersToTheTotalForOneForce() {
        //the card is drawn as a 3 and Vader's +1 goes to the total; without it the card itself becomes a 4
        assertEquals(4, TotalBattleDestiny(true));
        assertEquals(4, TotalBattleDestiny(false));
    }

    @Test
    public void JabbasHavenRetrievesAlienOrIndependentStarshipIntoHandOncePerGame() {
        //test1: a non-[Maintenance] alien or an [Independent] starship may be chosen; test2: no others; test3: once per game
        var scn = StartWithHaven();
        var haven = scn.GetDSCard("haven");
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("alien"), scn.GetDSCard("maintenance"), scn.GetDSCard("slave"), scn.GetDSCard("tie"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(haven, "Retrieve");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("alien"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("slave")));
        for (String card : new String[]{"maintenance", "tie", "st1"})
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))); //test2
        scn.DSChooseCard(scn.GetDSCard("slave"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("slave"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(haven, "Retrieve")); //test3
    }

    @Test
    public void JabbasHavenIsImmuneToAlter() {
        var scn = StartWithHaven();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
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
        else scn.PlayerPass(decider);
    }
}
