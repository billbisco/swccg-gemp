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
 * Soon You Will Learn To Appreciate Me (soon-you-will-learn-to-appreciate-me), Captives &amp; Creatures, 1 point, Dark Side.
 * Catalog wording: "Your Jabba or bounty hunter escorts a captive Leia."
 * <p>
 * Changed by Bill 21 Dec 2026: Jabba or a bounty hunter, anywhere (was Jabba at the Audience Chamber), points 5 -&gt; 1,
 * matching Princess Leia Organa's "Deploys free as an escorted captive of Jabba, or a bounty hunter". Light's reward
 * for playing her is the new Really Made Jabba's Tail Wiggle.
 * Light puts Undercover on Leia Organa where Jabba The Hutt waits; in Dark's next deploy phase Dark plays Hutt Smooch
 * to capture her ('cover is broken') and seizes her with Jabba as her escort. Or Light deploys Princess Leia Organa as
 * the captive of Dark's Greedo, a bounty hunter.
 */
public class Achievement_soon_you_will_learn_to_appreciate_me_Tests {
    private static final String ID = "soon-you-will-learn-to-appreciate-me";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("leia", "1_017");     // Leia Organa (Premiere), a spy
                    put("undercover", "2_040");     // Undercover (A New Hope)
                    put("princess", "6_032");     // Princess Leia Organa (Jabba's Palace): deploys as a captive of Jabba or a bounty hunter
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");     // Jabba The Hutt (Jabba's Palace): may escort a captive
                    put("smooch", "6_155");     // Hutt Smooch (Jabba's Palace): capture an opponent's undercover spy
                    put("trooper", "1_194");     // Stormtrooper (Premiere)
                    put("greedo", "2_089");     // Greedo (A New Hope), a bounty hunter
                }});
    }

    @Test
    public void SoonYouWillLearnToAppreciateMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Soon You Will Learn To Appreciate Me", row.name());
        assertEquals("Your Jabba or bounty hunter escorts a captive Leia.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Light's deploy phase: Undercover goes on Leia at {@code site}, where {@code darkCards} wait. */
    private static void leiaGoesUndercoverAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... darkCards) {
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(site, leia);
        scn.MoveCardsToLocation(site, darkCards);
        B04Table.lightDeploys(scn, scn.GetLSCard("undercover"), leia, 5);
        assertTrue(leia.isUndercover());
    }

    /** Dark's next deploy phase: Hutt Smooch captures undercover Leia, seized by {@code escort}. */
    private static void huttSmoochCapturesLeia(VirtualTableScenario scn, PhysicalCardImpl escort) {
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToDSHand(scn.GetDSCard("smooch"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(2);
        scn.DSPlayCard(scn.GetDSCard("smooch"));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertFalse(leia.isUndercover());
        assertEquals(escort, leia.getAttachedTo());
    }

    @Test
    public void JabbaSeizingLeiaAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var jabba = scn.GetDSCard("jabba");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        leiaGoesUndercoverAt(scn, B04Table.chamber(scn), jabba);
        awards.AssertNobodyEarned(ID);

        huttSmoochCapturesLeia(scn, jabba);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JabbaSeizingLeiaAtAnotherSiteEarnsItForDarkOnly() {
        var scn = table();
        var jabba = scn.GetDSCard("jabba");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Jabba and Leia are at Tatooine: Marketplace, not the Audience Chamber.
        leiaGoesUndercoverAt(scn, B04Table.marketplace(scn), jabba);

        huttSmoochCapturesLeia(scn, jabba);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PrincessLeiaDeployedAsGreedosCaptiveEarnsItForDarkOnly() {
        var scn = table();
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("greedo"));

        // Light's deploy phase: Princess Leia Organa deploys free as the escorted captive of Greedo, a bounty hunter.
        B04Table.lightDeploysAsCaptive(scn, scn.GetLSCard("princess"), scn.GetDSCard("greedo"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AStormtrooperEscortingLeiaAtTheAudienceChamberDoesNotEarnIt() {
        var scn = table();
        var trooper = scn.GetDSCard("trooper");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Jabba is on table at Tatooine: Marketplace; the Stormtrooper (not a bounty hunter) seizes Leia at the Audience Chamber.
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("jabba"));
        leiaGoesUndercoverAt(scn, B04Table.chamber(scn), trooper);

        huttSmoochCapturesLeia(scn, trooper);

        awards.AssertNobodyEarned(ID);
    }
}
