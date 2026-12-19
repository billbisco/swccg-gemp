package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Concentrate Fire (concentrate-fire), Plays, 3 points, Generic.
 * Catalog wording: "3 or more of your starfighters fire weapons in one battle while your Concentrate All Fire or Fighter
 * Cover is on table."
 * Light: Concentrate All Fire (9_3) on table; three A-wings (9_62), each with an A-wing Cannon (9_86), battle three TIE
 * Fighters (1_304) at Kashyyyk (2_64) and each fires once (destiny 0: every shot misses). Dark: Fighter Cover (9_93) on
 * table; three TIE Fighters, each with an SFS L-s7.2 TIE Cannon (9_181), battle three X-wings (1_146) at Tatooine (1_289)
 * and each fires once (destiny 0: misses).
 * Near miss: only two of Light's A-wings fire.
 */
public class Achievement_concentrate_fire_Tests {
    private static final String ID = "concentrate-fire";

    private static VirtualTableScenario ready() {
        Map<String, String> light = new HashMap<>(Map.of("kashyyyk", "2_64", "caf", "9_3"));
        Map<String, String> dark = new HashMap<>(Map.of("tatooine", "1_289", "fighterCover", "9_93"));
        for (int i = 1; i <= 3; i++) {
            light.put("awing" + i, "9_62");
            light.put("cannon" + i, "9_86");
            light.put("xwing" + i, "1_146");
            dark.put("tie" + i, "1_304");
            dark.put("tieCannon" + i, "9_181");
            dark.put("target" + i, "1_304");
        }
        var scn = OrdersHarness.scenario(light, dark);
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(tatooine);
        for (int i = 1; i <= 3; i++) {
            scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("awing" + i), scn.GetDSCard("target" + i));
            scn.AttachCardsTo(scn.GetLSCard("awing" + i), scn.GetLSCard("cannon" + i));
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie" + i), scn.GetLSCard("xwing" + i));
            scn.AttachCardsTo(scn.GetDSCard("tie" + i), scn.GetDSCard("tieCannon" + i));
        }
        return scn;
    }

    /** Light's A-wing {@code i} fires its cannon at TIE {@code i}; destiny 0 + maneuver 5 is not more than 6: miss. */
    private static void lightFires(VirtualTableScenario scn, int i) {
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("cannon" + i));
        scn.LSChooseCard(scn.GetDSCard("target" + i));
        scn.PassAllResponsesUntil("Choose weapons segment action");
    }

    /** Dark's TIE {@code i} fires its cannon at X-wing {@code i}; destiny 0 is not more than 4: miss. */
    private static void darkFires(VirtualTableScenario scn, int i) {
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("tieCannon" + i));
        scn.DSChooseCard(scn.GetLSCard("xwing" + i));
        scn.PassAllResponsesUntil("Choose weapons segment action");
    }

    private static void lightBattles(VirtualTableScenario scn) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("caf"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
    }

    @Test
    public void ThreeAwingsFiringEarnItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        lightFires(scn, 1);
        scn.DSPass();
        lightFires(scn, 2);
        awards.AssertNotEarned(scn.LS, ID);
        scn.DSPass();
        lightFires(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeTiesFiringEarnItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighterCover"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassBattleStartResponses();
        darkFires(scn, 1);
        scn.LSPass();
        darkFires(scn, 2);
        scn.LSPass();
        darkFires(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OnlyTwoAwingsFiringEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        lightFires(scn, 1);
        scn.DSPass();
        lightFires(scn, 2);
        scn.DSPass();
        scn.LSPass();

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ConcentrateFireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Concentrate Fire", row.name());
        assertEquals("3 or more of your starfighters fire weapons in one battle while your Concentrate All Fire or Fighter Cover is on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
