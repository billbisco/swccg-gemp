package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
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
 * Text states of I Thought They Smelled Bad On The Outside (3_43o; docs/legacy-versions.md "Text states").
 * As printed it protects any "one character at same site", also one aboard a vehicle or an opponent's character (the errata:
 * "present").
 */
public class Card_3_043_TextStates_Tests extends TextStateTestBase {
    @Test
    public void IThoughtTheySmelledBadOnTheOutsidePrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_43o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_43", "Printed",
                "Sacrifice (lose) one of your creature vehicles to cause one character at same site to be immune to Exposure, Ice Storm, Frostbite or Gravel Storm this turn. (Two characters are immune if sacrificing a Ronto.) OR Double Tzizvvt's power until he moves.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(7, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** A Tauntaun is with a Rebel Trooper aboard an enclosed Snowspeeder and a Stormtrooper. */
    private static VirtualTableScenario tauntaun(String id) {
        var scn = ground(Map.of("smelled", id, "tauntaun", "3_70", "speeder", "3_69"), Map.of());
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("tauntaun"), scn.GetLSCard("speeder"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSFiller(2));
        scn.MoveCardsToLSHand(scn.GetLSCard("smelled"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("smelled"), "Sacrifice");
        scn.LSChooseCard(scn.GetLSCard("tauntaun"));
        return scn;
    }

    @Test
    public void IThoughtTheySmelledBadPrintedProtectsAnyCharacterAtSameSite() {
        var scn = tauntaun("3_43o");
        var aboard = scn.GetLSFiller(2);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSFiller(1), aboard, scn.GetDSFiller(1)));
        scn.LSChooseCard(aboard);
        scn.PassAllResponses();
        assertTrue(lost(scn.GetLSCard("tauntaun")));
        for (String title : List.of(Title.Exposure, Title.Ice_Storm, Title.Frostbite, Title.Gravel_Storm)) {
            assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), aboard, title));
            assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSFiller(1), title));
        }
    }

    @Test
    public void IThoughtTheySmelledBadProtectsYourCharacterPresent() {
        var scn = tauntaun("3_43");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1)));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSFiller(2), scn.GetDSFiller(1)));
    }
}
