package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static org.junit.Assert.assertEquals;

/** Older texts whose end is the day of an errata sheet or a rules post, not the day of the next card image. */
public class DatedVersionsTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private static TextState state(String id) {
        return LIBRARY.getSwccgoCardBlueprint(id).getTextState();
    }

    @Test
    public void TheTextsOf2014EndWithTheirErrata() {
        var harc = info("200_15o", "Printed", LocalDate.of(2014, 9, 24), "[Pilot] 2. For each of opponent's non-battleground locations on table, your Force generation is +1. Your leaders are deploy -2 to same site. Once per game, may [upload] an Immediate Effect.");
        assertEquals(LocalDate.of(2017, 9, 25), harc.getTextState().supersededOn());
        var push = info("200_120o", "Printed", LocalDate.of(2014, 9, 24), "Once per game, choose: during battle, use 2 Force to target your Dark Jedi and opponent's character of equal or lesser ability present. Both targets are excluded from battle. OR Exchange two cards from hand with any one card from Force Pile; reshuffle.");
        assertEquals(LocalDate.of(2024, 8, 2), push.getTextState().supersededOn());
    }

    @Test
    public void ATextEndsWhenTheNextOneIsInForce() {
        String[][] rows = {
                {"2019-07-27", "209_14o"},
                {"2019-09-09", "209_29o", "209_29o1"},
                {"2019-09-09", "209_29o_BACK", "209_29o1_BACK"},
                {"2013-04-16", "12_79o"},
                {"2013-04-16", "12_170o"},
                {"2017-05-31", "9_143o"},
                {"2017-05-31", "9_144o"},
                {"2021-04-11", "112_1o"},
                {"2021-04-11", "112_1o_BACK"},
                {"2021-04-11", "112_15o"},
                {"2021-04-11", "112_15o_BACK"},
                {"2022-01-11", "1_119o"},
                {"2019-12-08", "702_210042o", "702_210042o1"},
                {"2019-12-08", "702_210042o_BACK", "702_210042o1_BACK"},
                {"2019-12-08", "202_5o"},
                {"2019-12-08", "209_16o", "209_16o1"},
                {"2020-03-22", "200_21o"},
                {"2020-03-22", "200_26o", "200_26o1"},
                {"2020-03-22", "200_70o", "200_70o1"},
                {"2020-03-22", "200_95o"},
                {"2020-03-22", "200_104o"},
                {"2020-03-22", "200_123o", "200_123o1"},
                {"2020-03-22", "201_6o", "201_6o1"},
                {"2020-03-22", "201_28o", "201_28o1"},
                {"2020-03-22", "205_7o", "205_7o1"},
                {"2020-03-22", "211_10o", "211_10o1"},
                {"2020-03-22", "211_16o", "211_16o1"},
                {"2020-03-22", "211_29o", "211_29o1"},
                {"2022-08-15", "201_27o"},
                {"2020-10-15", "200_47o", "200_47o1"},
                {"2020-10-15", "201_6o1", "201_6o2"},
                {"2020-10-15", "208_32o"},
                {"2020-10-15", "209_12o"},
                {"2020-10-15", "209_18o", "209_18o1"},
                {"2020-10-15", "209_29o1", "209_29o2"},
                {"2020-10-15", "209_29o1_BACK", "209_29o2_BACK"},
                {"2020-10-15", "211_29o1"},
                {"2020-10-15", "211_36o", "211_36o1"},
                {"2020-10-15", "211_36o_BACK", "211_36o1_BACK"},
                {"2020-10-15", "212_2o"},
                {"2020-10-15", "212_4o", "212_4o1", "212_4o2"},
                {"2020-10-15", "200_89o"},
                {"2021-09-21", "201_6o2", "201_6o3"},
                {"2021-09-21", "215_11o", "215_11o1"},
                {"2022-04-21", "200_87o1"},
                {"2022-04-21", "212_4o1", "212_4o2"},
                {"2022-08-15", "213_57o"},
                {"2022-08-15", "214_9o"},
                {"2023-06-03", "207_15o", "207_15o1"},
                {"2023-06-28", "221_27o"},
                {"2026-03-09", "209_16o3"},
                {"2026-03-09", "211_19o"},
                {"2026-03-09", "211_36o3"},
                {"2026-03-09", "211_36o3_BACK"},
                {"2026-03-09", "214_12o"},
                {"2026-03-09", "215_25o", "215_25o1"},
                {"2026-03-09", "216_15o"},
                {"2026-03-09", "216_16o"},
                {"2026-03-09", "220_5o"},
                {"2026-03-09", "225_9o"},
        };
        for (String[] row : rows) {
            assertEquals(row[1], LocalDate.parse(row[0]), state(row[1]).supersededOn());
            if (row.length > 2)
                assertEquals(row[2], LocalDate.parse(row[0]), state(row[2]).printedOn());
        }
    }

    /** Deploy cost of General Dodonna, a leader, to the site where Harc is. */
    private static float leaderCost(String harc) {
        var scn = scenario("L:harc=" + harc, "L:dodonna=1_10");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("harc"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dodonna"));
        var dodonna = scn.GetLSCard("dodonna");
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), dodonna, dodonna, site, false, null, false, 0, null, false);
    }

    @Test
    public void HarcOf2014MakesYourLeadersDeployForTwoLess() {
        assertEquals(leaderCost("200_15") - 2, leaderCost("200_15o"), 0.001);
    }
}
