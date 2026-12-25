package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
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

    /** The cannon's fire actions, as the set of cards that may be chosen together, for a Stormtrooper and a Bubo at same site. */
    private static VirtualTableScenario cannon(String id) {
        var scn = ground(Map.of("cannon", id, "eg4", "3_8", "remote", "3_28"), Map.of("bubo", "6_138", "bubo2", "1_194"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("eg4"), scn.GetDSFiller(1), scn.GetDSCard("bubo"));
        scn.AttachCardsTo(site, scn.GetLSCard("cannon"));
        scn.LSActivateForceCheat(4);
        return scn;
    }

    /** How many of the possible fire actions take two targets: with one character and one creature there, the mixed pair is the only pair. */
    private static long pairs(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        var actions = scn.GetLSCard("cannon").getBlueprint().getFireWeaponActions(scn.LS, scn.game(), scn.GetLSCard("cannon"), false, 0, scn.GetLSCard("cannon"), false, Filters.none, null, Filters.any, true);
        return actions == null ? 0 : actions.size();
    }

    @Test
    public void MediumRepeatingBlasterCannonDecipherErrataDoesNotTargetACharacterTogetherWithACreature() {
        assertEquals(1, pairs(cannon("3_77d")));
        assertEquals(2, pairs(cannon("3_77")));
    }

    @Test
    public void MediumRepeatingBlasterCannonDecipherErrataTargetsTwoCharacters() {
        var scn = cannon("3_77d");
        var site = scn.GetDSStartingLocation();
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSCard("bubo2");
        scn.MoveCardsToLocation(site, trooper2);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "two");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1))) {
            scn.LSChooseCard(scn.GetLSFiller(1));
        }
        assertTrue(scn.LSHasCardChoicesAvailable(trooper1, trooper2));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("bubo")));
        scn.LSChooseCards(trooper1, trooper2);
        scn.PassAllResponses();
        assertTrue(trooper1.isHit());
        assertTrue(trooper2.isHit());
    }
}
