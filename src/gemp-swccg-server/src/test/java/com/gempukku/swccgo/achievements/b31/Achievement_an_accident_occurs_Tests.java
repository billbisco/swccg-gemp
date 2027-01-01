package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * An Accident Occurs (an-accident-occurs), Battle, 3 points, Generic.
 * Catalog wording: "Your Friendly Fire or Collateral Damage makes an opponent's character lost."
 * <p>
 * Both cards: "An accident occurs at the beginning of a battle at any site where opponent has at least two characters and
 * one weapon. Draw destiny. If destiny &lt; number of opponent's characters at that site, one is lost. (Opponent's
 * choice.)" At Tatooine: Marketplace, two characters of the battling side (one with a blaster) face one of the other side.
 * Near miss: a destiny of 2 against two characters, so nothing is lost.
 */
public class Achievement_an_accident_occurs_Tests {
    private static final String ID = "an-accident-occurs";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("ff", "1_80");           // Friendly Fire
                    put("rebel1", "1_28");       // Rebel Trooper
                    put("rebel2", "1_28");
                    put("blaster", "1_152");     // Blaster
                }},
                new HashMap<>() {{
                    put("cd", "1_237");          // Collateral Damage
                    put("trooper1", "1_194");    // Stormtrooper
                    put("trooper2", "1_194");
                    put("rifle", "1_312");       // Blaster Rifle
                }});
    }

    /** Dark battles at the Marketplace with two Stormtroopers (one armed); Light answers with Friendly Fire. */
    private static void lightPlaysFriendlyFire(VirtualTableScenario scn, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel1"));
        scn.AttachCardsTo(scn.GetDSCard("trooper1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToHand(scn.GetLSCard("ff"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(marketplace);
        scn.PrepareLSDestiny(destiny);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("ff"));
        scn.PassAllResponses();
    }

    @Test
    public void AnAccidentOccursCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("An Accident Occurs", row.name());
        assertEquals("Your Friendly Fire or Collateral Damage makes an opponent's character lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FriendlyFireMakingAStormtrooperLostEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 < 2 Stormtroopers: one is lost, Dark's choice.
        lightPlaysFriendlyFire(scn, 1);
        scn.DSChooseCard(scn.GetDSCard("trooper2"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("trooper2").getZone()));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FriendlyFireDrawingTwoAgainstTwoStormtroopersEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2, not < 2 Stormtroopers: nobody is lost.
        lightPlaysFriendlyFire(scn, 2);

        assertTrue(scn.GetDSCard("trooper1").getZone().isInPlay());
        assertTrue(scn.GetDSCard("trooper2").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CollateralDamageMakingARebelTrooperLostEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetDSCard("trooper1"));
        scn.AttachCardsTo(scn.GetLSCard("rebel1"), scn.GetLSCard("blaster"));
        scn.MoveCardsToHand(scn.GetDSCard("cd"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(marketplace);
        // Destiny 0 < 2 Rebel Troopers: one is lost, Light's choice.
        scn.PrepareDSDestiny(0);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("cd"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("rebel2"));
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("rebel2").getZone()));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
