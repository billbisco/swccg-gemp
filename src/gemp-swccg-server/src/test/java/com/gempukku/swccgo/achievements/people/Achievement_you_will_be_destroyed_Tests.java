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
 * You Will Be Destroyed (you-will-be-destroyed), People, 5 points, Generic.
 * Catalog wording: "Your Force Lightning makes an opponent's character lost."
 * <p>
 * Force Lightning (9_136) LOST: "Draw destiny. Target lost if destiny +1 &gt; defense value." The Rebel Trooper's defense
 * value is its ability, 1. Only Dark has Force Lightning, so only Dark can earn it.
 */
public class Achievement_you_will_be_destroyed_Tests {
    private static final String ID = "you-will-be-destroyed";

    @Test
    public void YouWillBeDestroyedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Will Be Destroyed", row.name());
        assertEquals("Your Force Lightning makes an opponent's character lost.", row.description());
        assertEquals(5, row.points());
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

    /** USED: target is defense value -4 for the turn. */
    private static void usedOn(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.DSPlayCard(scn.GetDSCard("lightning"), "USED");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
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
    public void LightningLosesTheTrooperAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 1 + 1 = 2 > defense value 1: lost.
        lostOn(scn, scn.GetLSCard("trooper"), 1);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightningThatMissesEarnsNothing() {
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
    public void LightningThatLosesYourOwnAdvisorEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn);

        // Destiny 7 + 1 = 8 > Janus's defense value 4: Dark loses its own character.
        lostOn(scn, scn.GetDSCard("janus"), 7);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("janus"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ForceLightningAndRiseMyFriendLosesTheTrooperAndEarnsItForDarkOnly() {
        // The combo card's first half is Force Lightning, with the same text.
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ready(scn, "lightningCombo");

        // Destiny 1 + 1 = 2 > defense value 1: lost.
        lostOn(scn, "lightningCombo", scn.GetLSCard("trooper"), 1);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
