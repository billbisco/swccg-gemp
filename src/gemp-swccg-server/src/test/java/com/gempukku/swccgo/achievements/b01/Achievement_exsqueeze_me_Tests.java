package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Exsqueeze Me (exsqueeze-me), People, 3 points, Light Side.
 * Catalog wording: "You draw a Gungan for battle destiny and your Gungan General takes it into hand or your Captain
 * Tarpals deploys it."
 * <p>
 * Gungan General: "While in a battle, if you just drew a Gungan for battle destiny you may take that card into hand."
 * Captain Tarpals: "Once per turn, if you just drew a Gungan for battle destiny, may deploy that Gungan for free to
 * cancel that destiny and re-draw." The Gungan Warrior beside them ("While with another Gungan, draws one battle
 * destiny if unable to otherwise") gives Light its one battle destiny against a Stormtrooper.
 */
public class Achievement_exsqueeze_me_Tests {
    private static final String ID = "exsqueeze-me";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("general", "14_012");
                    put("tarpals", "14_007");
                    put("warrior1", "12_007");
                    put("warrior2", "12_007");  // the Gungan drawn for battle destiny
                    put("rebel", "1_028");      // a destiny that is no Gungan
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    /** Light battles with {@code leader} and a Gungan Warrior; {@code destiny} is on top and is drawn for battle destiny. */
    private static void lightDrawsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl leader, PhysicalCardImpl destiny) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, leader, scn.GetLSCard("warrior1"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.MoveCardsToTopOfLSReserveDeck(destiny);
        scn.LSChooseYes();
        scn.DSPass(); // COST_TO_DRAW_DESTINY_CARD
        scn.LSPass();
        scn.DSPass(); // ABOUT_TO_DRAW_DESTINY_CARD
        scn.LSPass();
        scn.DSPass(); // DESTINY_DRAWN: Light answers next
    }

    @Test
    public void ExsqueezeMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Exsqueeze Me", row.name());
        assertEquals("You draw a Gungan for battle destiny and your Gungan General takes it into hand or your Captain Tarpals deploys it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void GunganGeneralTakingTheGunganDestinyIntoHandEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDrawsBattleDestiny(scn, scn.GetLSCard("general"), scn.GetLSCard("warrior2"));
        scn.LSExpectDecision("Just drew");
        scn.LSUseCardAction(scn.GetLSCard("general"), "Take destiny card into hand");
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard("warrior2"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CaptainTarpalsDeployingTheGunganDestinyEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDrawsBattleDestiny(scn, scn.GetLSCard("tarpals"), scn.GetLSCard("warrior2"));
        scn.LSExpectDecision("Just drew");
        scn.LSUseCardAction(scn.GetLSCard("tarpals"), "Cancel destiny and cause re-draw");
        scn.LSExpectDecision("Choose where to deploy");
        scn.LSChooseCard(scn.GetLSStartingLocation());
        // The re-drawn destiny is a filler; the battle goes on to the damage segment.
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard("warrior2"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ARebelTrooperDrawnForBattleDestinyEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDrawsBattleDestiny(scn, scn.GetLSCard("general"), scn.GetLSCard("rebel"));
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("general"), "Take destiny card into hand"));
        scn.LSPass();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
