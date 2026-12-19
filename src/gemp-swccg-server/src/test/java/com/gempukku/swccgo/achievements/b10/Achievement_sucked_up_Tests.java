package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Sucked Up (sucked-up), Plays, 1 point, Generic. The "it happened to you" row of Into The Sandcrawler.
 * Catalog wording: "Your character is sucked up by an opponent's Magnetic Suction Tube."
 * <p>
 * Table and steps in {@link SuctionTube}. The targets are troopers of ability 1.
 */
public class Achievement_sucked_up_Tests {
    private static final String ID = "sucked-up";

    @Test
    public void SuckedUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sucked Up", row.name());
        assertEquals("Your character is sucked up by an opponent's Magnetic Suction Tube.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsRebelTrooperSuckedUpEarnsItForLightOnly() {
        var scn = SuctionTube.table();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, true, rebel);

        // Destiny 3 > ability 1.
        SuctionTube.darkSucks(scn, rebel, 3);
        assertEquals(Zone.TOP_OF_USED_PILE, rebel.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksStormtrooperSuckedUpEarnsItForDarkOnly() {
        var scn = SuctionTube.table();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, false, trooper);

        // Destiny 3 > ability 1.
        SuctionTube.lightSucks(scn, trooper, 3);
        assertEquals(Zone.TOP_OF_USED_PILE, trooper.getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SurvivingTheTubeDoesNotEarnIt() {
        var scn = SuctionTube.table();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuctionTube.arrange(scn, true, rebel);

        // Destiny 1 is not > ability 1.
        SuctionTube.darkSucks(scn, rebel, 1);
        assertEquals(Zone.AT_LOCATION, rebel.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
