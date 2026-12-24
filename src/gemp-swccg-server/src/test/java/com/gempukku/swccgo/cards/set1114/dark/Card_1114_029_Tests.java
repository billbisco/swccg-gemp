package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("tatooine", "1_127"),
                        Map.entry("yavin", "1_135"),
                        Map.entry("luke", "1_19"),
                        Map.entry("xwing", "1_146"),
                        Map.entry("haven", "5_24"),
                        Map.entry("staging", "9_40"),
                        Map.entry("cruiser", "9_79"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("puhr", "1_171"),
                        Map.entry("straight", "14_97"),
                        Map.entry("devastator", "1_301"),
                        Map.entry("kessel", "1_288"),
                        Map.entry("order", "1114_29"),
                        Map.entry("starting", "13_69"),
                        Map.entry("shield1", "13_51"),
                        Map.entry("shield2", "13_52"),
                        Map.entry("shield3", "13_54"),
                        Map.entry("shield4", "13_61"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void NothingCanGetThroughOurShieldStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();
        assertEquals("Nothing Can Get Through Our Shield", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.ADMIRALS_ORDER)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.ADMIRALS_ORDER, Icon.THEED_PALACE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Started(boolean order) {
        var scn = GetScenario();
        scn.StartGame();
        for (String system : List.of("tatooine", "yavin")) scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        if (order) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        return scn;
    }

    private int CruiserCostWithStagingAreas(boolean order) {
        var scn = Started(order);
        // Staging Areas: your non-unique Star Cruisers are deploy -1.
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("staging"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cruiser"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.GetDeployCost(scn.GetLSCard("cruiser"));
    }

    @Test
    public void NothingCanGetThroughOurShieldKeepsReducedStarshipAtItsPrintedDeployCost() {
        assertEquals(7, CruiserCostWithStagingAreas(false));
        assertEquals(8, CruiserCostWithStagingAreas(true));
    }

    /** Deploys an X-wing (printed deploy cost 2) to the Yavin 4 system and returns the Force used. */
    private int ForceUsedToDeployXWing(boolean order, boolean increased, boolean reduced) {
        var scn = Started(order);
        var xwing = scn.GetLSCard("xwing");
        // Fighters Straight Ahead: opponent's non-unique starfighters are deploy +1. Haven: your starships deploy -2 here.
        if (increased) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("straight"));
        if (reduced) scn.AttachCardsTo(scn.GetLSCard("yavin"), scn.GetLSCard("haven"));
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(scn.GetLSCard("yavin"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("yavin"), xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void NothingCanGetThroughOurShieldReductionsStillOffsetIncreases() {
        assertEquals(1, ForceUsedToDeployXWing(false, true, true));
        assertEquals(2, ForceUsedToDeployXWing(true, true, true));
    }

    @Test
    public void NothingCanGetThroughOurShieldDoesNotStopIncreases() {
        assertEquals(3, ForceUsedToDeployXWing(true, true, false));
    }

    private VirtualTableScenario SpaceBattle(int shields, boolean lsInitiates) {
        var scn = Started(true);
        var system = scn.GetDSCard("kessel");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"));
        for (int i = 1; i <= shields; i++) scn.StackCardsFaceDownOn(scn.GetDSCard("starting"), scn.GetDSCard("shield" + i));
        scn.MoveCardsToLocation(system, scn.GetLSCard("cruiser"), scn.GetDSCard("devastator"));
        if (lsInitiates) scn.SkipToLSTurn(Phase.BATTLE);
        else scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.EnsureDSForcePile(2);
        if (lsInitiates) scn.LSInitiateBattle(system);
        else scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        if (scn.AwaitingLSWeaponsSegmentActions()) scn.LSPass();
        return scn;
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void NothingCanGetThroughOurShieldPlacesThreeShieldsOutOfPlayToMakeYourStarshipImmuneToAttritionThisTurn() {
        for (boolean opponentsTurn : new boolean[]{false, true}) {
            var scn = SpaceBattle(4, opponentsTurn);
            var ship = scn.GetDSCard("devastator");
            scn.DSUseCardAction(scn.GetDSCard("order"), "Make starship immune to attrition");
            if (scn.DSHasCardChoiceAvailable(ship)) scn.DSChooseCard(ship);
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("cruiser")));
            scn.DSChooseCards(scn.GetDSCard("shield1"), scn.GetDSCard("shield2"), scn.GetDSCard("shield3"));
            scn.PassAllResponses();
            assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("shield1"), scn.GetDSCard("shield2"), scn.GetDSCard("shield3"));
            assertTrue(scn.IsStackedOn(scn.GetDSCard("starting"), scn.GetDSCard("shield4")));
            assertEquals(Float.MAX_VALUE, ImmunityOf(scn, ship), scn.epsilon);
            assertEquals(0, ImmunityOf(scn, scn.GetLSCard("cruiser")), scn.epsilon);
        }
    }

    @Test
    public void NothingCanGetThroughOurShieldImmunityEndsWithTheTurn() {
        var scn = SpaceBattle(3, false);
        var ship = scn.GetDSCard("devastator");
        scn.DSUseCardAction(scn.GetDSCard("order"), "Make starship immune to attrition");
        if (scn.DSHasCardChoiceAvailable(ship)) scn.DSChooseCard(ship);
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("shield1"))) scn.DSChooseCards(scn.GetDSCard("shield1"), scn.GetDSCard("shield2"), scn.GetDSCard("shield3"));
        scn.PassAllResponses();
        assertEquals(Float.MAX_VALUE, ImmunityOf(scn, ship), scn.epsilon);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        if (scn.AwaitingLSBattleDamagePayment()) scn.LSPayRemainingBattleDamageFromReserveDeck();
        if (scn.AwaitingDSBattleDamagePayment()) scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, ImmunityOf(scn, ship), scn.epsilon);
    }

    @Test
    public void NothingCanGetThroughOurShieldNeedsThreeShieldsUnderYourStartingEffect() {
        var scn = SpaceBattle(2, false);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order")));
    }

    @Test
    public void NothingCanGetThroughOurShieldIsNotUsableOutsideBattle() {
        var scn = Started(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"));
        for (int i = 1; i <= 3; i++) scn.StackCardsFaceDownOn(scn.GetDSCard("starting"), scn.GetDSCard("shield" + i));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("devastator"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order")));
    }

    /** Both players draw a battle destiny of 3 at Tatooine: Marketplace; returns {your total, opponent's total}. */
    private int[] BattleDestinyTotalsAtTatooineSite(String systemOccupied, boolean byYou) {
        var scn = Started(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("puhr"));
        var system = systemOccupied.equals("kessel") ? scn.GetDSCard("kessel") : scn.GetLSCard(systemOccupied);
        scn.MoveCardsToLocation(system, byYou ? scn.GetDSCard("devastator") : scn.GetLSCard("cruiser"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        return new int[]{scn.GetDSTotalDestiny(), scn.GetLSTotalDestiny()};
    }

    @Test
    public void NothingCanGetThroughOurShieldAddsOneToYourTotalBattleDestinyAtSitesRelatedToSystemsYouOccupy() {
        assertArrayEquals(new int[]{4, 3}, BattleDestinyTotalsAtTatooineSite("tatooine", true));
    }

    @Test
    public void NothingCanGetThroughOurShieldAddsNothingWhenTheRelatedSystemIsNotOccupiedByYou() {
        assertArrayEquals(new int[]{3, 3}, BattleDestinyTotalsAtTatooineSite("kessel", true));
        assertArrayEquals(new int[]{3, 3}, BattleDestinyTotalsAtTatooineSite("tatooine", false));
    }
}
