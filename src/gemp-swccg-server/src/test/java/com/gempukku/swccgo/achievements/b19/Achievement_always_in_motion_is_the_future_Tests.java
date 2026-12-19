package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Always In Motion Is The Future (always-in-motion-is-the-future), Plays group, 3 points, Generic.
 * Catalog wording: "You use your Electrobinoculars, Maul's Electrobinoculars or Droid Sensorscope 3 times in one game."
 * <p>
 * Light: Electrobinoculars (1_35) on a Rebel Trooper ("use 2 Force to peek at the top card of your Reserve Deck")
 * and Droid Sensorscope (1 Force: peek at the top card of the opponent's Reserve Deck, once per control phase) on
 * R2-X2. Dark: Maul's Electrobinoculars (11_67) on Darth Maul ("use 1 Force to peek at the top card of your Force
 * Pile"). The devices are put on their bearers; each use is the device's own action.
 */
public class Achievement_always_in_motion_is_the_future_Tests {
    private static final String ID = "always-in-motion-is-the-future";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("bino", "1_35");
                    put("r2x2", "1_24");
                    put("scope", "4_9");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("maulsBino", "11_67");
                }});
    }

    @Test
    public void AlwaysInMotionIsTheFutureCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Always In Motion Is The Future", row.name());
        assertEquals("You use your Electrobinoculars, Maul's Electrobinoculars or Droid Sensorscope 3 times in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ElectrobinocularsTwiceAndDroidSensorscopeOnceEarnItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lightControlPhase(scn);

        lightElectrobinoculars(scn);
        lightElectrobinoculars(scn);
        awards.AssertNotEarned(scn.LS, ID);
        lightSensorscope(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MaulsElectrobinocularsThreeTimesEarnItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.AttachCardsTo(maul, scn.GetDSCard("maulsBino"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);

        darkMaulsElectrobinoculars(scn);
        darkMaulsElectrobinoculars(scn);
        darkMaulsElectrobinoculars(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoUsesDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lightControlPhase(scn);

        lightElectrobinoculars(scn);
        lightSensorscope(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void UsesAddUpOverTurnsAndEarnItOnce() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lightControlPhase(scn);
        lightElectrobinoculars(scn);
        lightElectrobinoculars(scn);

        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        lightElectrobinoculars(scn);
        lightElectrobinoculars(scn);

        // 2 + 2 over two turns: earned at the third use, once.
        assertEquals(1, awards.Count(scn.LS, ID));
        assertEquals("3", awards.Detail(scn.LS, ID));
    }

    /** Rebel Trooper with Electrobinoculars and R2-X2 with Droid Sensorscope at Light's site; Light's control phase. */
    private static void lightControlPhase(VirtualTableScenario scn) {
        var rebel = scn.GetLSCard("rebel");
        var r2x2 = scn.GetLSCard("r2x2");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebel, r2x2);
        scn.AttachCardsTo(rebel, scn.GetLSCard("bino"));
        scn.AttachCardsTo(r2x2, scn.GetLSCard("scope"));
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
    }

    /** Use 2 Force, peek at the top of the Reserve Deck, leave it there; Dark passes. */
    private static void lightElectrobinoculars(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("bino"), "Peek");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSExpectDecision("on your Force Pile?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** Use 1 Force, peek at the top of Dark's Reserve Deck; Dark passes. */
    private static void lightSensorscope(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("scope"), "Peek");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** Use 1 Force, peek at the top of the Force Pile, leave it there; Light passes. */
    private static void darkMaulsElectrobinoculars(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("maulsBino"), "Peek");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSExpectDecision("on your Reserve Deck?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.LSPass();
    }
}
