package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Man Your Ships (man-your-ships), Ships and places, 3 points, Generic.
 * Catalog wording: "You deploy 3 starfighters with their matching pilots in one game using Squadron Assignments, Get To
 * Your Ships! or Combat Response."
 * Light: Squadron Assignments (9_39) on table. In three deploy phases Light reveals Red 1 (1_144), Gold 1 (1_141) and
 * Red 3 (1_145) from hand and deploys each to Kashyyyk (2_64) with its matching pilot from Reserve Deck: Red Leader
 * (1_29), Dutch (1_8) and Biggs Darklighter (1_3).
 * Dark: Combat Response (9_121) does the same with Black 2 (1_299), Black 3 (1_300) and Black 4 (2_151) and DS-61-2
 * (1_173), DS-61-3 (1_174) and DS-61-4 (2_88) at Kashyyyk (2_146).
 * Near miss: Light deploys two pairs with Squadron Assignments and deploys the third pair (Red 3 with Biggs
 * aboard) from hand by the normal rules.
 */
public class Achievement_man_your_ships_Tests {
    private static final String ID = "man-your-ships";
    private static final String REVEAL = "Reveal pilot or unpiloted starfighter from hand";

    /** {@code system} picks whose Kashyyyk is on the table, "light" (2_64) or "dark" (2_146): the side deploying there. */
    private static VirtualTableScenario ready(String system) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "assignments", "9_39", "red1", "1_144", "redLeader", "1_29",
                        "gold1", "1_141", "dutch", "1_8", "red3", "1_145", "biggs", "1_3"),
                Map.of("kashyyyk", "2_146", "response", "9_121", "black2", "1_299", "ds612", "1_173",
                        "black3", "1_300", "ds613", "1_174", "black4", "2_151", "ds614", "2_88"));
        scn.StartGame();
        scn.MoveLocationToTable(system.equals("light") ? scn.GetLSCard("kashyyyk") : scn.GetDSCard("kashyyyk"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("assignments"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("response"));
        return scn;
    }

    /** Light's next deploy phase: Squadron Assignments reveals {@code ship} from hand and deploys it with {@code pilot}. */
    private static void lightPair(VirtualTableScenario scn, String ship, String pilot) {
        var starfighter = scn.GetLSCard(ship);
        var matching = scn.GetLSCard(pilot);
        scn.MoveCardsToLSHand(starfighter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        // Force first: the cheat takes cards from the top of the Reserve Deck, where the pilot then goes.
        scn.LSActivateForceCheat(8);
        scn.MoveCardsToTopOfLSReserveDeck(matching);
        scn.LSUseCardAction(scn.GetLSCard("assignments"), REVEAL);
        scn.LSChooseCard(starfighter);
        scn.PassAllResponses();
        // Kashyyyk is the only place the pair can go, so the game puts them there without asking.
        scn.LSChooseCard(matching);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(starfighter, matching));
        assertEquals(scn.GetLSCard("kashyyyk"), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), starfighter));
    }

    /** Dark's next deploy phase: Combat Response reveals {@code ship} from hand and deploys it with {@code pilot}. */
    private static void darkPair(VirtualTableScenario scn, String ship, String pilot) {
        var starfighter = scn.GetDSCard(ship);
        var matching = scn.GetDSCard(pilot);
        scn.MoveCardsToDSHand(starfighter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(8);
        scn.MoveCardsToTopOfDSReserveDeck(matching);
        scn.DSUseCardAction(scn.GetDSCard("response"), REVEAL);
        scn.DSChooseCard(starfighter);
        scn.PassAllResponses();
        scn.DSChooseCard(matching);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(starfighter, matching));
        assertEquals(scn.GetDSCard("kashyyyk"), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), starfighter));
    }

    @Test
    public void ManYourShipsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Man Your Ships", row.name());
        assertEquals("You deploy 3 starfighters with their matching pilots in one game using Squadron Assignments, Get To Your Ships! or Combat Response.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreePairsWithSquadronAssignmentsEarnItForLightOnly() {
        var scn = ready("light");
        var awards = AchievementRecorder.attach(scn);

        lightPair(scn, "red1", "redLeader");
        lightPair(scn, "gold1", "dutch");
        awards.AssertNotEarned(scn.LS, ID);
        lightPair(scn, "red3", "biggs");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoPairsWithSquadronAssignmentsAndOneDeployedByHandEarnNothing() {
        var scn = ready("light");
        var awards = AchievementRecorder.attach(scn);
        var red3 = scn.GetLSCard("red3");
        var biggs = scn.GetLSCard("biggs");

        lightPair(scn, "red1", "redLeader");
        lightPair(scn, "gold1", "dutch");
        scn.MoveCardsToLSHand(red3, biggs);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(8);
        // The unpiloted Red 3 deploys from hand with Biggs aboard, by the normal deploy rules.
        scn.LSDeployCard(red3);
        scn.LSChooseCard(biggs);
        scn.LSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.PassAllResponses();

        assertTrue(scn.IsAboardAsPilot(red3, biggs));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreePairsWithCombatResponseEarnItForDarkOnly() {
        var scn = ready("dark");
        var awards = AchievementRecorder.attach(scn);

        darkPair(scn, "black2", "ds612");
        darkPair(scn, "black3", "ds613");
        darkPair(scn, "black4", "ds614");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
