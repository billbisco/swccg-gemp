package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Powerless (powerless), Battle, 3 points, Generic.
 * Catalog wording: "You reduce an opponent's total power at a location to 0."
 * <p>
 * GEMP's own total power at the location (the number shown before battle destiny) must be 0, the opponent must have a
 * card there with printed power above 0, and one of the modifiers that brought it down must come from your card.
 * <ul>
 *   <li>In a battle: Light's Glancing Blow (5_49, Cloud City): "If you have a character with a lightsaber present in a
 *   battle with Vader, lose 1 Force to reduce Vader's power to zero." Obi-Wan Kenobi (1_21) with Obi-Wan's Lightsaber
 *   (1_157) battles Darth Vader (1_168, power 6) alone at Tatooine: Marketplace.</li>
 *   <li>Outside a battle: Dark's Disarmed (1_214, Premiere): "Character loses all weapons, is power -1 ..." on Light's
 *   Rebel Trooper (1_28, power 1) with a Blaster (1_152), present with Dark's Stormtrooper (1_194) and its Blaster
 *   Rifle (1_312) at the Marketplace.</li>
 *   <li>Near misses: Disarmed on Luke Skywalker (power 3) instead: Light's total power there is 2; Glancing Blow on
 *   Vader while a Stormtrooper (power 1) battles beside him.</li>
 * </ul>
 */
public class Achievement_powerless_Tests {
    private static final String ID = "powerless";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiWan", "1_21");
                    put("saber", "1_157");
                    put("glancing", "5_49");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("disarmed", "1_214");
                }});
        scn.StartGame();
        return scn;
    }

    /** Dark's control phase: Disarmed on Light's {@code victim} (carrying the Blaster) at the Marketplace. */
    private static void darkDisarms(VirtualTableScenario scn, PhysicalCardImpl victim) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, victim, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(victim, scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.DSDeployCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(victim);
        scn.PassAllResponses();
        assertEquals(victim, scn.GetDSCard("disarmed").getAttachedTo());
    }

    @Test
    public void PowerlessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Powerless", row.name());
        assertEquals("You reduce an opponent's total power at a location to 0.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    /** Light's Obi-Wan battles Vader (and {@code others}) at the Marketplace and plays Glancing Blow on Vader. */
    private static void glancingBlowOnVader(VirtualTableScenario scn, PhysicalCardImpl... others) {
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiWan"), vader);
        scn.MoveCardsToLocation(site, others);
        scn.AttachCardsTo(scn.GetLSCard("obiWan"), scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("glancing"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertEquals(6, scn.GetPower(vader));

        scn.LSPlayCard(scn.GetLSCard("glancing"), "Reset Vader's power to zero");
        scn.LSChooseCard(vader);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertEquals(0, scn.GetPower(vader));
    }

    @Test
    public void GlancingBlowOnALoneVaderInBattleEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        glancingBlowOnVader(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tatooine: Marketplace", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GlancingBlowOnVaderBesideAStormtrooperEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // The Stormtrooper (power 1) keeps Dark's total power at 1.
        glancingBlowOnVader(scn, scn.GetDSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DisarmingAPowerOneRebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        darkDisarms(scn, rebel);
        // Power 1 - 1 = 0: Light's only card at the Marketplace.
        assertEquals(0, scn.GetPower(rebel));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DisarmingLukeLeavesPowerTwoAndEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var luke = scn.GetLSCard("luke");

        darkDisarms(scn, luke);
        assertEquals(2, scn.GetPower(luke));

        awards.AssertNobodyEarned(ID);
    }
}
