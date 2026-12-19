package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * I Can See Them (i-can-see-them), Plays, 1 points, Generic.
 * Catalog wording: "You peek at a card."
 * <p>
 * Bill, 18 Dec 2026: any peek counts (top or bottom of a card pile, a face-down card, the opponent's hand). The shared
 * peek effects report it once the cards are shown. Cards used here:
 * <ul>
 *   <li>Electrobinoculars (1_35, on a warrior, Light): "you may peek at the top card of your Reserve Deck by using 2
 *       Force. You may choose to move that card to the top of your Force Pile." On Light's Rebel Trooper.</li>
 *   <li>Maul's Electrobinoculars (11_67, on Maul, Dark): peek at the top card of the Force Pile. On Darth Maul (11_54).</li>
 *   <li>Scanning Crew (1_266, Dark Used Interrupt): "Use 1 Force to glance at the cards in the opponent's hand".</li>
 * </ul>
 * See {@link DeviceTable}.
 */
public class Achievement_i_can_see_them_Tests {
    private static final String ID = "i-can-see-them";

    @Test
    public void ICanSeeThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Can See Them", row.name());
        assertEquals("You peek at a card.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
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
    public void LeavingThePeekedCardInPlaceStillEarnsIt() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        peek(scn);
        int forcePile = scn.GetLSForcePileCount();

        // The peek itself is the moment; the card stays on the Reserve Deck.
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(forcePile, scn.GetLSForcePileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MaulsElectrobinocularsPeekAtTheForcePileEarnsItForDarkOnly() {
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

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ScanningCrewPeekingAtLightsHandEarnsItForDarkOnly() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("binoculars", "1_35");     // Electrobinoculars: not a Rebel, so Scanning Crew finds nothing to move
                }},
                new HashMap<>() {{
                    put("scanning", "1_266");     // Scanning Crew
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("binoculars"));
        scn.MoveCardsToDSHand(scn.GetDSCard("scanning"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(1);

        // Dark uses 1 Force and glances at Light's hand; Light, whose hand is seen, earns nothing.
        scn.DSPlayCard(scn.GetDSCard("scanning"), "Peek at opponent's hand");
        scn.PassAllResponses();
        scn.DSExpectDecision("Opponent's hand");
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ElectrobinocularsOnTableButNotUsedEarnNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetLSCard("trooper");
        var binoculars = scn.GetLSCard("binoculars");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, binoculars);

        // Light's whole turn passes with the Electrobinoculars ready but never used.
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToDSTurn(Phase.CONTROL);

        awards.AssertNobodyEarned(ID);
    }
}
