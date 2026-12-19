package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Jam Session (jam-session), People, 3 points, Light Side.
 * Catalog wording: "Your Joh Yowza 'jams' a destiny an opponent just drew."
 * <p>
 * Joh Yowza: "When opponent draws destiny, may 'jam' (place that card face down under Joh)." Dark's Bok Askol draws a
 * destiny in Dark's deploy phase; the Rebel Trooper filler on top of Dark's Reserve Deck is that destiny.
 */
public class Achievement_jam_session_Tests {
    private static final String ID = "jam-session";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("joh", "7_023");
                }},
                new HashMap<>() {{
                    put("bok", "14_075");       // Bok Askol: "Draw destiny"
                }});
    }

    /** Bok Askol draws destiny; the windows before the draw pass; Light is then asked about the drawn card. */
    private static void bokDrawsDestiny(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("joh"), scn.GetDSCard("bok"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("bok"), "Draw destiny");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1));
        scn.LSPass(); // COST_TO_DRAW_DESTINY_CARD
        scn.DSPass();
        scn.LSPass(); // ABOUT_TO_DRAW_DESTINY_CARD
        scn.DSPass();
        scn.LSExpectDecision("Just drew");
    }

    @Test
    public void JamSessionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jam Session", row.name());
        assertEquals("Your Joh Yowza 'jams' a destiny an opponent just drew.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void JohJammingDarksDestinyEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bokDrawsDestiny(scn);
        scn.LSUseCardAction(scn.GetLSCard("joh"), "'Jam'");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("joh"), scn.GetDSFiller(1)));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void JohLettingTheDestinyStandEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bokDrawsDestiny(scn);
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(scn.GetLSCard("joh"), scn.GetDSFiller(1)));

        awards.AssertNobodyEarned(ID);
    }
}
