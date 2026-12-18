package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fire Everything (fire-everything), Battle, 3 points, Light Side.
 * Catalog wording: "Your Aim High adds 5 to your total power."
 * <p>
 * Aim High (8_34, Endor Effect): "Deploy on table. When you fire two weapons (except lightsabers) in a battle, your
 * total power is +5." Light battles at Tatooine: Marketplace with two Rebel Troopers (1_28), each carrying a Blaster
 * Rifle (1_153: "Target hit if destiny +1 &gt; defense value"), against two Stormtroopers (1_194).
 */
public class Achievement_fire_everything_Tests {
    private static final String ID = "fire-everything";

    @Test
    public void FireEverythingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fire Everything", row.name());
        assertEquals("Your Aim High adds 5 to your total power.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario battleWithAimHigh() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("aimHigh", "8_34");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("rifle", "1_153");
                    put("rifle2", "1_153");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("stormtrooper2", "1_194");
                }});
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("aimHigh"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("stormtrooper2"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("rebel2"), scn.GetLSCard("rifle2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    /** Light fires {@code rifle} at {@code target} (weapon destiny 3: 3 + 1 &gt; 1, a hit), then Dark acts. */
    private static void fire(VirtualTableScenario scn, String rifle, String target) {
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard(rifle), "Fire");
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
    }

    @Test
    public void FiringTwoBlasterRiflesWithAimHighEarnsItForLightOnly() {
        var scn = battleWithAimHigh();
        var awards = AchievementRecorder.attach(scn);
        // Two Rebel Troopers of power 1.
        assertEquals(2, scn.GetLSTotalPower(), scn.epsilon);

        fire(scn, "rifle", "stormtrooper");
        scn.DSPass();
        fire(scn, "rifle2", "stormtrooper2");

        // 2 + 5 from Aim High.
        assertEquals(7, scn.GetLSTotalPower(), scn.epsilon);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiringOneBlasterRifleEarnsNothing() {
        var scn = battleWithAimHigh();
        var awards = AchievementRecorder.attach(scn);

        fire(scn, "rifle", "stormtrooper");

        assertTrue(scn.GetDSCard("stormtrooper").isHit());
        assertEquals(2, scn.GetLSTotalPower(), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }
}
