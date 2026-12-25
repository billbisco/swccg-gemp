package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Cards that name a group ("a cannon", "Gold Squadron", "Dreadnaught") find every card in it, in each text state.
 * Advanced Rulebook, Chapter 10: a card is referred to by its name, subtype or icon (or part of them) and by its game text,
 * not by its lore; squadron designations are "contained in title, lore or game text".
 */
public class GroupKeywordsTests extends TextStateTestBase {

    private static void assertGroup(boolean member, Filter group, boolean dark, String... ids) {
        for (String id : ids) {
            var scn = dark ? ground(Map.of(), Map.of("card", id)) : ground(Map.of("card", id), Map.of());
            var card = dark ? scn.GetDSCard("card") : scn.GetLSCard("card");
            scn.StartGame();
            assertEquals(id, member, group.accepts(scn.game(), card));
        }
    }

    @Test
    public void CannonsAreCannonsByTitle() {
        assertGroup(true, Filters.cannon, true, "8_178", "1109_28", "1230_57", "4_178", "4_178o", "54_178", "225_21", "14_127", "3_158");
        assertGroup(true, Filters.laser_cannon, true, "14_127", "12_187", "7_324");
        // Its lore says "laser cannons", but lore does not name a weapon's group; and a superlaser is no cannon
        assertGroup(false, Filters.laser_cannon, true, "3_158", "3_158o", "222_3", "1104_27", "1220_83", "8_178");
        assertGroup(false, Filters.cannon, true, "9_182", "2_161");
    }

    @Test
    public void DroidStarfighterLaserCannonsAreAStarshipCannon() {
        assertGroup(true, Filters.starship_cannon, true, "14_127");
    }

    @Test
    public void AttackCruisersAreCruisers() {
        assertGroup(true, Filters.cruiser, false, "221_58", "221_71", "9_74", "12_93");
        assertGroup(false, Filters.cruiser, true, "1_302");
    }

    @Test
    public void VirtualStalkerAndYT1300TransportAreInTheirGroups() {
        assertGroup(true, Filters.Death_Squadron_starship, true, "1104_48", "1104_48o", "1220_77");
        assertGroup(true, Filters.transport, false, "8_80", "1115_36", "1240_110");
    }

    /** A pilot aboard the starship is a pilot of its squadron. */
    private static void assertSquadronPilot(String starship, boolean dark, Filter squadronPilot) {
        String pilotId = dark ? "1_180" : "1_27";
        var cards = Map.of("starship", starship, "pilot", pilotId);
        var scn = dark ? space(Map.of(), cards) : space(cards, Map.of());
        var pilot = dark ? scn.GetDSCard("pilot") : scn.GetLSCard("pilot");
        var ship = dark ? scn.GetDSCard("starship") : scn.GetLSCard("starship");
        var system = dark ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame();
        assertFalse(starship, squadronPilot.accepts(scn.game(), pilot));
        scn.MoveCardsToLocation(system, ship);
        scn.BoardAsPilot(ship, pilot);
        assertTrue(starship, squadronPilot.accepts(scn.game(), pilot));
    }

    @Test
    public void AStarshipsPilotIsAPilotOfItsSquadron() {
        for (String id : new String[]{"1_142", "1_142o", "51_142"})
            assertSquadronPilot(id, false, Filters.Gold_Squadron_Pilot);
        assertSquadronPilot("211_28", false, Filters.Black_Squadron_pilot);
        assertSquadronPilot("1271_29", true, Filters.Saber_Squadron_pilot);
    }

    @Test
    public void GreenLeadersAWingIsInGreenSquadron() {
        assertGroup(true, Filters.and(Keyword.GREEN_SQUADRON), false, "201_18", "9_71", "205_10");
    }

    @Test
    public void DeathStarAssaultSquadronIsABlackSquadronTie() {
        assertGroup(true, Filters.Black_Squadron_tie, true, "7_303", "105_5", "1_306", "1_299");
        assertGroup(false, Filters.Black_Squadron_tie, true, "2_153", "1_304");
    }

    @Test
    public void DutchAddsToForfeitOfTheGold5Pilot() {
        for (String id : new String[]{"1_142", "1_142o", "51_142"}) {
            var scn = space(Map.of("gold5", id, "pilot", "1_27", "dutch", "1_8", "xwing", "1_146"), Map.of());
            var system = scn.GetLSStartingLocation();
            var pilot = scn.GetLSCard("pilot");
            scn.StartGame();
            scn.MoveCardsToLocation(system, scn.GetLSCard("gold5"), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetLSCard("gold5"), pilot);
            int forfeit = scn.GetForfeit(pilot);
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("dutch"));
            assertEquals(id, forfeit + 1, scn.GetForfeit(pilot));
        }
    }

    @Test
    public void PhennirAddsToForfeitOfTheSaberSquadronTiePilot() {
        var scn = space(Map.of("xwing", "1_146"), Map.of("saber2", "9_163", "phennir", "9_116", "saberTie", "1271_29", "pilot", "1_180", "tie", "1_304", "other", "1_180"));
        var system = scn.GetDSStartingLocation();
        var pilot = scn.GetDSCard("pilot");
        var other = scn.GetDSCard("other");
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("saber2"), scn.GetDSCard("saberTie"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("saber2"), scn.GetDSCard("phennir"));
        scn.BoardAsPilot(scn.GetDSCard("saberTie"), pilot);
        scn.BoardAsPilot(scn.GetDSCard("tie"), other);
        int forfeit = scn.GetForfeit(other);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(forfeit + 1, scn.GetForfeit(pilot));
        assertEquals(forfeit, scn.GetForfeit(other));
    }

    @Test
    public void EvacuationControlHelpsQuantumStorm() {
        for (String id : new String[]{"223_44", "3_65"}) {
            var scn = ground(Map.of("control", "3_35", "warRoom", "3_57", "hoth", "3_55", "transport", id), Map.of());
            var transport = scn.GetLSCard("transport");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("hoth"));
            scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
            scn.MoveCardsToLocation(scn.GetLSCard("hoth"), transport);
            float hyperspeed = hyperspeed(scn, transport);
            scn.AttachCardsTo(scn.GetLSCard("warRoom"), scn.GetLSCard("control"));
            assertEquals(id, hyperspeed + 2, hyperspeed(scn, transport), VirtualTableScenario.epsilon);
        }
    }

    private static float hyperspeed(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), starship);
    }

    @Test
    public void KatanaHelpsInvisibleHand() {
        var scn = space(Map.of(), Map.of("katana", "1116_56", "hand", "211_23", "destroyer", "1_302"));
        var system = scn.GetDSStartingLocation();
        var hand = scn.GetDSCard("hand");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToLocation(system, hand, destroyer);
        int forfeit = scn.GetForfeit(hand);
        int destroyersForfeit = scn.GetForfeit(destroyer);
        scn.MoveCardsToLocation(system, scn.GetDSCard("katana"));
        assertEquals(forfeit + 2, scn.GetForfeit(hand));
        assertEquals(destroyersForfeit, scn.GetForfeit(destroyer));
    }
}
