package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * There's Nothing For Me Here Now (theres-nothing-for-me-here-now), Plays, 3 points, Light Side.
 * Catalog wording: "Your Luke takes part in a battle while he has the power bonus from your Owen Lars or Beru Lars lost during an opponent's turn."
 * Owen Lars (1_22) is at Tatooine: Lars' Moisture Farm (1_294) with Dark's Darth Vader (1_168); Luke Skywalker (1_19)
 * faces a Stormtrooper (1_194) at Dark's site. Dark battles at the farm and Light forfeits Owen: lost during the
 * opponent's turn, he makes Luke power +3. Dark then battles Luke, who takes part with the bonus.
 * Near miss: Light battles at the farm in its own turn and forfeits Owen there (no bonus), then battles with Luke.
 */
public class Achievement_theres_nothing_for_me_here_now_Tests {
    private static final String ID = "theres-nothing-for-me-here-now";

    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(Map.of("owen", "1_22", "luke", "1_19"),
                Map.of("vader", "1_168", "stormtrooper", "1_194", "farm", "1_294"));
        scn.StartGame();
        var farm = scn.GetDSCard("farm");
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("owen"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        return scn;
    }

    /** At the farm Vader 6 beats Owen's 1: Light owes 5, forfeits Owen (4) and pays the last 1 from the Reserve Deck. */
    private static void owenIsForfeited(VirtualTableScenario scn) {
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(scn.GetLSCard("owen"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("owen").getZone());
    }

    @Test
    public void LukeBattlingWithOwensBonusEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSCard("farm"));
        owenIsForfeited(scn);
        // Owen was lost during Light's opponent's turn: Luke is power 3 + 3 = 6 until the end of Light's next turn.
        assertEquals(6, scn.GetPower(scn.GetLSCard("luke")), scn.epsilon);
        awards.AssertNobodyEarned(ID);

        scn.LSPass();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OwenLostInLightsOwnTurnGivesNoBonusAndEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSCard("farm"));
        owenIsForfeited(scn);
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")), scn.epsilon);

        scn.DSPass();
        scn.LSInitiateBattle(scn.GetDSStartingLocation());

        assertTrue(scn.IsActiveBattle());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheresNothingForMeHereNowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There's Nothing For Me Here Now", row.name());
        assertEquals("Your Luke takes part in a battle while he has the power bonus from your Owen Lars or Beru Lars lost during an opponent's turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }
}
