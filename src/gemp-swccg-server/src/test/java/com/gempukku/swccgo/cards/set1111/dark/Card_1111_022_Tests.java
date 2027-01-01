package com.gempukku.swccgo.cards.set1111.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tawss", "1107_10");
                    put("doallyn", "6_38");
                    put("ellorrs", "1108_7");
                    put("ellorrs2", "1108_7");
                    put("oldEllorrs", "1_49");
                    put("win", "11_32");
                    put("harvest", "7_90");
                    put("beru", "1_2");
                    put("jawa", "1_12");
                    put("gran", "6_17");
                    put("bothan", "7_5");
                    put("snivvian", "6_41");
                    put("wookiee", "2_3");
                }},
                new HashMap<>() {{
                    put("dinner", "1111_22");
                    put("colo", "13_60");
                    put("pinned", "8_129");
                    put("assault", "1_238");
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
    public void FrozenDinnerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dinner").getBlueprint();
        assertEquals("Frozen Dinner", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FrozenDinnerSitsOnTableAndCancelsColoClawFish() {
        var scn = GetScenario();
        var dinner = scn.GetDSCard("dinner");
        var colo = scn.GetDSCard("colo");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(dinner);
        scn.MoveCardsToDSSideOfTable(colo);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        assertTrue(colo.getZone() == Zone.LOST_PILE || colo.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void FrozenDinnerTakesPinnedDownIntoHandOncePerGame() {
        var scn = GetScenario();
        var dinner = scn.GetDSCard("dinner");
        var pinned = scn.GetDSCard("pinned");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(dinner);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(pinned);
        scn.DSUseCardAction(dinner, "Pinned Down");
        scn.PassAllResponses();
        scn.DSChooseCard(pinned);
        scn.PassAllResponses();
        assertInHand(pinned);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(dinner, "Pinned Down"));
    }

    /** Tawss Khaa is at Marketplace and Sergeant Doallyn at Chasm Walkway; you may cancel a Force drain at one of them? */
    private boolean counterAssaultMayCancelDrain(VirtualTableScenario scn, boolean withShield, boolean atTawssSite) {
        var marketplace = scn.GetDSStartingLocation();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("dinner"));
        }
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("tawss"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("doallyn"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSForceDrainAt(atTawssSite ? marketplace : walkway);
        return offered(scn, scn.DS, scn.GetDSCard("assault"), "");
    }

    @Test
    public void FrozenDinnerTawssKhaaNoLongerProtectsForceDrainsAtDoallynsSite() {
        var scn = GetScenario();
        assertTrue(counterAssaultMayCancelDrain(scn, true, false));
    }

    @Test
    public void FrozenDinnerTawssKhaaStillProtectsForceDrainsAtHerSite() {
        var scn = GetScenario();
        assertFalse(counterAssaultMayCancelDrain(scn, true, true));
    }

    @Test
    public void FrozenDinnerTawssKhaaProtectsForceDrainsAtDoallynsSiteWithoutTheShield() {
        var scn = GetScenario();
        assertFalse(counterAssaultMayCancelDrain(scn, false, false));
    }

    @Test
    public void FrozenDinnerOnlyOneCopyOfVirtualSetEightEllorrsMadakMayBeOnTable() {
        var scn = GetScenario();
        var ellorrs2 = scn.GetLSCard("ellorrs2");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("dinner"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ellorrs"));
        scn.MoveCardsToLSHand(ellorrs2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(ellorrs2));
    }

    @Test
    public void FrozenDinnerASecondEllorrsMadakMayDeployWithoutTheShield() {
        var scn = GetScenario();
        var ellorrs2 = scn.GetLSCard("ellorrs2");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ellorrs"));
        scn.MoveCardsToLSHand(ellorrs2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(ellorrs2));
    }

    /** Aliens of five species at Chasm Walkway, where each side has one icon: the size of opponent's Force drain there. */
    private float drainWithFiveSpecies(VirtualTableScenario scn, boolean withShield) {
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("dinner"));
        }
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ellorrs"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("jawa"), scn.GetLSCard("gran"), scn.GetLSCard("bothan"), scn.GetLSCard("snivvian"), scn.GetLSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), walkway, scn.LS);
    }

    @Test
    public void FrozenDinnerTreatsEachTwoOnEllorrsMadakAsOne() {
        var scn = GetScenario();
        assertEquals(2, drainWithFiveSpecies(scn, true), scn.epsilon);
    }

    @Test
    public void FrozenDinnerEllorrsMadakAddsTwoWithoutTheShield() {
        var scn = GetScenario();
        assertEquals(3, drainWithFiveSpecies(scn, false), scn.epsilon);
    }

    /** Light Side plays Either Way, You Win (3 Force) and Harvest (one card) in one turn. */
    private int cardsRetrievedWithTwoInterrupts(VirtualTableScenario scn, String ellorrsKey) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("beru"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("dinner"));
        if (ellorrsKey.equals("ellorrs")) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ellorrs"));
        } else {
            scn.AttachCardsTo(scn.GetLSCard("beru"), scn.GetLSCard("oldEllorrs"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("win"), scn.GetLSCard("harvest"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(1, 8));
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponsesUntil("Choose effect");
        scn.DSChoose("etrieve 1 Force");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("harvest"));
        scn.PassAllResponses();
        if (ellorrsKey.equals("oldEllorrs")) {
            scn.LSChooseCard(scn.GetLSFiller(5));
            scn.PassAllResponses();
        }
        // the two Interrupts themselves are lost
        return 8 + 2 - scn.GetLSLostPileCount();
    }

    @Test
    public void FrozenDinnerOpponentMayRetrieveForceOnlyOncePerTurnWithVirtualSetEightEllorrsMadak() {
        var scn = GetScenario();
        assertEquals(3, cardsRetrievedWithTwoInterrupts(scn, "ellorrs"));
    }

    @Test
    public void FrozenDinnerDoesNotLimitRetrievalForAnotherEllorrsMadak() {
        var scn = GetScenario();
        assertEquals(4, cardsRetrievedWithTwoInterrupts(scn, "oldEllorrs"));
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
}
