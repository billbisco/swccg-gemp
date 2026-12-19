package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Vote Of No Confidence (a-vote-of-no-confidence), Plays, 3 points, Generic.
 * Catalog wording: "Your Vote Now! draws 4 cards."
 * <p>
 * Played with real cards in {@link SenateTable}: Senator Palpatine (Light) or Lott Dod (Dark), politics 4 each, is the
 * only senator at Galactic Senate, so X = 4 - 0 = 4. Vote Now!'s destiny is a 3 (&gt; 2).
 */
public class Achievement_a_vote_of_no_confidence_Tests {
    private static final String ID = "a-vote-of-no-confidence";

    @Test
    public void AVoteOfNoConfidenceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Vote Of No Confidence", row.name());
        assertEquals("Your Vote Now! draws 4 cards.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    /** Light's control phase: Senator Palpatine at the Senate; Light plays Vote Now! and draws {@code cards}. */
    private static void lightVotes(VirtualTableScenario scn, int cards) {
        scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetLSCard("palpatine"));
        var voteNow = scn.GetLSCard("voteNow");
        scn.MoveCardsToLSHand(voteNow);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(3);
        int hand = scn.GetLSHandCount();
        scn.LSPlayCard(voteNow);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose number of cards to draw");
        scn.PlayerDecided(scn.LS, String.valueOf(cards));
        scn.PassAllResponses();
        // Vote Now! left the hand; the cards drawn came in.
        assertEquals(hand - 1 + cards, scn.GetLSHandCount());
    }

    @Test
    public void LightDrawingFourEarnsItForLightOnly() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);

        lightVotes(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("4", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDrawingFourEarnsItForDarkOnly() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetDSCard("lottDod"));
        var voteNow = scn.GetDSCard("voteNow");
        scn.MoveCardsToDSHand(voteNow);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        int hand = scn.GetDSHandCount();

        scn.DSPlayCard(voteNow);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose number of cards to draw");
        scn.PlayerDecided(scn.DS, "4");
        scn.PassAllResponses();

        assertEquals(hand - 1 + 4, scn.GetDSHandCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrawingThreeEarnsNothing() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);

        // X = 4, but Light chooses to draw 3.
        lightVotes(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
