package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Let The Wookiee Win (2_53o; docs/legacy-versions.md "Text states").
 * As printed it plays after the battle ("If a Wookiee survived a battle you just lost"), and any Wookiee that survived
 * counts, not only yours. The current card plays when you just lost the battle, before the damage segment.
 */
public class Card_2_053_TextStates_Tests extends TextStateTestBase {
    @Test
    public void LetTheWookieeWinPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_53o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_53", "Printed",
                "During a 'dejarik battle,' add one battle destiny. OR If a Wookiee survived a battle you just lost, deploy on one opponent's character of ability < 5 present. Character is Disarmed (power -1 and may no longer carry weapons).",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(5, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Light Side loses a battle against Vader and a Stormtrooper with this character, and pays the damage from Reserve Deck. */
    private static VirtualTableScenario lostBattle(String id, String lightCharacter, String darkCharacter) {
        var scn = ground(Map.of("wookieeWin", id, "loser", lightCharacter), Map.of("vader", "1_168", "other", darkCharacter));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("loser"), scn.GetDSCard("vader"), scn.GetDSCard("other"), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("wookieeWin"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(false);
        return scn;
    }

    private static boolean mayDisarm(VirtualTableScenario scn) {
        return lightMay(scn, scn.GetLSCard("wookieeWin"), "Disarm character");
    }

    private static void payDamage(VirtualTableScenario scn) {
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        while (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
            if (mayDisarm(scn)) {
                return;
            }
            passResponsesUntil(scn, () -> mayDisarm(scn));
        }
    }

    @Test
    public void LetTheWookieeWinPrintedPlaysAfterTheBattle() {
        // Chewbacca (power 6) against Vader 6, Stormtrooper 1 + 1
        var scn = lostBattle("2_53o", "2_3", "1_194");
        assertFalse(passResponsesUntil(scn, () -> mayDisarm(scn)));
        payDamage(scn);
        assertEquals(0, scn.GetUnpaidLSBattleDamage());
        assertTrue(mayDisarm(scn));
        var trooper = scn.GetDSCard("other");
        scn.LSPlayCard(scn.GetLSCard("wookieeWin"), "Disarm character");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(trooper, scn.GetLSCard("wookieeWin")));
        assertTrue(trooper.isDisarmed());
        assertEquals(0, scn.GetPower(trooper));
    }

    @Test
    public void LetTheWookieeWinPlaysWhenTheBattleIsJustLost() {
        var scn = lostBattle("2_53", "2_3", "1_194");
        assertTrue(passResponsesUntil(scn, () -> mayDisarm(scn)));
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
    }

    @Test
    public void LetTheWookieeWinPrintedCountsAnyWookiee() {
        // Snoova, a Dark Side Wookiee, survived; Luke lost the battle and stays
        var scn = lostBattle("2_53o", "1_19", "10_48");
        payDamage(scn);
        assertTrue(mayDisarm(scn));

        var bare = lostBattle("2_53", "1_19", "10_48");
        assertFalse(passResponsesUntil(bare, () -> mayDisarm(bare)));
    }
}
