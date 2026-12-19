package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Apology Accepted, Captain Needa (apology-accepted-captain-needa), People group, 3 points, Generic.
 * Catalog wording: "An Imperial is lost to your Report To Lord Vader, to your Vader's 'choke' after a losing battle, or
 * to your Apology Accepted." Cards and table: see {@link NeedaTable}.
 */
public class Achievement_apology_accepted_captain_needa_Tests {
    private static final String ID = "apology-accepted-captain-needa";

    @Test
    public void ApologyAcceptedCaptainNeedaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Apology Accepted, Captain Needa", row.name());
        assertEquals("An Imperial is lost to your Report To Lord Vader, to your Vader's 'choke' after a losing battle, or to your Apology Accepted.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ReportToLordVaderMakesTheStormtrooperLostEarningItForLightOnly() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        // Destiny 3 > 2: the Stormtrooper is lost.
        NeedaTable.reportOnTheStormtrooper(scn, 3);

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ReportDestinyOfTwoLeavesTheStormtrooperAndEarnsNothing() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        // Destiny 2 is not > 2: the Stormtrooper stays.
        NeedaTable.reportOnTheStormtrooper(scn, 2);

        assertTrue(scn.GetDSCard("stormtrooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ApologyAcceptedLosesTheStormtrooperEarningItForDarkOnly() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        NeedaTable.battleEnds(scn);
        awards.AssertNobodyEarned(ID);
        NeedaTable.apologyAcceptedLosesTheStormtrooper(scn);

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderChokesTheStormtrooperEarningItForDarkOnly() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Choke destiny 5 > 4.
        NeedaTable.lightBeatsIntroVader(scn, 5);
        NeedaTable.vaderChokesTheStormtrooper(scn);

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ChokeDestinyOfFourEarnsNothing() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Choke destiny 4 is not > 4: nobody is choked; Dark then pays its 3 battle damage (8 against 5).
        NeedaTable.lightBeatsIntroVader(scn, 4);
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertTrue(scn.GetDSCard("stormtrooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
