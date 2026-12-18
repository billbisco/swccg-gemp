package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * He Can Go About His Business (he-can-go-about-his-business), Battle, 1 point, Generic. The inverse of You Can Go
 * About Your Business.
 * Catalog wording: "An opponent excludes your character from a battle, stops it from battling, or makes it move away
 * from a battle (or be lost instead)."
 * <p>
 * Table and moments: {@link ExclusionTable}.
 */
public class Achievement_he_can_go_about_his_business_Tests {
    private static final String ID = "he-can-go-about-his-business";

    @Test
    public void HeCanGoAboutHisBusinessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He Can Go About His Business", row.name());
        assertEquals("An opponent excludes your character from a battle, stops it from battling, or makes it move away from a battle (or be lost instead).", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void JQuilleExcludingYourRebelTrooperEarnsItForLightOnly() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jquille"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));

        ExclusionTable.jQuilleExcludesARebelTrooper(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ObiWanMakingYourStormtrooperMoveAwayOrBeLostEarnsItForDarkOnly() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ExclusionTable.placeCantina(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));

        ExclusionTable.obiWanMakesTheStormtrooperLost(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void YourOwnBlastTheDoorExcludingYourLukeEarnsNothing() {
        var scn = ExclusionTable.open();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ExclusionTable.placeCantina(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // Light's own Interrupt excludes Light's own Luke: no opponent did it.
        ExclusionTable.blastTheDoorExcludesOnlyLuke(scn);

        awards.AssertNobodyEarned(ID);
    }
}
