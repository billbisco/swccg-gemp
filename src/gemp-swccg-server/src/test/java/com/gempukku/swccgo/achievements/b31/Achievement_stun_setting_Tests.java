package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Stun Setting (stun-setting), Battle, 3 points, Generic.
 * Catalog wording: "Your Mos Eisley Blaster, Electropole, Jar Jar's Electropole, Captain Tarpals' Electropole, Ewok
 * Spear, Amidala's Blaster or IG-88's Neural Inhibitor succeeds against an opponent's character."
 * <p>
 * None of these weapons ever 'hit'. Dark's Ponda Baba fires a Mos Eisley Blaster ("Target is forfeit -2 for remainder of
 * turn if destiny +2 > defense value"); Light's Gungan Warrior fires an Electropole ("If destiny > defense value,
 * character is power -4 for remainder of turn"). Near miss: the Mos Eisley Blaster's shot at Luke fails.
 */
public class Achievement_stun_setting_Tests {
    private static final String ID = "stun-setting";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("gungan", "12_7");       // Gungan Warrior
                    put("pole", "14_65");        // Electropole
                    put("rebel", "1_28");        // Rebel Trooper, defense value 1
                    put("luke", "1_19");         // Luke Skywalker, defense value 4
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");       // Ponda Baba, alien warrior
                    put("meb", "6_178");         // Mos Eisley Blaster (Dark)
                    put("trooper", "1_194");     // Stormtrooper, defense value 1
                }});
    }

    private static void darkFiresAt(VirtualTableScenario scn, String target, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        var meb = scn.GetDSCard("meb");
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ponda"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("ponda"), meb);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(meb, "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void StunSettingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stun Setting", row.name());
        assertEquals("Your Mos Eisley Blaster, Electropole, Jar Jar's Electropole, Captain Tarpals' Electropole, Ewok Spear, Amidala's Blaster or IG-88's Neural Inhibitor succeeds against an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AMosEisleyBlasterShotThatSucceedsEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");
        int forfeit = scn.GetForfeit(rebel);

        // Destiny 1 + 2 = 3 > the Rebel Trooper's defense value 1: forfeit -2 for the rest of the turn, no 'hit'.
        darkFiresAt(scn, "rebel", 1);

        assertFalse(rebel.isHit());
        assertEquals(forfeit - 2, scn.GetForfeit(rebel));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Mos Eisley Blaster", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMosEisleyBlasterShotThatFailsEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var luke = scn.GetLSCard("luke");
        int forfeit = scn.GetForfeit(luke);

        // Destiny 1 + 2 = 3, not > Luke's defense value 4: nothing happens.
        darkFiresAt(scn, "luke", 1);

        assertEquals(forfeit, scn.GetForfeit(luke));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AnElectropoleShotThatSucceedsEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var pole = scn.GetLSCard("pole");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("gungan"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("gungan"), pole);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        assertEquals(1, scn.GetPower(trooper));
        // Destiny 2 > the Stormtrooper's defense value 1: power -4 for the rest of the turn (1 - 4, shown as 0).
        scn.PrepareLSDestiny(2);

        scn.LSUseCardAction(pole, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        assertEquals(0, scn.GetPower(trooper));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Electropole", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }
}
