package com.gempukku.swccgo.game;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** The cards of a snapshot share empty collections; those of a game never do. */
public class SnapshotCardsTests {
    @Test
    public void ACardTakenBackFromASnapshotCanBeUsedAsBefore() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("luke", "1_19", "rifle", "1_153", "second", "1_152")), new HashMap<>(), 10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);

        //test1: a snapshot without weapons; what is attached later is not in it
        PhysicalCard without = new SnapshotData().getDataForSnapshot((PhysicalCard) luke);
        scn.AttachCardsTo(luke, rifle);
        assertTrue(without.getCardsAttached().isEmpty());

        //test2: a snapshot with the weapon has a copy of it
        PhysicalCard with = new SnapshotData().getDataForSnapshot((PhysicalCard) luke);
        assertEquals(1, with.getCardsAttached().size());
        assertSame(with, with.getCardsAttached().get(0).getAttachedTo());
        assertEquals(rifle.getPermanentCardId(), with.getCardsAttached().get(0).getPermanentCardId());

        //test3: after going back to a step without weapons a weapon can be attached again
        scn.gameState().removeCardsFromZone(List.of(rifle));
        scn.gameState().addCardToZone(rifle, com.gempukku.swccgo.common.Zone.HAND, scn.LS);
        var game = (DefaultSwccgGame) scn.game();
        game.takeSnapshot("without weapons");
        var step = game.getSnapshots().get(game.getSnapshots().size() - 1);
        scn.userFeedback().getUsersPendingDecision().stream().toList().forEach(scn.userFeedback()::participantDecided);
        game.requestRestoreSnapshot(step.getId());
        game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(luke.getCardsAttached().isEmpty());
        scn.AttachCardsTo(luke, rifle);
        assertEquals(List.of(rifle), luke.getCardsAttached());
    }
}
