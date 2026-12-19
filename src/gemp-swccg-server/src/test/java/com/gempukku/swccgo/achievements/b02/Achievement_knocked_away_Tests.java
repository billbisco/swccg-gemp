package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Knocked Away (knocked-away), People, 3 points, Dark Side.
 * Catalog wording: "Your Gaderffii Stick knocks away an opponent's character's weapons."
 * <p>
 * Gaderffii Stick: "If a battle has just been initiated where present, target a character for free; draw two destiny.
 * If total destiny > 5, target's weapons are 'knocked away' (may not be used this battle)." A Tusken Raider with the
 * stick battles a Rebel Trooper armed with a Blaster Rifle at Tatooine: Marketplace.
 */
public class Achievement_knocked_away_Tests {
    private static final String ID = "knocked-away";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");
                    put("rifle", "1_153");      // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("tusken", "1_196");
                    put("stick", "1_315");      // Gaderffii Stick
                }});
    }

    @Test
    public void KnockedAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Knocked Away", row.name());
        assertEquals("Your Gaderffii Stick knocks away an opponent's character's weapons.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void GaderffiiStickKnockingAwayTheRebelsRifleEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var stick = scn.GetDSCard("stick");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken"), rebel);
        scn.AttachCardsTo(scn.GetDSCard("tusken"), stick);
        scn.AttachCardsTo(rebel, scn.GetLSCard("rifle"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        // Two destiny: 3 + 3 = 6 > 5.
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);

        scn.DSUseCardAction(stick, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw(2);
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ATotalOfFiveEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var stick = scn.GetDSCard("stick");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken"), rebel);
        scn.AttachCardsTo(scn.GetDSCard("tusken"), stick);
        scn.AttachCardsTo(rebel, scn.GetLSCard("rifle"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        // Two destiny: 2 + 3 = 5, not > 5.
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);

        scn.DSUseCardAction(stick, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw(2);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
