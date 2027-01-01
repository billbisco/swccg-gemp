package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unlimited Power! (full-power-of-the-dark-side), People, 1 point, Generic.
 * Catalog wording: "Your Force Lightning targets one of your own characters."
 * <p>
 * Force Lightning (9_136): "Target any character (even a captive) present with Emperor." Both its USED and LOST
 * halves target. The joke (Bill): the Emperor zapping his own advisor, here Janus Greejatus. Only Dark has Force
 * Lightning, so only Dark can earn it.
 */
public class Achievement_full_power_of_the_dark_side_Tests {
    private static final String ID = "full-power-of-the-dark-side";

    @Test
    public void UnlimitedPowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Unlimited Power!", row.name());
        assertEquals("Your Force Lightning targets one of your own characters.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    /** Emperor Palpatine and Janus Greejatus (ability 4) for Dark, a Rebel Trooper (ability 1) for Light. */
    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                }},
                new HashMap<>() {{
                    put("emperor", "9_109");
                    put("janus", "9_110");
                    put("lightning", "9_136");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** The Emperor, Janus and the trooper at Dark's Marketplace, Force Lightning in hand, Dark's deploy phase. */
    private static void ready(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetDSCard("janus"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** USED: target is defense value -4 for the turn. */
    private static void usedOn(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.DSPlayCard(scn.GetDSCard("lightning"), "USED");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    /** LOST: the Emperor loses immunity and is defense value -2; destiny + 1 &gt; target's defense value makes it lost. */
    private static void lostOn(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("lightning"), "LOST");
        scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void UsedForceLightningOnJanusEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        usedOn(scn, scn.GetDSCard("janus"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LostForceLightningOnJanusEarnsItToo() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 0 + 1 is not > Janus's defense value 4: he survives, but he was targeted.
        lostOn(scn, scn.GetDSCard("janus"), 0);
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("janus").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForceLightningOnAnOpponentsCharacterEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        usedOn(scn, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
