package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Price On Your Head (the-price-on-your-head), People, 1 point, Generic.
 * Catalog wording: "A bounty on your character resolves for an opponent."
 * <p>
 * Bounty (5_113) on Leia Organa, captured and seized by Boba Fett, then delivered to Jabba's Palace: Dungeon. See {@link CaptureHarness}.
 */
public class Achievement_the_price_on_your_head_Tests {
    private static final String ID = "the-price-on-your-head";

    @Test
    public void ThePriceOnYourHeadCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Price On Your Head", row.name());
        assertEquals("A bounty on your character resolves for an opponent.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BountyOnLeiaResolvesAndEarnsItForLightOnly() {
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

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CaptiveWithoutABountyEarnsNothing() {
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
