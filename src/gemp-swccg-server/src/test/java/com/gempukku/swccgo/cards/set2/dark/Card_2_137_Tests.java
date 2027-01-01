package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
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

public class Card_2_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("momaw", "1_20");
                    put("kesselrun", "1_52");
                    put("kessel", "1_126");
                    put("falcon", "1_143");
                    put("rebel", "1_28");
                    put("corridor", "5_82");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                    put("card", "2_137");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OotaGootaSoloStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Oo-ta Goo-ta, Solo?", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private void transport(VirtualTableScenario scn, int force) {
        var lsite = scn.GetLSStartingLocation();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var momaw = scn.GetLSCard("momaw");
        var rebel = scn.GetLSCard("rebel");
        var dsite = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var nabrun = scn.GetLSCard("nabrun");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, han, luke, momaw, rebel);
        scn.MoveCardsToLocation(dsite, trooper, trooper2);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(force);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(lsite);
        scn.LSChooseCard(dsite);
        scn.LSChooseCards(han, luke, momaw);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
    }

    @Test
    public void OotaGootaSoloCapturesTransportedRebelsAndLosesNabrunLeidsForTwoForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var nabrun = scn.GetLSCard("nabrun");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var dsite = scn.GetDSStartingLocation();
        var momaw = scn.GetLSCard("momaw");
        var luke = scn.GetLSCard("luke");

        transport(scn, 2);
        scn.PassCardPlayResponses();
        scn.PassResponses("Optional responses");
        scn.DSPlayCard(card, "capture");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, nabrun);
        assertEquals(0, scn.GetDSForcePileCount());
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertAtLocation(dsite, momaw);
        assertFalse(momaw.isCaptive());
        assertTrue(han.isCaptive());
        assertTrue(luke.isCaptive());
    }

    @Test
    public void OotaGootaSoloNotPlayableOnATransportWithOnlyOneForce() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var han = scn.GetLSCard("han");

        transport(scn, 1);
        scn.PassCardPlayResponses();
        scn.PassResponses("Optional responses");
        assertAtLocation(dsite, han);
    }

    private void deployHan(VirtualTableScenario scn) {
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var han = scn.GetLSCard("han");
        var card = scn.GetDSCard("card");
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, rebel);
        scn.MoveCardsToLSHand(han);
        scn.MoveCardsToDSHand(card);
        scn.MoveLocationToTable(corridor);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(han);
        scn.LSChooseCard(lsite);
        scn.PassForceUseResponses();
    }

    @Test
    public void OotaGootaSoloPreventsJustDeployedSmugglerFromMovingThisTurn() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");

        deployHan(scn);
        scn.DSPlayCard(card, "Prevent");
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(rebel));
        assertFalse(scn.LSMoveAvailable(han));
    }

    @Test
    public void OotaGootaSoloDecliningLeavesTheSmugglerFreeToMove() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");

        deployHan(scn);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(han));
    }

    private void playKesselRun(VirtualTableScenario scn) {
        var kessel = scn.GetLSCard("kessel");
        var bespin = scn.GetLSCard("bespin");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var kesselrun = scn.GetLSCard("kesselrun");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLSHand(kesselrun);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(kesselrun);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
    }

    @Test
    public void OotaGootaSoloCancelsKesselRunBeingPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var kesselrun = scn.GetLSCard("kesselrun");

        playKesselRun(scn);
        scn.DSPlayCard(card, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, kesselrun);
        assertInZone(Zone.USED_PILE, card);
    }

    @Test
    public void OotaGootaSoloCancelsKesselRunOnTable() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var kesselrun = scn.GetLSCard("kesselrun");
        var card = scn.GetDSCard("card");

        playKesselRun(scn);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, kesselrun));
        scn.DSPlayCard(card, "Cancel");
        scn.DSChooseCard(kesselrun);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, kesselrun);
    }
}
