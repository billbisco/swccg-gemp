package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Now I Am the Master (now-i-am-the-master), Duels and Lightsaber Combat, 3 points.
 * Catalog wording: "You win a duel against Obi-Wan."
 * <p>
 * Any duel counts (Bill, 21 Dec 2026; it was Epic Duels only). Besides the Epic Duel ({@link CircleEpicDuelHarness}),
 * The Circle Is Now Complete (1_271) starts a plain duel: "If Vader and Obi-Wan are present at same site, use 1 Force
 * to initiate a duel between them. Compare their power, and add 2 if that character is armed with a lightsaber. Loser
 * (lowest total) of duel is placed out of play." Premiere Darth Vader (1_168) is power 6, Obi-Wan Kenobi (1_021) 5.
 */
public class Achievement_now_i_am_the_master_Tests {
    private static final String ID = "now-i-am-the-master";

    @Test
    public void NowIAmTheMasterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Now I Am the Master", row.name());
        assertEquals("You win a duel against Obi-Wan.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WinningAnEpicDuelAgainstObiWanEarnsItForDarkSideOnly() {
        var scn = CircleEpicDuelHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.obiLoses(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderLosingAnEpicDuelDoesNotEarnIt() {
        var scn = CircleEpicDuelHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.vaderLoses(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningAPlainDuelAgainstObiWanEarnsItForDarkSideOnly() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("obi", "1_021")),
                new HashMap<>(Map.of("circle", "1_271", "vader", "1_168")),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, obi);
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(2);

        scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate duel");
        scn.DSChooseCard(obi);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();

        // Power 6 against 5, neither armed: Vader wins and Obi-Wan is placed out of play.
        assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // More Powerful Than You Can Imagine stays an Epic Duel row.
        awards.AssertNobodyEarned("more-powerful-than-you-can-imagine");
    }
}
