package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Fortune Teller (fortune-teller), People, 3 points, Light Side.
 * Catalog wording: "Your Tawss Khaa correctly predicts the winner of a battle you initiated."
 * <p>
 * Tawss Khaa (7_44, power 3): "If you just initiated battle where present, predict the winner. If correct, randomly
 * retrieve 1 Force. If incorrect, lose 1 Force." Light's Tawss Khaa battles Dark's Stormtrooper (1_194, power 1) at
 * Dark's Tatooine: Marketplace; nobody draws battle destiny, so Light wins 3 to 1.
 */
public class Achievement_fortune_teller_Tests {
    private static final String ID = "fortune-teller";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("tawss", "7_44"), Map.of("trooper", "1_194"));
    }

    @Test
    public void FortuneTellerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fortune Teller", row.name());
        assertEquals("Your Tawss Khaa correctly predicts the winner of a battle you initiated.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light initiates a battle at the Marketplace, Tawss Khaa predicts {@code side}, and Light wins 3 to 1. */
    private static void battleAndPredict(VirtualTableScenario scn, String side) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("tawss"), scn.GetDSCard("trooper"));
        // One card in Light's Lost Pile for a correct prediction to retrieve.
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponsesUntil("Predict winner");
        scn.LSChooseOption(side);
        scn.SkipToDamageSegment(false);
        // 3 against 1: Dark owes 2. Tawss Khaa's prediction is settled as the result is determined.
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
    }

    /** Dark pays the 2 battle damage from its Reserve Deck and the battle ends. */
    private static void darkPays(VirtualTableScenario scn) {
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void PredictingLightWinsEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battleAndPredict(scn, "Light side");
        // The correct prediction retrieves the one card in Light's Lost Pile.
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        darkPays(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void PredictingDarkWinsEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        battleAndPredict(scn, "Dark side");
        // The wrong prediction: Light loses 1 Force (its Lost Pile goes from 1 card to 2).
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        darkPays(scn);
        awards.AssertNobodyEarned(ID);
    }
}
