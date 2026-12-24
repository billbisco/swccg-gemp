package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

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
}
