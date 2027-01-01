package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * The table for batch 34. Starting sites: Cloud City: Chasm Walkway (Light) and Tatooine: Marketplace (Dark).
 * <p>
 * Light: K'lor'slug (1_053, Effect, "Deploy on your side of table"), Rebel Trooper (1_028), Leesub Sirln (1_016, unique,
 * power 1, ability 3, forfeit 3; two copies), Han Solo (1_011, unique), Luke Skywalker (1_019, ability 4: draws 1
 * battle destiny), four X-wings (1_146, power 3, "Permanent pilot aboard provides ability of 1", forfeit 4).
 * Dark: Blaster Rack (1_211, Effect, "Deploy on your side of table"), Stormtrooper (1_194), Commander Praji (1_167,
 * unique, power 1, ability 2, forfeit 3; two copies), Darth Vader (1_168, ability 6, adds 1 to his battle destiny),
 * four TIE Fighters (1_304, power 1, "Permanent pilot aboard provides ability of 1", forfeit 2), and the Tatooine
 * system (1_289: 2 Dark and 1 Light Force icons), put in the layout by the tests that need it.
 * <p>
 * A game ends the way GEMP ends it, as batch 18 does: the loser's Life Force (Reserve Deck + Force Pile + Used Pile)
 * is put at 0 and the game checks for depleted Life Force.
 */
final class B34Table {
    private B34Table() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("klorslug", "1_053");
                    put("rebel", "1_028");
                    put("rebel2", "1_028");
                    put("leesub", "1_016");
                    put("leesub2", "1_016");
                    put("han", "1_011");
                    put("luke", "1_019");
                    put("xwing1", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("xwing4", "1_146");
                }},
                new HashMap<>() {{
                    put("rack", "1_211");
                    put("trooper", "1_194");
                    put("praji", "1_167");
                    put("praji2", "1_167");
                    put("vader", "1_168");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("tatooine", "1_289");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    // ---- Ending the game ----

    /** Life Force is Reserve Deck + Force Pile + Used Pile. */
    static int lifeForce(VirtualTableScenario scn, String player) {
        GameState state = scn.game().getGameState();
        return state.getReserveDeckSize(player) + state.getForcePileSize(player) + state.getUsedPile(player).size();
    }

    /** {@code loser}'s Life Force goes to the Lost Pile, the game checks for depleted Life Force, and the other player wins. */
    static void depleted(VirtualTableScenario scn, String loser) {
        assertNull(scn.game().getWinner());
        List<PhysicalCardImpl> cards = new ArrayList<>();
        for (PhysicalCard card : scn.GetReserveDeck(loser))
            cards.add((PhysicalCardImpl) card);
        for (PhysicalCard card : scn.GetForcePile(loser))
            cards.add((PhysicalCardImpl) card);
        for (PhysicalCard card : scn.GetUsedPile(loser))
            cards.add((PhysicalCardImpl) card);
        for (PhysicalCardImpl card : cards)
            scn.MoveCardsToTopOfLostPile(loser, card);
        assertEquals(0, lifeForce(scn, loser));
        scn.game().checkLifeForceDepleted();
        assertEquals(scn.game().getOpponent(loser), scn.game().getWinner());
    }

    static void darkWins(VirtualTableScenario scn) {
        depleted(scn, scn.LS);
    }

    static void lightWins(VirtualTableScenario scn) {
        depleted(scn, scn.DS);
    }

    // ---- Deploying ----
    // A card only shows up as a deploy action if it is in hand (and its Force is there) before the player's decision
    // is made, so each step puts the card in hand while the other player is deciding or before skipping to the phase.

    /** Dark, deciding in its deploy phase, deploys {@code card} (to {@code target}, if given); Light then passes. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        scn.DSDeployCard(card);
        if (target != null)
            scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
        scn.LSPass();
    }

    /** Light, deciding in its deploy phase, deploys {@code card} (to {@code target}, if given); Dark then passes. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        scn.LSDeployCard(card);
        if (target != null)
            scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
        scn.DSPass();
    }

    /** Dark's first deploy phase: Dark deploys Blaster Rack on its side of the table. */
    static void darkDeploysBlasterRack(VirtualTableScenario scn) {
        var rack = scn.GetDSCard("rack");
        scn.MoveCardsToDSHand(rack);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        darkDeploys(scn, rack, null);
        assertEquals(Zone.SIDE_OF_TABLE, rack.getZone());
    }

    /** Light's first deploy phase: Light deploys K'lor'slug on its side of the table. */
    static void lightDeploysKlorslug(VirtualTableScenario scn) {
        var klorslug = scn.GetLSCard("klorslug");
        scn.MoveCardsToLSHand(klorslug);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        lightDeploys(scn, klorslug, null);
        assertEquals(Zone.SIDE_OF_TABLE, klorslug.getZone());
    }

    /** Dark's first deploy phase: Dark deploys a Stormtrooper to the Marketplace. */
    static void darkDeploysStormtrooper(VirtualTableScenario scn) {
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToDSHand(trooper);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        darkDeploys(scn, trooper, scn.GetDSStartingLocation());
        assertEquals(Zone.AT_LOCATION, trooper.getZone());
    }

    /** Light's first deploy phase: Light deploys a Rebel Trooper to the Chasm Walkway. */
    static void lightDeploysRebelTrooper(VirtualTableScenario scn) {
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLSHand(rebel);
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        lightDeploys(scn, rebel, scn.GetLSStartingLocation());
        assertEquals(Zone.AT_LOCATION, rebel.getZone());
    }

    /** Dark's first deploy phase: the Tatooine system is in the layout and Dark deploys a TIE Fighter there. */
    static void darkDeploysTie(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie1");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(tie);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        darkDeploys(scn, tie, tatooine);
        assertEquals(Zone.AT_LOCATION, tie.getZone());
    }

    /** Light's first deploy phase: the Tatooine system is in the layout and Light deploys an X-wing there. */
    static void lightDeploysXwing(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        var xwing = scn.GetLSCard("xwing1");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        lightDeploys(scn, xwing, tatooine);
        assertEquals(Zone.AT_LOCATION, xwing.getZone());
    }

    /** Light's next deploy phase: {@code card} goes to hand (with 6 Force) and Light deploys it to the Chasm Walkway. */
    static void lightDeploysToChasmWalkwayNextTurn(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        lightDeploys(scn, card, scn.GetLSStartingLocation());
        assertEquals(Zone.AT_LOCATION, card.getZone());
    }

    /** Dark's next deploy phase: {@code card} goes to hand (with 6 Force) and Dark deploys it to the Marketplace. */
    static void darkDeploysToMarketplaceNextTurn(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        darkDeploys(scn, card, scn.GetDSStartingLocation());
        assertEquals(Zone.AT_LOCATION, card.getZone());
    }

    // ---- Battles with attrition ----

    /**
     * Dark's turn: Vader is put at the Chasm Walkway with Light's {@code victim} (power 1, forfeit 2 or 3) and Dark
     * battles there. Vader draws 1 battle destiny (prepared 1, Vader adds 1): 6 + 2 = 8 against 1, so Light owes 7
     * battle damage, paid from the Reserve Deck, then 2 attrition, paid by forfeiting {@code victim}.
     */
    static void vaderBattlesAtChasmWalkway(VirtualTableScenario scn, PhysicalCardImpl victim) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(1);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(victim);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetLSLostPile().contains(victim));
    }

    /**
     * Light's turn: Luke is put at the Marketplace with Dark's {@code victim} (power 1, forfeit 3) and Light battles
     * there. Luke draws 1 battle destiny (prepared 2): 3 + 2 = 5 against 1, so Dark owes 4 battle damage, paid from
     * the Reserve Deck, then 2 attrition, paid by forfeiting {@code victim}.
     */
    static void lukeBattlesAtMarketplace(VirtualTableScenario scn, PhysicalCardImpl victim) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(victim);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetDSLostPile().contains(victim));
    }

    /**
     * Dark's first turn: four TIE Fighters (power 4, ability 4 from their permanent pilots) battle Light's X-wing
     * (power 3, ability 1) at the Tatooine system. With {@code drawDestiny} Dark draws 1 battle destiny (prepared 3):
     * 4 + 3 = 7 against 3, so Light owes 4 battle damage, paid from the Reserve Deck, then 3 attrition, paid by
     * forfeiting the X-wing (forfeit 4). Without it, 4 against 3: Light owes 1 battle damage and no attrition, paid by
     * forfeiting the X-wing.
     */
    static void tiesBattleXwing(VirtualTableScenario scn, boolean drawDestiny) {
        var tatooine = scn.GetDSCard("tatooine");
        var xwing = scn.GetLSCard("xwing1");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"),
                scn.GetDSCard("tie4"), xwing);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(tatooine);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        if (drawDestiny) {
            scn.DSChooseYes();
            scn.PassAllResponsesUntil("forfeit");
            assertEquals(4, scn.GetUnpaidLSBattleDamage());
            scn.LSPayRemainingBattleDamageFromReserveDeck();
            assertEquals(3, scn.GetUnpaidLSAttrition());
            scn.LSPayAttritionFromCardInPlay(xwing);
        }
        else {
            scn.DSChooseNo();
            scn.PassAllResponsesUntil("forfeit");
            assertEquals(1, scn.GetUnpaidLSBattleDamage());
            assertEquals(0, scn.GetUnpaidLSAttrition());
            scn.LSPayBattleDamageFromCardInPlay(xwing);
        }
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetLSLostPile().contains(xwing));
    }

    /**
     * Light's turn: four X-wings (power 12, ability 4) battle Dark's TIE Fighter (power 1, forfeit 2) at the Tatooine
     * system. Light draws 1 battle destiny (prepared 1): 12 + 1 = 13 against 1, so Dark owes 12 battle damage, paid
     * from the Reserve Deck, then 1 attrition, paid by forfeiting the TIE.
     */
    static void xwingsBattleTie(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie1");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing1"), scn.GetLSCard("xwing2"), scn.GetLSCard("xwing3"),
                scn.GetLSCard("xwing4"), tie);
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(1);
        scn.LSInitiateBattle(tatooine);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(12, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(1, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(tie);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetDSLostPile().contains(tie));
    }
}
