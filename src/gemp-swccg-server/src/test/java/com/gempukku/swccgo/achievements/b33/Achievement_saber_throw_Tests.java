package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Saber Throw (saber-throw), Duels and Lightsaber Combat, 3 points, Dark Side.
 * Catalog wording: "Your Vader throws Darth Vader's Lightsaber during a duel."
 * <p>
 * Darth Vader (1_168) carries Darth Vader's Lightsaber (9_178: "during a duel, Vader may 'throw' this lightsaber to add 1
 * to each of his duel destiny draws (place lightsaber in Used Pile at end of duel)") and starts an Epic Duel (5_129) with
 * The Circle Is Now Complete (1_271) against Obi-Wan Kenobi (1_021) at Tatooine: Marketplace. Dark draws 7 and 6, Light
 * draws 0 and 1: Vader wins either way, so the award depends only on the throw. The near miss lets the moment pass.
 */
public class Achievement_saber_throw_Tests {
    private static final String ID = "saber-throw";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("obi", "1_021"),
                Map.of("epic", "5_129", "circle", "1_271", "vader", "1_168", "saber", "9_178"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epic"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.EnsureLSForcePile(10);
        scn.EnsureDSForcePile(10);
        scn.SkipToDSTurn(Phase.MOVE);
        // Last card placed is drawn first: Dark draws 7 then 6, Light draws 0 then 1.
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(6), scn.GetDSDestiny(7));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        return scn;
    }

    /** Dark initiates the epic duel (Vader against Obi-Wan) and reaches the step where duel destinies may be modified. */
    private static void startDuel(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSExpectDecision("Choose Dark Side character");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSExpectDecision("Choose Light Side character");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.LSExpectDecision("The Circle Is Now Complete");
        scn.LSPass();
        scn.DSExpectDecision("The Circle Is Now Complete");
        scn.DSPass();
        scn.LSExpectDecision("DUEL_INITIATED");
        scn.LSPass();
        scn.DSExpectDecision("DUEL_INITIATED");
        scn.DSPass();
        scn.DSExpectDecision("Duel - add or modify duel destinies");
    }

    /** Obi-Wan loses the duel and is placed out of play; Light loses 9 Force. */
    private static void obiLoses(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("obi").getZone());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(9, scn.GetLSLostPileCount() - lostBefore);
    }

    @Test
    public void SaberThrowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Saber Throw", row.name());
        assertEquals("Your Vader throws Darth Vader's Lightsaber during a duel.", row.description());
        assertEquals(3, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VaderThrowingHisLightsaberEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var saber = scn.GetDSCard("saber");

        startDuel(scn);
        scn.DSUseCardAction(saber, "'Throw' lightsaber");
        obiLoses(scn);

        // "place lightsaber in Used Pile at end of duel"
        assertEquals(Zone.TOP_OF_USED_PILE, saber.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DuelWonWithoutThrowingTheLightsaberDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var saber = scn.GetDSCard("saber");

        startDuel(scn);
        // Dark lets the moment pass; the lightsaber stays on Vader.
        scn.DSPass();
        obiLoses(scn);

        assertEquals(Zone.ATTACHED, saber.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
