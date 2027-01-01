package com.gempukku.swccgo.cards.set1100.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "1_146");
                    put("system", "1_127");
                    put("plan", "8_35");
                    put("trooper", "1_28");
                    put("dagobah", "4_87");
                }},
                new HashMap<>() {{
                    put("shield", "1100_10"); put("ship", "9_175"); put("system", "1_282");
                    put("tie", "1_304");
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void BattleOrderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Battle Order", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BattleOrderPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void BattleOrderRequiresThreeForceToDrainUnlessOccupyingBattlegroundSiteAndSystem() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var character = scn.GetDSFiller(1);
        var ship = scn.GetDSCard("ship");
        var site = scn.GetDSStartingLocation();
        var system = scn.GetDSCard("system");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLocation(site, character);
        assertEquals(3, scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS), scn.epsilon);

        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ship);
        assertEquals(0, scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS), scn.epsilon);
    }

    /** Dark controls Chasm Walkway, a battleground site; optionally the Alderaan system too. */
    private VirtualTableScenario yourControlPhase(boolean site, boolean system, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        if (site) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        }
        if (system) {
            scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("tie"));
        }
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.DSPass();
        scn.DSChooseYes();
        scn.PassActivateActions();
        return scn;
    }

    @Test
    public void BattleOrderYouUseThreeForceToDrainWithOnlyASite() {
        var scn = yourControlPhase(true, false, 4);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void BattleOrderYouCannotDrainWithOnlyASiteAndTwoForce() {
        var scn = yourControlPhase(true, false, 2);
        assertFalse(scn.DSForceDrainAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void BattleOrderYouUseThreeForceToDrainWithOnlyASystem() {
        var scn = yourControlPhase(false, true, 3);
        scn.DSForceDrainAt(scn.GetLSCard("system"));
        scn.PassForceUseResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BattleOrderYouDrainForFreeWhileOccupyingABattlegroundSiteAndSystem() {
        var scn = yourControlPhase(true, true, 0);
        //occupying is enough, control is not needed
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ship"));
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        assertTrue(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BattleOrderNonBattlegroundSiteDoesNotCount() {
        var scn = yourControlPhase(false, true, 4);
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        scn.MoveCardsToLocation(scn.GetLSCard("dagobah"), scn.GetDSCard("vader"));
        int before = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(scn.GetLSCard("system"));
        scn.PassForceUseResponses();
        assertEquals(before - 3, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario opponentsControlPhase(boolean system, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        if (system) {
            scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ship"));
        }
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.LSPass();
        scn.LSChooseYes();
        scn.PassActivateActions();
        return scn;
    }

    @Test
    public void BattleOrderOpponentUsesThreeForceToDrainWithOnlyASite() {
        var scn = opponentsControlPhase(false, 4);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void BattleOrderOpponentCannotDrainWithOnlyASiteAndTwoForce() {
        var scn = opponentsControlPhase(false, 2);
        assertFalse(scn.LSForceDrainAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void BattleOrderOpponentDrainsForFreeWhileOccupyingABattlegroundSiteAndSystem() {
        var scn = opponentsControlPhase(true, 0);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        assertTrue(scn.IsActiveForceDrain());
    }

    @Test
    public void BattleOrderIsSuspendedWhileBattlePlanIsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(6);
        scn.DrainDSForcePileTo(6);
        scn.DSPass();
        scn.DSChooseYes();
        scn.PassActivateActions();
        //only Battle Plan's own 3 Force, not 3 more
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(3, scn.GetDSForcePileCount());
    }
}
