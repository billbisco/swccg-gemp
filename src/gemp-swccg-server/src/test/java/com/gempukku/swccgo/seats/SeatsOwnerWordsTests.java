package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * A card that names characters without "your" or "opponent's" does not ask whose they are (Bill's rule for all games,
 * docs/multiplayer-battles.md; Advanced Rulebook 2023, "In A Battle Together": two characters in the same battle).
 */
public class SeatsOwnerWordsTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String LUKE = "1_19", LEIA = "1_17", ALIEN = "1_20", HAN = "1_11", OBI_WAN = "1_21";

    private static SeatsTable table(SeatPlan.Mode mode, Side[] sides, String... playersAndCards) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < playersAndCards.length; i += 2)
            cards.put(playersAndCards[i], playersAndCards[i + 1]);
        SeatsTable table = SeatsTable.withCards(mode, "wc96", cards, sides);
        table.game.startGame();
        return table;
    }

    /** Whether p1, who attacks p2 at a site, can do this with a card in hand in the weapons segment. */
    private static boolean canPlay(SeatsTable table, String cardInHand, String action, String... playersAndCharacters) throws Exception {
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        for (int i = 0; i < playersAndCharacters.length; i += 2)
            table.at(site, playersAndCharacters[i], playersAndCharacters[i + 1]);
        table.inHand("p1", cardInHand);
        table.giveForce("p1", 8);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle()
                && table.feedback.getAwaitingDecision("p1") != null
                && table.feedback.getAwaitingDecision("p1").getText().contains("weapons segment"), 60));
        return table.actions("p1").contains(action);
    }

    private static boolean inSameSideGameForTwo(String card, String action, String mine, String theirs) throws Exception {
        SeatsTable table = table(SeatPlan.Mode.ONE_ON_ONE, new Side[]{L, L}, "p1", card + "," + mine, "p2", theirs);
        return canPlay(table, card, action, "p1", mine, "p2", theirs);
    }

    @Test
    public void SkywalkersWithAnOpponentsLeia() throws Exception {
        //test1: "If Luke and Leia are in a battle together", one each, in a game for two with Light decks on both sides
        assertTrue(inSameSideGameForTwo("1_110", "Add two battle destiny", LUKE, LEIA));
        assertTrue(inSameSideGameForTwo("1_110", "Add two battle destiny", LEIA, LUKE));
        assertEquals(false, inSameSideGameForTwo("1_110", "Add two battle destiny", LUKE, HAN));
    }

    @Test
    public void SkywalkersInAFreeForAll() throws Exception {
        //test2: the same between two of three players
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, new Side[]{L, L, D}, "p1", "1_110," + LUKE, "p2", LEIA);
        assertTrue(canPlay(table, "1_110", "Add two battle destiny", "p1", LUKE, "p2", LEIA));
    }

    @Test
    public void TheForceIsStrongWithAnybodysLuke() throws Exception {
        //test3: "If Luke is in battle with an opponent's character of ability > 3": Luke himself is not that character
        assertTrue(inSameSideGameForTwo("203_18", "Add one battle destiny", LUKE, OBI_WAN));
        assertEquals(false, inSameSideGameForTwo("203_18", "Add one battle destiny", HAN, LUKE));
    }

    @Test
    public void RugHugWithAnOpponentsLuke() throws Exception {
        //test4: "If Luke (or a Jedi) and your alien are in battle together": Luke is the opponent's, the alien is mine
        assertTrue(inSameSideGameForTwo("1283_23", "Add one battle destiny", ALIEN, LUKE));
        assertEquals(false, inSameSideGameForTwo("1283_23", "Add one battle destiny", LUKE, ALIEN));
    }

    @Test
    public void CourageOfASkywalkerIsForYourSkywalker() throws Exception {
        //test5: the other way round, "one of your Skywalkers present"
        assertEquals(false, inSameSideGameForTwo("5_41", "Add a Skywalker's ability to power", HAN, "9_24"));
        assertTrue(inSameSideGameForTwo("5_41", "Add a Skywalker's ability to power", "9_24", HAN));
    }

    @Ignore("until every player of the attacked team is in the battle (BattleSides in the initiation)")
    @Test
    public void SkywalkersWithATeammatesLeia() throws Exception {
        //test6: 2 against 2: p2 has Luke and the card, partner p4 has Leia; p1 attacks both
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p2", "1_110," + LUKE, "p4", LEIA);
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        table.at(site, "p2", LUKE);
        table.at(site, "p4", LEIA);
        table.inHand("p2", "1_110");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p2") != null
                && table.feedback.getAwaitingDecision("p2").getText().contains("weapons segment"), 60));
        assertTrue(table.actions("p2").contains("Add two battle destiny"));
    }
}
