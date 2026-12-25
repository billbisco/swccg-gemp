package com.gempukku.swccgo.stakes;

import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.podrace.PodraceRacers;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One bet on a game against the computer. */
public class StakesTests {
    private int _credits = 80;

    private Stakes bet(int bet, double pays) {
        Stakes stakes = new Stakes("you", pays, new Stakes.Purse() {
            @Override
            public int balance() {
                return _credits;
            }

            @Override
            public void change(int amount) {
                _credits += amount;
            }
        });
        stakes.setBet(bet);
        return stakes;
    }

    private static void over(Stakes stakes, String winner) {
        stakes.gameFinished(winner, "", Map.of(), "", "");
    }

    @Test
    public void aWinPaysTheOddsAndALossCostsTheBetOnce() {
        Stakes stakes = bet(50, 0.9);
        over(stakes, "you");
        over(stakes, "you");
        assertEquals(125, _credits);
        assertEquals(45, stakes.getChange());
        over(bet(50, 0.9), "~them");
        assertEquals(75, _credits);
    }

    @Test
    public void aCanceledGameOrNoBetCostsNothing() {
        Stakes stakes = bet(50, 1);
        stakes.gameCancelled();
        over(stakes, "~them");
        over(bet(0, 1), "~them");
        over(bet(0, 1), "you");
        assertEquals(80, _credits);
        assertEquals(0, stakes.getChange());
    }

    @Test
    public void aBetCountsOnlyAsFarAsTheCreditsGo() {
        Stakes lost = bet(50, 1), won = bet(50, 1);
        _credits = 20;
        over(lost, "~them");
        assertEquals(0, _credits);
        over(won, "you");
        assertEquals(0, _credits, "nothing left at stake");
        assertEquals(0, won.getMaximumBet());
        assertThrows(IllegalArgumentException.class, () -> lost.setBet(101));
    }

    @Test
    public void everyPodraceKeepsASmallShareForTheHouse() {
        for (int target : new int[]{24, 49})
            for (PodraceRacers.Racer yours : PodraceRacers.get().all())
                for (PodraceRacers.Racer theirs : PodraceRacers.get().all())
                    if (yours != theirs) {
                        double chance = Odds.load("/podrace/odds.json").chance(target, yours.getId(), theirs.getId());
                        assertTrue(chance != 0.5, "odds are known: " + yours.getId() + " " + theirs.getId());
                        double back = chance * (1 + PodraceRacers.get().pays(target, yours, theirs));
                        assertEquals(0.98, back, 0.03);
                    }
    }
}
