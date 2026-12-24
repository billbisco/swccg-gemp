package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.MayNotBeForfeitedInBattleModifier;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Ghhhk (2_132o; docs/legacy-versions.md "Text states").
 * You must have forfeited your cards in that battle: if they were all lost before the damage segment, or one that may not be
 * forfeited is left, it may not be played (the current text only asks that no card is left that can be forfeited).
 */
public class Card_2_132_TextStates_Tests extends TextStateTestBase {
    @Test
    public void GhhhkPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_132o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_132", "Printed",
                "If you just lost a battle and after having forfeited all cards from the battle location still have battle damage remaining, cancel all the remaining battle damage. (Immune to Sense.) OR Cancel Nightfall.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Dark Side loses a battle with two troopers; one of them may be unable to be forfeited. */
    private static VirtualTableScenario lostBattle(String id, boolean oneMayNotBeForfeited) {
        var scn = ground(Map.of("strong", "2_3", "strong2", "1_19"), Map.of("interrupt", id));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("strong"), scn.GetLSCard("strong2"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToDSHand(scn.GetDSCard("interrupt"));
        if (oneMayNotBeForfeited) {
            scn.ApplyAdHocModifier(new MayNotBeForfeitedInBattleModifier(scn.GetDSFiller(2), scn.GetDSFiller(2)));
        }
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 4);
        return scn;
    }

    private static boolean mayPlay(VirtualTableScenario scn) {
        return darkMay(scn, scn.GetDSCard("interrupt"), "Cancel all remaining battle damage");
    }

    private static void forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        passResponsesUntil(scn, scn::AwaitingDSBattleDamagePayment);
        scn.DSPayBattleDamageFromCardInPlay(card);
    }

    @Test
    public void GhhhkOlderTextsPlayAfterYouForfeitedAllYourCards() {
        for (String id : List.of("2_132o")) {
            var scn = lostBattle(id, false);
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            forfeit(scn, scn.GetDSFiller(1));
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            scn.DSChooseCard(scn.GetDSFiller(2));
            assertTrue(passResponsesUntil(scn, () -> mayPlay(scn)));
            scn.DSPlayCard(scn.GetDSCard("interrupt"), "Cancel all remaining battle damage");
            scn.PassAllResponses();
            assertFalse(scn.IsActiveBattle());
            assertTrue(lost(scn.GetDSCard("interrupt")));
        }
    }

    @Test
    public void GhhhkOlderTextsMayNotBePlayedWhileACardThatMayNotBeForfeitedIsLeft() {
        for (String id : List.of("2_132o")) {
            var scn = lostBattle(id, true);
            passResponsesUntil(scn, scn::AwaitingDSBattleDamagePayment);
            scn.DSChooseCard(scn.GetDSFiller(1));
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            assertTrue(scn.AwaitingDSBattleDamagePayment());
        }
        var scn = lostBattle("2_132", true);
        passResponsesUntil(scn, scn::AwaitingDSBattleDamagePayment);
        scn.DSChooseCard(scn.GetDSFiller(1));
        assertTrue(passResponsesUntil(scn, () -> mayPlay(scn)));
    }

    @Test
    public void GhhhkOlderTextsNeedAForfeitedCard() {
        for (String id : List.of("2_132o", "2_132")) {
            var scn = ground(Map.of("strong", "2_3", "strong2", "1_19"), Map.of("interrupt", id));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("strong"), scn.GetLSCard("strong2"), scn.GetDSFiller(1));
            scn.MoveCardsToDSHand(scn.GetDSCard("interrupt"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            passResponsesUntil(scn, scn::AwaitingDSBattleDamagePayment);
            // The only card in the battle is lost some other way (not forfeited) during the damage segment
            scn.gameState().removeCardsFromZone(Collections.singletonList(scn.GetDSFiller(1)));
            scn.gameState().addCardToTopOfZone(scn.GetDSFiller(1), Zone.LOST_PILE, scn.DS);
            scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
            assertEquals(id.equals("2_132"), passResponsesUntil(scn, () -> mayPlay(scn)));
        }
    }
}
