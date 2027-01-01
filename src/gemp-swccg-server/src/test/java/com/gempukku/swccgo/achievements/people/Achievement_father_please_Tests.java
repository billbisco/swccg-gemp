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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Father, Please! (father-please), People, 1 point, Generic. The "it happened to you" row of You Will Be Destroyed.
 * Catalog wording: "Your character is lost to an opponent's Force Lightning."
 * <p>
 * Force Lightning (9_136) LOST: "Draw destiny. Target lost if destiny +1 &gt; defense value." The Rebel Trooper's defense
 * value is its ability, 1. Only Dark has Force Lightning, so only Light's characters can be lost to an opponent's.
 */
public class Achievement_father_please_Tests {
    private static final String ID = "father-please";

    @Test
    public void FatherPleaseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Father, Please!", row.name());
        assertEquals("Your character is lost to an opponent's Force Lightning.", row.description());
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
                    put("lightningCombo", "15_242"); // Force Lightning & Rise, My Friend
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
        ready(scn, "lightning");
    }

    /** The same with {@code lightningKey} in hand: Force Lightning or the combo card Force Lightning &amp; Rise, My Friend. */
    private static void ready(VirtualTableScenario scn, String lightningKey) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetDSCard("janus"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard(lightningKey));
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** LOST: the Emperor loses immunity and is defense value -2; destiny + 1 &gt; target's defense value makes it lost. */
    private static void lostOn(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        lostOn(scn, "lightning", target, destiny);
    }

    /** The same, played with {@code lightningKey}. */
    private static void lostOn(VirtualTableScenario scn, String lightningKey, PhysicalCardImpl target, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard(lightningKey), "LOST");
        scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void TrooperLostToForceLightningEarnsItForLightSideOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 1 + 1 = 2 > defense value 1: lost.
        lostOn(scn, scn.GetLSCard("trooper"), 1);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "you-will-be-destroyed");
    }

    @Test
    public void SurvivingForceLightningEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 0 + 1 = 1 is not > defense value 1: the trooper stays.
        lostOn(scn, scn.GetLSCard("trooper"), 0);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LosingYourOwnAdvisorToYourOwnLightningEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 7 + 1 = 8 > Janus's defense value 4: Dark loses its own character, not to an opponent's Lightning.
        lostOn(scn, scn.GetDSCard("janus"), 7);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("janus"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TrooperLostToForceLightningAndRiseMyFriendEarnsItForLightSideOnly() {
        // The combo card's first half is Force Lightning, with the same text.
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn, "lightningCombo");

        // Destiny 1 + 1 = 2 > defense value 1: lost.
        lostOn(scn, "lightningCombo", scn.GetLSCard("trooper"), 1);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
