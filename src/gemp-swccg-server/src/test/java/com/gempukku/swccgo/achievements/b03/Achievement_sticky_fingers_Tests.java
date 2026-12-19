package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Sticky Fingers (sticky-fingers), People, 3 points, Light Side.
 * Catalog wording: "Your Kabe, your Chadra-Fan or your Retractable Arm 'steals' an opponent's weapon or device."
 * <p>
 * Kabe (Premiere), in Light's control phase: target an opponent's weapon or device at the same site, draw destiny; if
 * destiny &lt; the target's destiny, Kabe 'steals' it. Chadra-Fan (Jabba's Palace), in Light's control phase: glance at
 * a random card in the opponent's hand; if it is a character weapon, may 'steal' it into hand. Retractable Arm
 * (Dagobah), deployed on an R-unit droid (here R2-X2 (Artoo-Extoo), Premiere), once in Light's control phase: use 1 Force
 * to target a weapon or device present, draw destiny; if destiny &gt; 2, the target is 'stolen' onto the droid. The
 * weapon is Dark's Blaster Rifle (destiny 3).
 */
public class Achievement_sticky_fingers_Tests {
    private static final String ID = "sticky-fingers";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("kabe", "1_014");
                    put("chadrafan", "6_009");
                    put("artoo", "1_024");
                    put("arm", "4_015");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                }});
    }

    @Test
    public void StickyFingersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sticky Fingers", row.name());
        assertEquals("Your Kabe, your Chadra-Fan or your Retractable Arm 'steals' an opponent's weapon or device.",
                row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Kabe and the Stormtrooper with its Blaster Rifle at the Marketplace; Kabe tries to steal the rifle. */
    private static void kabeTriesToSteal(VirtualTableScenario scn, int destiny) {
        var site = B03Table.marketplace(scn);
        var kabe = scn.GetLSCard("kabe");
        var rifle = scn.GetDSCard("rifle");
        scn.MoveCardsToLocation(site, kabe, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(kabe, "Steal");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
    }

    @Test
    public void KabeStealingTheBlasterRifleEarnsItForLightOnly() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0 < the Blaster Rifle's destiny 3: stolen.
        kabeTriesToSteal(scn, 0);
        assertEquals(scn.GetLSCard("kabe"), scn.GetDSCard("rifle").getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void KabesDestinyEqualToTheRiflesDoesNotEarnIt() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 is not < 3: the steal fails and the rifle stays with the Stormtrooper.
        kabeTriesToSteal(scn, 3);
        assertEquals(scn.GetDSCard("trooper"), scn.GetDSCard("rifle").getAttachedTo());

        awards.AssertNobodyEarned(ID);
    }

    /** The Blaster Rifle is the only card in Dark's hand; Chadra-Fan glances at it. */
    private static void chadraFanGlances(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(B03Table.chamber(scn), scn.GetLSCard("chadrafan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetDSHandCount());
        scn.LSUseCardAction(scn.GetLSCard("chadrafan"), "Reveal");
        scn.PassAllResponses();
        // Light sees the Blaster Rifle, then is asked whether to 'steal' it.
        scn.LSDismissRevealedCards();
        scn.LSExpectDecision("into hand?");
    }

    @Test
    public void ChadraFanStealingTheBlasterRifleFromHandEarnsItForLightOnly() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        chadraFanGlances(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(scn.GetDSCard("rifle")));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ChadraFanLeavingTheRifleInHandDoesNotEarnIt() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        chadraFanGlances(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(scn.GetDSCard("rifle")));

        awards.AssertNobodyEarned(ID);
    }

    /**
     * R2-X2 carrying Retractable Arm and the Stormtrooper with its Blaster Rifle at the Marketplace; in Light's control
     * phase the Arm targets the rifle (1 Force) and draws destiny.
     */
    private static void armTriesToSteal(VirtualTableScenario scn, int destiny) {
        var site = B03Table.marketplace(scn);
        var artoo = scn.GetLSCard("artoo");
        var arm = scn.GetLSCard("arm");
        var rifle = scn.GetDSCard("rifle");
        scn.MoveCardsToLocation(site, artoo, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(artoo, arm);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(arm, "Steal");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
    }

    @Test
    public void RetractableArmStealingTheBlasterRifleEarnsItForLightOnly() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 > 2: the rifle is 'stolen' onto R2-X2.
        armTriesToSteal(scn, 3);
        assertEquals(scn.GetLSCard("artoo"), scn.GetDSCard("rifle").getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RetractableArmDestinyOfTwoDoesNotEarnIt() {
        var scn = table();
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 is not > 2: the steal fails and the rifle stays with the Stormtrooper.
        armTriesToSteal(scn, 2);
        assertEquals(scn.GetDSCard("trooper"), scn.GetDSCard("rifle").getAttachedTo());

        awards.AssertNobodyEarned(ID);
    }
}
