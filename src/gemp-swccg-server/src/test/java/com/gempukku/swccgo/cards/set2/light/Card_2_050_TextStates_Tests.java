package com.gempukku.swccgo.cards.set2.light;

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
 * Text states of Houjix (2_50o, 2_50d; docs/legacy-versions.md "Text states").
 * You must have forfeited your cards in that battle: if they were all lost before the damage segment, or one that may not be
 * forfeited is left, it may not be played (the current text only asks that no card is left that can be forfeited).
 */
public class Card_2_050_TextStates_Tests extends TextStateTestBase {
    @Test
    public void HoujixPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_50o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_50", "Printed",
                "If you just lost a battle and after having forfeited all cards from the battle location still have battle damage remaining, cancel all the remaining battle damage. (Immune to Sense.) OR Cancel Sunsdown.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    @Test
    public void HoujixDecipherErrataTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_50d"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_50", "D-E1",
                "If you just forfeited all your cards that participated in a battle you lost, cancel all remaining battle damage. (Immune to Sense.) OR Cancel Sunsdown.",
                LocalDate.of(1998, 11, 1), LocalDate.of(2007, 7, 6));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Light Side loses a battle with two troopers; one of them may be unable to be forfeited. */
    private static VirtualTableScenario lostBattle(String id, boolean oneMayNotBeForfeited) {
        var scn = ground(Map.of("interrupt", id), Map.of("strong", "1_168", "strong2", "1_183"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("strong"), scn.GetDSCard("strong2"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
        if (oneMayNotBeForfeited) {
            scn.ApplyAdHocModifier(new MayNotBeForfeitedInBattleModifier(scn.GetLSFiller(2), scn.GetLSFiller(2)));
        }
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 4);
        return scn;
    }

    private static boolean mayPlay(VirtualTableScenario scn) {
        return lightMay(scn, scn.GetLSCard("interrupt"), "Cancel all remaining battle damage");
    }

    private static void forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSPayBattleDamageFromCardInPlay(card);
    }

    @Test
    public void HoujixOlderTextsPlayAfterYouForfeitedAllYourCards() {
        for (String id : List.of("2_50o", "2_50d")) {
            var scn = lostBattle(id, false);
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            forfeit(scn, scn.GetLSFiller(1));
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            scn.LSChooseCard(scn.GetLSFiller(2));
            assertTrue(passResponsesUntil(scn, () -> mayPlay(scn)));
            scn.LSPlayCard(scn.GetLSCard("interrupt"), "Cancel all remaining battle damage");
            scn.PassAllResponses();
            assertFalse(scn.IsActiveBattle());
            assertTrue(lost(scn.GetLSCard("interrupt")));
        }
    }

    @Test
    public void HoujixOlderTextsMayNotBePlayedWhileACardThatMayNotBeForfeitedIsLeft() {
        for (String id : List.of("2_50o", "2_50d")) {
            var scn = lostBattle(id, true);
            passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
            scn.LSChooseCard(scn.GetLSFiller(1));
            assertFalse(passResponsesUntil(scn, () -> mayPlay(scn)));
            assertTrue(scn.AwaitingLSBattleDamagePayment());
        }
        var scn = lostBattle("2_50", true);
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSChooseCard(scn.GetLSFiller(1));
        assertTrue(passResponsesUntil(scn, () -> mayPlay(scn)));
    }

    @Test
    public void HoujixOlderTextsNeedAForfeitedCard() {
        for (String id : List.of("2_50o", "2_50d", "2_50")) {
            var scn = ground(Map.of("interrupt", id), Map.of("strong", "1_168", "strong2", "1_183"));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("strong"), scn.GetDSCard("strong2"), scn.GetLSFiller(1));
            scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
            // The only card in the battle is lost some other way (not forfeited) during the damage segment
            scn.gameState().removeCardsFromZone(Collections.singletonList(scn.GetLSFiller(1)));
            scn.gameState().addCardToTopOfZone(scn.GetLSFiller(1), Zone.LOST_PILE, scn.LS);
            scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
            assertEquals(id.equals("2_50"), passResponsesUntil(scn, () -> mayPlay(scn)));
        }
    }
}
