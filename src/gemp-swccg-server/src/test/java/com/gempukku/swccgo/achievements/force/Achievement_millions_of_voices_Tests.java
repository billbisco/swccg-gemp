package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Millions Of Voices (millions-of-voices), Force group, 5 points.
 * Catalog wording: "Your A Disturbance In The Force or your A Tremor In The Force resolves."
 */
public class Achievement_millions_of_voices_Tests {
    private static final String ID = "millions-of-voices";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("tremor", "1_042");
                }},
                new HashMap<>() {{
                    put("disturbance", "1_208");
                }}
        );
    }

    @Test
    public void MillionsOfVoicesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Millions Of Voices", row.name());
        assertEquals("Your A Disturbance In The Force or your A Tremor In The Force resolves.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DisturbanceResolvingEarnsItForDarkSideOnly() {
        var scn = open();
        var disturbance = scn.GetDSCard("disturbance");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.darkResolves(scn, disturbance);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(Zone.TOP_OF_LOST_PILE, disturbance.getZone());
    }

    @Test
    public void TremorResolvingEarnsItForLightSideOnly() {
        var scn = open();
        var tremor = scn.GetLSCard("tremor");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightResolves(scn, tremor);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(Zone.TOP_OF_LOST_PILE, tremor.getZone());
    }

    @Test
    public void LeavingTheInsertInHandEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(scn.GetDSCard("disturbance"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
