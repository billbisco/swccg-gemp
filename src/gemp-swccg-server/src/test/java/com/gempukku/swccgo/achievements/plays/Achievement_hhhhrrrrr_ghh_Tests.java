package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Hhhhrrrrr-ghh! (hhhhrrrrr-ghh), Plays group, 1 point.
 * Catalog wording: "An opponent's card makes you lose 2 or more cards from hand at once."
 * <p>
 * Two kinds count (Bill): cards lost from hand (Monnok) and Force lost from hand (Fear's hand option), even though
 * the player who lost the cards chose that option. The player who lost the cards earns it; He Made A Fair Move is the other seat's side.
 */
public class Achievement_hhhhrrrrr_ghh_Tests {
    private static final String ID = "hhhhrrrrr-ghh";

    @Test
    public void HhhhrrrrrGhhCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hhhhrrrrr-ghh!", row.name());
        assertEquals("An opponent's card makes you lose 2 or more cards from hand at once.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MonnokMakingLightLoseTwoRebelTroopersEarnsItForLightOnly() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.monnokTwoDuplicates(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("2", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FearsHandOptionLosingTwoCardsEarnsItForLightOnly() {
        var scn = FairMove.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        FairMove.fearHandOptionTwoCards(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
