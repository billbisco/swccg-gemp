package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Let The Wookiee Win (let-the-wookiee-win), People, 1 point, Generic. The "it happened to you" row of Wookiee Strangle.
 * Catalog wording: "Your character is lost to an opponent's Wookiee Strangle."
 * <p>
 * Wookiee Strangle (5_075): "Use 2 Force to target an opponent's non-droid character present with one of your
 * Wookiees. Both players draw destiny. Add ability and power. Target is lost if Wookiee's total destiny &gt; target's total
 * destiny." Wookiee Strangle is a Light Side Interrupt, so only Dark's characters can be lost to it.
 */
public class Achievement_let_the_wookiee_win_Tests {
    private static final String ID = "let-the-wookiee-win";

    @Test
    public void LetTheWookieeWinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Let The Wookiee Win", row.name());
        assertEquals("Your character is lost to an opponent's Wookiee Strangle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    /** Chewbacca: power 6, ability 2. Stormtrooper: power 1, ability 1. Kitik Keed'kak: power 8, ability 1. */
    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_003");
                    put("strangle", "5_075");
                    put("strangleCombo", "15_151"); // Wookiee Strangle & We'll Find Han
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("kitik", "1_183");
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

    /** Light plays Wookiee Strangle (2 Force) with Chewbacca on {@code target} in its deploy phase. */
    private static void strangle(VirtualTableScenario scn, String target, int lightDestiny, int darkDestiny) {
        strangle(scn, "strangle", target, lightDestiny, darkDestiny);
    }

    /** The same with {@code strangleKey}: Wookiee Strangle or the combo card Wookiee Strangle &amp; We'll Find Han. */
    private static void strangle(VirtualTableScenario scn, String strangleKey, String target, int lightDestiny, int darkDestiny) {
        var victim = scn.GetDSCard(target);
        var chewie = scn.GetLSCard("chewie");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), chewie, victim);
        scn.MoveCardsToLSHand(scn.GetLSCard(strangleKey));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.PrepareLSDestiny(lightDestiny);
        scn.PrepareDSDestiny(darkDestiny);

        scn.LSPlayCard(scn.GetLSCard(strangleKey));
        scn.LSChooseCard(victim);
        scn.LSChooseCard(chewie);
        // Dark passes the Force use and the play; both players draw destiny.
        scn.PassAllResponses();
    }

    @Test
    public void StormtrooperLostToWookieeStrangleEarnsItForDarkSideOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Chewbacca 1 + 2 + 6 = 9 against the Stormtrooper 1 + 1 + 1 = 3: lost.
        strangle(scn, "stormtrooper", 1, 1);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "wookiee-strangle");
    }

    @Test
    public void SurvivingWookieeStrangleEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Chewbacca 1 + 2 + 6 = 9 against Kitik 0 + 1 + 8 = 9: not greater, Kitik stays.
        strangle(scn, "kitik", 1, 0);
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("kitik").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void StormtrooperLostToWookieeStrangleAndWellFindHanEarnsItForDarkSideOnly() {
        // The combo card's first half is Wookiee Strangle, with the same text.
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Chewbacca 1 + 2 + 6 = 9 against the Stormtrooper 1 + 1 + 1 = 3: lost.
        strangle(scn, "strangleCombo", "stormtrooper", 1, 1);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
