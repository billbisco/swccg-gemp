package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Lieutenant Grond (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_10. */
public class Card_2230_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("grond", "2230_10");
                    put("dyer", "8_93");
                    put("swoop", "7_314");
                    put("bike", "8_169");
                    put("walker", "8_172");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("endor", "8_157");
                    put("vader", "1_168");
                }},
                40, 40,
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
    public void LieutenantGrondStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("grond").getBlueprint();

        assertEquals("Lieutenant Grond", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LieutenantGrondAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, walker);
        scn.BoardAsPilot(walker, grond);
        assertEquals(5, scn.GetPower(walker)); //3 printed
    }

    @Test
    public void LieutenantGrondAddsOneBattleDestinyWithColonelDyer() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dyer = scn.GetDSCard("dyer");
        var dark = scn.GetDSCard("dark");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, grond, dyer, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
        assertEquals(2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LieutenantGrondAddsNoBattleDestinyWithColonelDyerAtAnotherSite() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dyer = scn.GetDSCard("dyer");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, grond, vader, luke);
        scn.MoveCardsToLocation(ancient, dyer);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LieutenantGrondAddsOneBattleDestinyWhileDrivingASwoop() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var swoop = scn.GetDSCard("swoop");
        var dark = scn.GetDSCard("dark");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, swoop, luke);
        scn.BoardAsPilot(swoop, grond);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LieutenantGrondAddsNoBattleDestinyWhilePilotingASpeederBike() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var bike = scn.GetDSCard("bike");
        var dark = scn.GetDSCard("dark");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, bike, luke);
        scn.BoardAsPilot(bike, grond);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dark);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LieutenantGrondIsPlacedInUsedPileToCancelForceDrainAtRelatedSite() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, grond);
        scn.MoveCardsToLocation(ancient, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(ancient);
        scn.DSUseCardAction(grond, "Cancel Force drain");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, grond);
        assertEquals(lost, scn.GetDSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void LieutenantGrondMayBeKeptOnTableAndForceDrainContinues() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, grond);
        scn.MoveCardsToLocation(ancient, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(ancient);
        assertTrue(scn.DSCardActionAvailable(grond, "Cancel Force drain"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertAtLocation(dark, grond);
        assertTrue(scn.GetDSLostPileCount() > lost);
    }

    @Test
    public void LieutenantGrondCancelsForceDrainAtRelatedSystem() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dark = scn.GetDSCard("dark");
        var endor = scn.GetDSCard("endor");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, grond);
        scn.MoveCardsToLocation(endor, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(endor);
        assertTrue(scn.DSCardActionAvailable(grond, "Cancel Force drain"));
    }

    @Test
    public void LieutenantGrondCannotCancelForceDrainAtUnrelatedLocation() {
        var scn = GetScenario();
        var grond = scn.GetDSCard("grond");
        var dark = scn.GetDSCard("dark");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, grond);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(grond));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_10");
                    put("current", "1230_10");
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
    public void LieutenantGrondIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Adds 2 to power of anything he pilots. Adds one battle destiny with Colonel Dyer or if driving a swoop. May place Lieutenant Grond in Used Pile to cancel a Force drain at a related location.",
                "1230_10", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }

    @Test
    public void LieutenantGrondAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
