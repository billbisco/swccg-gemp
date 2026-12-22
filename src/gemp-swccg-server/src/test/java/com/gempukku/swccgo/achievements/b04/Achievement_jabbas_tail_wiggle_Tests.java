package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Really Made Jabba's Tail Wiggle (jabbas-tail-wiggle), Captives &amp; Creatures, 5 points, Light Side.
 * Catalog wording: "Your Princess Leia Organa (deployed as a captive) is released."
 * <p>
 * Princess Leia Organa (Jabba's Palace): "Deploys free as an escorted captive of Jabba, or a bounty hunter ... If
 * released, retrieve 5 Force." She can only be played where the opponent has Jabba or a bounty hunter, and her payoff
 * comes when she is released. Light deploys her as Greedo's captive at Tatooine: Marketplace, then plays Strangle
 * ("Target an escort alone and its captive. Draw destiny. Escort lost if destiny + captive's power &gt; escort's
 * ability + power."): destiny 1 + her power 3 = 4 &gt; Greedo's ability 1 + power 2 = 3, so Greedo is lost and she is
 * released.
 */
public class Achievement_jabbas_tail_wiggle_Tests {
    private static final String ID = "jabbas-tail-wiggle";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("princess", "6_032");     // Princess Leia Organa (Jabba's Palace)
                    put("leia", "1_017");     // Leia Organa (Premiere): a Leia, but not the card Princess Leia Organa
                    put("strangle", "6_076");     // Strangle (Jabba's Palace)
                }},
                new HashMap<>() {{
                    put("greedo", "2_089");     // Greedo (A New Hope), a bounty hunter: power 2, ability 1
                }});
    }

    @Test
    public void JabbasTailWiggleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Really Made Jabba's Tail Wiggle", row.name());
        assertEquals("Your Princess Leia Organa (deployed as a captive) is released.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Light Side", row.side());
    }

    /**
     * Light plays Strangle (already in hand) in its current deploy phase: Greedo is lost and {@code captive} is
     * released.
     */
    private static void strangleGreedo(VirtualTableScenario scn, PhysicalCardImpl captive) {
        var greedo = scn.GetDSCard("greedo");
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("strangle"));
        scn.LSChooseCard(greedo);
        scn.LSChooseCard(captive);
        scn.PassAllResponses();
        scn.LSChooseOption("Rally");
        scn.PassAllResponses();
        assertEquals("Lost Pile", greedo.getZone().getHumanReadable());
        assertFalse(captive.isCaptive());
    }

    @Test
    public void PrincessLeiaDeployedAsACaptiveAndReleasedEarnsItForLightOnly() {
        var scn = table();
        var princess = scn.GetLSCard("princess");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("greedo"));
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));

        // Light's deploy phase: Princess Leia Organa deploys free as Greedo's escorted captive.
        B04Table.lightDeploysAsCaptive(scn, princess, scn.GetDSCard("greedo"));
        awards.AssertNotEarned(scn.LS, ID);
        // Dark is offered an action after Light's deploy and passes.
        scn.DSPass();

        // Same deploy phase: Strangle. Destiny 1 + 3 = 4 > 1 + 2 = 3: Greedo is lost, she is released.
        strangleGreedo(scn, princess);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnotherLeiaReleasedDoesNotEarnIt() {
        var scn = table();
        var leia = scn.GetLSCard("leia");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("greedo"));
        // Leia Organa (Premiere) is put in Greedo's custody directly (she cannot deploy as a captive).
        scn.CaptureCardWith(scn.GetDSCard("greedo"), leia);
        assertTrue(leia.isCaptive());
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(Phase.DEPLOY);

        // Destiny 1 + Leia Organa's power 3 = 4 > 3: Greedo is lost, she is released.
        strangleGreedo(scn, leia);

        awards.AssertNobodyEarned(ID);
    }
}
