package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * One Of Our Own (one-of-our-own), Objectives group, 3 points, Generic.
 * Catalog wording: "Your objective cancels 2 Force drains or battle destinies with copies of your Rep in one game."
 * <p>
 * Played by {@link RepObjectives}: Light's No Love For The Empire (Rep: Chewbacca) and Dark's Fearless And Inventive
 * (Rep: Bib Fortuna), each "once per turn", so the two cancels come in two turns. Force drains and battle destinies
 * count together.
 */
public class Achievement_one_of_our_own_Tests {
    private static final String ID = "one-of-our-own";

    @Test
    public void OneOfOurOwnCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("One Of Our Own", row.name());
        assertEquals("Your objective cancels 2 Force drains or battle destinies with copies of your Rep in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Generic", row.side());
    }

    /** A Force drain in Dark's first turn, then a battle destiny in its next turn, each canceled with a Chewbacca. */
    @Test
    public void LightCancelingADrainAndABattleDestinyEarnsItForLightOnly() {
        var scn = RepObjectives.lightTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipLight(scn);
        RepObjectives.lightCancelsDrain(scn, "chewie2");
        awards.AssertNobodyEarned(ID);

        RepObjectives.lightCancelsBattleDestiny(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    /** Light's Force drains in two of its turns, each canceled with a Bib Fortuna. */
    @Test
    public void DarkCancelingTwoDrainsEarnsItForDarkOnly() {
        var scn = RepObjectives.darkTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipDark(scn);
        RepObjectives.darkCancelsDrain(scn, "bib2");
        awards.AssertNobodyEarned(ID);

        RepObjectives.darkCancelsDrain(scn, "bib3");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** One drain canceled; with no copy of Chewbacca left, Dark's next drain goes through: one cancel. */
    @Test
    public void LightCancelingOneDrainDoesNotEarnIt() {
        var scn = RepObjectives.lightTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipLight(scn);
        RepObjectives.lightCancelsDrain(scn, "chewie2");

        scn.SkipToDSTurn(Phase.CONTROL);
        RepObjectives.darkDrainsThrough(scn);

        awards.AssertNobodyEarned(ID);
    }

    /** One drain canceled; with no copy of Bib Fortuna left, Light's next drain goes through: one cancel. */
    @Test
    public void DarkCancelingOneDrainDoesNotEarnIt() {
        var scn = RepObjectives.darkTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipDark(scn);
        RepObjectives.darkCancelsDrain(scn, "bib2");

        RepObjectives.lightDrainsThrough(scn);

        awards.AssertNobodyEarned(ID);
    }
}
