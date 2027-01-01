package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgFormat;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Premiere - Virtual Set 0 to 27: Open as it was at the events of 2014 to 2026. Refs the ticket board 1991. */
public class DatedModernPoolsTests {
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    private static final int NEWEST = 27;
    /** World Championship: its year, and the newest Virtual Set in the decks that were played there. */
    private static final Map<Integer, Integer> WORLDS = Map.ofEntries(Map.entry(2015, 2), Map.entry(2016, 4), Map.entry(2017, 7), Map.entry(2018, 9), Map.entry(2019, 11),
            Map.entry(2020, 13), Map.entry(2021, 16), Map.entry(2022, 19), Map.entry(2023, 21), Map.entry(2024, 23), Map.entry(2025, 25), Map.entry(2026, 27));

    private static SwccgFormat pool(int set) {
        return FORMATS.getFormat("premiere_vs" + set);
    }

    private static void legal(int set, String... ids) throws DeckInvalidException {
        for (String id : ids)
            pool(set).validateCard(pool(set).resolveCardId(id), false);
    }

    private static void illegal(int set, String... ids) {
        for (String id : ids)
            assertThrows(id + " in Virtual Set " + set, DeckInvalidException.class, () -> pool(set).validateCard(pool(set).resolveCardId(id), false));
    }

    @Test
    public void EveryPoolHasItsSetsAndNoLaterOne() {
        for (int set = 0; set <= NEWEST; set++) {
            assertEquals("Premiere - Virtual Set " + set, pool(set).getName());
            assertEquals("Premiere - Virtual Set " + set, FORMATS.getFormatInfo("premiere_vs" + set).wiki());
            assertTrue(FORMATS.getHallFormats().containsKey("premiere_vs" + set));
            for (int other = 0; other <= NEWEST; other++)
                assertEquals(set + " and " + other, other <= set, pool(set).getValidSets().contains(200 + other));
            assertFalse(pool(set).getValidSets().contains(701) || pool(set).getValidSets().contains(702));
        }
    }

    @Test
    public void TheWorldsPoolsSayWhichWorlds() {
        WORLDS.forEach((year, set) -> {
            assertTrue(FORMATS.getFormatInfo("premiere_vs" + set).description().contains("(" + year + " World Championship)"));
            assertEquals(year.intValue(), pool(set).getOccupancyDate().getYear());
        });
    }

    /** The Players Committee gave five numbers of Set 0 to other cards. */
    @Test
    public void AReusedNumberIsTheCardOfThatTime() throws Exception {
        assertEquals("701_109", pool(7).resolveCardId("200_109"));
        legal(7, "200_109", "701_109", "701_39");
        assertEquals("200_109", pool(16).resolveCardId("200_109"));
        legal(16, "200_109");
        illegal(16, "701_109");
        legal(23, "701_63", "701_90");
        illegal(24, "701_63", "701_90");
    }

    @Test
    public void AWithdrawnCardIsLegalUntilItsDay() throws Exception {
        legal(7, "702_200068");     // Anakin's Lightsaber (V), until 1 December 2017
        illegal(9, "702_200068");
        legal(11, "702_208012");    // Young Skywalker, until 16 December 2019
        illegal(13, "702_208012");
        legal(20, "702_210042");    // Ralltiir Operations (V), until 15 July 2023
        illegal(22, "702_210042");
        legal(25, "225_4");         // No Bargain (V), until 10 May 2026
        illegal(27, "702_225004");
        legal(11, "701_201030");    // Imperial Domination (V), before Imperial Enforcement took its number
        illegal(10, "201_30");
        legal(13, "201_30");
    }

    @Test
    public void PreviewCardsAreLegalBeforeTheirSet() throws Exception {
        legal(0, "201_12", "701_201030");   // the second is Imperial Domination (V), on the preview sheet of September 2014
        illegal(0, "201_1", "201_30", "201_39");
        legal(3, "204_42");
        illegal(3, "204_1");
        legal(10, "211_1");
        illegal(10, "211_3");
        legal(22, "223_6");
        illegal(22, "223_7");
        legal(24, "225_8");
        illegal(24, "225_11");
        legal(26, "227_1");
        illegal(26, "227_7");
    }

    @Test
    public void PremiumCardsCameInWaves() throws Exception {
        illegal(4, "301_1");
        legal(7, "301_1");
        illegal(7, "301_6");
        legal(11, "301_6");
        illegal(6, "301_5");
        legal(19, "301_1", "301_8");
    }

    /** The current text stays legal, and so does one that was in force in the time of the pool; Open has only the current one. */
    @Test
    public void TheTextsOfThePeriodAreLegal() throws Exception {
        legal(7, "200_99o", "200_99");      // Vote Of No Confidence, replaced on 22 July 2024
        illegal(23, "200_99o");
        illegal(27, "200_99o");
        assertThrows(DeckInvalidException.class, () -> FORMATS.getFormat("open").validateCard("200_99o", false));
        assertThrows(DeckInvalidException.class, () -> FORMATS.getFormat("premiere_block_9_1").validateCard("2_45o", false));
        illegal(7, "2_45o");                // as printed in 1996, replaced long before
        legal(0, "1_98d");                  // Narrow Escape that cancels the battle, until 31 May 2017
        legal(4, "1_98d", "1_98");
        illegal(9, "1_98d");
    }

    /** Alter (V) and Dengar With Blaster Carbine (V): the words they had until 31 July 2022 are in GEMP under the number of the Legacy copy only. */
    @Test
    public void TheFirstWordsOfAlterAreLegalUntilTheyChanged() throws Exception {
        legal(7, "601_239", "601_196", "601_6", "200_48", "200_79");
        illegal(19, "601_239", "601_196", "601_6");
        illegal(7, "601_80");
    }

    /** The format of the charity event of 2025 has today's texts and shields, and its own name again. */
    @Test
    public void PremiereToVirtualSet3IsAnotherFormat() {
        assertEquals("Premiere to Virtual Set 3", FORMATS.getFormat("premiere_set3").getName());
        assertEquals("Premiere to Virtual Set 3", FORMATS.getFormatInfo("premiere_set3").wiki());
    }

    @Test
    public void ACardThatWasLegalForPartOfAPoolIsInIt() throws DeckInvalidException {
        legal(11, "701_201030", "201_30", "201_30o");
        legal(19, "702_203016", "702_203030");
        legal(20, "702_210037");
        legal(21, "702_210042");
        legal(26, "702_225004");
        //test2: the texts of the events that began shortly before the set
        legal(17, "204_47o", "211_16o1", "214_20o");
        legal(24, "213_22o");
        illegal(22, "702_210042");
        illegal(27, "702_225004");
    }
}
