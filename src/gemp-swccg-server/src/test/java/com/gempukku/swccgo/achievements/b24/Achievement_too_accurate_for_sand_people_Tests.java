package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Too Accurate For Sand People (too-accurate-for-sand-people), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Laser Projector hits an opponent's character."
 * <p>
 * Laser Projector (1_319): "Use 2 Force to deploy on an interior site. May target a seeker (use defense value = 1),
 * character or creature for free. Draw destiny. Target hit if destiny -1 &gt; defense value." It sits on Tatooine:
 * Cantina (1_128, interior). Dark battles there with a Stormtrooper (1_194) against Light's Rebel Trooper (1_28,
 * defense value 1).
 */
public class Achievement_too_accurate_for_sand_people_Tests {
    private static final String ID = "too-accurate-for-sand-people";

    @Test
    public void TooAccurateForSandPeopleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Too Accurate For Sand People", row.name());
        assertEquals("Your Laser Projector hits an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    private static VirtualTableScenario table() {
        return B24Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");
                    put("projector", "1_319");
                    put("stormtrooper", "1_194");
                }});
    }

    /** The Laser Projector on the Cantina, with the Stormtrooper and the Rebel Trooper there. */
    private static VirtualTableScenario atTheCantina() {
        var scn = table();
        scn.StartGame();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.AttachCardsTo(cantina, scn.GetDSCard("projector"));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("stormtrooper"), scn.GetLSCard("rebel"));
        return scn;
    }

    /** Dark battles at the Cantina and fires the Laser Projector at the Rebel Trooper, weapon destiny {@code destiny}. */
    private static void fire(VirtualTableScenario scn, int destiny) {
        scn.DSActivateForceCheat(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("cantina"));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("projector"), "Fire");
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    @Test
    public void TheLaserProjectorHittingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = atTheCantina();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 - 1 = 2 > defense value 1.
        fire(scn, 3);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheLaserProjectorMissingEarnsNothing() {
        var scn = atTheCantina();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 - 1 = 1, not more than defense value 1.
        fire(scn, 2);

        assertFalse(scn.GetLSCard("rebel").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
