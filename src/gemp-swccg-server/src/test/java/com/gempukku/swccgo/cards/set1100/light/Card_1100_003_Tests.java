package com.gempukku.swccgo.cards.set1100.light;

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

public class Card_1100_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_3");
                    put("ship", "1_146");
                    put("system", "1_127");
                    put("starting", "13_5");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("tie", "1_304");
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
    public void BattlePlanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Battle Plan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void BattlePlanPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void BattlePlanYouMustUseThreeForceToInitiateAForceDrain() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(4);
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void BattlePlanDrainsAreFreeWhileYouOccupyABattlegroundSiteAndABattlegroundSystem() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(system, scn.GetLSCard("ship"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        assertTrue(scn.LSForceDrainAvailable(site));
        assertTrue(scn.LSForceDrainAvailable(system));
    }

    @Test
    public void BattlePlanOpponentMustAlsoUseThreeForceToInitiateAForceDrain() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BattlePlanOpponentDrainsForFreeWhileOccupyingABattlegroundSiteAndSystem() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void BattlePlanPlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var starting = scn.GetLSCard("starting");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSUseCardAction(starting, "Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** The player whose turn it is activates exactly this much Force, then the control phase starts. */
    private void controlPhaseWithForce(VirtualTableScenario scn, String player, int force) {
        scn.SkipToTurn(player, 1);
        scn.ChooseAction(player, "Activate Force");
        scn.PlayerDecided(player, String.valueOf(force));
        String opponent = player.equals(scn.LS) ? scn.DS : scn.LS;
        if (scn.DecisionAvailable(opponent, "to allow opponent to activate")) {
            scn.PlayerDecided(opponent, String.valueOf(force));
        }
        scn.PassActivateActions();
        assertEquals(Phase.CONTROL, scn.GetCurrentPhase());
    }

    @Test
    public void BattlePlanYouMayNotDrainWithOnlyTwoForce() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
        controlPhaseWithForce(scn, scn.LS, 2);
        assertFalse(scn.LSForceDrainAvailable(site));
    }

    @Test
    public void BattlePlanOccupyingOnlyASystemIsNotEnough() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("ship"));
        controlPhaseWithForce(scn, scn.LS, 2);
        assertFalse(scn.LSForceDrainAvailable(system));
    }

    @Test
    public void BattlePlanYourOccupationDoesNotMakeOpponentsDrainsFree() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(system, scn.GetLSCard("ship"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        controlPhaseWithForce(scn, scn.DS, 2);
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSStartingLocation()));
    }
}
