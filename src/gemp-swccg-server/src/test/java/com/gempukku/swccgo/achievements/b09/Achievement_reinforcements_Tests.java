package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Reinforcements (reinforcements), Force, 3 points, Generic.
 * Catalog wording: "You retrieve 2 or more cards with Imperial Reinforcements or Rebel Reinforcements."
 * <p>
 * The player is outnumbered in characters on table (1 against 2), uses 1 Force and draws destiny; that many
 * Stormtroopers (Dark) or Rebel Troopers (Light) come back from the Lost Pile.
 */
public class Achievement_reinforcements_Tests {
    private static final String ID = "reinforcements";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                    put("rebel2", "1_28");
                    put("lost1", "1_28");
                    put("lost2", "1_28");
                    put("lost3", "1_28");
                    put("rebelReinforcements", "1_106");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper
                    put("trooper2", "1_194");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                    put("lost3", "1_194");
                    put("imperialReinforcements", "1_251");
                }});
    }

    @Test
    public void ReinforcementsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Reinforcements", row.name());
        assertEquals("You retrieve 2 or more cards with Imperial Reinforcements or Rebel Reinforcements.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ImperialReinforcementsRetrievingTwoStormtroopersEarnsItForDarkOnly() {
        var scn = table();
        var awards = darkOutnumbered(scn);

        darkPlaysImperialReinforcements(scn, 2);
        // Destiny 2: two of the three Stormtroopers come back from the Lost Pile.
        assertEquals(1, titled(scn.GetDSLostPile(), "Stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ImperialReinforcementsRetrievingOneStormtrooperDoesNotEarnIt() {
        var scn = table();
        var awards = darkOutnumbered(scn);

        darkPlaysImperialReinforcements(scn, 1);
        // Destiny 1: only one of the three Stormtroopers comes back.
        assertEquals(2, titled(scn.GetDSLostPile(), "Stormtrooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RebelReinforcementsRetrievingTwoRebelTroopersEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var played = scn.GetLSCard("rebelReinforcements");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Dark has 2 characters on table, Light 1: Light is outnumbered.
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"), scn.GetLSCard("lost3"));
        scn.MoveCardsToLSHand(played);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);

        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(played);
        scn.PassAllResponses();
        // One card at a time.
        scn.LSExpectDecision("Choose card to retrieve");
        scn.LSChooseCard(scn.GetLSCard("lost1"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to retrieve");
        scn.LSChooseCard(scn.GetLSCard("lost2"));
        scn.PassAllResponses();
        // Destiny 2: two of the three Rebel Troopers come back from the Lost Pile.
        assertEquals(1, titled(scn.GetLSLostPile(), "Rebel Trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Starts the game with Dark outnumbered 1 to 2 and three Stormtroopers in Dark's Lost Pile. */
    private static AchievementRecorder darkOutnumbered(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("imperialReinforcements"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        return awards;
    }

    /** Dark plays Imperial Reinforcements with {@code destiny} on top of its Reserve Deck. */
    private static void darkPlaysImperialReinforcements(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("imperialReinforcements"));
        scn.PassAllResponses();
        // One card at a time.
        for (int i = 1; i <= destiny; i++) {
            scn.DSExpectDecision("Choose card to retrieve");
            scn.DSChooseCard(scn.GetDSCard("lost" + i));
            scn.PassAllResponses();
        }
    }

    /** How many cards with this title are in the pile. */
    private static long titled(java.util.List<? extends com.gempukku.swccgo.game.PhysicalCard> pile, String title) {
        return pile.stream().filter(c -> title.equals(c.getTitle())).count();
    }
}
