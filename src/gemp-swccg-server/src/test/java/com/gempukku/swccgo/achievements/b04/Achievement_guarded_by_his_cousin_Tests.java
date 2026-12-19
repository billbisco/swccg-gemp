package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Guarded By His Cousin (guarded-by-his-cousin), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Saurin with Sai'torr Kal Fas takes part."
 * <p>
 * Light's Saurin, with Sai'torr Kal Fas on it, battles a Stormtrooper at Tatooine: Marketplace. Nobody draws
 * battle destiny, so power alone decides.
 */
public class Achievement_guarded_by_his_cousin_Tests {
    private static final String ID = "guarded-by-his-cousin";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("saurin", "2_020");     // Saurin (A New Hope), power 2, a warrior
                    put("saitorr", "1_064");     // Sai'torr Kal Fas (Premiere): on a warrior, power +1
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");     // Stormtrooper (Premiere), power 1
                }});
    }

    @Test
    public void GuardedByHisCousinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Guarded By His Cousin", row.name());
        assertEquals("You win a battle in which your Saurin with Sai'torr Kal Fas takes part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SaurinWithSaitorrKalFasWinningEarnsItForLightOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var saurin = scn.GetLSCard("saurin");
        var saitorr = scn.GetLSCard("saitorr");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, saurin, scn.GetDSCard("trooper"));
        // Sai'torr Kal Fas (an Effect, no deploy cost) deploys on the Saurin in Light's deploy phase.
        B04Table.lightDeploys(scn, saitorr, saurin, 0);
        assertEquals(saurin, saitorr.getAttachedTo());
        awards.AssertNobodyEarned(ID);
        // Saurin 2 + 1 (Sai'torr Kal Fas on a warrior) + 1 (its own text with Sai'torr attached) = 4.
        assertEquals(4, scn.GetPower(saurin));

        // Same turn, battle phase: 4 against 1. Dark owes 3.
        B04Table.lightBattlesThisTurnToDamage(scn, site);
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SaurinWithoutSaitorrKalFasWinningDoesNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("saurin"), scn.GetDSCard("trooper"));

        // Saurin 2 against 1: Light wins, but no Sai'torr Kal Fas. Dark owes 1.
        B04Table.lightBattlesAndWins(scn, site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
