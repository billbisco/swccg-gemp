package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Hero Of The Dune Sea (hero-of-the-dune-sea), People, 3 points, Generic.
 * Catalog wording: "Your Jawa weapon hits, steals or excludes from a battle an opponent's character."
 * <p>
 * Jawa Blaster (Dark): "If destiny -1 > defense value, target hit." Jawa Ion Gun (Light): "Targeted droid stolen if
 * destiny +1 > forfeit. Targeted non-droid character excluded from battle if destiny = defense value." All fired in
 * a battle at Dark's Tatooine: Marketplace.
 */
public class Achievement_hero_of_the_dune_sea_Tests {
    private static final String ID = "hero-of-the-dune-sea";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("jawa", "1_012");
                    put("iongun", "2_078");     // Jawa Ion Gun
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");
                    put("blaster", "2_159");    // Jawa Blaster
                    put("trooper", "1_194");
                    put("r1g4", "1_192");       // R1-G4, forfeit 3
                }});
    }

    @Test
    public void HeroOfTheDuneSeaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hero Of The Dune Sea", row.name());
        assertEquals("Your Jawa weapon hits, steals or excludes from a battle an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void JawaBlasterHittingARebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa"), rebel);
        scn.AttachCardsTo(scn.GetDSCard("jawa"), blaster);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 3 - 1 = 2 > defense value 1: hit.
        scn.PrepareDSDestiny(3);

        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(rebel.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JawaIonGunStealingR1G4EarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var r1g4 = scn.GetDSCard("r1g4");
        var iongun = scn.GetLSCard("iongun");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // R1-G4 has no ability, so a Stormtrooper gives Dark the presence a battle needs.
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa"), r1g4, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("jawa"), iongun);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 3 + 1 = 4 > forfeit 3: R1-G4 is stolen.
        scn.PrepareLSDestiny(3);

        scn.LSUseCardAction(iongun, "Fire");
        scn.LSChooseCard(r1g4);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertEquals(scn.LS, r1g4.getZoneOwner());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void JawaIonGunExcludingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var iongun = scn.GetLSCard("iongun");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("jawa"), iongun);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 1 = defense value 1: the Stormtrooper is excluded from the battle.
        scn.PrepareLSDestiny(1);

        scn.LSUseCardAction(iongun, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(trooper));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void JawaBlasterMissingEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa"), rebel);
        scn.AttachCardsTo(scn.GetDSCard("jawa"), blaster);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 2 - 1 = 1, not > defense value 1: miss.
        scn.PrepareDSDestiny(2);

        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(rebel.isHit());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void JawaIonGunMissingTheExactDefenseValueEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var iongun = scn.GetLSCard("iongun");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("jawa"), iongun);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
        // Destiny 2 is not the Stormtrooper's defense value 1: nothing happens.
        scn.PrepareLSDestiny(2);

        scn.LSUseCardAction(iongun, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper));

        awards.AssertNobodyEarned(ID);
    }
}
