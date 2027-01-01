package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** A Power Loss: original text (2021). */
public class Card_215_002_TextStates_Tests {
    @Test
    public void APowerLossOriginalText() {
        info("215_2o", "Printed", LocalDate.of(2021, 6, 22),
                "Deploy on Central Core. Leia may not modify Force drains. Once per game, opponent may stack up to two cards from hand face-down here. Allow The Ship To Leave: If you just won a battle at a Death Star site (or initiated a Force drain here), place a card stacked here in owner's Lost Pile. That Old Man Did It!: If you occupy this site and another Death Star site while no cards stacked here, power 'shut down' (place this card out of play; your movement between Death Star locations is free this turn).");
    }

    @Test
    public void APowerLossShutsDownPowerIsPlacedOutOfPlayAndMakesMovementFree() {
        var scn = scenario("L:loss=215_2o", "L:core=215_6o", "L:corridor=215_7o", "L:luke=1_19", "L:han=1_11", "D:beam=2_111", "D:x=1_194");
        var loss = scn.GetLSCard("loss");
        var core = scn.GetLSCard("core");
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(core, loss);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(luke);
        toPhase(scn, scn.LS, Phase.DEPLOY, 6);
        assertFalse(scn.game().getModifiersQuerying().isDeathStarPowerShutDown());
        scn.LSDeployCard(luke);
        scn.LSChooseCard(core);
        stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.game().getModifiersQuerying().isDeathStarPowerShutDown());
        assertEquals(Zone.OUT_OF_PLAY, loss.getZone());
        again(scn, scn.LS);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke));
        // Next turn the movement costs Force again
        toPhase(scn, scn.LS, Phase.MOVE, 0);
        assertFalse(scn.LSMoveAvailable(luke));
    }

    @Test
    public void APowerLossLeiaMayNotModifyForceDrainsAndDoesNotMoveFree() {
        for (String id : new String[]{"215_2o", "215_2"}) {
            var scn = scenario("L:loss=" + id, "L:core=215_6o", "L:corridor=215_7o", "L:leia=1_17", "D:x=1_194");
            var core = scn.GetLSCard("core");
            var leia = scn.GetLSCard("leia");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(core);
            scn.MoveLocationToTable(scn.GetLSCard("corridor"));
            scn.AttachCardsTo(core, scn.GetLSCard("loss"));
            scn.MoveCardsToLocation(site, leia);
            scn.ApplyAdHocModifier(new ForceDrainModifier(leia, site, 1, scn.LS));
            boolean original = id.endsWith("o");
            assertEquals(id, original ? 1 : 2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.LS), 0.001);
            scn.MoveCardsToLocation(core, leia);
            toPhase(scn, scn.LS, Phase.MOVE, 0);
            assertEquals(id, !original, scn.LSMoveAvailable(leia));
        }
    }

    @Test
    public void APowerLossDoesNotCancelPathOfLeastResistance() {
        for (String id : new String[]{"215_2o", "215_2"}) {
            var scn = scenario("L:loss=" + id, "L:core=215_6o", "L:path=5_62", "L:chamber=5_78", "L:luke=1_19", "D:x=1_194");
            var path = scn.GetLSCard("path");
            var luke = scn.GetLSCard("luke");
            var from = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("core"));
            scn.MoveLocationToTable(scn.GetLSCard("chamber"));
            scn.AttachCardsTo(scn.GetLSCard("core"), scn.GetLSCard("loss"));
            scn.MoveCardsToLocation(from, luke);
            scn.MoveCardsToLSHand(path);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(path);
            stepUntil(scn, () -> selectable(scn, scn.LS, luke) || selectable(scn, scn.LS, scn.GetLSCard("chamber")));
            if (selectable(scn, scn.LS, luke))
                scn.LSChooseCard(luke);
            if (selectable(scn, scn.LS, scn.GetLSCard("chamber")))
                scn.LSChooseCard(scn.GetLSCard("chamber"));
            stepUntil(scn, () -> zone(path).isCardPile());
            settle(scn);
            assertEquals(id, id.endsWith("o") ? scn.GetLSCard("chamber") : from, luke.getAtLocation());
        }
    }
}
