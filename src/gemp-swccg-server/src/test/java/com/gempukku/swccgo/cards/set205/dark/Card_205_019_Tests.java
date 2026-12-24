package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("sacrificed", "205_19");
                    put("trophies", "202_12"); // Jabba's Trophies
                    put("double", "208_43"); // Double Back (V)
                    put("st1", "1_194");
                    put("fett", "5_91");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ATrophySacrificedStatsAreCorrect() {
        /**
         * Title: A Trophy Sacrificed
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 5
         * Set: Virtual Set 5
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sacrificed").getBlueprint();

        assertEquals("A Trophy Sacrificed", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trophies"));
        if (stacked) scn.StackCardsOn(scn.GetDSCard("trophies"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrificed"));
        return scn;
    }

    @Test
    public void ATrophySacrificedDrawsTopCardOfReserveDeck() {
        var scn = Start(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("st1"));
        scn.DSPlayCard(scn.GetDSCard("sacrificed"), "Draw");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        assertEquals(scn.GetLSCard("trooper"), scn.GetTopOfLSLostPile()); //a cost, to its owner's Lost Pile
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("st1"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sacrificed"));
    }

    private boolean MayRespond(boolean stacked, String target) {
        var scn = Start(stacked);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("fett"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrificed"), "Cancel weapon")) {
                scn.DSPlayCard(scn.GetDSCard("sacrificed"), "Cancel weapon");
                scn.DSChooseCard(scn.GetLSCard("trooper"));
                scn.PassAllResponses();
                assertFalse(scn.GetDSCard(target).isHit());
                assertEquals(scn.GetDSCard("sacrificed"), scn.GetTopOfDSLostPile());
                return true;
            }
            Step(scn);
        }
        assertTrue(scn.GetDSCard(target).isHit());
        return false;
    }

    @Test
    public void ATrophySacrificedCancelsWeaponTargetingYourAlien() {
        //test1: an alien; test2: a stormtrooper; test3: no card on Jabba's Trophies
        assertTrue(MayRespond(true, "fett")); //test1
        assertFalse(MayRespond(true, "st1")); //test2
        assertFalse(MayRespond(false, "fett")); //test3
    }

    @Test
    public void ATrophySacrificedMayNotBePlayedWithoutStackedCard() {
        var scn = Start(false);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sacrificed")));
    }

    @Test
    public void ATrophySacrificedCancelsSense() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
        scn.MoveCardsToDSHand(scn.GetDSCard("double"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.DSPlayCard(scn.GetDSCard("double"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "");
        scn.LSPlayCard(scn.GetLSCard("sense"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrificed"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("sacrificed"), "Cancel");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sense"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));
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
