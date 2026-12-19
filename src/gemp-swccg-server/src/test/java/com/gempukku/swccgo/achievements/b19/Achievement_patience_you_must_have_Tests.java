package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Patience You Must Have (patience-you-must-have), Plays group, 3 points, Generic.
 * Catalog wording: "You have 16 or more cards in hand at once."
 * <p>
 * A player holding 15 cards draws one more with the normal draw action in their draw phase. Checked whenever a card
 * comes into a hand; the count is the hand at that moment.
 */
public class Achievement_patience_you_must_have_Tests {
    private static final String ID = "patience-you-must-have";

    private static VirtualTableScenario table() {
        return B19Table.open(new HashMap<>(), new HashMap<>());
    }

    @Test
    public void PatienceYouMustHaveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Patience You Must Have", row.name());
        assertEquals("You have 16 or more cards in hand at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkDrawingTheSixteenthCardEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B19Table.darkHandOf(scn, 1, 15);
        B19Table.darkDrawPhase(scn, 3);

        B19Table.darkDraws(scn);

        // 15 + 1 = 16 cards in hand.
        assertEquals(16, scn.GetDSHandCount());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("16", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightDrawingTheSixteenthCardEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B19Table.lightHandOf(scn, 1, 15);
        B19Table.lightDrawPhase(scn, 3);

        B19Table.lightDraws(scn);

        assertEquals(16, scn.GetLSHandCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FifteenCardsInHandDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B19Table.darkHandOf(scn, 1, 14);
        B19Table.darkDrawPhase(scn, 3);

        B19Table.darkDraws(scn);

        // 14 + 1 = 15: one short.
        assertEquals(15, scn.GetDSHandCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DrawingPastSixteenEarnsItOnce() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B19Table.darkHandOf(scn, 1, 15);
        B19Table.darkDrawPhase(scn, 3);

        B19Table.darkDraws(scn);
        // Light passes between Dark's two draws.
        scn.LSPass();
        B19Table.darkDraws(scn);

        assertEquals(17, scn.GetDSHandCount());
        assertEquals(1, awards.Count(scn.DS, ID));
        assertEquals("16", awards.Detail(scn.DS, ID));
    }
}
