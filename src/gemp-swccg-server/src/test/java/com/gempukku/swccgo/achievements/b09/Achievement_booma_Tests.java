package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Booma (booma), Battle, 3 points, Light Side.
 * Catalog wording: "Your Booma makes an opponent's character or vehicle lost."
 * <p>
 * A Fambaa ridden by a Gungan Guard carries Booma at Tatooine: Marketplace, facing two Stormtroopers. Booma draws
 * destiny; if it is less than the 2 opponent's characters and vehicles present, one of them is lost (Dark chooses).
 */
public class Achievement_booma_Tests {
    private static final String ID = "booma";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("fambaa", "14_59");     // Fambaa
                    put("guard", "14_13");      // Gungan Guard, riding the Fambaa
                    put("booma", "14_63");      // Booma
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");   // Stormtrooper
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void BoomaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Booma", row.name());
        assertEquals("Your Booma makes an opponent's character or vehicle lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BoomaDestinyOneMakesAStormtrooperLostAndEarnsItForLightOnly() {
        var scn = table();
        var awards = fireBooma(scn, 1);
        // 1 < 2 present: Dark loses one Stormtrooper.
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(scn.GetDSCard("trooper1"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BoomaDestinyTwoMakesNothingLostAndDoesNotEarnIt() {
        var scn = table();
        var awards = fireBooma(scn, 2);
        // 2 is not < 2 present: nothing is lost.
        assertEquals(0, scn.GetDSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }

    /** Light battles at the Marketplace and fires Booma, drawing {@code destiny}. */
    private static AchievementRecorder fireBooma(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var fambaa = scn.GetLSCard("fambaa");
        var booma = scn.GetLSCard("booma");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, fambaa, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.BoardAsPassenger(fambaa, scn.GetLSCard("guard"));
        scn.AttachCardsTo(fambaa, booma);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);

        scn.LSUseCardAction(booma, "Fire");
        scn.PrepareLSDestiny(destiny);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        return awards;
    }
}
