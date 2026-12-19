package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Lucky Guess (lucky-guess), People, 3 points, Light Side.
 * Catalog wording: "Your Leesub Sirln guesses the card type of a card in an opponent's hand and it is lost."
 * <p>
 * Leesub Sirln (1_16): "Once each turn during your control phase, may use 1 Force to guess a card type and point to a
 * card in opponent's hand. Card must be shown. If guessed correctly, card is lost." Dark's only card in hand is a
 * Stormtrooper (1_194), an Imperial.
 */
public class Achievement_lucky_guess_Tests {
    private static final String ID = "lucky-guess";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("leesub", "1_16"), Map.of("trooper", "1_194"));
    }

    @Test
    public void LuckyGuessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lucky Guess", row.name());
        assertEquals("Your Leesub Sirln guesses the card type of a card in an opponent's hand and it is lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** In Light's control phase Leesub Sirln (at Light's Chasm Walkway) guesses {@code cardType}; the Stormtrooper is shown. */
    private static void guess(VirtualTableScenario scn, String cardType) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leesub"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.LSUseCardAction(scn.GetLSCard("leesub"), "Guess card type");
        scn.PassAllResponses();
        scn.LSExpectDecision("Guess a card type");
        scn.LSChooseOption(cardType);
        scn.PassAllResponses();
        scn.LSExpectDecision("Random card from opponent's hand");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void GuessingImperialMakesTheStormtrooperLostAndEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        guess(scn, "Imperial");
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void GuessingRebelLeavesTheStormtrooperInHandAndEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        guess(scn, "Rebel");
        assertEquals(Zone.HAND, scn.GetDSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
