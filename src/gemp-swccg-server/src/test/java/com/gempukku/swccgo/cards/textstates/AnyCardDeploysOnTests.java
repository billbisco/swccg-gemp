package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * "Deploy on any ..." and "target a ...", without "your" (docs/legacy-versions.md, "Any"): weapons and devices still
 * deploy only on your own cards, by rule; Effects follow their game text, so either player's card is meant.
 */
public class AnyCardDeploysOnTests extends TextStateTestBase {

    // ---------------------------------------------------------------- devices: your own only

    /** The device may not deploy on opponent's starship or vehicle alone, and only on your own beside it. */
    private static void assertOwnOnly(boolean dark, String deviceId, String targetId, String opponentsLocation) {
        // Both sides have a card of the kind the device names: the second one is Dark Side's or Light Side's by stealing
        var ds = Map.of("device", deviceId, "own", targetId, "stolen", targetId, "place", opponentsLocation);
        var scn = dark ? ground(Map.of(), ds) : ground(ds, Map.of());
        var device = dark ? scn.GetDSCard("device") : scn.GetLSCard("device");
        var own = dark ? scn.GetDSCard("own") : scn.GetLSCard("own");
        var stolen = dark ? scn.GetDSCard("stolen") : scn.GetLSCard("stolen");
        var place = dark ? scn.GetDSCard("place") : scn.GetLSCard("place");
        scn.StartGame();
        scn.MoveLocationToTable(place);
        scn.MoveCardsToLocation(place, stolen);
        stolen.setOwner(dark ? scn.LS : scn.DS);
        scn.MoveCardsToHand(device);
        if (dark) scn.SkipToPhase(Phase.DEPLOY);
        else scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(deviceId, dark ? scn.DSDeployAvailable(device) : scn.LSDeployAvailable(device));

        scn.MoveCardsToLocation(place, own);
        if (dark) scn.SkipToDSTurn(Phase.DEPLOY);
        else scn.SkipToLSTurn(Phase.DEPLOY);
        if (dark) scn.DSActivateForceCheat(4);
        if (dark) scn.DSDeployCard(device);
        else scn.LSDeployCard(device);
        assertTrue(deviceId, dark ? scn.DSHasCardChoiceAvailable(own) : scn.LSHasCardChoiceAvailable(own));
        assertFalse(deviceId, dark ? scn.DSHasCardChoiceAvailable(stolen) : scn.LSHasCardChoiceAvailable(stolen));
    }

    @Test
    public void ElectroRangefinderVDeploysOnYourOwnAtAtOnly() {
        assertOwnOnly(true, "223_11", "3_157", "3_148");
    }

    @Test
    public void DeflectorShieldGeneratorsVPrintedDeploysOnYourOwnStarDestroyerOnly() {
        assertOwnOnly(true, "1104_36o", "1_302", "1_289");
    }

    // ---------------------------------------------------------------- Effects: either player's

    /** Plays the Effect beside one character of each player and returns the scenario at the choice of the character. */
    private static VirtualTableScenario effect(String id, boolean dark, String option) {
        var cards = Map.of("effect", id);
        var scn = dark ? ground(Map.of("rebel", "1_28"), Map.of("effect", id, "trooper", "1_194"))
                : ground(Map.of("effect", id, "rebel", "1_28"), Map.of("trooper", "1_194"));
        var effect = dark ? scn.GetDSCard("effect") : scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.MoveCardsToHand(effect);
        if (dark) scn.SkipToPhase(Phase.DEPLOY);
        else scn.SkipToLSTurn(Phase.DEPLOY);
        if (dark) scn.DSPlayCard(effect, option);
        else scn.LSPlayCard(effect, option);
        return scn;
    }

    private static boolean mayChoose(VirtualTableScenario scn, boolean dark, PhysicalCardImpl card) {
        return dark ? scn.DSHasCardChoiceAvailable(card) : scn.LSHasCardChoiceAvailable(card);
    }

    @Test
    public void MercSunletAndSwillaCoreyPrintedDeployOnOpponentsNonThiefToo() {
        for (String id : new String[]{"2_36", "2_36o", "2_126", "2_126o", "2_126d"}) {
            boolean dark = id.startsWith("2_126");
            boolean printed = id.endsWith("o") || id.endsWith("d");
            var scn = effect(id, dark, "Deploy on non-thief");
            var opponents = dark ? scn.GetLSCard("rebel") : scn.GetDSCard("trooper");
            var own = dark ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel");
            assertTrue(id, mayChoose(scn, dark, own));
            assertEquals(id, printed, mayChoose(scn, dark, opponents));
            if (printed) {
                if (dark) scn.DSChooseCard(opponents);
                else scn.LSChooseCard(opponents);
                scn.PassAllResponses();
                assertTrue(id, Filters.thief.accepts(scn.game(), opponents));
                assertFalse(id, Filters.thief.accepts(scn.game(), own));
            }
        }
    }

    @Test
    public void SolomahalPrintedDeploysOnOpponentsWarriorToo() {
        for (String id : new String[]{"2_38", "2_38o"}) {
            var scn = effect(id, false, "Deploy on warrior");
            assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
            assertEquals(id, id.equals("2_38o"), scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
            if (id.equals("2_38o")) {
                scn.LSChooseCard(scn.GetDSCard("trooper"));
                scn.PassAllResponses();
                assertTrue(Filters.scout.accepts(scn.game(), scn.GetDSCard("trooper")));
            }
        }
    }

    @Test
    public void RycarsRunTargetsEitherPlayersStarfighter() {
        var scn = ground(Map.of("run", "4_36", "kessel", "1_126", "bigOne", "4_82", "ywing", "1_147"), Map.of("tie", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("bigOne"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ywing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("run"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("run"));
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("bigOne")))
            scn.LSChooseCard(scn.GetLSCard("bigOne"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("ywing")));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bigOne"), scn.GetLSCard("run")));
    }

    @Test
    public void ThiefEffectOnOpponentsCharacterGivesYouNoTheft() {
        for (String id : new String[]{"2_126o", "2_126d"}) {
            for (boolean own : new boolean[]{true, false}) {
                var scn = ground(Map.of("rebel", "1_28", "gear", "3_30", "luke", "1_19"), Map.of("effect", id, "trooper", "1_194"));
                var thief = own ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
                scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("gear"));
                scn.AttachCardsTo(thief, scn.GetDSCard("effect"));
                scn.GetDSCard("effect").setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_1);
                scn.SkipToPhase(Phase.CONTROL);
                assertEquals(id, own, scn.DSCardActionAvailable(scn.GetDSCard("effect"), "Steal device"));
            }
        }
    }
}
