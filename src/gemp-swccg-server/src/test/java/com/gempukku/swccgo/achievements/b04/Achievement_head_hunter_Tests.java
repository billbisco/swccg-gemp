package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Serial Head Hunter (head-hunter), Characters, 5 points, Dark Side.
 * Catalog wording: "Your Amanaman and/or Dannik Jerriko have 2 or more victims in one game."
 * <p>
 * Changed by Bill 21 Dec 2026: renamed from Head Hunter (that name went to the new first-victim row), and the victims of
 * Amanaman and Dannik Jerriko add together (Amanaman 1 + Dannik Jerriko 1 earns it).
 * <p>
 * Amanaman (Jabba's Palace): once per battle, may use 2 Force to 'behead' (place out of play) an opposing non-droid
 * character lost or forfeited where present. Dannik Jerriko (A New Hope): once per battle, may use 1 Force to 'eat the
 * soup' of (place out of play) an opposing non-droid character just lost or forfeited at the same site. Each battle here
 * is Dark's, at Tatooine: Marketplace, against one Rebel Trooper; nobody draws battle destiny and Light forfeits the
 * Rebel Trooper to pay the battle damage.
 */
public class Achievement_head_hunter_Tests {
    private static final String ID = "head-hunter";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel1", "1_028");     // Rebel Trooper (Premiere), power 1, forfeit 2
                    put("rebel2", "1_028");
                }},
                new HashMap<>() {{
                    put("amanaman", "6_092");     // Amanaman (Jabba's Palace), power 3
                    put("dannik", "2_084");     // Dannik Jerriko (A New Hope), power = 1 + total ability of its victims
                    put("trooper", "1_194");     // Stormtrooper (Premiere), power 1
                }});
    }

    @Test
    public void HeadHunterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Serial Head Hunter", row.name());
        assertEquals("Your Amanaman and/or Dannik Jerriko have 2 or more victims in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark's battle phase: Dark battles {@code rebel} at the Marketplace, Light forfeits it and {@code killer} takes it. */
    private static void darkBattlesAndTakesAVictim(VirtualTableScenario scn, PhysicalCardImpl rebel, PhysicalCardImpl killer,
                                                   String actionText, int damage) {
        var site = B04Table.marketplace(scn);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        // The Rebel Trooper's forfeit 2 pays it all (the tests owe 1 or 2).
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(rebel);
        scn.DSUseCardAction(killer, actionText);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, rebel.getZone());
        scn.PassAllResponses();
    }

    @Test
    public void AmanamanBeheadingTwoVictimsEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var amanaman = scn.GetDSCard("amanaman");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, amanaman, scn.GetLSCard("rebel1"));

        // First battle: Amanaman 3 against 1, Light owes 2. One victim.
        darkBattlesAndTakesAVictim(scn, scn.GetLSCard("rebel1"), amanaman, "'Behead'", 2);
        awards.AssertNobodyEarned(ID);

        // Dark's next turn, a second battle: Amanaman 3 against 1 again, Light owes 2. Second victim.
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        darkBattlesAndTakesAVictim(scn, scn.GetLSCard("rebel2"), amanaman, "'Behead'", 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneVictimEachForAmanamanAndDannikJerrikoEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var chamber = B04Table.chamber(scn);
        var amanaman = scn.GetDSCard("amanaman");
        var dannik = scn.GetDSCard("dannik");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, amanaman, scn.GetLSCard("rebel1"));
        scn.MoveCardsToLocation(chamber, dannik);

        // First battle: Amanaman 3 against 1, Light owes 2. Amanaman's one victim.
        darkBattlesAndTakesAVictim(scn, scn.GetLSCard("rebel1"), amanaman, "'Behead'", 2);
        awards.AssertNobodyEarned(ID);

        // Dark's next turn, Dannik Jerriko and a Stormtrooper at the Marketplace (Amanaman has left for the Audience
        // Chamber): 1 + 1 = 2 against 1, Light owes 1. Dannik Jerriko eats the soup: Dark's second victim.
        scn.MoveCardsToLocation(chamber, amanaman);
        scn.MoveCardsToLocation(site, dannik, scn.GetDSCard("trooper"), scn.GetLSCard("rebel2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        darkBattlesAndTakesAVictim(scn, scn.GetLSCard("rebel2"), dannik, "'Eat the soup'", 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }
}
