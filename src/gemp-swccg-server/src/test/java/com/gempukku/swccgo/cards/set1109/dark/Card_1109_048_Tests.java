package com.gempukku.swccgo.cards.set1109.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("bothan", "7_5");
                }},
                new HashMap<>() {{
                    put("sneak", "1109_48");
                    put("atst", "8_171");
                    put("biker", "8_92");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("vader", "1_168");
                    put("fett", "5_91");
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
    public void SneakAttackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sneak").getBlueprint();
        assertEquals("Sneak Attack", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SneakAttackStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var sneak = scn.GetDSCard("sneak");
        scn.StartGame();
        scn.MoveCardsToDSHand(sneak);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, sneak.getZone());
        assertEquals(4, scn.GetDestiny(sneak), scn.epsilon);
    }

    private boolean usedOfferedWhenBattleStarts(VirtualTableScenario scn, boolean opponentInitiates, boolean otherCard) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetLSCard("han"));
        if (opponentInitiates) {
            scn.SkipToLSTurn(Phase.BATTLE);
        } else {
            scn.SkipToDSTurn(Phase.BATTLE);
        }
        while (scn.GetDSHandCount() > 0) {
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) scn.GetDSHand().getFirst());
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("sneak"));
        if (otherCard) {
            scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        }
        scn.EnsureLSForcePile(1);
        scn.EnsureDSForcePile(1);
        if (opponentInitiates) {
            scn.LSUseCardAction(site, "Initiate battle");
        } else {
            scn.DSUseCardAction(site, "Initiate battle");
        }
        return offered(scn, scn.DS, scn.GetDSCard("sneak"), "Reserve Deck");
    }

    @Test
    public void SneakAttackUsedPlacesACardFromHandOnTopOfReserveDeck() {
        var scn = GetScenario();
        var sneak = scn.GetDSCard("sneak");
        var vader = scn.GetDSCard("vader");
        assertTrue(usedOfferedWhenBattleStarts(scn, true, true));
        scn.DSPlayCard(sneak, "Reserve Deck");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("hoose card")) {
            scn.DSChooseCard(vader);
            scn.PassAllResponses();
        }
        assertEquals(vader, scn.GetTopOfDSReserveDeck());
        assertTrue(scn.GetDSUsedPile().contains(sneak));
    }

    @Test
    public void SneakAttackUsedIsNotPlayableWithNoOtherCardInHand() {
        var scn = GetScenario();
        assertFalse(usedOfferedWhenBattleStarts(scn, true, false));
    }

    @Test
    public void SneakAttackUsedDoesNotAnswerABattleYouInitiated() {
        var scn = GetScenario();
        assertFalse(usedOfferedWhenBattleStarts(scn, false, true));
    }

    private boolean lostOffered(VirtualTableScenario scn, String... keys) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("bothan"));
        for (String key : keys) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(key));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("sneak"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.DSCardPlayAvailable(scn.GetDSCard("sneak"), "battle destiny");
    }

    @Test
    public void SneakAttackLostAddsOneBattleDestinyWithAnAtSt() {
        var scn = GetScenario();
        var sneak = scn.GetDSCard("sneak");
        assertTrue(lostOffered(scn, "atst"));
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.DSPlayCard(sneak, "battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.GetDSLostPile().contains(sneak));
    }

    @Test
    public void SneakAttackLostWorksWithAScout() {
        var scn = GetScenario();
        assertTrue(lostOffered(scn, "biker", "trooper"));
    }

    @Test
    public void SneakAttackLostWorksWithALoneImperialOfLowAbility() {
        var scn = GetScenario();
        assertTrue(lostOffered(scn, "trooper"));
    }

    @Test
    public void SneakAttackLostNeedsTheImperialToBeAlone() {
        var scn = GetScenario();
        assertFalse(lostOffered(scn, "trooper", "trooper2"));
    }

    @Test
    public void SneakAttackLostNeedsAbilityLessThanFourForTheLoneImperial() {
        var scn = GetScenario();
        assertFalse(lostOffered(scn, "vader"));
    }

    @Test
    public void SneakAttackLostDoesNotCountALoneAlien() {
        var scn = GetScenario();
        assertFalse(lostOffered(scn, "fett"));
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
