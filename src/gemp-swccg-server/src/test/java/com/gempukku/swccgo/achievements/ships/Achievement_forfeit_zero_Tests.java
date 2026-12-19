package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Forfeit Zero (forfeit-zero), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Tarn Mison makes the characters aboard a starship forfeit = 0."
 * As in the card test: a B-wing with Concussion Missiles battles Executor at Hoth, with a Dark character (forfeit 3)
 * aboard Executor. When the B-wing Tarn Mison pilots fires at Executor, that character's forfeit becomes 0.
 * Tarn Mison is a Light Side card, so only Light can earn it. Near miss: Luke pilots the B-wing instead.
 */
public class Achievement_forfeit_zero_Tests {
    private static final String ID = "forfeit-zero";

    /** {@code pilot} only picks who flies the B-wing: Tarn Mison or Luke. */
    private VirtualTableScenario ready(String pilot) {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("tarn", "7_30", "luke", "1_019", "bwing", "9_66", "missiles", "9_87", "hoth", "3_55")),
                new HashMap<>(Map.of("executor", "4_167", "margo", "213_9")),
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
        scn.StartGame();
        var hoth = scn.GetLSCard("hoth");
        var bwing = scn.GetLSCard("bwing");
        var executor = scn.GetDSCard("executor");
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(hoth, bwing, executor);
        scn.BoardAsPilot(bwing, scn.GetLSCard(pilot));
        scn.BoardAsPassenger(executor, scn.GetDSCard("margo"));
        scn.AttachCardsTo(bwing, scn.GetLSCard("missiles"));
        return scn;
    }

    /** Light battles at Hoth and fires the Concussion Missiles at Executor. */
    private static void fireAtExecutor(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("hoth"));
        scn.PassBattleStartResponses();
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("margo")), scn.epsilon);
        scn.LSUseCardAction(scn.GetLSCard("missiles"));
        scn.LSChooseCard(scn.GetDSCard("executor"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void ForfeitZeroCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Forfeit Zero", row.name());
        assertEquals("Your Tarn Mison makes the characters aboard a starship forfeit = 0.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TarnMisonsBwingFiringAtExecutorEarnsItForLightOnly() {
        var scn = ready("tarn");
        var awards = AchievementRecorder.attach(scn);

        fireAtExecutor(scn);

        assertEquals(0, scn.GetForfeit(scn.GetDSCard("margo")), scn.epsilon);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSameShotWithLukePilotingEarnsNothing() {
        var scn = ready("luke");
        var awards = AchievementRecorder.attach(scn);

        fireAtExecutor(scn);

        assertEquals(3, scn.GetForfeit(scn.GetDSCard("margo")), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }
}
