package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Speeder Chase (speeder-chase), Plays, 1 point, Generic.
 * Catalog wording: "You play Get Alongside That One or High-speed Tactics."
 * <p>
 * Both Interrupts (Light 8_53, Dark 8_145): "Target two non-creature vehicles with maneuver (one yours, one
 * opponent's) present at same site. Both players draw destiny; add your vehicle's maneuver to your total. Lowest
 * total loses vehicle." At Tatooine: Marketplace stand Light's Snowspeeder (3_69, permanent pilot, maneuver 4) and
 * Dark's Speeder Bike (8_169, maneuver 5) piloted by a Biker Scout Trooper (8_92).
 * The near miss plays Trample (3_138), another vehicle Interrupt, with Blizzard Scout 1 (3_156).
 */
public class Achievement_speeder_chase_Tests {
    private static final String ID = "speeder-chase";

    @Test
    public void SpeederChaseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Speeder Chase", row.name());
        assertEquals("You play Get Alongside That One or High-speed Tactics.", row.description());
        assertEquals(1, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void GetAlongsideThatOneEarnsItForLightOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        int lostBefore = scn.GetDSLostPileCount();

        scn.SkipToLSTurn(Phase.CONTROL);
        // Light: destiny 5 + maneuver 4 = 9. Dark: destiny 1. Dark's Speeder Bike is lost.
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("alongside"));
        scn.LSChooseCard(scn.GetLSCard("snowspeeder"));
        scn.LSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();
        // The Speeder Bike and its Biker Scout go to the Lost Pile together; Dark orders them.
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();

        assertEquals(lostBefore + 2, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HighSpeedTacticsEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        int lostBefore = scn.GetLSLostPileCount();

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        // Dark: destiny 5 + maneuver 5 = 10. Light: destiny 1. Light's Snowspeeder is lost.
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard("tactics"));
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.DSChooseCard(scn.GetLSCard("snowspeeder"));
        scn.PassAllResponses();

        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TrampleEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"), trooper);
        int lostBefore = scn.GetLSLostPileCount();

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 2 > ability 1.
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();

        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("snowspeeder"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("biker"));
        scn.MoveCardsToHand(scn.GetLSCard("alongside"), scn.GetDSCard("tactics"), scn.GetDSCard("trample"));
        return AchievementRecorder.attach(scn);
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("snowspeeder", "3_69");
                    put("alongside", "8_53");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bike", "8_169");
                    put("biker", "8_92");
                    put("tactics", "8_145");
                    put("trample", "3_138");
                    put("scout", "3_156");
                }});
    }
}
