package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("commission", "223_41");
                    put("obiwan", "201_4"); // Obi-Wan Kenobi (V) ([Set 1])
                    put("oldObi", "1_21"); // Obi-Wan Kenobi
                    put("art1", "1_72");
                    put("beru", "1_2"); // Beru Lars (forfeit +2 with Owen)
                    put("owen", "1_22");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("collection", "219_20"); // Thrawn's Art Collection
                    put("art2", "1_194");
                    put("st1", "1_194");
                    put("tagge", "1_178"); // General Tagge
                    put("adjacent", "3_144"); // Hoth: Defensive Perimeter
                    put("far", "3_148"); // Hoth: Ice Plains
                    put("evazan", "1_172"); // Dr. Evazan ('operates' on just 'hit' characters)
                    put("vader", "1_168");
                    put("saber", "1_324"); // Dark Jedi Lightsaber
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_149"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OutOfCommissionStatsAreCorrect() {
        /**
         * Title: Out Of Commission
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, A New Hope, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: "I hope that old man got that tractor beam out of commission or this is gonna be a real short trip."
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("commission").getBlueprint();

        assertEquals("Out Of Commission", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("\"I hope that old man got that tractor beam out of commission or this is gonna be a real short trip.\"", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void OutOfCommissionMakesArtworkCardLost() {
        //test1: either player's artwork card, to its owner's Lost Pile
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("collection"));
        scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard("art1"), scn.GetDSCard("art2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("commission"), "artwork");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("art1"), scn.GetDSCard("art2")));
        scn.LSChooseCard(scn.GetDSCard("art2"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("art2").getZone()); //test1
        assertTrue(scn.IsStackedOn(scn.GetDSCard("collection"), scn.GetLSCard("art1")));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("commission").getZone());
    }

    @Test
    public void OutOfCommissionNeedsAnArtworkCard() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("collection"));
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "artwork"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "forfeit"));
    }

    @Test
    public void OutOfCommissionStopsForfeitIncreasesForRemainderOfTurn() {
        //test1: both players' cards; test2: over next turn
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("beru"), scn.GetLSCard("owen"), scn.GetDSCard("tagge"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("beru")));
        int tagge = scn.GetForfeit(scn.GetDSCard("tagge"));
        scn.LSPlayCard(scn.GetLSCard("commission"), "forfeit");
        scn.PassAllResponses();
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("beru"))); //test1
        assertEquals(tagge - 1, scn.GetForfeit(scn.GetDSCard("tagge")));
        scn.SkipToDSTurn();
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("beru"))); //test2
        assertEquals(tagge, scn.GetForfeit(scn.GetDSCard("tagge")));
    }

    private boolean EvazanMayOperateOnLuke(boolean play) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (play) {
            scn.DSPass();
            scn.LSPlayCard(scn.GetLSCard("commission"), "forfeit");
            scn.PassAllResponses();
        }
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 30 && !scn.GetLSCard("luke").isHit(); i++) Step(scn);
        assertTrue(scn.GetLSCard("luke").isHit());
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan"), "")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void OutOfCommissionStopsOpponentFromTargetingYourHitCardsToBeLost() {
        assertTrue(EvazanMayOperateOnLuke(false));
        assertFalse(EvazanMayOperateOnLuke(true));
    }

    private VirtualTableScenario WithObiWan(String card) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveLocationToTable(scn.GetDSCard("far"));
        scn.MoveCardsToLocation(scn.GetDSCard("adjacent"), scn.GetLSCard(card));
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        return scn;
    }

    @Test
    public void OutOfCommissionRelocatesSet1ObiWanToAdjacentSiteForOneForce() {
        //test1: adjacent site only; test2: 1 Force
        var scn = WithObiWan("obiwan");
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("commission"), "Relocate");
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("far"))); //test1
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void OutOfCommissionMayNotRelocateOtherObiWanOrInAnotherPhase() {
        //test1: Obi-Wan of another set; test2: not after your control phase; test3: not in opponent's control phase
        var scn = WithObiWan("oldObi");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "Relocate")); //test1
        scn = WithObiWan("obiwan");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "Relocate"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "Relocate")); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("commission"), "Relocate")); //test3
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

    @Test
    public void OutOfCommissionDoesNotStopYouFromTargetingYourOwnHitCardsToBeLost() {
        //test1: your cards; test2: opponent's cards
        var scn = Start();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scn.GetDSCard("vader"));
        luke.setHit(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("commission"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("commission"), "forfeit");
        scn.PassAllResponses();
        assertTrue(Filters.canBeTargetedBy(scn.GetLSCard("owen"), TargetingReason.TO_BE_LOST).accepts(scn.game(), luke)); //test1
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_LOST).accepts(scn.game(), luke)); //test2
    }
}
