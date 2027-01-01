package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Let Go Your Conscious Self (let-go-your-conscious-self), Battle, 3 points, Generic.
 * Catalog wording: "Your Seeker makes an opponent's character lost."
 * <p>
 * Played with real cards in {@link SeekerTable}: a warrior of ability 1 walks onto the site where a Seeker waits;
 * the Seeker makes it lost and is lost too.
 */
public class Achievement_let_go_your_conscious_self_Tests {
    private static final String ID = "let-go-your-conscious-self";

    @Test
    public void LetGoYourConsciousSelfCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Let Go Your Conscious Self", row.name());
        assertEquals("Your Seeker makes an opponent's character lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LeiaSeekerMakingTheRebelTrooperLostEarnsItForDarkOnly() {
        var scn = SeekerTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");
        SeekerTable.place(scn, scn.GetDSCard("seeker"), rebel);

        SeekerTable.lightWalksIn(scn, rebel);
        scn.LSExpectDecision("Choose card to be lost");
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(rebel.getZone()));
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("seeker").getZone()));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TaggeSeekerMakingTheStormtrooperLostEarnsItForLightOnly() {
        var scn = SeekerTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        SeekerTable.place(scn, scn.GetLSCard("seeker"), stormtrooper);

        SeekerTable.darkWalksIn(scn, stormtrooper);
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(stormtrooper.getZone()));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LeiaSeekerMakingDarksOwnStormtrooperLostEarnsNothing() {
        var scn = SeekerTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        SeekerTable.place(scn, scn.GetDSCard("seeker"), stormtrooper);

        // Leia Seeker counts any warrior of ability < 3, Dark's own Stormtrooper included.
        SeekerTable.darkWalksIn(scn, stormtrooper);
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(stormtrooper.getZone()));
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("seeker").getZone()));
        awards.AssertNobodyEarned(ID);
    }
}
