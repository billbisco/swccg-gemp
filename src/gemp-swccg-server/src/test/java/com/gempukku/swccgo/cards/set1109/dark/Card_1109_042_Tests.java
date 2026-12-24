package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("watts", "1109_42");
                    put("cantina", "1_290");
                    put("rifle", "1_312");
                    put("trooper", "1_194");
                    put("black3", "1_300");
                    put("hut", "6_163");
                    put("system", "1_282");
                }},
                20,
                20,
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

    @Test
    public void LieutenantWattsAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var black3 = scn.GetDSCard("black3");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), black3);
        scn.BoardAsPilot(black3, scn.GetDSCard("watts"));
        assertEquals(3, scn.GetPower(black3));
    }

    private VirtualTableScenario OpponentDrains(String wattsAt, boolean weaponLost) {
        var scn = GetScenario();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(scn.GetDSCard("hut"));
        var sites = new HashMap<String, PhysicalCardImpl>();
        sites.put("related", scn.GetDSStartingLocation());
        sites.put("unrelated", scn.GetLSStartingLocation());
        sites.put("nonbattleground", scn.GetDSCard("hut"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(sites.get(wattsAt), scn.GetDSCard("watts"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper"));
        if (weaponLost)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("rifle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        return scn;
    }

    @Test
    public void LieutenantWattsTakesLostWeaponToCancelDrainAtRelatedSite() {
        var scn = OpponentDrains("related", true);
        scn.DSUseCardAction(scn.GetDSCard("watts"), "cancel Force drain");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("rifle"));
        assertFalse(scn.IsActiveForceDrain());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void LieutenantWattsMayDeclineAndDrainResolves() {
        var scn = OpponentDrains("related", true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("watts")));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("rifle"));
    }

    @Test
    public void LieutenantWattsNeedsAWeaponInLostPile() {
        var scn = OpponentDrains("related", false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("watts")));
    }

    @Test
    public void LieutenantWattsDoesNotCancelDrainAtUnrelatedSite() {
        var scn = OpponentDrains("unrelated", true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("watts")));
    }

    @Test
    public void LieutenantWattsNeedsABattlegroundSite() {
        var scn = OpponentDrains("nonbattleground", true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("watts")));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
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

    private void drainNextToWatts(VirtualTableScenario scn, PhysicalCardImpl drained) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drained);
    }

    @Test
    public void LieutenantWattsMayTakeAStarshipWeapon() {
        var scn = GetScenarioWithOtherCards();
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
    public void LieutenantWattsCannotCancelForceDrainAtRelatedSystem() {
        var scn = GetScenarioWithOtherCards();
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
    public void LieutenantWattsCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenarioWithOtherCards();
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
