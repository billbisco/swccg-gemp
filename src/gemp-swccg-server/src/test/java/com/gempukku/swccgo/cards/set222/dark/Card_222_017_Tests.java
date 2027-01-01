package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("objective", "222_27"); // a [Hoth] objective
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("hoth", "3_55"); // Hoth
                    put("corvette", "1_140"); // Corellian Corvette
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("garrison", "222_17");
                    put("objective", "222_14"); // The Shield Will Be Down In Moments
                    put("veersPremium", "206_11"); // Veers (V), [Premium]
                    put("veers", "3_87"); // General Veers
                    put("walkerPremium", "104_5"); // Imperial Walker, [Premium]
                    put("blizzard2", "3_155"); // Blizzard 2
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                    put("cannon", "3_158"); // AT-AT Cannon
                    put("probeLaser", "3_161"); // Probe Droid Laser
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WalkerGarrisonStatsAreCorrect() {
        /**
         * Title: Walker Garrison
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Premium, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("garrison").getBlueprint();

        assertEquals("Walker Garrison", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withObjective) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("objective"));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.StartGame();
        if (withObjective) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("objective"));
        else scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        scn.MoveCardsToDSHand(scn.GetDSCard("garrison"));
        return scn;
    }

    @Test
    public void WalkerGarrisonTakesPremiumVeersOrPremiumATATIntoHand() {
        var scn = Start(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("veersPremium"), scn.GetDSCard("veers"), scn.GetDSCard("walkerPremium"), scn.GetDSCard("blizzard2"));
        scn.DSPlayCard(scn.GetDSCard("garrison"), "Take Veers");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("veersPremium")));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("walkerPremium")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("veers")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("blizzard2")));
        scn.DSChooseCard(scn.GetDSCard("walkerPremium"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("walkerPremium"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("garrison"));
    }

    @Test
    public void WalkerGarrisonRetrievesAnATATCannon() {
        var scn = Start(true);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("cannon"), scn.GetDSCard("probeLaser"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("garrison"), "Retrieve");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("cannon"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("probeLaser"));
    }

    @Test
    public void WalkerGarrisonDoesNothingWithOnlyOpponentsHothObjective() {
        var scn = Start(false);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("garrison")));
    }

    private boolean MayCancelDrain(boolean withObjective, String walkerSite, String drainAt) {
        var scn = Start(withObjective);
        for (String site : new String[]{"hoth", "perimeter", "ridge"}) scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        var walkerAt = walkerSite.equals("plains") ? scn.GetDSCard("plains") : scn.GetLSCard(walkerSite);
        var drain = drainAt.equals("start") ? scn.GetDSStartingLocation() : scn.GetLSCard(drainAt);
        scn.MoveCardsToLocation(walkerAt, scn.GetDSCard("blizzard2"));
        scn.MoveCardsToLocation(drain, scn.GetLSCard(drainAt.equals("hoth") ? "corvette" : "trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drain);
        for (int i = 0; i < 6 && !scn.AwaitingDSForceLossPayment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("garrison"), "Cancel Force drain")) {
                int lost = scn.GetDSLostPileCount();
                scn.DSPlayCard(scn.GetDSCard("garrison"), "Cancel Force drain");
                scn.PassAllResponses();
                assertFalse(scn.IsActiveForceDrain());
                assertEquals(lost + 1, scn.GetDSLostPileCount()); //just the Interrupt
                return true;
            }
            scn.PassResponses();
        }
        return false;
    }

    @Test
    public void WalkerGarrisonCancelsForceDrainAtSiteRelatedToBattlegroundSiteYourATATOccupies() {
        //test1: AT-AT at a related battleground site; test2: Ice Plains is no battleground; test3: unrelated site; test4: a system
        //test5: only opponent has a [Hoth] objective
        assertTrue(MayCancelDrain(true, "perimeter", "ridge")); //test1
        assertFalse(MayCancelDrain(true, "plains", "ridge")); //test2
        assertFalse(MayCancelDrain(true, "perimeter", "start")); //test3
        assertFalse(MayCancelDrain(true, "perimeter", "hoth")); //test4
        assertFalse(MayCancelDrain(false, "perimeter", "ridge")); //test5
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
