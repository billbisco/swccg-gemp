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

    /** The day of the errata sheet, glossary, rulebook or rules post that first gave other words (docs/legacy-versions.md, "Dates"). */
    @Test
    public void ATextEndsOnTheDayOfItsFirstErrata() {
        String[][] rows = {
                {"1998-11-01", "1_179o 2_9o 2_19o 2_28o 2_35o 2_40o 2_60o 2_61o 2_66o 2_76o 2_85o 2_94o 2_103o 2_104o 2_113o 2_114o 2_126o " +
                        "2_129o 2_149o 5_99o 6_18o 6_111o 6_136o"},
                {"2002-01-29", "4_84o 5_64o 5_124o 5_152o 7_15o 7_19o 7_68o 7_123o 7_216o 7_278o 7_279o 11_88o"},
                {"2003-01-27", "6_97o 13_77o"},
                {"2004-10-12", "1107_10o 1107_11o"},
                {"2005-11-09", "1106_40o 1108_46o"},
                {"2006-12-04", "1108_4o"},
                {"2007-06-25", "1108_5o 1108_30o 1111_8o 1111_27o"},
                {"2007-07-06", "1_199d 1_315o 2_35d 2_50d 2_84o 2_132d 2_152o 3_76d 3_160d 5_32o"},
                {"2007-09-14", "1106_32o"},
                {"2007-09-17", "1108_22o 1109_10o"},
                {"2009-10-21", "13_29o"},
                {"2011-05-20", "6_144o"},
                {"2012-08-27", "2_93o 2_109o 5_16o 5_113o 10_8o 10_15o 10_39o 11_25o 13_57o 13_74o"},
                {"2013-04-16", "1_165d 2_33o 2_42d 2_127o 2_136o 3_19d 6_90o 6_180o 7_104o 12_128o 13_3o"},
                {"2015-05-05", "5_145o"},
                {"2016-01-18", "2_39o 7_110o 7_221o 10_21o 10_27o 10_46o"},
                {"2016-03-12", "7_37o 13_75o"},
                {"2016-05-31", "5_98o"},
                {"2016-09-03", "2_45d 2_140d"},
                {"2017-03-12", "2_70o 2_71o"},
                {"2017-05-18", "3_42d 5_125o 7_243o"},
                {"2017-05-31", "2_125o 6_141o 7_12o 52_125"},
                {"2017-07-13", "11_71o"},
                {"2018-10-26", "203_13o"},
                {"2019-07-27", "2_58o"},
                {"2019-09-09", "204_32o 204_32o_BACK"},
                {"2019-12-08", "204_10o 204_32o1 204_32o1_BACK"},
                {"2020-11-25", "5_4o 6_96o"},
                {"2021-03-08", "7_254o"},
                {"2021-11-27", "7_241o"},
                {"2022-01-11", "4_146o 5_48o"},
                {"2022-01-25", "216_4o"},
                {"2022-02-17", "1_199o1"},
                {"2022-09-19", "219_48o 219_48o_BACK"},
                {"2022-12-12", "210_45o 210_47o 213_10o 214_8o 215_5o 215_7o 217_34o 702_210042o1 702_210042o1_BACK"},
                {"2023-12-22", "212_4o2"},
                {"2024-07-22", "200_100o"},
                {"2024-07-25", "223_29o 223_30o"},
                {"2024-12-30", "210_6o 210_7o 210_35o 211_10o1 213_4o 213_22o 214_15o 215_2o 215_5o1 215_7o1 215_11o2 215_17o 215_17o_BACK " +
                        "217_39o 219_10o2 219_13o 219_28o 219_35o 219_38o1 219_48o1 219_48o1_BACK 221_43o 222_28o"},
                {"2025-12-08", "223_8o"}
        };
        for (String[] row : rows)
            for (String id : row[1].split(" "))
                assertEquals(id, LocalDate.parse(row[0]), state(id).supersededOn());
    }
}
