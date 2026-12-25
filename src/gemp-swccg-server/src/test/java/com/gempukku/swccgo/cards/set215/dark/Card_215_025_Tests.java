package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "215_25");
                    put("mobilization", "9_129");
                    put("tatooine", "1_289");
                    put("slave", "5_177");
                    put("star", "1_301");
                    put("tie", "1_304");
                    put("fleet", "7_227");
                    put("flagship", "9_125");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EmperorsOrdersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Emperor's Orders", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EmperorsOrdersDeploysBattlegroundSystemOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tatooine"), scn.GetDSCard("trooper"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tatooine").getZone().isInPlay());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void EmperorsOrdersPreventsYouFromDeployingNonImperialStarships() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("slave"), scn.GetDSCard("star"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("slave")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("star")));
    }

    @Test
    public void EmperorsOrdersSuspendsDreadedImperialStarfleetUnlessYouOccupyBattlegroundSite() {
        for (boolean occupy : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"), scn.GetDSCard("fleet"));
            if (occupy)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!occupy, scn.GetDSCard("fleet").isSuspended());
        }
    }

    @Test
    public void EmperorsOrdersLetsFlagshipOperationsDeployWithoutExecutorSites() {
        for (boolean orders : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
            if (orders)
                scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard("flagship"));
            scn.EnsureDSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(orders, scn.DSDeployAvailable(scn.GetDSCard("flagship")));
        }
    }

    @Test
    public void EmperorsOrdersMakesForceDrainTwoWhereYouHavePilotedCapitalStarshipAndTIE() {
        for (boolean pair : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
            if (pair)
                scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
            assertEquals(pair ? 2 : 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.DS), scn.epsilon);
        }
    }

    private VirtualTableScenario Battle(boolean occupy) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        if (occupy)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void EmperorsOrdersAddsOneDestinyToTotalPowerInBattleAtSiteRelatedToSystemYouOccupy() {
        var scn = Battle(true);
        assertEquals(0, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.DS, false, false));
        scn.DSUseCardAction(scn.GetDSCard("card"), "destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.DS, false, false));
    }

    @Test
    public void EmperorsOrdersRecirculatesInBattleAtSiteRelatedToSystemYouOccupy() {
        var scn = Battle(true);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("trooper"), scn.GetDSCard("slave"));
        int used = scn.GetDSUsedPile().size();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "irculate");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSUsedPile().size());
        assertEquals(reserve + used, scn.GetDSReserveDeckCount());
    }

    @Test
    public void EmperorsOrdersDoesNothingInBattleUnlessYouOccupyRelatedSystem() {
        var scn = Battle(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
