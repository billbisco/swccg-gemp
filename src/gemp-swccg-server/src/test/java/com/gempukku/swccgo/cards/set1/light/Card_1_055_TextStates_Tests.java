package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ForfeitedToUsedPileModifier;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Mantellian Savrip (1_55; Players Committee D-E1 card of 15 October 2024: the cards are placed in Lost Pile, not forfeited)
 * and its printed text 1_55o ("forfeited directly from your hand"; docs/legacy-versions.md "Text states").
 */
public class Card_1_055_TextStates_Tests extends TextStateTestBase {
    @Test
    public void MantellianSavripPrintedTextAndBareErrataTextAreCorrect() {
        var scn = ground(Map.of("printed", "1_55o", "bare", "1_55"), Map.of());
        assertTextState(scn.GetLSCard("printed"), "1_55", "Printed",
                "Use 3 Force to deploy on your side of table (free if C-3PO on table). After losing any battle: characters, starships and vehicles may be forfeited directly from your hand (for forfeit value) to reduce attrition or battle damage.",
                LocalDate.of(1995, 12, 1), LocalDate.of(2024, 10, 15));
        assertEquals("Use 3 Force to deploy on your side of table (free if C-3PO on table). After losing any battle, characters, starships, and vehicles in your hand may be placed in your Lost Pile to reduce attrition and/or battle damage by their forfeit values.",
                scn.GetLSCard("bare").getBlueprint().getGameText());
    }

    /** Vader (power 6) beats a Rebel Trooper (power 1) without destiny: Light owes 5 and uses Luke (forfeit 7) in hand. */
    private static VirtualTableScenario lukeLeavesHand(String id, boolean forfeitsGoToUsedPile) {
        var scn = ground(Map.of("savrip", id, "rebel", "1_28", "luke", "1_19"), Map.of("vader", "1_168"));
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("savrip"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(luke);
        if (forfeitsGoToUsedPile) {
            scn.ApplyAdHocModifier(new ForfeitedToUsedPileModifier(scn.GetLSCard("savrip"), Filters.sameCardId(luke)));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSUseCardAction(scn.GetLSCard("savrip"), id.equals("1_55o") ? "Forfeit a card from hand" : "Place a card from hand in Lost Pile");
        if (scn.LSHasCardChoiceAvailable(luke)) {
            scn.LSChooseCard(luke);
        }
        scn.PassAllResponses();
        assertTrue(scn.gameState().getBattleState() == null || scn.GetUnpaidLSBattleDamage() <= 0);
        return scn;
    }

    @Test
    public void MantellianSavripPlacesTheCardInLostPileForItsForfeitValue() {
        assertTrue(lost(lukeLeavesHand("1_55", false).GetLSCard("luke")));
        assertTrue(lost(lukeLeavesHand("1_55o", false).GetLSCard("luke")));
    }

    @Test
    public void MantellianSavripDoesNotForfeitTheCardButThePrintedTextDoes() {
        assertTrue(lost(lukeLeavesHand("1_55", true).GetLSCard("luke")));
        assertFalse(lost(lukeLeavesHand("1_55o", true).GetLSCard("luke")));
    }
}
