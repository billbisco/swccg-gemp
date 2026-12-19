package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Precise Attack (precise-attack), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Precise Attack hits an opponent's character or vehicle."
 * <p>
 * At Cloud City: Chasm Walkway two Stormtroopers (1_194) each carry a Blaster Rifle (1_312: "Draw destiny. Target hit if
 * destiny +1 > defense value") against Obi-Wan Kenobi (1_021, defense value 6: his ability). In the weapons segment
 * Dark plays Precise Attack (1_265): "Add all weapon destiny draws together. Apply that total separately for each
 * weapon." Near misses: Precise Attack draws too low; one rifle firing alone hits a Rebel Trooper (1_28).
 */
public class Achievement_precise_attack_Tests {
    private static final String ID = "precise-attack";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("obi", "1_021", "rebel", "1_28"),
                Map.of("st1", "1_194", "st2", "1_194", "rifle1", "1_312", "rifle2", "1_312", "precise", "1_265"));
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetLSCard("obi"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle1"));
        scn.AttachCardsTo(scn.GetDSCard("st2"), scn.GetDSCard("rifle2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("precise"));
        return scn;
    }

    /** Dark battles, plays Precise Attack on Obi-Wan with both rifles and draws {@code first} then {@code second}. */
    private static void preciseAttack(VirtualTableScenario scn, int first, int second) {
        var obi = scn.GetLSCard("obi");
        B33Table.darkBattles(scn, scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSPlayCard(scn.GetDSCard("precise"));
        scn.DSExpectDecision("Choose opponent's character or vehicle");
        scn.DSChooseCard(obi);
        scn.DSExpectDecision("Choose two or more weapons");
        scn.DSChooseCards(scn.GetDSCard("rifle1"), scn.GetDSCard("rifle2"));
        scn.PassAllResponses();
        // The combined total applies to each rifle in an order Dark chooses.
        scn.DSExpectDecision("Choose which weapon result applies first");
        scn.PlayerDecided(scn.DS, scn.DSGetCardChoices().getFirst());
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    @Test
    public void PreciseAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Precise Attack", row.name());
        assertEquals("Your Precise Attack hits an opponent's character or vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void PreciseAttackHittingObiWanEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var obi = scn.GetLSCard("obi");

        // 3 + 4 = 7, + 1 = 8 > Obi-Wan's defense value 6: hit (either draw alone would miss).
        preciseAttack(scn, 3, 4);

        assertTrue(obi.isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PreciseAttackMissingDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var obi = scn.GetLSCard("obi");

        // 1 + 1 = 2, + 1 = 3 is not more than defense value 6: a miss.
        preciseAttack(scn, 1, 1);

        assertFalse(obi.isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneRifleHittingWithoutPreciseAttackDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        B33Table.darkBattles(scn, scn.GetLSStartingLocation());
        // 5 + 1 = 6 > the Rebel Trooper's defense value 1: hit, by one rifle alone.
        B33Table.darkFires(scn, scn.GetDSCard("rifle1"), rebel, 5);

        assertTrue(rebel.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
