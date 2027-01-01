package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I've Made A Lot Of Special Modifications Myself (ive-made-a-lot-of-special-modifications-myself), Ships and places,
 * 3 points, Generic.
 * Catalog wording: "3 or more of your devices are on your starship at once."
 * <p>
 * Played with real cards in {@link StarshipTable}: a capital starship (any number of devices) carrying two devices
 * gets a third.
 */
public class Achievement_ive_made_a_lot_of_special_modifications_myself_Tests {
    private static final String ID = "ive-made-a-lot-of-special-modifications-myself";

    @Test
    public void IveMadeALotOfSpecialModificationsMyselfCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I've Made A Lot Of Special Modifications Myself", row.name());
        assertEquals("3 or more of your devices are on your starship at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AThirdDeviceOnTheStarDestroyerEarnsItForDarkOnly() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);
        var destroyer = scn.GetDSCard("destroyer");
        StarshipTable.atTatooine(scn, destroyer, scn.GetDSCard("tractorBeam"), scn.GetDSCard("shieldGenerators"));

        StarshipTable.darkDeploysOn(scn, scn.GetDSCard("tanks"), destroyer);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Imperial-Class Star Destroyer", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AThirdDeviceOnTheCorellianCorvetteEarnsItForLightOnly() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);
        var corvette = scn.GetLSCard("corvette");
        StarshipTable.atTatooine(scn, corvette, scn.GetLSCard("rectenna"), scn.GetLSCard("targeting"));

        StarshipTable.lightDeploysOn(scn, scn.GetLSCard("tanks"), corvette);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASecondDeviceEarnsNothing() {
        var scn = StarshipTable.table();
        var awards = AchievementRecorder.attach(scn);
        var destroyer = scn.GetDSCard("destroyer");
        StarshipTable.atTatooine(scn, destroyer, scn.GetDSCard("tractorBeam"));

        StarshipTable.darkDeploysOn(scn, scn.GetDSCard("tanks"), destroyer);

        awards.AssertNobodyEarned(ID);
    }
}
