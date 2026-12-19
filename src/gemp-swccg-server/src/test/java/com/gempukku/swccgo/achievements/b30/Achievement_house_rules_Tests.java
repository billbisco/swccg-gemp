package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * House Rules (house-rules), Ships and places, 3 points, Generic.
 * Catalog wording: "Your gambler at Cloud City: Casino wins Cloud City Sabacc and you retrieve Force."
 * <p>
 * Cloud City: Casino (7_111 Light's, 7_269 Dark's; the owner's side: "Whenever your gambler present here wins Cloud City
 * Sabacc, retrieve 2 Force (3 if Lando)."). Cloud City Sabacc (5_39 Light, 5_134 Dark; requirements: a gambler, thief
 * or smuggler on Cloud City). Lando Calrissian (5_5 Light, 5_99 Dark) is a gambler. The opponent has no character on
 * Cloud City, so it plays an unseen adversary. Each player's two sabacc cards are stacked on top of the Reserve Deck and
 * nobody draws a third. Three filler cards wait in each Lost Pile.
 */
public class Achievement_house_rules_Tests {
    private static final String ID = "house-rules";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("casino", "7_111");
                    put("lando", "5_5");
                    put("sabacc", "5_39");
                }},
                new HashMap<>() {{
                    put("casino", "7_269");
                    put("lando", "5_99");
                    put("sabacc", "5_134");
                }});
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        return scn;
    }

    /** In Dark's activate phase Light's Lando (at {@code site}) plays sabacc: 3 + 4 = 7 against Dark's 1 + 2 = 3. */
    private static void lightLandoWinsAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var lando = scn.GetLSCard("lando");
        scn.MoveCardsToLocation(site, lando);
        scn.MoveCardsToLSHand(scn.GetLSCard("sabacc"));
        scn.DSPass();
        scn.DSChooseYes();
        var three = scn.GetLSDestiny(3);
        var one = scn.GetDSDestiny(1);
        scn.MoveCardsToTopOfLSReserveDeck(three, scn.GetLSDestiny(4));
        scn.MoveCardsToTopOfDSReserveDeck(one, scn.GetDSDestiny(2));
        scn.LSPlayCard(scn.GetLSCard("sabacc"));
        scn.LSChooseCard(lando);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose card to be lost");
        assertEquals(7, scn.GetLSSabaccTotal());
        assertEquals(3, scn.GetDSSabaccTotal());
        scn.LSChooseCard(one);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.LSChooseCard(three);
        scn.PassAllResponsesUntil("Choose Activate action or Pass");
    }

    @Test
    public void HouseRulesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("House Rules", row.name());
        assertEquals("Your gambler at Cloud City: Casino wins Cloud City Sabacc and you retrieve Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightLandoWinningAtTheCasinoEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var casino = scn.GetLSCard("casino");
        scn.MoveLocationToTable(casino);

        lightLandoWinsAt(scn, casino);

        // Lando: retrieve 3, all three cards of Light's Lost Pile.
        assertEquals(0, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkLandoWinningAtTheCasinoEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var casino = scn.GetDSCard("casino");
        var lando = scn.GetDSCard("lando");
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, lando);
        scn.MoveCardsToDSHand(scn.GetDSCard("sabacc"));
        scn.SkipToPhase(Phase.CONTROL);
        var three = scn.GetDSDestiny(3);
        scn.MoveCardsToTopOfDSReserveDeck(three, scn.GetDSDestiny(4));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(2));

        // Dark's control phase: Dark's Lando plays 3 + 4 = 7 against Light's 1 + 2 = 3.
        scn.DSPlayCard(scn.GetDSCard("sabacc"));
        scn.DSChooseCard(lando);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSChooseNo();
        // Dark wins; Light's cards go without a choice, and Dark puts its own two in its Used Pile.
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        assertEquals(7, scn.GetDSSabaccTotal());
        scn.DSChooseCard(three);
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        // Lando: retrieve 3, all three filler cards of Dark's Lost Pile.
        assertEquals(0, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningAwayFromTheCasinoDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("casino"));

        // Chasm Walkway is a Cloud City site too, but not the Casino: nothing is retrieved.
        lightLandoWinsAt(scn, scn.GetLSStartingLocation());

        assertEquals(3, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
