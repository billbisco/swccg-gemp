package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 215_14 against the current card. */
public class Card_215_014_TextStates_Tests {
    @Test
    public void KashyyykKachirhoPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "215_14o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "215_14", "Printed", LocalDate.of(2021, 6, 23),
                null);
        assertEquals("Once per turn, if you occupy with a Wookiee, may [download] a Kashyyyk location.", card.getLocationLightSideGameText());
        assertEquals("Total ability of 6 or more required for you to draw battle destiny here.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void KashyyykKachirhoPrintedNeedsAbilitySixForDarkBattleDestiny() {
        for (String id : new String[]{"215_14o", "215_14"}) {
            for (boolean six : new boolean[]{false, true}) {
                var scn = started(cards("kachirho", id, "luke", "1_19"), cards("kylo", "204_43", "trooper", "1_194"));
                var kachirho = scn.GetLSCard("kachirho");
                scn.MoveLocationToTable(kachirho);
                scn.MoveCardsToLocation(kachirho, scn.GetDSCard("kylo"), scn.GetLSCard("luke"));
                if (six)
                    scn.MoveCardsToLocation(kachirho, scn.GetDSCard("trooper"));
                battle(scn, DS, kachirho);
                scn.SkipToPowerSegment();
                assertEquals(six || id.equals("215_14") ? 1 : 0, scn.GetDSBattleDestinyCount());
                assertEquals(1, scn.GetLSBattleDestinyCount());
            }
        }
    }

    @Test
    public void KashyyykKachirhoPrintedDoesNotRaiseDeployCosts() {
        for (String id : new String[]{"215_14o", "215_14"}) {
            var scn = started(cards("kachirho", id), cards("kylo", "204_43"));
            scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
            scn.MoveCardsToHand(scn.GetDSCard("kylo"));
            ready(scn, DS, 8, Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("kylo"));
            choose(scn, DS, scn.GetLSCard("kachirho"));
            settle(scn);
            assertEquals(force - (id.equals("215_14o") ? 5 : 6), scn.GetDSForcePileCount());
        }
    }
}
