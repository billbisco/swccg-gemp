package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_021_Tests {
    private static final StartingSetup LSOutside = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("base", "7_136");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("restore", "208_17");
                    put("yavin", "1_135");
                    put("naboo", "12_78");
                    put("alternatives", "2_44");
                    put("wait", "3_44");
                    put("xwing", "1_146");
                    put("fighter", "14_58");
                }},
                new HashMap<>()
                {{
                    put("telemetry", "223_21");
                    put("telemetry2", "223_21");
                    put("droid", "3_90");
                    put("sith", "11_64");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("dagobah", "4_157");
                    put("bespin", "5_164");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                LSOutside,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ProbeTelemetryStatsAndKeywordsAreCorrect() {
        /**
         * Title: Probe Telemetry
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used Interrupt
         * Uniqueness: Unrestricted
         * Destiny: 4
         * Lore: Probe droids use electromagnetic, seismic, acoustic, olfactory and optical sensors. They report their findings using an omnisignal unicode.
         * Game Text: If Systems Will Slip Through Your Fingers on table, may reveal from hand and place face down
         *              under a system to 'probe' there. ▲ a probe droid. OR Cancel Alternatives To Fighting or It
         *              Can Wait. OR Subtract 3 from an attempt to 'liberate' a system.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("telemetry").getBlueprint();

        assertEquals("Probe Telemetry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PutHiddenBaseOnTable(VirtualTableScenario scn, boolean flipped) {
    var base = scn.GetLSCard("base");
    scn.MoveCardsToLSSideOfTable(base);
    if (flipped)
    scn.gameState().flipCard(scn.game(), base, true);
    }

    @Test
    public void ProbeTelemetryProbesSystemFromHandWhileSystemsWillSlipThroughYourFingersIsOnTable() {
        var scn = GetScenario();

        var telemetry = scn.GetDSCard("telemetry");
        var telemetry2 = scn.GetDSCard("telemetry2");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        PutHiddenBaseOnTable(scn, true);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(telemetry, telemetry2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(telemetry, "'Probe' a system");
        scn.DSChooseCard(bespin);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(bespin, telemetry));
        assertTrue(telemetry.isProbeCard());
        //the only system already has a 'probe' card
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(telemetry2, "'Probe' a system"));
    }

    @Test
    public void ProbeTelemetryDoesNotProbeWhileHiddenBaseSideIsUp() {
        var scn = GetScenario();

        var telemetry = scn.GetDSCard("telemetry");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        PutHiddenBaseOnTable(scn, false);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(telemetry);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(telemetry, "'Probe' a system"));
    }

    @Test
    public void ProbeTelemetryTakesProbeDroidIntoHand() {
        var scn = GetScenario();

        var telemetry = scn.GetDSCard("telemetry");
        var droid = scn.GetDSCard("droid");
        var sith = scn.GetDSCard("sith");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToDSHand(telemetry);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(droid, sith, trooper);
        scn.DSPlayCard(telemetry);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, droid);
        assertInZone(Zone.TOP_OF_USED_PILE, telemetry);
    }

    @Test
    public void ProbeTelemetryCancelsAlternativesToFighting() {
        var scn = GetScenario();

        var alternatives = scn.GetLSCard("alternatives");
        var xwing = scn.GetLSCard("xwing");
        var telemetry = scn.GetDSCard("telemetry");
        var tie = scn.GetDSCard("tie");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, xwing, tie);
        scn.MoveCardsToDSHand(telemetry);
        scn.MoveCardsToLSHand(alternatives);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bespin);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(alternatives);
        scn.PassForceUseResponses();
        scn.DSPlayCard(telemetry);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(xwing));
        assertInZone(Zone.TOP_OF_LOST_PILE, alternatives);
    }

    @Test
    public void ProbeTelemetryCancelsItCanWait() {
        var scn = GetScenario();

        var wait = scn.GetLSCard("wait");
        var telemetry = scn.GetDSCard("telemetry");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(telemetry, trooper);
        scn.MoveCardsToLSHand(wait);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(marketplace);
        scn.PassForceUseResponses();
        scn.PassResponses("PLAY");
        scn.LSPlayCard(wait);
        scn.PassForceUseResponses();
        scn.DSPlayCard(telemetry);
        scn.PassAllResponses();
        assertAtLocation(marketplace, trooper);
        assertInZone(Zone.TOP_OF_LOST_PILE, wait);
    }

    private void DrawSixToLiberateNaboo(VirtualTableScenario scn) {
    var naboo = scn.GetLSCard("naboo");
    scn.MoveLocationToTable(naboo);
    scn.MoveCardsToLSSideOfTable(scn.GetLSCard("restore"));
    scn.MoveCardsToLocation(naboo, scn.GetLSCard("xwing"));
    scn.MoveCardsToDSHand(scn.GetDSCard("telemetry"));
    scn.DSActivateForceCheat(3);
    scn.SkipToLSTurn(Phase.CONTROL);
    scn.PrepareLSDestiny(6);
    scn.LSForceDrainAt(naboo);
    scn.DSPass();
    scn.LSUseCardAction(scn.GetLSCard("restore"));
    scn.PassDestinyDrawResponses();
    scn.PassResponses("DRAWING_DESTINY_COMPLETE");
    scn.DSExpectDecision("Calculating");
    }

    @Test
    public void ProbeTelemetrySubtractsThreeFromAttemptToLiberateSystem() {
        var scn = GetScenario();

        var naboo = scn.GetLSCard("naboo");
        var telemetry = scn.GetDSCard("telemetry");

        scn.StartGame();

        DrawSixToLiberateNaboo(scn);
        scn.DSPlayCard(telemetry);
        scn.PassAllResponses();
        //the Force drain itself
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(Filters.liberated_system.accepts(scn.game(), naboo));
        assertInZone(Zone.USED_PILE, telemetry);
    }

    @Test
    public void ProbeTelemetryMayBeDeclinedDuringAttemptToLiberateSystem() {
        var scn = GetScenario();

        var naboo = scn.GetLSCard("naboo");
        var telemetry = scn.GetDSCard("telemetry");

        scn.StartGame();

        DrawSixToLiberateNaboo(scn);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(Filters.liberated_system.accepts(scn.game(), naboo));
    }
}
