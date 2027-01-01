package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("belt", "1115_31");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("owenberu", "10_18");
                    put("cliegg", "217_32");
                    put("droid", "1240_71");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("ig88", "109_11");
                    put("rifle", "7_321");
                    put("vader", "1_168");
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
    public void TatooineUtilityBeltVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("belt").getBlueprint();
        assertEquals("Tatooine Utility Belt", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TatooineUtilityBeltVDeploysOnHanOrALarsOnly() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("owenberu"), scn.GetLSCard("cliegg"), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("belt"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("belt"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("owenberu"), scn.GetLSCard("cliegg")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("droid")));
        scn.LSChooseCard(scn.GetLSCard("cliegg"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("cliegg"), scn.GetLSCard("belt")));
    }

    /** IG-88 (permanent riot gun, and carrying a stun rifle that captures) battles Han (with the belt), Luke and Leia. */
    private VirtualTableScenario ig88WeaponsSegment(boolean withBelt) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("ig88"));
        scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("rifle"));
        if (withBelt) {
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("belt"));
        }
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private void checkHanTargetable(VirtualTableScenario scn, PhysicalCardImpl weapon, boolean targetable) {
        scn.DSUseCardAction(weapon, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia")));
        assertEquals(targetable, scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
    }

    @Test
    public void TatooineUtilityBeltVPreventsCharacterFromBeingTargetedByPermanentWeapon() {
        var scn = ig88WeaponsSegment(true);
        checkHanTargetable(scn, scn.GetDSCard("ig88"), false);
    }

    @Test
    public void TatooineUtilityBeltVPreventsCharacterFromBeingTargetedToBeCaptured() {
        var scn = ig88WeaponsSegment(true);
        checkHanTargetable(scn, scn.GetDSCard("rifle"), false);
    }

    @Test
    public void WithoutTatooineUtilityBeltVPermanentWeaponMayTargetHan() {
        var scn = ig88WeaponsSegment(false);
        checkHanTargetable(scn, scn.GetDSCard("ig88"), true);
    }

    @Test
    public void WithoutTatooineUtilityBeltVHanMayBeTargetedToBeCaptured() {
        var scn = ig88WeaponsSegment(false);
        checkHanTargetable(scn, scn.GetDSCard("rifle"), true);
    }

    @Test
    public void TatooineUtilityBeltVGoesToUsedPileWhenLost() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var han = scn.GetLSCard("han");
        var belt = scn.GetLSCard("belt");
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, scn.GetDSCard("vader"));
        scn.AttachCardsTo(han, belt);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSPayBattleDamageFromCardInPlay(han);
        scn.PassAllResponses();
        for (int i = 0; i < 4 && scn.LSHasCardChoiceAvailable(belt); i++) {
            scn.LSChooseCard(belt);
            scn.PassAllResponses();
        }
        assertTrue(scn.GetLSUsedPile().contains(belt));
        assertTrue(scn.GetLSLostPile().contains(han));
    }

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("belt", "1115_31");
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>(),
                30, 30,
                StartingSetup.ProfitObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Frees Han at the Audience Chamber (flipping to ...Or Be Destroyed) and reaches the end of Light Side's next control phase. */
    private VirtualTableScenario orBeDestroyedLoss(boolean withBelt) {
        var scn = GetObjectiveScenario();
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(han);
        assertTrue(scn.GetLSCard("profit").isFlipped());
        scn.PassAllResponses();
        if (withBelt) {
            scn.AttachCardsTo(han, scn.GetLSCard("belt"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TatooineUtilityBeltVMakesOrBeDestroyedForceLossComeFromReserveDeck() {
        var scn = orBeDestroyedLoss(true);
        int reserve = scn.GetDSReserveDeckCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        // Han and Leia at the Audience Chamber, Luke at the Marketplace
        for (int i = 0; i < 2; i++) {
            assertTrue(scn.AwaitingDSForceLossPayment());
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(reserve - 2, scn.GetDSReserveDeckCount());
    }

    @Test
    public void WithoutTatooineUtilityBeltVDarkSideChoosesWhereOrBeDestroyedForceIsLostFrom() {
        var scn = orBeDestroyedLoss(false);
        scn.PassControlActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
    }
}
