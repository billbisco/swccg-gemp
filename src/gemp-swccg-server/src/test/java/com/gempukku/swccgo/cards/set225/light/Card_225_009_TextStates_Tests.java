package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** My Sister Has It: the first published text (225_9o) against today's card (225_9). */
public class Card_225_009_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario battle(String id, String light) {
        var scn = table(cards("sister=" + id, "leia=1_17", "luke=1_19"), cards("guri=10_41", "storm=1_194"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("guri"), scn.GetDSCard("storm"), scn.GetLSCard(light));
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        return scn;
    }

    @Test
    public void MySisterHasItOriginalText() {
        var card = identity("225_9o", "Printed", "During battle involving Rebel Leia, the number of battle destiny draws may not be limited. OR Subtract 1 from a just drawn Force Lightning or 'choke' destiny (unless targeting an Undercover spy). OR If a [Skywalker] Effect on table, [upload] Chief Chirpa's Hut or Guest Quarters.",
                Icon.INTERRUPT, Icon.SKYWALKER, Icon.VIRTUAL_SET_25);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(CardSubtype.USED_OR_LOST, LIBRARY.getSwccgoCardBlueprint("225_9").getCardSubtype());
    }

    @Test
    public void MySisterHasItOriginalStopsLimitsOnBattleDestinyDrawsWithRebelLeia() {
        //test1: Guri limits the Light Side to one; test2: no longer; test3: Used
        var scn = battle("225_9o", "leia");
        assertEquals(1, scn.GetLSBattleDestinyLimit()); //test1
        scn.LSPlayCard(scn.GetLSCard("sister"), "Prevent number of draws being limited");
        scn.PassAllResponses();
        assertTrue(scn.GetLSBattleDestinyLimit() > 1); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("sister")); //test3
    }

    @Test
    public void MySisterHasItOriginalNeedsLeiaAndDoesNotCancelImmunityToAttrition() {
        var scn = battle("225_9o", "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sister")));
        scn = battle("225_9o", "leia");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sister"), "Cancel all immunity"));
        scn = battle("225_9", "leia");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sister"), "Cancel all immunity"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sister"), "Prevent number"));
    }
}
