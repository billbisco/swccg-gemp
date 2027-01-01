package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Medium Repeating Blaster Cannon (3_77d; docs/legacy-versions.md "Text states").
 * It targets "up to two characters or two creatures", not one character and one creature together (the Supplement: "up to two
 * characters or creatures").
 */
public class Card_3_077_TextStates_Tests extends TextStateTestBase {
    @Test
    public void MediumRepeatingBlasterCannonDecipherErrataTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_77d"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_77", "D-E1",
                "Deploy on a site. May be moved by two warriors for 1 additional Force. Your warrior present may target up to two characters or two creatures at same or adjacent site using 2 Force. Draw two destiny. Target(s) hit if total destiny > total defense value.",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** A Rebel Trooper fires the cannon in the control phase (Sorry About The Mess) with only a Stormtrooper and Bubo, a creature, to target. */
    private static boolean mayTargetCharacterAndCreature(String id) {
        var scn = ground(Map.of("cannon", id, "eg4", "3_8", "mess", "2_57"), Map.of("bubo", "6_138"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("eg4"), scn.GetDSFiller(1));
        scn.AttachCardsTo(site, scn.GetLSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mess"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, scn.GetDSCard("bubo"));
        scn.LSPlayCard(scn.GetLSCard("mess"));
        scn.LSChooseCard(scn.GetLSCard("cannon"));
        passResponsesUntil(scn, () -> false);
        String decision = scn.DescribeDecision(scn.LS);
        return List.of(scn.LSGetADParam("results") != null ? scn.LSGetADParam("results") : new String[0]).toString().contains("2 targets")
                || List.of(scn.LSGetADParam("actionText") != null ? scn.LSGetADParam("actionText") : new String[0]).toString().contains("2 targets")
                || decision.contains("2 targets");
    }

    @Test
    public void MediumRepeatingBlasterCannonDecipherErrataDoesNotTargetACharacterTogetherWithACreature() {
        assertFalse(mayTargetCharacterAndCreature("3_77d"));
        assertTrue(mayTargetCharacterAndCreature("3_77"));
    }

    @Test
    public void MediumRepeatingBlasterCannonDecipherErrataTargetsTwoCharacters() {
        var scn = ground(Map.of("cannon", "3_77d", "eg4", "3_8"), Map.of("target", "1_194"));
        var site = scn.GetDSStartingLocation();
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSCard("target");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("eg4"), trooper1, trooper2);
        scn.AttachCardsTo(site, scn.GetLSCard("cannon"));
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "2 targets");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1))) {
            scn.LSChooseCard(scn.GetLSFiller(1));
        }
        assertTrue(scn.DescribeDecision(scn.LS), scn.LSHasCardChoicesAvailable(trooper1, trooper2));
        scn.LSChooseCards(trooper1, trooper2);
        settle(scn);
        assertTrue(trooper1.isHit());
        assertTrue(trooper2.isHit());
    }
}
