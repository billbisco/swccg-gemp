package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Your Friend Is Quite A Mercenary (your-friend-is-quite-a-mercenary), People, 5 points, Generic.
 * Catalog wording: "Your Oo-ta Goo-ta, Solo? or Quite A Mercenary makes the characters an opponent just transported
 * captured or lost."
 * <p>
 * Played with real cards in {@link TransportTable}: Nabrun Leids transports Han Solo and Dark answers with Oo-ta Goo-ta,
 * Solo?; Elis Helrot transports a Stormtrooper and Light answers with Quite A Mercenary.
 */
public class Achievement_your_friend_is_quite_a_mercenary_Tests {
    private static final String ID = "your-friend-is-quite-a-mercenary";

    @Test
    public void YourFriendIsQuiteAMercenaryCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Friend Is Quite A Mercenary", row.name());
        assertEquals("Your Oo-ta Goo-ta, Solo? or Quite A Mercenary makes the characters an opponent just transported captured or lost.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void OotaGootaCapturingTheTransportedHanEarnsItForDarkOnly() {
        var scn = TransportTable.table();
        var han = scn.GetLSCard("han");
        var awards = AchievementRecorder.attach(scn);

        TransportTable.nabrunTransports(scn, han);
        // 2 Force: Nabrun is lost and Han, a Rebel just transported, is captured; Vader seizes him.
        scn.DSPlayCard(scn.GetDSCard("oota"), "capture Rebels");
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();

        assertTrue(han.isCaptive());
        assertEquals(scn.GetDSCard("vader"), han.getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Han Solo", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void QuiteAMercenaryMakingTheTransportedStormtrooperLostEarnsItForLightOnly() {
        var scn = TransportTable.table();
        var storm = scn.GetDSCard("storm");
        var awards = AchievementRecorder.attach(scn);

        TransportTable.elisTransportsStormtrooper(scn);
        // 2 Force: Elis and the Stormtrooper just transported are lost.
        scn.LSPlayCard(scn.GetLSCard("quite"), "Elis");
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(storm));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OotaGootaAfterTransportingTalzCapturesNobodyAndEarnsNothing() {
        var scn = TransportTable.table();
        var talz = scn.GetLSCard("talz");
        var awards = AchievementRecorder.attach(scn);

        // Talz is not a Rebel: Nabrun is lost, but nobody is captured.
        TransportTable.nabrunTransports(scn, talz);
        scn.DSPlayCard(scn.GetDSCard("oota"), "capture Rebels");
        scn.PassAllResponses();

        assertFalse(talz.isCaptive());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("nabrun")));
        awards.AssertNobodyEarned(ID);
    }
}
