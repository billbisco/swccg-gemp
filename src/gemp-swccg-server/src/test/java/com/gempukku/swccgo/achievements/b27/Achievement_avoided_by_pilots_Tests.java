package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Avoided By Pilots (avoided-by-pilots), People, 3 points, Generic.
 * Catalog wording: "An opponent forfeits a pilot from a site where your Sic-Six or Lobel is."
 * <p>
 * Sic-Six (6_40, Jabba's Palace, Light) and Lobel (7_186, Special Edition, Dark): "Subtracts 2 from forfeit of each
 * opponent's pilot at same site." Battles at Tatooine: Marketplace without battle destiny:
 * <ul>
 *   <li>Light's Sic-Six (power 2) and Luke Skywalker (1_19, power 3) against Dark's Imperial Pilot (1_180, power 0,
 *   forfeit 2 - 2 = 0): Dark owes 5 and forfeits the pilot.</li>
 *   <li>Dark's Lobel (power 2) and Darth Vader (1_168, power 6) against Light's Biggs Darklighter (1_3, pilot, power
 *   2, forfeit 5 - 2 = 3): Light owes 6 and forfeits Biggs.</li>
 *   <li>Near miss: Sic-Six and Luke against a Stormtrooper (1_194, not a pilot).</li>
 * </ul>
 */
public class Achievement_avoided_by_pilots_Tests {
    private static final String ID = "avoided-by-pilots";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("sicSix", "6_40");
                    put("luke", "1_19");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("lobel", "7_186");
                    put("vader", "1_168");
                    put("pilot", "1_180");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    /** Light (Sic-Six and Luke) battles Dark's {@code victim} at the Marketplace; Dark forfeits it and pays the rest. */
    private static void sicSixBattles(VirtualTableScenario scn, String victim, int forfeit, int damage) {
        var site = scn.GetDSStartingLocation();
        var card = scn.GetDSCard(victim);
        scn.MoveCardsToLocation(site, scn.GetLSCard("sicSix"), scn.GetLSCard("luke"), card);
        assertEquals(forfeit, scn.GetForfeit(card));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayBattleDamageFromCardInPlay(card);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, card.getZone());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
    }

    @Test
    public void AvoidedByPilotsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Avoided By Pilots", row.name());
        assertEquals("An opponent forfeits a pilot from a site where your Sic-Six or Lobel is.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkForfeitingAnImperialPilotAtSicSixsSiteEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        // Imperial Pilot: forfeit 2 - 2 = 0 at Sic-Six's site; 2 + 3 = 5 against power 0: Dark owes 5.
        sicSixBattles(scn, "pilot", 0, 5);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Imperial Pilot", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightForfeitingBiggsAtLobelsSiteEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var site = scn.GetDSStartingLocation();
        var biggs = scn.GetLSCard("biggs");
        scn.MoveCardsToLocation(site, scn.GetDSCard("lobel"), scn.GetDSCard("vader"), biggs);
        // Biggs' forfeit 5, minus 2 from Lobel.
        assertEquals(3, scn.GetForfeit(biggs));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // 2 + 6 = 8 against 2: Light owes 6.
        assertEquals(6, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(biggs);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, biggs.getZone());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForfeitingAStormtrooperAtSicSixsSiteEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Stormtrooper (forfeit 2, not a pilot); 2 + 3 = 5 against 1: Dark owes 4.
        sicSixBattles(scn, "trooper", 2, 4);

        awards.AssertNobodyEarned(ID);
    }
}
