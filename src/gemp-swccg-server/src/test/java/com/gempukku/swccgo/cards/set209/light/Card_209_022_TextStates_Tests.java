package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Rescue In The Clouds (V) as first printed (209_22o): takes one of the top 3 cards of Reserve Deck, and cancels a
 * destiny at a system or mobile location, such as a Death Star site.
 */
public class Card_209_022_TextStates_Tests {
    private static VirtualTableScenario withRescue(String rescue) {
        var scn = start("rescue=" + rescue + " leia=1_17 trooper=1_28 pilot=1_27 han=1_11 luke=1_19", "vader=1_168 saber=1_324 corridor=5_171 core=1_283 cantina=1_290");
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        return scn;
    }

    @Test
    public void RescueInTheCloudsPrintedTextTakesOneOfTheTopThreeCardsOfReserveDeck() {
        //test1: the top 3 cards, not the 4th; test2: the chosen card is in hand
        var scn = withRescue("209_22o");
        assertState(scn.GetLSCard("rescue").getBlueprint(), "209_22", "Printed", LocalDate.of(2018, 7, 6), "USED: Peek at the top 3 cards of your Reserve Deck and take one into hand; reshuffle. OR Cancel a just drawn destiny targeting the ability or defense value of your non-Undercover character of ability < 5 at a system or mobile location. LOST: Cancel Close Call.");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetLSCard("pilot"), scn.GetLSCard("han"));
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("rescue"), "Peek");
        for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetLSCard("han")); i++)
            step(scn);
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("pilot"))); //test1
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("trooper")));
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("han")); //test2
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("rescue"));
    }

    private static boolean cancelsWeaponDestinyAt(String rescue, String location) {
        var scn = withRescue(rescue);
        var site = scn.GetDSCard(location);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("rescue"), "Cancel destiny")) {
                scn.LSPlayCard(scn.GetLSCard("rescue"), "Cancel destiny");
                for (int j = 0; j < 40 && !scn.AwaitingLSWeaponsSegmentActions(); j++)
                    step(scn);
                assertFalse(scn.GetLSCard("leia").isHit());
                return true;
            }
            step(scn);
        }
        return false;
    }

    @Test
    public void RescueInTheCloudsPrintedTextCancelsDestinyAtAMobileLocation() {
        //Death Star and Cloud City sites are mobile, Tatooine sites are not; the current card names Bespin locations
        assertTrue(cancelsWeaponDestinyAt("209_22o", "core"));
        assertTrue(cancelsWeaponDestinyAt("209_22o", "corridor"));
        assertFalse(cancelsWeaponDestinyAt("209_22o", "cantina"));
        assertFalse(cancelsWeaponDestinyAt("209_22", "core"));
        assertTrue(cancelsWeaponDestinyAt("209_22", "corridor"));
    }
}
