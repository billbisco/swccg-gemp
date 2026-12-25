package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Courage Of A Skywalker (V) (225_42): older texts.  */
public class Card_225_042_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("courage", id, "effect", "218_15", "luke", "1_19", "han", "1_11", "saber", "9_90", "anakins", "3_71", "blaster", "1_152"), cards("vader", "1_168", "tarkin", "1_179", "st", "1_194"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void CourageOfASkywalkerPrintedText() {
        var courage = start("225_42o").GetLSCard("courage");
        assertTextState(courage, "225_42", "Printed", LocalDate.of(2025, 8, 7));
        assertGameText("If a [Skywalker] Effect on table, destiny +2 when drawn for destiny. Take a lightsaber into hand from Force Pile; reshuffle. OR Retrieve Anakin's Lightsaber. OR Once per game, during a battle or duel involving a Skywalker and a Dark Jedi, make a just drawn destiny = 2.", courage);
    }

    private int destinyDrawn(boolean skywalkerEffect) {
        var scn = start("225_42o");
        var site = scn.GetDSStartingLocation();
        if (skywalkerEffect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tarkin"));
        ready(scn, LS, Phase.BATTLE, 3);
        scn.LSInitiateBattle(site);
        stepUntil(scn, scn::AwaitingLSWeaponsSegmentActions);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("courage"));
        stepUntil(scn, scn::IsReachedDamageSegment);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void CourageOfASkywalkerPrintedDestinyPlusTwoWithASkywalkerEffectOnTable() {
        assertEquals(2, destinyDrawn(false));
        assertEquals(2 + 2, destinyDrawn(true));
    }

    @Test
    public void CourageOfASkywalkerPrintedTakesALightsaberIntoHandFromForcePile() {
        var scn = start("225_42o");
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        ready(scn, LS, Phase.CONTROL, 3);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        scn.LSPlayCard(scn.GetLSCard("courage"), "Take a lightsaber into hand");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("saber")));
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("saber"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("courage"));
    }

    @Test
    public void CourageOfASkywalkerPrintedRetrievesAnakinsLightsaber() {
        var scn = start("225_42o");
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("anakins"), scn.GetLSCard("saber"));
        ready(scn, LS, Phase.CONTROL, 3);
        scn.LSPlayCard(scn.GetLSCard("courage"), "Retrieve Anakin's Lightsaber");
        for (int i = 0; i < 20 && scn.GetLSLostPile().contains(scn.GetLSCard("anakins")); i++) {
            if (mayChoose(scn, LS, scn.GetLSCard("anakins"))) scn.LSChooseCard(scn.GetLSCard("anakins"));
            else step(scn);
        }
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("anakins")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("saber")));
    }

    private boolean setsDestinyToTwo(String id, String enemy) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(enemy), scn.GetDSCard("st"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        if (!offeredBefore(scn, LS, scn.GetLSCard("courage"), "Set destiny to 2", scn::IsReachedDamageSegment)) return false;
        scn.LSPlayCard(scn.GetLSCard("courage"), "Set destiny to 2");
        stepUntil(scn, scn::IsReachedDamageSegment);
        assertEquals(2, scn.GetDSTotalDestiny()); // reset, so Vader's +1 is gone
        return true;
    }

    @Test
    public void CourageOfASkywalkerPrintedMakesDestinyTwoOnlyWithADarkJedi() {
        assertTrue(setsDestinyToTwo("225_42o", "vader"));
        assertFalse(setsDestinyToTwo("225_42o", "tarkin"));
    }

    @Test
    public void CourageOfASkywalkerPrintedDoesNotAddBattleDestiny() {
        var scn = start("225_42o");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        ready(scn, LS, Phase.BATTLE, 3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("courage"), "battle destiny"));
    }
}
