package com.gempukku.swccgo.cards.set2281.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment (V): card list version of 1281_17, which says "starship" for "starfighter". */
public class Card_2281_1017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("precise", "7_99");
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                }},
                new HashMap<>() {{
                    put("sonic", "2281_1017");
                    put("devastator", "1_301");
                    put("dengar", "4_100");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Opponent plays Precise Hit on the starship your alien pilots. */
    private void OpponentPlaysPreciseHit(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        var precise = scn.GetLSCard("precise");
        var xwing = scn.GetLSCard("xwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToDSHand(scn.GetDSCard("sonic"));
        scn.MoveCardsToLocation(system, xwing, devastator);
        scn.BoardAsPilot(devastator, scn.GetDSCard("dengar"));
        scn.AttachCardsTo(xwing, torpedoes);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.LSPlayUsedInterrupt(precise);
        scn.LSChooseCard(torpedoes);
        scn.LSChooseCard(devastator);
        scn.PassCardPlayResponses();
    }

    @Test
    public void SonicBombardmentVCancelsOpponentsAttemptToModifyPowerOfAStarshipPilotedByYourAlien() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var devastator = scn.GetDSCard("devastator");

        OpponentPlaysPreciseHit(scn);
        int power = scn.GetPower(devastator);
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(devastator));
        assertInZone(Zone.USED_PILE, sonic);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void SonicBombardmentVMayLetThePowerOfAStarshipBeModified() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var devastator = scn.GetDSCard("devastator");

        OpponentPlaysPreciseHit(scn);
        int power = scn.GetPower(devastator);
        assertTrue(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(power - 4, scn.GetPower(devastator));
        assertInHand(sonic);
    }
}
