package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * I Want Them Alive (i-want-them-alive), People, 3 points, Dark Side.
 * Catalog wording: "You capture an opponent's character with We Have A Prisoner or All Wrapped Up instead of it being
 * lost or forfeited."
 * <p>
 * Played with real cards in {@link CaptureTable}: Vader battles a Rebel Trooper, Light forfeits it and We Have A
 * Prisoner captures it instead.
 */
public class Achievement_i_want_them_alive_Tests {
    private static final String ID = "i-want-them-alive";

    @Test
    public void IWantThemAliveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Want Them Alive", row.name());
        assertEquals("You capture an opponent's character with We Have A Prisoner or All Wrapped Up instead of it being lost or forfeited.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WeHaveAPrisonerCapturingTheForfeitedTrooperEarnsItForDarkOnly() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        CaptureTable.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LettingTheForfeitHappenEarnsNothing() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        CaptureTable.vaderBattlesAndTrooperIsForfeited(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HiddenWeaponsCapturingEarnsNothing() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2: Hidden Weapons captures, but not with We Have A Prisoner or All Wrapped Up.
        CaptureTable.bobaPlaysHiddenWeapons(scn, 2);
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("trooper").isCaptive());
        awards.AssertNobodyEarned(ID);
    }
}
