package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scavenged (scavenged), People, 3 points, Dark Side.
 * Catalog wording: "Your Tusken Scavengers makes 2 or more of an opponent's cards lost or stolen from their Used Pile."
 * <p>
 * Tusken Scavengers: "Use 1 Force to draw destiny. If destiny < the number of Tusken Raiders on table, you may
 * scavenge (search through) the opponent's Used Pile. All vehicles, weapons or devices you find there are lost."
 * Skrilling: "When you play Tusken Scavengers, may steal vehicles, weapons and devices found (place them in your Used
 * Pile)." 3 Tusken Raiders wait at Tatooine: Marketplace; destiny 1 < 3.
 */
public class Achievement_scavenged_Tests {
    private static final String ID = "scavenged";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("rifle1", "1_153");     // Blaster Rifle
                    put("rifle2", "1_153");
                }},
                new HashMap<>() {{
                    put("tusken1", "1_196");
                    put("tusken2", "1_196");
                    put("tusken3", "1_196");
                    put("scavengers", "1_275"); // Tusken Scavengers
                    put("skrilling", "6_123");
                }});
    }

    @Test
    public void ScavengedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scavenged", row.name());
        assertEquals("Your Tusken Scavengers makes 2 or more of an opponent's cards lost or stolen from their Used Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoRiflesMadeLostEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"));
        scn.MoveCardsToTopOfLSUsedPile(rifle1, rifle2);
        scn.MoveCardsToDSHand(scn.GetDSCard("scavengers"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        // Destiny 1 < 3 Tusken Raiders on table.
        scn.PrepareDSDestiny(1);

        int lostBefore = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("scavengers"), "Scavenge");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(rifle1);
        scn.PassAllResponses();
        scn.DSChooseCard(rifle2);
        scn.PassAllResponses();
        // Both players verify Light's Used Pile once nothing more is found.
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        // Both Blaster Rifles found in Light's Used Pile are lost.
        assertEquals(2, scn.GetLSLostPileCount() - lostBefore);
        assertEquals(scn.LS, rifle1.getZoneOwner());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoRiflesStolenWithSkrillingEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"), scn.GetDSCard("skrilling"));
        scn.MoveCardsToTopOfLSUsedPile(rifle1, rifle2);
        scn.MoveCardsToDSHand(scn.GetDSCard("scavengers"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(1);

        int lostBefore = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("scavengers"), "Scavenge");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        // Skrilling: steal the rifles into Dark's Used Pile.
        scn.DSChooseYes();
        scn.PassAllResponses();
        // Dark takes the rifles one at a time.
        scn.DSChooseCard(rifle1);
        scn.PassAllResponses();
        scn.DSChooseCard(rifle2);
        scn.PassAllResponses();
        // Both rifles now sit in Dark's Used Pile; none went to Light's Lost Pile.
        assertEquals(scn.DS, rifle1.getZoneOwner());
        assertEquals(scn.DS, rifle2.getZoneOwner());
        assertEquals(0, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneRifleMadeLostEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rifle1 = scn.GetLSCard("rifle1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"));
        scn.MoveCardsToTopOfLSUsedPile(rifle1);
        scn.MoveCardsToDSHand(scn.GetDSCard("scavengers"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(1);

        int lostBefore = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("scavengers"), "Scavenge");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(rifle1);
        scn.PassAllResponses();
        // Both players verify Light's Used Pile once nothing more is found.
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        // Only 1 weapon was in Light's Used Pile.
        assertEquals(1, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertNobodyEarned(ID);
    }
}
