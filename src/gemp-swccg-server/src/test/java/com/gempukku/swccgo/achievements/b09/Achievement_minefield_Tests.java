package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Minefield (minefield), Battle, 3 points, Generic.
 * Catalog wording: "Your mine makes an opponent's character, vehicle or starship lost."
 * <p>
 * An Infantry Mine sits at Tatooine: Marketplace (an exterior site) next to its owner's mining droid. It 'explodes'
 * when an opponent's character deploys there: destiny is drawn, and the character is lost if destiny + 2 is greater
 * than its defense value (ability). The mine is lost either way.
 */
public class Achievement_minefield_Tests {
    private static final String ID = "minefield";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, ability 1
                    put("luke", "1_19");        // Luke Skywalker, ability 4
                    put("linv8k", "1_18");      // LIN-V8K, mining droid
                    put("mine", "3_76");        // Infantry Mine
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper, ability 1
                    put("linv8m", "1_186");     // LIN-V8M, mining droid
                    put("mine", "3_160");       // Infantry Mine
                }});
    }

    @Test
    public void MinefieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Minefield", row.name());
        assertEquals("Your mine makes an opponent's character, vehicle or starship lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarksInfantryMineKillingARebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("linv8m"));
        scn.AttachCardsTo(site, scn.GetDSCard("mine"));

        // 1 + 2 = 3 > defense value 1: the Rebel Trooper is lost.
        lightDeploysOntoTheMine(scn, rebel, 1);
        assertTrue(scn.GetLSLostPile().contains(rebel));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightsInfantryMineKillingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("linv8k"));
        scn.AttachCardsTo(site, scn.GetLSCard("mine"));
        scn.MoveCardsToDSHand(trooper);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(trooper);
        scn.DSChooseCard(site);
        // 1 + 2 = 3 > defense value 1: the Stormtrooper is lost.
        scn.PrepareLSDestiny(1);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeSurvivingTheMineDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var mine = scn.GetDSCard("mine");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("linv8m"));
        scn.AttachCardsTo(site, mine);

        // 1 + 2 = 3 is not greater than Luke's defense value 4: only the mine itself is lost.
        lightDeploysOntoTheMine(scn, luke, 1);
        assertTrue(luke.getZone().isInPlay());
        assertTrue(scn.GetDSLostPile().contains(mine));

        awards.AssertNobodyEarned(ID);
    }

    /** Light deploys {@code character} from hand to the Marketplace, where Dark's mine waits; Dark draws {@code destiny}. */
    private static void lightDeploysOntoTheMine(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl character, int destiny) {
        scn.MoveCardsToLSHand(character);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(character);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.PassAllResponses();
    }
}
