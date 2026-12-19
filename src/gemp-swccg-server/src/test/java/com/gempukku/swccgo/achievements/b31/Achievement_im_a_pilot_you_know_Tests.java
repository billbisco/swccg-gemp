package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I'm A Pilot, You Know (im-a-pilot-you-know), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a battle in which your character with Ellorrs Madak or Baniss Keeg pilots a starship or
 * vehicle."
 * <p>
 * Played with real cards in {@link PilotTable}. Light: Luke with Ellorrs Madak pilots Red 5 and beats a TIE Fighter at
 * Kashyyyk. Dark: Vader with Baniss Keeg pilots Vader's Custom TIE and beats an X-wing. No battle destiny is drawn: power
 * decides. Near miss: Luke without Ellorrs Madak wins the same battle.
 */
public class Achievement_im_a_pilot_you_know_Tests {
    private static final String ID = "im-a-pilot-you-know";

    /** Light, in its battle phase, battles at Kashyyyk and wins on power; Dark pays the damage from its Reserve Deck. */
    private static void lightWinsAtKashyyyk(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(PilotTable.kashyyyk(scn));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ImAPilotYouKnowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm A Pilot, You Know", row.name());
        assertEquals("You win a battle in which your character with Ellorrs Madak or Baniss Keeg pilots a starship or vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LukeWithEllorrsMadakWinningInRed5EarnsItForLightOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.lukeInRed5(scn);
        scn.MoveCardsToLocation(PilotTable.kashyyyk(scn), scn.GetDSCard("tie"));
        PilotTable.lightDeploysEllorrsOnLuke(scn);
        awards.AssertNotEarned(scn.LS, ID);

        lightWinsAtKashyyyk(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Luke Skywalker in Red 5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeWithoutEllorrsMadakWinningEarnsNothing() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.lukeInRed5(scn);
        scn.MoveCardsToLocation(PilotTable.kashyyyk(scn), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.DEPLOY);

        lightWinsAtKashyyyk(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VaderWithBanissKeegWinningInHisCustomTieEarnsItForDarkOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.vaderInCustomTie(scn);
        scn.MoveCardsToLocation(PilotTable.kashyyyk(scn), scn.GetLSCard("xwing"));
        PilotTable.darkDeploysBanissOnVader(scn);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(PilotTable.kashyyyk(scn));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Darth Vader in Vader's Custom TIE", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
