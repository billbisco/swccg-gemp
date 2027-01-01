package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * He's All Yours, Bounty Hunter (hes-all-yours-bounty-hunter), People, 5 points, Generic.
 * Catalog wording: "A bounty on an opponent's character resolves for you."
 * <p>
 * Bounty (5_113): "Deploy on an opponent's non-droid character. If subsequently captured, seized by a bounty hunter, and then transferred to a prison, retrieve Force equal to character's forfeit -2." Bounty is Dark only. See {@link CaptureHarness}.
 */
public class Achievement_hes_all_yours_bounty_hunter_Tests {
    private static final String ID = "hes-all-yours-bounty-hunter";

    @Test
    public void HesAllYoursBountyHunterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He's All Yours, Bounty Hunter", row.name());
        assertEquals("A bounty on an opponent's character resolves for you.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BountyOnLeiaResolvesAndEarnsItForDarkOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.bobaAndLeiaAtTheDungeon(scn);
        CaptureHarness.bountyOnLeia(scn);
        CaptureHarness.bobaCapturesLeia(scn);
        CaptureHarness.bobaDeliversLeia(scn);
        int lostBefore = scn.GetDSLostPileCount();
        // Bounty: Leia's forfeit 6, +5 while Boba escorts her, -2 = 9. The Dungeon adds 2 for a bounty hunter's delivery.
        scn.DSChooseAction("Retrieve 9 Force");
        scn.PassAllResponses();
        assertEquals(11, lostBefore - scn.GetDSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeliveringACaptiveWithoutABountyEarnsNothing() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // No Bounty on Leia: the same capture and delivery retrieve nothing.
        CaptureHarness.bobaAndLeiaAtTheDungeon(scn);
        CaptureHarness.bobaCapturesLeia(scn);
        CaptureHarness.bobaDeliversLeia(scn);
        int lostBefore = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        // Only the Dungeon's 2 Force for a bounty hunter's delivery.
        assertEquals(2, lostBefore - scn.GetDSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
