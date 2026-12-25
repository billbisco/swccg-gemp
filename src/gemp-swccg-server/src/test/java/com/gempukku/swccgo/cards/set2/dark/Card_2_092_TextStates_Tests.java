package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Imperial Squad Leader (2_92o; docs/legacy-versions.md "Text states").
 * As printed his own forfeit is +1 too ("your troopers at same site"), and Imperial Trooper Guards may move only with him
 * (at normal use of the Force), not on their own; Guards may also be part of the 'squad' that moves for 1 Force.
 */
public class Card_2_092_TextStates_Tests extends TextStateTestBase {
    @Test
    public void ImperialSquadLeaderPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_92o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_92", "Printed",
                "When moving with a 'squad' of exactly three troopers, all four move for 1 Force. Your troopers at same site are forfeit +1. Imperial Trooper Guards may move with Imperial Squad Leader (at normal use of the Force).",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    private static VirtualTableScenario squad(String id) {
        var scn = ground(Map.of("plaza", "5_84"), Map.of("leader", id, "guard", "1_181", "guard2", "1_181"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        return scn;
    }

    @Test
    public void ImperialSquadLeaderPrintedAddsOneToHisOwnForfeitToo() {
        for (String id : List.of("2_92o", "2_92")) {
            var scn = squad(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("leader"), scn.GetDSFiller(1));
            assertEquals(id.equals("2_92o") ? 4 : 3, scn.GetForfeit(scn.GetDSCard("leader")));
            assertEquals(3, scn.GetForfeit(scn.GetDSFiller(1)));
        }
    }

    @Test
    public void ImperialSquadLeaderPrintedLetsGuardsMoveOnlyWithHim() {
        var scn = squad("2_92o");
        var walkway = scn.GetLSStartingLocation();
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");
        var guard = scn.GetDSCard("guard");
        var guard2 = scn.GetDSCard("guard2");
        scn.MoveCardsToLocation(walkway, leader, guard, guard2);
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(guard));
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(leader, plaza);
        assertTrue(passResponsesUntil(scn, () -> darkMay(scn, leader, "Guards with him")));
        scn.DSUseCardAction(leader, "Guards with him");
        scn.DSChooseCards(guard);
        scn.PassAllResponses();
        assertAtLocation(plaza, leader, guard);
        assertAtLocation(walkway, guard2);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ImperialSquadLeaderLetsGuardsMoveOnTheirOwn() {
        var scn = squad("2_92");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("leader"), scn.GetDSCard("guard"));
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("guard")));
    }

    @Test
    public void ImperialSquadLeaderPrintedSquadMayIncludeGuardsForOneForce() {
        var scn = squad("2_92o");
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leader, scn.GetDSCard("guard"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(leader, plaza);
        assertTrue(passResponsesUntil(scn, () -> darkMay(scn, leader, "squad")));
        scn.DSUseCardAction(leader, "squad");
        scn.DSChooseCards(scn.GetDSCard("guard"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
        assertAtLocation(plaza, leader, scn.GetDSCard("guard"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
