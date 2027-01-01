package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * He Made A Fair Move (he-made-a-fair-move), Plays group, 3 points.
 * Catalog wording: "Your card makes an opponent lose 2 or more cards from hand at once."
 * <p>
 * Two kinds count (Bill): cards lost from hand (Monnok) and Force lost from hand (Fear's hand option), even though
 * the opponent chose that option. The card's owner earns it; Hhhhrrrrr-ghh! is the other seat's side of it.
 */
public class Achievement_he_made_a_fair_move_Tests {
    private static final String ID = "he-made-a-fair-move";

    @Test
    public void HeMadeAFairMoveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He Made A Fair Move", row.name());
        assertEquals("Your card makes an opponent lose 2 or more cards from hand at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MonnokMakingLightLoseTwoRebelTroopersEarnsItForDarkOnly() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.monnokTwoDuplicates(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("2", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FearsHandOptionLosingTwoCardsEarnsItForDarkOnly() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.fearHandOptionTwoCards(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MonnokWithNoDuplicatesInHandDoesNotEarnIt() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.monnokNoDuplicates(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MiiyoomOnithMakingLightLoseOneCardDoesNotEarnIt() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.miiyoomLosesOne(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FearsHandOptionWithOnlyOneCardInHandDoesNotEarnIt() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.fearHandOptionOneCard(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FearsReserveDeckOptionDoesNotEarnIt() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.fearFromReserveDeck(scn);

        awards.AssertNobodyEarned(ID);
    }
}
