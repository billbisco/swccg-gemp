package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("artoo", "219_28");
                    put("aggression", "200_35"); // Anger, Fear, Aggression (Starting Effect)
                    put("plan", "13_8"); // Battle Plan (Defensive Shield)
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("anakin", "200_2");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("destructive", "5_139"); // End This Destructive Conflict
                    put("crew", "1_266"); // Scanning Crew
                    put("crew2", "1_266");
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ArtooStatsAreCorrect() {
        /**
         * Title: Artoo
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 2
         * Forfeit: 4
         * Icons: Droid, Jabbas Palace, Nav Computer, Virtual Set 19
         * Keywords: Spy
         * Persona: R2D2
         * Set: Virtual Set 19
         * Lore: Counterpart to C-3PO. Spy. Obstinate, headstrong and always full of surprises. R2-D2 was an integral part of Luke Skywalker's rescue plans.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("artoo").getBlueprint();

        assertEquals("Artoo", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Counterpart to C-3PO. Spy. Obstinate, headstrong and always full of surprises. R2-D2 was an integral part of Luke Skywalker's rescue plans.", card.getLore());
        assertTrue(card.hasPersona(Persona.R2D2));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.JABBAS_PALACE);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ArtooHasTwoDestinies() {
        var scn = GetScenario();
        assertEquals(1, scn.GetLSCard("artoo").getBlueprint().getDestiny(), scn.epsilon);
        assertEquals(6, scn.GetLSCard("artoo").getBlueprint().getAlternateDestiny(), scn.epsilon);
    }

    private VirtualTableScenario Deployed(boolean shield) {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("aggression"));
        if (shield) scn.StackCardsFaceDownOn(scn.GetLSCard("aggression"), scn.GetLSCard("plan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("artoo"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("artoo"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void ArtooWhenDeployedMayPlayDefensiveShieldFromUnderStartingEffect() {
        var scn = Deployed(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("artoo"), "Play a Defensive Shield");
        scn.LSUseCardAction(scn.GetLSCard("artoo"), "Play a Defensive Shield");
        scn.LSChooseCard(scn.GetLSCard("plan"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"));
    }

    @Test
    public void ArtooWhenDeployedMayDeclineToPlayDefensiveShield() {
        var scn = Deployed(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("artoo"), "Play a Defensive Shield");
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("aggression"), scn.GetLSCard("plan")));
    }

    @Test
    public void ArtooPlacesOpponentsJustPlayedInterruptOutOfPlayForOneForceOncePerGame() {
        //test1: out of play for 1 Force; test2: only once per game
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"), scn.GetDSCard("crew2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("threepio"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("artoo"), "out of play");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("artoo"), "out of play");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("crew").getZone()); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("crew2"));
        for (int i = 0; i < 20 && scn.GetDSCard("crew2").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("artoo"), "out of play")); //test2
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("crew2").getZone());
    }

    @Test
    public void ArtooNeedsOneForceToPlaceInterruptOutOfPlay() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("threepio"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetLSForcePileCount());
        scn.DSPlayCard(scn.GetDSCard("crew"));
        for (int i = 0; i < 20 && scn.GetDSCard("crew").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("artoo"), "out of play"));
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("crew").getZone());
    }

    private int AttritionAgainst(boolean light, String companion) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("artoo"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        if (companion != null) scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareLSDestiny(5);
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsAttritionCalculated(); i++) Step(scn);
        assertTrue(scn.IsAttritionCalculated());
        return light ? scn.GetUnpaidLSAttrition() : scn.GetUnpaidDSAttrition();
    }

    @Test
    public void ArtooWithAnakinC3POOrLukeReducesAttritionAgainstYouByTwo() {
        //test1: with C-3PO, Luke or Anakin; test2: not without them; test3: not attrition against opponent
        int without = AttritionAgainst(true, null); //test2
        assertEquals(without - 2, AttritionAgainst(true, "threepio")); //test1
        assertEquals(without - 2, AttritionAgainst(true, "luke"));
        assertEquals(without - 2, AttritionAgainst(true, "anakin"));
        assertEquals(AttritionAgainst(false, null), AttritionAgainst(false, "threepio")); //test3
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
