package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Tortured Artist (tortured-artist), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Zutton reduces an opponent's total battle destiny."
 * <p>
 * Zutton (A New Hope): "Where present, just before opponent draws battle destiny, you may use 1 Force to reduce
 * opponent's total battle destiny by 1." Light (Zutton, power 2, and a Rebel Trooper, power 1; ability 3, so no
 * battle destiny) battles at Dark's Tatooine: Marketplace. Grotto Werribee (power 1, ability 4) lets Dark draw one
 * battle destiny; a Stormtrooper (ability 1) does not.
 */
public class Achievement_tortured_artist_Tests {
    private static final String ID = "tortured-artist";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("zutton", "2_24");      // Zutton
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("grotto", "12_107");    // Grotto Werribee, power 1, ability 4
                    put("trooper", "1_194");    // Stormtrooper, ability 1
                }});
    }

    @Test
    public void TorturedArtistCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tortured Artist", row.name());
        assertEquals("You win a battle in which your Zutton reduces an opponent's total battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /**
     * Light battles at the Marketplace and uses Zutton just before Dark draws battle destiny; {@code darkDestiny} is
     * put on top of Dark's Reserve Deck once Light's turn has come.
     */
    private static void lightBattlesUsingZutton(VirtualTableScenario scn, PhysicalCardImpl site, int darkDestiny) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(darkDestiny);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.PassWeaponsSegmentActions();
        // "Before either player draws battle destiny": Dark passes, then Light uses Zutton (1 Force).
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("zutton"));
        scn.PassAllResponses();
    }

    @Test
    public void ZuttonReducingGrottosDestinyInABattleLightWinsEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("zutton"), scn.GetLSCard("rebel"), scn.GetDSCard("grotto"));

        lightBattlesUsingZutton(scn, marketplace, 1);
        scn.SkipBattleDestinyDraws(true);
        // Dark draws 1, Zutton makes it 0: Light 2 + 1 = 3 against Grotto's 1 + 0 = 1. Dark owes 2.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ZuttonUsedWhenDarkDrawsNoBattleDestinyDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("zutton"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        lightBattlesUsingZutton(scn, marketplace, 1);
        scn.SkipBattleDestinyDraws(true);
        // A Stormtrooper alone (ability 1) draws no battle destiny, so there is no total to reduce. 3 against 1.
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ZuttonReducingDestinyInABattleLightLosesDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var zutton = scn.GetLSCard("zutton");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, zutton, scn.GetDSCard("grotto"), scn.GetDSCard("trooper"));

        lightBattlesUsingZutton(scn, marketplace, 3);
        scn.SkipBattleDestinyDraws(true);
        // Dark draws 3, Zutton makes it 2: Zutton's 2 against 1 + 1 + 2 = 4. Dark wins; Light owes 2 battle damage
        // and attrition 2, and forfeits Zutton (forfeit 2) for both.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(zutton);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
