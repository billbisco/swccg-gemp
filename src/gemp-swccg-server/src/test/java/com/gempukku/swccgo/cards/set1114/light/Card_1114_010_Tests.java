package com.gempukku.swccgo.cards.set1114.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1114_10");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("vader", "1_168");
                    put("hidden", "6_154");
                    put("maneuvers", "1_266");
                }},
                30, 30,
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
    public void PutThatDownVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("card").getBlueprint();
        assertEquals("Put That Down", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private static final String HIT_INSTEAD = "instead";
    private static final String ACTIVATE = "Activate 2 Force";

    /** Boba Fett and Vader battle Luke and a trooper; Dark Side targets Luke with Hidden Weapons (destiny 2 or 3: captured, 6 or more: lost). */
    private VirtualTableScenario hiddenWeaponsPlayed(int destiny) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hidden"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("hidden"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    /** Passes responses until Light Side is offered the given use of the card; false if Dark Side's action finishes first. */
    private boolean reachPlay(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("Optional responses"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("card"), text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private void checkHitInstead(int destiny) {
        var scn = hiddenWeaponsPlayed(destiny);
        var luke = scn.GetLSCard("luke");
        assertTrue(reachPlay(scn, HIT_INSTEAD));
        scn.LSPlayCard(scn.GetLSCard("card"), HIT_INSTEAD);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), luke);
        assertTrue(luke.isHit());
        assertFalse(luke.isCaptive());
        assertFalse(scn.GetLSLostPile().contains(luke));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
        // Protected until the damage segment
        var canBeCaptured = Filters.canBeTargetedBy(scn.GetDSCard("boba"), TargetingReason.TO_BE_CAPTURED);
        var canBeLost = Filters.canBeTargetedBy(scn.GetDSCard("boba"), TargetingReason.TO_BE_LOST);
        assertFalse(canBeCaptured.accepts(scn.game(), luke));
        assertFalse(canBeLost.accepts(scn.game(), luke));
        assertTrue(canBeCaptured.accepts(scn.game(), scn.GetLSCard("trooper")));
        scn.SkipToDamageSegment(false);
        assertTrue(canBeCaptured.accepts(scn.game(), luke));
        assertTrue(canBeLost.accepts(scn.game(), luke));
    }

    @Test
    public void PutThatDownVMakesCharacterAboutToBeCapturedHitInstead() {
        checkHitInstead(2);
    }

    @Test
    public void PutThatDownVMakesCharacterAboutToBeLostHitInstead() {
        checkHitInstead(7);
    }

    @Test
    public void PutThatDownVDeclinedLetsCharacterBeLost() {
        var scn = hiddenWeaponsPlayed(7);
        assertTrue(reachPlay(scn, HIT_INSTEAD));
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void PutThatDownVMayNotSaveCharacterForfeitedInDamageSegment() {
        var scn = hiddenWeaponsPlayed(0);
        assertFalse(reachPlay(scn, HIT_INSTEAD));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("trooper"));
        assertFalse(reachPlay(scn, HIT_INSTEAD));
    }

    @Test
    public void PutThatDownVActivatesTwoForceWhenOpponentPlaysInterruptDuringBattle() {
        var scn = hiddenWeaponsPlayed(0);
        assertTrue(reachPlay(scn, ACTIVATE));
        int force = scn.GetLSForcePileCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("card"), ACTIVATE);
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
        assertEquals(reserve - 2, scn.GetLSReserveDeckCount());
    }

    @Test
    public void PutThatDownVMayNotActivateForceForOpponentsInterruptOutsideBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("maneuvers"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("maneuvers"));
        assertFalse(reachPlay(scn, ACTIVATE));
    }
}
