package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_042B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("lsblaster", "1_152");
                }},
                new HashMap<>() {{
                    put("watts", "1109_42");
                    put("blaster", "1_317");
                    put("cannon", "1_313");
                    put("stormtrooper", "1_194");
                    put("walker", "8_172");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("clearing", "8_164");
                    put("hut", "8_160");
                    put("endor", "8_157");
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
    public void LieutenantWattsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("watts").getBlueprint();

        assertEquals("Lieutenant Watts", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void drainNextToWatts(VirtualTableScenario scn, PhysicalCardImpl drained) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drained);
    }


    @Test
    public void LieutenantWattsAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, walker);
        scn.BoardAsPilot(walker, watts);
        assertEquals(5, scn.GetPower(walker)); //3 printed
    }

    @Test
    public void LieutenantWattsTakesWeaponFromLostPileToCancelForceDrainAtRelatedSite() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToTopOfOwnLostPile(blaster, stormtrooper);
        int lost = scn.GetDSLostPileCount();
        drainNextToWatts(scn, ancient);
        scn.DSUseCardAction(watts, "Take weapon into hand to cancel Force drain");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(blaster));
        assertEquals(1, scn.DSGetSelectableCount()); //not the Stormtrooper
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertInHand(blaster);
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost - 1, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void LieutenantWattsMayBeIgnoredAndForceDrainContinues() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToTopOfOwnLostPile(blaster);
        int lost = scn.GetDSLostPileCount();
        drainNextToWatts(scn, ancient);
        assertTrue(scn.DSCardActionAvailable(watts));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertInZone(Zone.LOST_PILE, blaster);
        assertTrue(scn.GetDSLostPileCount() > lost);
    }

    @Test
    public void LieutenantWattsMayTakeAStarshipWeapon() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var cannon = scn.GetDSCard("cannon");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToTopOfOwnLostPile(cannon);
        drainNextToWatts(scn, ancient);
        assertTrue(scn.DSCardActionAvailable(watts, "Take weapon into hand to cancel Force drain"));
    }

    @Test
    public void LieutenantWattsCannotCancelForceDrainWithoutAWeaponInYourLostPile() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var luke = scn.GetLSCard("luke");
        var lsblaster = scn.GetLSCard("lsblaster");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToTopOfOwnLostPile(stormtrooper, lsblaster);
        drainNextToWatts(scn, ancient);
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(watts));
    }

    @Test
    public void LieutenantWattsCannotCancelForceDrainAtRelatedSystem() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var dark = scn.GetDSCard("dark");
        var endor = scn.GetDSCard("endor");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(endor, xwing);
        scn.MoveCardsToTopOfOwnLostPile(blaster);
        drainNextToWatts(scn, endor);
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(watts));
    }

    @Test
    public void LieutenantWattsCannotCancelForceDrainAtUnrelatedSite() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var dark = scn.GetDSCard("dark");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToTopOfOwnLostPile(blaster);
        drainNextToWatts(scn, scn.GetDSStartingLocation());
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(watts));
    }

    @Test
    public void LieutenantWattsCannotCancelForceDrainFromANonBattlegroundSite() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var ancient = scn.GetDSCard("ancient");
        var hut = scn.GetDSCard("hut");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToTopOfOwnLostPile(blaster);
        drainNextToWatts(scn, ancient);
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(watts));
    }

    @Test
    public void LieutenantWattsCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        var watts = scn.GetDSCard("watts");
        var blaster = scn.GetDSCard("blaster");
        var cannon = scn.GetDSCard("cannon");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var clearing = scn.GetDSCard("clearing");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(clearing);
        scn.MoveCardsToLocation(dark, watts);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToLocation(clearing, trooper);
        scn.MoveCardsToTopOfOwnLostPile(blaster, cannon);
        drainNextToWatts(scn, ancient);
        scn.DSUseCardAction(watts);
        scn.PassAllResponses();
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(clearing);
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.DSCardActionAvailable(watts));
    }
}
