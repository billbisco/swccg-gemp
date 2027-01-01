package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ominous Rumors (V) (223_19): older texts. 223_19o1 is the Players Committee errata E1. */
public class Card_223_019_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("luke", "1_19", "kensaric", "8_7", "han", "1_11"), cards("rumors", id, "bunker", "8_160", "shield", "9_124", "patrol", "8_128", "tarkin", "1_179", "st", "1_194", "dsii", "9_146", "other", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        return scn;
    }

    @Test
    public void OminousRumorsOlderTexts() {
        var o = start("223_19o").GetDSCard("rumors");
        assertTextState(o, "223_19", "Printed", LocalDate.of(2024, 7, 20));
        assertGameText("Deploy on Bunker; may immediately take any one [Endor] or [Death Star II] card into hand from Force Pile; reshuffle. While an Imperial leader here, your total Force generation is +1. If opponent controls Bunker, place Effect in Used Pile. [Immune to Alter.]", o);
        var e1 = start("223_19o1").GetDSCard("rumors");
        assertTextState(e1, "223_19", "PC-E1", LocalDate.of(2024, 12, 29));
        assertGameText("Deploy on Bunker; may immediately take any one [Endor] or [Death Star II] card into hand from Force Pile; reshuffle. While an Imperial leader here, your total Force generation is +1. Perimeter Patrol is suspended. If opponent controls Bunker, place Effect in Used Pile. [Immune to Alter.]", e1);
    }

    @Test
    public void OminousRumorsOlderTextsTakeAnEndorOrDeathStarIICardFromForcePile() {
        for (String id : List.of("223_19o", "223_19o1")) {
            var scn = start(id);
            var rumors = scn.GetDSCard("rumors");
            scn.MoveCardsToDSHand(rumors);
            ready(scn, DS, Phase.DEPLOY, 3);
            scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("shield"), scn.GetDSCard("dsii"), scn.GetDSCard("other"));
            scn.DSDeployCard(rumors);
            if (mayChoose(scn, DS, scn.GetDSCard("bunker"))) scn.DSChooseCard(scn.GetDSCard("bunker"));
            useWhenOffered(scn, DS, rumors, "Take card into hand from Force Pile");
            for (int i = 0; i < 10 && !mayChoose(scn, DS, scn.GetDSCard("dsii")); i++) step(scn);
            assertTrue(mayChoose(scn, DS, scn.GetDSCard("shield")));
            assertFalse(mayChoose(scn, DS, scn.GetDSCard("other")));
            scn.DSChooseCard(scn.GetDSCard("dsii"));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard("dsii"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), rumors));
        }
    }

    @Test
    public void OminousRumorsOlderTextsAddOneToForceGenerationWhileImperialLeaderHere() {
        var scn = start("223_19o");
        var query = scn.game().getModifiersQuerying();
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("st"));
        float before = query.getTotalForceGeneration(scn.gameState(), DS);
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("tarkin"));
        assertEquals(before + 1, query.getTotalForceGeneration(scn.gameState(), DS), 0);
    }

    @Test
    public void OminousRumorsOlderTextsGoToUsedPileWhenOpponentControlsBunker() {
        for (String id : List.of("223_19o", "223_19o1", "223_19")) {
            var scn = start(id);
            scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("223_19"), scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors")));
        }
    }

    @Test
    public void OminousRumorsErrataOneSuspendsPerimeterPatrolAndDoesNotCancelKensaric() {
        for (String id : List.of("223_19o", "223_19o1")) {
            var scn = start(id);
            scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"), scn.GetDSCard("patrol"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kensaric"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id.equals("223_19o1"), scn.GetDSCard("patrol").isSuspended());
            assertFalse(scn.GetLSCard("kensaric").isGameTextCanceled());
        }
    }
}
