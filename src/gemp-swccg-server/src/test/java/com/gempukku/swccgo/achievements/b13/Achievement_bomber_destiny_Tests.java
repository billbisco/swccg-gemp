package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Bomber Destiny (bomber-destiny), Ships and places, 3 points, Dark Side.
 * Dark's TIE Bomber (4_173) and two Scimitar Squadron TIEs (9_168; total ability 1 + 2 + 2 = 5, enough to draw battle
 * destiny) battle Light's X-wing (1_146) at Tatooine (1_289) with Planetary Subjugation (7_235) on table. Dark draws a second TIE Bomber (destiny 0) for battle destiny and uses Planetary Subjugation to add 5 to it.
 * Near miss: Dark adds only 4.
 */
public class Achievement_bomber_destiny_Tests {
    private static final String ID = "bomber-destiny";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("xwing", "1_146"),
                Map.of("tatooine", "1_289", "bomber", "4_173", "scimitar1", "9_168", "scimitar2", "9_168",
                        "destinyBomber", "4_173", "subjugation", "7_235"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetDSCard("bomber"), scn.GetDSCard("scimitar1"),
                scn.GetDSCard("scimitar2"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("subjugation"));
        return scn;
    }

    /**
     * Dark battles at Tatooine, draws the TIE Bomber from the top of its Reserve Deck for battle destiny and adds
     * {@code added} to it with Planetary Subjugation. Light's X-wing (ability 1) is under the ability of 4 needed to draw. Light pays
     * {@code damage} from its Reserve Deck and forfeits the X-wing to the attrition.
     */
    private static void darkBattlesAdding(VirtualTableScenario scn, int added, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("destinyBomber"));
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("DESTINY_DRAWN");
        scn.LSPass();
        scn.DSExpectDecision("Just drew");
        scn.DSUseCardAction(scn.GetDSCard("subjugation"));
        scn.DSExpectDecision("Choose amount");
        scn.DSDecided(added);
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // The TIE Bomber's destiny is 0, so the total battle destiny is what Planetary Subjugation added.
        assertEquals(added, scn.GetDSTotalDestiny());
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void BomberDestinyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bomber Destiny", row.name());
        assertEquals("You add 5 to the destiny of a TIE Bomber drawn for battle destiny or weapon destiny with Planetary Subjugation.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void AddingFiveToATieBomberBattleDestinyEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Bomber 1 + two Scimitar Squadron TIEs 1 each + battle destiny 0 + 5 = 8 against the X-wing's 3: Light owes 5.
        darkBattlesAdding(scn, 5, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AddingFourEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Bomber 1 + two Scimitar Squadron TIEs 1 each + battle destiny 0 + 4 = 7 against the X-wing's 3: Light owes 4.
        darkBattlesAdding(scn, 4, 4);

        awards.AssertNobodyEarned(ID);
    }
}
