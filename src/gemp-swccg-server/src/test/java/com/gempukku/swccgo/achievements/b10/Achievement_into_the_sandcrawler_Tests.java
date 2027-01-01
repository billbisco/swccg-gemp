package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Into The Sandcrawler (into-the-sandcrawler), Plays, 3 points, Generic.
 * Catalog wording: "Your Magnetic Suction Tube sucks up an opponent's character."
 * <p>
 * Table and steps in {@link SuctionTube}. The targets are troopers of ability 1, so destiny 2 or more sucks them up
 * and destiny 1 fails.
 */
public class Achievement_into_the_sandcrawler_Tests {
    private static final String ID = "into-the-sandcrawler";

    @Test
    public void IntoTheSandcrawlerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Sandcrawler", row.name());
        assertEquals("Your Magnetic Suction Tube sucks up an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarksTubeSuckingUpARebelTrooperEarnsItForDarkOnly() {
        var scn = SuctionTube.table();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, true, rebel);

        // Destiny 3 > ability 1: sucked up into Light's Used Pile.
        SuctionTube.darkSucks(scn, rebel, 3);
        assertEquals(Zone.TOP_OF_USED_PILE, rebel.getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightsTubeSuckingUpAStormtrooperEarnsItForLightOnly() {
        var scn = SuctionTube.table();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, false, trooper);

        // Destiny 3 > ability 1: sucked up into Dark's Used Pile.
        SuctionTube.lightSucks(scn, trooper, 3);
        assertEquals(Zone.TOP_OF_USED_PILE, trooper.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ADestinyThatDoesNotBeatTheAbilityDoesNotEarnIt() {
        var scn = SuctionTube.table();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, true, rebel);

        // Destiny 1 is not > ability 1: the Rebel Trooper stays.
        SuctionTube.darkSucks(scn, rebel, 1);
        assertEquals(Zone.AT_LOCATION, rebel.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
