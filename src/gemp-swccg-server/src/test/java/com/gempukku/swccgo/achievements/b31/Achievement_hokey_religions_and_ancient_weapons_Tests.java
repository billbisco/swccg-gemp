package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Hokey Religions And Ancient Weapons (hokey-religions-and-ancient-weapons), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle in which 2 or more of your characters fire an Ewok Bow, Ewok Spear, Electropole
 * (any), Gaderffii Stick, Gamorrean Ax or Vibro-Ax."
 * <p>
 * Light: Wicket and an Ewok Sentry, each with an Ewok Bow ("Draw destiny. Add 1 for each other Ewok present who is armed
 * with an Ewok Bow. Target hit if total destiny &gt; defense value."), with Luke Skywalker for power, against two
 * Stormtroopers at Tatooine: Marketplace. Dark: two Gamorrean Guards with Gamorrean Axes ("Target hit if destiny &gt;
 * defense value") against two Rebel Troopers. No battle destiny is drawn: power decides. Near miss: only Wicket fires.
 */
public class Achievement_hokey_religions_and_ancient_weapons_Tests {
    private static final String ID = "hokey-religions-and-ancient-weapons";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("wicket", "8_32");       // Wicket
                    put("sentry", "8_11");       // Ewok Sentry
                    put("bow1", "8_87");         // Ewok Bow
                    put("bow2", "8_87");
                    put("luke", "1_19");         // Luke Skywalker, power 3
                    put("rebel1", "1_28");       // Rebel Trooper, defense value 1
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("guard1", "6_105");      // Gamorrean Guard
                    put("guard2", "6_105");
                    put("ax1", "6_177");         // Gamorrean Ax
                    put("ax2", "6_177");
                    put("trooper1", "1_194");    // Stormtrooper, defense value 1
                    put("trooper2", "1_194");
                }});
    }

    /** An Ewok fires its bow at a Stormtrooper (1 Force): destiny 1 + 1 (the other Ewok with a bow) = 2 &gt; 1, hit. */
    private static void ewokFires(VirtualTableScenario scn, PhysicalCardImpl bow, PhysicalCardImpl target) {
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(bow, "Fire");
        scn.LSChooseCard(target);
        scn.PassResponses("Use 1 Force");
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(target.isHit());
    }

    /** The Ewoks, their bows and Luke face two Stormtroopers at the Marketplace; Light battles there. */
    private static void ewoksBattle(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wicket"), scn.GetLSCard("sentry"), scn.GetLSCard("luke"),
                scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(scn.GetLSCard("wicket"), scn.GetLSCard("bow1"));
        scn.AttachCardsTo(scn.GetLSCard("sentry"), scn.GetLSCard("bow2"));
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(marketplace);
    }

    /** Light wins on power (no battle destiny) and Dark pays the battle damage from its Reserve Deck. */
    private static void lightWins(VirtualTableScenario scn) {
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
    }

    /** Dark forfeits one of its 'hit' Stormtroopers, as the game requires. */
    private static void darkForfeits(VirtualTableScenario scn, PhysicalCardImpl hit) {
        scn.DSExpectDecision("Choose a card from battle to forfeit");
        scn.DSChooseCard(hit);
        scn.PassAllResponses();
    }

    @Test
    public void HokeyReligionsAndAncientWeaponsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hokey Religions And Ancient Weapons", row.name());
        assertEquals("You win a battle in which 2 or more of your characters fire an Ewok Bow, Ewok Spear, Electropole (any), Gaderffii Stick, Gamorrean Ax or Vibro-Ax.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoEwoksFiringBowsInABattleLightWinsEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ewoksBattle(scn);

        ewokFires(scn, scn.GetLSCard("bow1"), scn.GetDSCard("trooper1"));
        scn.DSPass();
        ewokFires(scn, scn.GetLSCard("bow2"), scn.GetDSCard("trooper2"));
        awards.AssertNotEarned(scn.LS, ID);
        lightWins(scn);
        darkForfeits(scn, scn.GetDSCard("trooper1"));
        darkForfeits(scn, scn.GetDSCard("trooper2"));
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tatooine: Marketplace", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OnlyOneEwokFiringEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ewoksBattle(scn);

        ewokFires(scn, scn.GetLSCard("bow1"), scn.GetDSCard("trooper1"));
        lightWins(scn);
        darkForfeits(scn, scn.GetDSCard("trooper1"));
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoGamorreanGuardsFiringAxesInABattleDarkWinsEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"),
                scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"));
        scn.AttachCardsTo(scn.GetDSCard("guard1"), scn.GetDSCard("ax1"));
        scn.AttachCardsTo(scn.GetDSCard("guard2"), scn.GetDSCard("ax2"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);

        // Each ax: destiny 2 > defense value 1, hit.
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("ax1"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel1"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("rebel1").isHit());
        scn.LSPass();
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("ax2"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel2"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("rebel2").isHit());

        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        // Light forfeits its two 'hit' Rebel Troopers.
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("rebel1"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("rebel2"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
