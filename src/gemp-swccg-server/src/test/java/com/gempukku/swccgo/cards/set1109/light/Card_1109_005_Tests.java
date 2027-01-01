package com.gempukku.swccgo.cards.set1109.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("countMeIn", "1109_5");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("backdoor", "8_69");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
    public void CountMeInStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("countMeIn").getBlueprint();
        assertEquals("Count Me In", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CountMeInDeploysOnLeiaOrBackDoorForTwoForce() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("countMeIn");
        var leia = scn.GetLSCard("leia");
        var backdoor = scn.GetLSCard("backdoor");
        scn.StartGame();
        scn.MoveLocationToTable(backdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(effect);
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        assertTrue(scn.LSHasCardChoiceAvailable(backdoor));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(backdoor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(backdoor, effect));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void CountMeInDeploysOnCaptiveLeiaAndWorksThere() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("countMeIn");
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, leia);
        scn.CaptureCardWith(trooper, leia);
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        scn.LSDeployCard(effect);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, effect));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        assertTrue(offered(scn, scn.LS, effect, "out of play"));
    }

    private void opponentDrains(VirtualTableScenario scn, boolean related) {
        var bunker = scn.GetLSCard("bunker");
        var backdoor = scn.GetLSCard("backdoor");
        scn.StartGame();
        scn.MoveLocationToTable(backdoor);
        scn.MoveLocationToTable(bunker);
        scn.AttachCardsTo(backdoor, scn.GetLSCard("countMeIn"));
        var drained = related ? backdoor : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(related ? bunker : scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        if (related) {
            scn.MoveCardsToLocation(backdoor, scn.GetDSCard("trooper2"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(drained);
    }

    @Test
    public void CountMeInMayBePlacedOutOfPlayToCancelAForceDrain() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("countMeIn");
        opponentDrains(scn, true);
        assertTrue(offered(scn, scn.LS, effect, "out of play"));
        scn.LSUseCardAction(effect, "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, effect);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void CountMeInMayBeKept() {
        var scn = GetScenario();
        opponentDrains(scn, true);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.ATTACHED, scn.GetLSCard("countMeIn"));
    }

    @Test
    public void CountMeInDoesNotCancelADrainAtAnUnrelatedSite() {
        var scn = GetScenario();
        opponentDrains(scn, false);
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("countMeIn"), ""));
    }

    @Test
    public void CountMeInAttritionAgainstOpponentIsPlusOne() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.AttachCardsTo(scn.GetLSCard("backdoor"), scn.GetLSCard("countMeIn"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("leia"), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(3);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.PassAllResponses();
        // Vader adds 1 to his own destiny
        assertEquals(4, scn.GetLSTotalDestiny());
        assertEquals(4, scn.GetDSTotalDestiny());
        assertEquals(5, scn.GetUnpaidDSAttrition());
        assertEquals(4, scn.GetUnpaidLSAttrition());
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("countMeIn", "1109_5");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("door", "8_69");
                    put("forest", "8_74");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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

    private VirtualTableScenario DrainAt(String drainSite) {
        var scn = GetScenarioWithOtherCards();
        var door = scn.GetLSCard("door");
        var effect = scn.GetLSCard("countMeIn");
        scn.StartGame();
        scn.MoveLocationToTable(door);
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.AttachCardsTo(door, effect);
        var site = drainSite == null ? scn.GetLSStartingLocation() : scn.GetLSCard(drainSite);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    @Test
    public void CountMeInCancelsForceDrainAtSameSite() {
        var scn = DrainAt("door");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("countMeIn")));
    }
}
