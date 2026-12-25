package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Anakin's Lightsaber (3_71o; docs/legacy-versions.md "Text states").
 * As printed it targets only characters (no creatures), hit if total destiny > ability (FireWeaponActionBuilder.
 * characterDefenseValueIsAbility). "Any Skywalker" is your own (weapons deploy only on your characters).
 */
public class Card_3_071_TextStates_Tests extends TextStateTestBase {
    @Test
    public void AnakinsLightsaberPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_71o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_71", "Printed",
                "Deploy on any Skywalker with ability > 3 (for free), and you may then use as follows: Add 1 to Force drain where present. OR Target a character for free. Draw two destiny. Character hit, and its forfeit = 0, if total destiny > ability.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Luke swings Anakin's Lightsaber at Boba Fett (ability 2, armor 5): total destiny 4. */
    private static VirtualTableScenario swing(String id) {
        var scn = ground(Map.of("luke", "3_3", "saber", id), Map.of("boba", "105_4", "bubo", "6_138"));
        var site = scn.GetDSStartingLocation();
        var boba = scn.GetDSCard("boba");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), boba, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(2);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(boba);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void AnakinsLightsaberPrintedHitsByAbility() {
        var printed = swing("3_71o");
        assertTrue(printed.GetDSCard("boba").isHit());
        assertEquals(0, printed.GetForfeit(printed.GetDSCard("boba")));
        assertFalse(swing("3_71").GetDSCard("boba").isHit());
    }

    @Test
    public void AnakinsLightsaberPrintedAddsOneToForceDrain() {
        var scn = ground(Map.of("luke", "3_3", "saber", "3_71o"), Map.of());
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("saber"), "Add 1 to Force drain")));
    }
}
