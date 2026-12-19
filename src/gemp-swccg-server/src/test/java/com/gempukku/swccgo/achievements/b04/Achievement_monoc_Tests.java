package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Monoc (monoc), People, 3 points, Dark Side.
 * Catalog wording: "Your Myo or Abyssins 'regenerate' 2 or more times in one game."
 * <p>
 * Myo (Premiere): if lost or forfeited as a result of a battle, 'regenerates' (placed on top of the Used Pile).
 * Abyssin (Jabba's Palace): if lost or forfeited during a battle, may use 2 Force to 'regenerate' (placed in the Used
 * Pile). Light's Chewbacca and two Wookiees battle Myo and an Abyssin at Tatooine: Marketplace; Dark forfeits both.
 */
public class Achievement_monoc_Tests {
    private static final String ID = "monoc";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("chewie", "2_003");     // Chewbacca (A New Hope), power 6
                    put("wookiee1", "7_050");   // Wookiee (Special Edition), power 4
                    put("wookiee2", "7_050");
                }},
                new HashMap<>() {{
                    put("myo", "1_189");        // Myo (Premiere), power 3, forfeit 5
                    put("abyssin", "6_091");    // Abyssin (Jabba's Palace), power 2, forfeit 2
                    put("chevin", "6_099");     // Chevin (Jabba's Palace), power 2, forfeit 2: not an Abyssin
                }});
    }

    @Test
    public void MonocCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Monoc", row.name());
        assertEquals("Your Myo or Abyssins 'regenerate' 2 or more times in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void MyoAndAnAbyssinRegeneratingInOneBattleEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var myo = scn.GetDSCard("myo");
        var abyssin = scn.GetDSCard("abyssin");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, myo, abyssin, scn.GetLSCard("chewie"), scn.GetLSCard("wookiee1"), scn.GetLSCard("wookiee2"));
        scn.EnsureDSForcePile(2);

        B04Table.lightBattlesToDamage(scn, site);
        // 6 + 4 + 4 = 14 against Myo 3 + Abyssin 2 = 5: Dark owes 9.
        assertEquals(9, scn.GetUnpaidDSBattleDamage());
        // Myo forfeits for 5 and 'regenerates' at once (required).
        scn.DSPayBattleDamageFromCardInPlay(myo);
        assertEquals(Zone.USED_PILE, GameUtils.getZoneFromZoneTop(myo.getZone()));
        awards.AssertNobodyEarned(ID);
        // Abyssin forfeits for 2; Dark uses 2 Force to 'regenerate' it.
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        scn.DSChooseCard(abyssin);
        // Light, the battle's initiator, is asked first and passes.
        scn.LSPass();
        scn.DSUseCardAction(abyssin, "'Regenerate'");
        scn.PassAllResponses();
        assertEquals(Zone.USED_PILE, GameUtils.getZoneFromZoneTop(abyssin.getZone()));
        // 9 - 5 - 2 = 2 left, from the Reserve Deck.
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MyoRegeneratingOnceDoesNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var myo = scn.GetDSCard("myo");
        var chevin = scn.GetDSCard("chevin");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, myo, chevin, scn.GetLSCard("chewie"), scn.GetLSCard("wookiee1"), scn.GetLSCard("wookiee2"));

        B04Table.lightBattlesToDamage(scn, site);
        // 14 against Myo 3 + Chevin 2 = 5: Dark owes 9.
        assertEquals(9, scn.GetUnpaidDSBattleDamage());
        scn.DSPayBattleDamageFromCardInPlay(myo);
        assertEquals(Zone.USED_PILE, GameUtils.getZoneFromZoneTop(myo.getZone()));
        // The Chevin is forfeited and stays in the Lost Pile: it does not 'regenerate'.
        scn.DSPayBattleDamageFromCardInPlay(chevin);
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(chevin.getZone()));
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
