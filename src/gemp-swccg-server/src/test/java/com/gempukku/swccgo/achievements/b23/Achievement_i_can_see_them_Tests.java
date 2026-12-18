package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Can See Them (i-can-see-them), Plays, 1 points, Generic.
 * Catalog wording: "You use Electrobinoculars or Droid Sensorscope to look at the top card of a Reserve Deck and move it."
 * <p>
 * Electrobinoculars (1_35, on a warrior): "At any time, you may peek at the top card of your Reserve Deck by using 2
 * Force. You may choose to move that card to the top of your Force Pile." Maul's Electrobinoculars (11_67, on Maul)
 * peek at the top of the Force Pile and may move it to the Reserve Deck, and Droid Sensorscope (4_9) only peeks, so by
 * the cards' text neither one looks at the top of a Reserve Deck and moves it (noted in batch-b23.md). Played on
 * Light's Rebel Trooper and Dark's Darth Maul (11_54). See {@link DeviceTable}.
 */
public class Achievement_i_can_see_them_Tests {
    private static final String ID = "i-can-see-them";

    @Test
    public void ICanSeeThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Can See Them", row.name());
        assertEquals("You use Electrobinoculars or Droid Sensorscope to look at the top card of a Reserve Deck and move it.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    /** Light's Rebel Trooper carries Electrobinoculars; Light peeks in its control phase. */
    private static void peek(VirtualTableScenario scn) {
        var trooper = scn.GetLSCard("trooper");
        var binoculars = scn.GetLSCard("binoculars");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, binoculars);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(binoculars, "Peek at top card of Reserve Deck");
        scn.PassAllResponses();
        scn.LSExpectDecision("Top card of Reserve Deck");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSExpectDecision("on your Force Pile?");
    }

    @Test
    public void MovingThePeekedCardToTheForcePileEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        peek(scn);
        int forcePile = scn.GetLSForcePileCount();

        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(forcePile + 1, scn.GetLSForcePileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void LeavingThePeekedCardInPlaceEarnsNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        peek(scn);
        int forcePile = scn.GetLSForcePileCount();

        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(forcePile, scn.GetLSForcePileCount());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MaulsElectrobinocularsMovingAForcePileCardEarnNothing() {
        var scn = DeviceTable.table();
        var maul = scn.GetDSCard("maul");
        var binoculars = scn.GetDSCard("maulbinoculars");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.AttachCardsTo(maul, binoculars);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        int reserve = scn.GetDSReserveDeckCount();

        scn.DSUseCardAction(binoculars, "Peek at top card of Force Pile");
        scn.PassAllResponses();
        scn.DSExpectDecision("Top card of Force Pile");
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSExpectDecision("on your Reserve Deck?");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(reserve + 1, scn.GetDSReserveDeckCount());

        awards.AssertNobodyEarned(ID);
    }
}
