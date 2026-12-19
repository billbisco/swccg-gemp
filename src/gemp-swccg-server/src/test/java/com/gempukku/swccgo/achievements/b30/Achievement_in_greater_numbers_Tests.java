package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * In Greater Numbers (in-greater-numbers), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You Force drain at Tatooine: Bluffs with 3 or more bluff cards there."
 * <p>
 * Tatooine: Bluffs (2_150) has 'Bluff Rules' and no Force icons of its own; Presence Of The Force (1_227, "Deploy on
 * any location to add one [Dark Side Force] and one [Light Side Force]") is on it so Dark can Force drain there. Each of
 * Dark's turns Dark places one card from hand face down there as a 'bluff card' with the location's own action; each
 * bluff card adds 1 to Dark's Force drains there. A Stormtrooper holds the site.
 */
public class Achievement_in_greater_numbers_Tests {
    private static final String ID = "in-greater-numbers";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(new HashMap<>(),
                new HashMap<>() {{
                    put("bluffs", "2_150");
                    put("presence", "1_227");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        var bluffs = scn.GetDSCard("bluffs");
        scn.MoveLocationToTable(bluffs);
        scn.AttachCardsTo(bluffs, scn.GetDSCard("presence"));
        scn.MoveCardsToLocation(bluffs, scn.GetDSCard("trooper"));
        return scn;
    }

    /**
     * Dark places filler {@code n}, its only card in hand, under Bluffs as this turn's bluff card (with one card in hand
     * there is nothing to choose). Light acts next.
     */
    private static void placeBluffCard(VirtualTableScenario scn, int n) {
        var bluffs = scn.GetDSCard("bluffs");
        var card = scn.GetDSFiller(n);
        assertEquals(1, scn.GetDSHandCount());
        scn.DSUseCardAction(bluffs, "Place 'bluff card' here");
        scn.PassAllResponses();
        assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
        assertTrue(card.isBluffCard());
    }

    /** One bluff card in each of Dark's first {@code turns} control phases; Light passes, so Dark acts again. */
    private static void bluffForTurns(VirtualTableScenario scn, int turns) {
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        placeBluffCard(scn, 1);
        for (int turn = 2; turn <= turns; turn++) {
            scn.MoveCardsToDSHand(scn.GetDSFiller(turn));
            scn.SkipToDSTurn(Phase.CONTROL);
            placeBluffCard(scn, turn);
        }
        scn.LSPass();
    }

    @Test
    public void InGreaterNumbersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In Greater Numbers", row.name());
        assertEquals("You Force drain at Tatooine: Bluffs with 3 or more bluff cards there.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DrainingAtBluffsWithThreeBluffCardsEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        bluffForTurns(scn, 3);

        // One Light Side icon (Presence Of The Force) + 3 bluff cards: a drain of 4.
        B30Table.darkDrains(scn, scn.GetDSCard("bluffs"), 4);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainingWithTwoBluffCardsDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        bluffForTurns(scn, 2);

        // 1 + 2 bluff cards: a drain of 3.
        B30Table.darkDrains(scn, scn.GetDSCard("bluffs"), 3);

        awards.AssertNobodyEarned(ID);
    }
}
