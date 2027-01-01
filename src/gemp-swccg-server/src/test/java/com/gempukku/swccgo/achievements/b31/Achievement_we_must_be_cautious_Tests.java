package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * We Must Be Cautious (we-must-be-cautious), Battle, 1 point, Generic.
 * Catalog wording: "You fire a Mos Eisley Blaster."
 * <p>
 * Mos Eisley Blaster (both sides): "May target a character for free. Draw destiny. Target is forfeit -2 for remainder of
 * turn if destiny +2 > defense value." Dark's Ponda Baba and Light's Wookiee (alien warriors) carry one each at Tatooine:
 * Marketplace. Firing is the point: a shot that fails still counts. Near miss: the Wookiee fires a Bowcaster instead.
 */
public class Achievement_we_must_be_cautious_Tests {
    private static final String ID = "we-must-be-cautious";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("wookiee", "7_50");      // Wookiee, alien warrior
                    put("meb", "6_89");          // Mos Eisley Blaster (Light)
                    put("bowcaster", "2_77");    // Bowcaster
                    put("luke", "1_19");         // Luke Skywalker, ability 4
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");       // Ponda Baba, alien warrior
                    put("meb", "6_178");         // Mos Eisley Blaster (Dark)
                    put("trooper", "1_194");     // Stormtrooper, defense value 1
                }});
    }

    @Test
    public void WeMustBeCautiousCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Must Be Cautious", row.name());
        assertEquals("You fire a Mos Eisley Blaster.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PondaBabaFiringAMosEisleyBlasterThatFailsStillEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var meb = scn.GetDSCard("meb");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ponda"), luke);
        scn.AttachCardsTo(scn.GetDSCard("ponda"), meb);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 + 2 = 3, not > Luke's defense value 4: the shot fails.
        scn.PrepareDSDestiny(1);

        scn.DSUseCardAction(meb, "Fire");
        scn.DSChooseCard(luke);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(luke.isHit());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Mos Eisley Blaster", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheWookieeFiringAMosEisleyBlasterEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var meb = scn.GetLSCard("meb");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("wookiee"), meb);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 + 2 = 3 > defense value 1: the Stormtrooper is forfeit -2.
        scn.PrepareLSDestiny(1);

        scn.LSUseCardAction(meb, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TheWookieeFiringABowcasterEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var bowcaster = scn.GetLSCard("bowcaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("wookiee"), bowcaster);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareLSDestiny(1);

        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
