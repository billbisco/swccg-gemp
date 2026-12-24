package com.gempukku.swccgo.cards.set1109.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_040B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("farm", "1_132");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("grond", "1109_40");
                    put("dyer", "8_93");
                    put("swoop", "7_314");
                    put("black2", "1_299");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LieutenantGrondAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var black2 = scn.GetDSCard("black2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), black2);
        scn.BoardAsPilot(black2, scn.GetDSCard("grond"));
        assertEquals(3, scn.GetPower(black2));
    }

    private int DestinyDraws(String... with) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("grond"), scn.GetLSCard("luke"));
        for (String card : with) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        }
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void LieutenantGrondAddsOneBattleDestinyWithColonelDyer() {
        // ability 2 + 3 also draws one
        assertEquals(2, DestinyDraws("dyer"));
    }


    @Test
    public void LieutenantGrondAddsNoBattleDestinyOtherwise() {
        assertEquals(0, DestinyDraws("trooper"));
    }

    /** Light Side drains at Lars' Moisture Farm with Grond at another location. */
    private VirtualTableScenario Drained(boolean related) {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(related ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("grond"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(farm);
        return scn;
    }

    @Test
    public void LieutenantGrondMayGoToUsedPileToCancelAForceDrainAtARelatedLocation() {
        var scn = Drained(true);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("grond"), "Cancel Force drain");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("grond"));
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void LieutenantGrondMayLetTheForceDrainHappen() {
        var scn = Drained(true);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("grond"));
    }

    @Test
    public void LieutenantGrondCannotCancelAForceDrainAtAnUnrelatedLocation() {
        var scn = Drained(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("grond"), "Cancel Force drain"));
    }

    @Test
    public void LieutenantGrondAddsOneBattleDestinyWhileDrivingASwoop() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var swoop = scn.GetDSCard("swoop");
        scn.StartGame();
        scn.MoveCardsToLocation(site, swoop, scn.GetLSCard("luke"));
        scn.BoardAsPilot(swoop, scn.GetDSCard("grond"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        // ability 2 draws none by itself
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
