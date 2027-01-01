package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * One Of Our Own (one-of-our-own), Objectives group, 3 points, Generic.
 * Catalog wording: "Your objective cancels a Force drain or battle destiny with a copy of your Rep."
 * <p>
 * Changed by Bill 21 Dec 2026: once is enough (it was 2 in one game). Played by {@link RepObjectives}: Light's No Love
 * For The Empire (Rep: Chewbacca) and Dark's Fearless And Inventive (Rep: Bib Fortuna).
 */
public class Achievement_one_of_our_own_Tests {
    private static final String ID = "one-of-our-own";

    @Test
    public void OneOfOurOwnCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("One Of Our Own", row.name());
        assertEquals("Your objective cancels a Force drain or battle destiny with a copy of your Rep.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Generic", row.side());
    }

    /** Dark drains in its first turn; Light cancels it with a Chewbacca. */
    @Test
    public void LightCancelingOneDrainEarnsItForLightOnly() {
        var scn = RepObjectives.lightTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipLight(scn);
        awards.AssertNobodyEarned(ID);

        RepObjectives.lightCancelsDrain(scn, "chewie2");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    /**
     * No drain is canceled (the first Chewbacca goes to the Lost Pile); in Dark's next turn Light cancels Dark's battle
     * destiny with its other Chewbacca.
     */
    @Test
    public void LightCancelingOneBattleDestinyEarnsIt() {
        var scn = RepObjectives.lightTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipLight(scn);
        scn.MoveCardsToTopOfLostPile(scn.LS, scn.GetLSCard("chewie2"));
        awards.AssertNobodyEarned(ID);

        RepObjectives.lightCancelsBattleDestiny(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    /** Light drains in its turn; Dark cancels it with a Bib Fortuna. */
    @Test
    public void DarkCancelingOneDrainEarnsItForDarkOnly() {
        var scn = RepObjectives.darkTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipDark(scn);
        awards.AssertNobodyEarned(ID);

        RepObjectives.darkCancelsDrain(scn, "bib2");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Dark has no copy of Bib Fortuna in hand: Light's drain goes through and nothing is canceled. */
    @Test
    public void ADrainThatIsNotCanceledEarnsNothing() {
        var scn = RepObjectives.darkTable();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RepObjectives.flipDark(scn);

        RepObjectives.lightDrainsThrough(scn);

        awards.AssertNobodyEarned(ID);
    }
}
