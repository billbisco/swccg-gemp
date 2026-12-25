package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droids", "1108_6");
                    put("c3po", "1_5");
                    put("luke", "1_19"); put("han", "1_11");
                    put("system", "1_127"); put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); put("vader", "1_168");
                    put("saber", "1_324"); put("barrier", "1_249"); put("bolt", "1_205");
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
    public void DontForgetTheDroidsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droids").getBlueprint();
        assertEquals("Don't Forget The Droids", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }


    @Test public void DontForgetTheDroidsLostPaysOneForceToLostAndPlacesOwnDroidOutOfPlay() {
        var scn = BattleReady(false); int force = scn.GetLSForcePileCount(); int lost = scn.GetLSLostPileCount();
        PlayLost(scn, false);
        assertEquals(force - 1, scn.GetLSForcePileCount()); assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("c3po")); assertInZone(Zone.LOST_PILE, scn.GetLSCard("droids"));
    }
    @Test public void DontForgetTheDroidsLostMayPayFromReserveWithNoForcePile() {
        var scn = BattleReady(false); scn.DrainLSForcePileTo(0); int reserve = scn.GetLSReserveDeckCount();
        PlayLost(scn, true); assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("c3po"));
    }
    @Test public void DontForgetTheDroidsUsedCancelsWeaponTargetingDroid() {
        var scn = BattleReady(true); scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire"); scn.DSChooseCard(scn.GetLSCard("c3po")); scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("droids"), "Cancel targeting"); scn.PassAllResponses();
        assertFalse(scn.GetLSCard("c3po").isHit()); assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("c3po"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("droids"));
    }
    @Test public void DontForgetTheDroidsUsedDoesNotCancelWeaponTargetingNonDroid() {
        var scn = BattleReady(true); scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire"); scn.DSChooseCard(scn.GetLSCard("luke")); scn.DSPass();
        assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("droids")));
    }
    @Test public void DontForgetTheDroidsLostUnavailableAfterBattleStartWindow() {
        var scn = BattleReady(false); scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSPlayLostInterruptAvailable(scn.GetLSCard("droids")));
    }
    @Test public void DontForgetTheDroidsLostRequiresOwnDroidAtBattleSite() {
        var scn = GetScenario(); scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("c3po"));
        scn.MoveCardsToLSHand(scn.GetLSCard("droids")); scn.EnsureDSForcePile(3); scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle"); scn.PassForceUseResponses(); scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Optional responses")); assertFalse(scn.LSPlayLostInterruptAvailable(scn.GetLSCard("droids")));
    }
    @Test public void DontForgetTheDroidsLostWorksWhenYouInitiateBattle() {
        var scn = GetScenario(); scn.StartGame(); var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("c3po"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("droids")); scn.EnsureLSForcePile(3); scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle"); scn.PassForceUseResponses(); scn.DSPass(); PlayLost(scn, false);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("c3po"));
    }
    @Test public void DontForgetTheDroidsLostPreventionExpiresAfterThisBattle() {
        var scn = BattleReady(false); PlayLost(scn, false); scn.SkipToDamageSegment(false); scn.PassAllResponses();
        scn.PassAllResponses(); scn.SkipToLSTurn(Phase.BATTLE); scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(6); scn.SkipToPowerSegment(); scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("battle destiny?")); scn.LSChooseNo(); scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("battle destiny?")); scn.DSChooseYes(); scn.PassAllResponses();
        assertEquals(7, scn.GetDSTotalDestiny());
    }
    private VirtualTableScenario BattleReady(boolean weapon) {
        var scn = GetScenario(); scn.StartGame(); var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("c3po"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        if (weapon) scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("droids")); scn.EnsureDSForcePile(5); scn.EnsureLSForcePile(3); scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle"); scn.PassForceUseResponses(); return scn;
    }
    private void PlayLost(VirtualTableScenario scn, boolean reserve) {
        scn.LSPlayCard(scn.GetLSCard("droids"), "Place droid out of play"); scn.LSChooseCard(scn.GetLSCard("c3po")); scn.PassAllResponses();
        if (reserve) scn.LSPayForceLossFromReserveDeck(); else scn.LSPayForceLossFromForcePile();
        scn.PassAllResponses();
    }

    @Test
    public void DontForgetTheDroidsLostPreventsOpponentFromDrawingBattleDestinyButNotYou() {
        var scn = BattleReady(false);
        PlayLost(scn, false);
        scn.SkipToPowerSegment();
        scn.PassAllResponses();
        // Vader alone has ability 6, enough to draw, but the first draw offered is Light Side's
        scn.LSExpectDecision("battle destiny?");
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSTotalDestiny());
        scn.SkipToDamageSegment(false);
        assertEquals(0, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        assertEquals(1, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.LS));
    }

    @Test
    public void DontForgetTheDroidsLostPreventsOpponentFromDrawingWeaponDestiny() {
        var scn = BattleReady(true);
        PlayLost(scn, false);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
    }

    @Test
    public void DontForgetTheDroidsLostDeclinedLetsOpponentFireAndDrawBattleDestiny() {
        var scn = BattleReady(true);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
        scn.SkipToPowerSegment();
        scn.PassAllResponses();
        scn.DSExpectDecision("battle destiny?");
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("c3po"));
        assertInHand(scn.GetLSCard("droids"));
    }

    @Test
    public void DontForgetTheDroidsUsedCancelsInterruptTargetingDroid() {
        var scn = BarrierReady("c3po");
        assertTrue(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("droids")));
        scn.LSPlayCard(scn.GetLSCard("droids"), "Cancel targeting");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("droids"));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromParticipatingInBattle(scn.gameState(), scn.GetLSCard("c3po"), scn.LS));
    }

    @Test
    public void DontForgetTheDroidsUsedDoesNotCancelInterruptTargetingNonDroid() {
        var scn = BarrierReady("luke");
        assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("droids")));
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromParticipatingInBattle(scn.gameState(), scn.GetLSCard("luke"), scn.LS));
    }

    private VirtualTableScenario BoltDeployedOnC3PO() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("droids"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bolt"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("c3po"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("bolt"));
        scn.DSChooseCard(scn.GetLSCard("c3po"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void DontForgetTheDroidsUsedCancelsDeploymentOfRestrainingBoltOnDroid() {
        var scn = BoltDeployedOnC3PO();
        scn.LSPlayCard(scn.GetLSCard("droids"), "Cancel targeting");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("droids"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bolt"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("c3po"));
    }

    @Test
    public void DontForgetTheDroidsUsedDeclinedLetsRestrainingBoltDeployOnDroid() {
        var scn = BoltDeployedOnC3PO();
        assertTrue(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("droids")));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("c3po"), scn.GetDSCard("bolt")));
        assertInHand(scn.GetLSCard("droids"));
    }

    @Test
    public void DontForgetTheDroidsUsedDoesNotCancelDeploymentOnNonDroid() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("droids"));
        scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("c3po"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 10 && !scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("droids")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")));
    }

    private VirtualTableScenario BarrierReady(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("droids"), scn.GetLSCard(target));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(target));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.DSPass();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("barrier"));
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Optional responses");
        return scn;
    }
}
