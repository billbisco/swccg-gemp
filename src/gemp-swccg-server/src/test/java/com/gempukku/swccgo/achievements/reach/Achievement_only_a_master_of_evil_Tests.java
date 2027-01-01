package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Only A Master Of Evil (only-a-master-of-evil), Reach group, 3 points.
 * Catalog wording: "Your Obi-Wan wins a duel."
 * <p>
 * The Circle Is Now Complete compares power, and adds 2 when that character is armed with a lightsaber.
 * Obi-Wan's power stays 5. Vader's power is 6. The lightsaber adds 2 inside the duel, so Obi-Wan's total is 7.
 */
public class Achievement_only_a_master_of_evil_Tests {
    private static final String ID = "only-a-master-of-evil";

    @Test
    public void OnlyAMasterOfEvilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Only A Master Of Evil", row.name());
        assertEquals("Your Obi-Wan wins a duel.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ObiWanWinningTheDuelEarnsItForLightSideOnly() {
        VirtualTableScenario scn = table();
        PhysicalCardImpl obi = scn.GetLSCard("obi");
        PhysicalCardImpl vader = scn.GetDSCard("vader");
        PhysicalCardImpl site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, obi, vader);
        scn.AttachCardsTo(obi, scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        assertEquals(5f, scn.game().getModifiersQuerying().getPower(scn.gameState(), obi), scn.epsilon);
        assertEquals(6f, scn.game().getModifiersQuerying().getPower(scn.gameState(), vader), scn.epsilon);
        assertTrue(scn.IsAttachedTo(obi, scn.GetLSCard("saber")));

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSChooseCard(obi);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, vader.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ObiWanLosingTheDuelEarnsNothing() {
        VirtualTableScenario scn = table();
        PhysicalCardImpl obi = scn.GetLSCard("obi");
        PhysicalCardImpl vader = scn.GetDSCard("vader");
        PhysicalCardImpl site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, obi, vader);
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        assertEquals(5f, scn.game().getModifiersQuerying().getPower(scn.gameState(), obi), scn.epsilon);
        assertEquals(6f, scn.game().getModifiersQuerying().getPower(scn.gameState(), vader), scn.epsilon);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSChooseCard(obi);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("saber", "1_157");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("circle", "1_271");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
