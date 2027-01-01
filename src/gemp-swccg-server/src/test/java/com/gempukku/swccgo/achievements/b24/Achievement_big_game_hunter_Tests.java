package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Big Game Hunter (big-game-hunter), Battle, 3 points, Generic.
 * Catalog wording: "Your Luke's Hunting Rifle or URoRRuR'R'R's Hunting Rifle hits a character or creature."
 * <p>
 * Luke's Hunting Rifle (2_79, Light) and URoRRuR'R'R's Hunting Rifle (2_162, Dark): "May target a character or
 * creature using 1 Force. Draw destiny. Subtract 1 if targeting a character. ... Target hit if total destiny &gt;
 * defense value." Luke Skywalker (1_19) and URoRRuR'R'R (2_108) carry them at Tatooine: Marketplace against a
 * Stormtrooper (1_194) or a Rebel Trooper (1_28), defense value 1.
 */
public class Achievement_big_game_hunter_Tests {
    private static final String ID = "big-game-hunter";

    @Test
    public void BigGameHunterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Big Game Hunter", row.name());
        assertEquals("Your Luke's Hunting Rifle or URoRRuR'R'R's Hunting Rifle hits a character or creature.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lukesRifle", "2_79");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("urorrurrr", "2_108");
                    put("tuskenRifle", "2_162");
                    put("stormtrooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    /** Luke with his rifle and the Stormtrooper at the Marketplace; Light battles there and fires, destiny {@code destiny}. */
    private static void lukeFires(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukesRifle"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("lukesRifle"), "Fire");
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
    }

    @Test
    public void LukesHuntingRifleHittingTheStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 - 1 for a character = 2 > defense value 1.
        lukeFires(scn, 3);

        assertTrue(scn.GetDSCard("stormtrooper").isHit());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void UrorrurrrsHuntingRifleHittingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("urorrurrr"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("urorrurrr"), scn.GetDSCard("tuskenRifle"));
        scn.DSActivateForceCheat(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);

        // Destiny 3 - 1 for a character = 2 > defense value 1.
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("tuskenRifle"), "Fire");
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LukesHuntingRifleMissingEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 - 1 = 1, not more than defense value 1.
        lukeFires(scn, 2);

        assertFalse(scn.GetDSCard("stormtrooper").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
