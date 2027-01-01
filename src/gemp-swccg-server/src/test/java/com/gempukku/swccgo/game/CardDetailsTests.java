package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The deck builder's card details: the text GEMP plays, where the card is legal, its other versions. */
public class CardDetailsTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);

    private static CardDetails details(String id) {
        return CardDetails.of(LIBRARY, FORMATS.getAllFormats().values(), id, false);
    }

    private static List<String> versionIds(String id) {
        return details(id).versions().stream().map(CardDetails.Version::id).toList();
    }

    private static List<String> formatCodes(String id) {
        return details(id).formats().stream().map(CardDetails.Format::code).toList();
    }

    @Test
    public void everyTextOfACardIsListedFromAnyOfThem() {
        //test1: the current text first, then the older ones from new to old, whichever version is open
        List<String> texts = List.of("2_45", "2_45d", "2_45o");
        for (String id : texts)
            assertEquals(texts, versionIds(id));
        CardDetails current = details("2_45");
        assertEquals("Current text", current.version().label());
        assertEquals("Decipher errata 1", current.versions().get(1).label());
        assertEquals("D-E1", current.versions().get(1).code());
        assertEquals("Original printing", current.versions().get(2).label());
        assertEquals(LocalDate.of(1996, 7, 1), current.versions().get(2).date());
        assertTrue(current.errata().contains("D"));
    }

    @Test
    public void theTextShownIsTheOneThisVersionPlays() {
        //test2: each version has its own words; the version says where they come from
        CardDetails printed = details("2_45o");
        assertEquals("2_45o", printed.version().id());
        assertEquals("A New Hope printing (Decipher, July 1996)", printed.version().source());
        assertEquals(LIBRARY.getSwccgoCardBlueprint("2_45o").getGameText(), printed.texts().get(0).text());
        assertNotEquals(printed.texts(), details("2_45").texts());
        assertNull(printed.texts().get(0).heading());
    }

    @Test
    public void legacyVersionsAreListed() {
        //test3: a Virtual Block card, by its sheet id, and one of its older versions
        CardDetails current = details("1261_33");
        assertEquals("1261_33", current.versions().get(0).id());
        assertTrue(current.versions().size() >= 6);
        assertTrue(versionIds("1261_33").contains("2261_33"));
        assertEquals("Original printing", details("2261_33").version().label());
        assertEquals("1261_33", versionIds("2261_33").get(0));
        assertEquals(List.of("anything_goes"), formatCodes("2261_33"));
        assertTrue(formatCodes("1261_33").contains("legacy"));
    }

    @Test
    public void largeAndFoilCardsKeepTheirMarkers() {
        //test4: the two box-topper Objectives list their large cards; a foil stays the foil it is
        assertEquals(List.of("7_138", "7_138~", "7_138*~"), versionIds("7_138").subList(0, 3));
        assertEquals("7_138*~", details("7_138~*").version().id());
        assertEquals("Large foil card", details("7_138*~").version().label());
        assertEquals("2_45*", versionIds("2_45*").get(0));
        assertEquals("2_45*", details("2_45*").version().id());
        assertEquals("2_45o*", details("2_45o*").version().id());
    }

    @Test
    public void bothSidesAreShown() {
        //test5: a site has a text for each side, an Objective one for its front and its back
        assertEquals(List.of("Dark Side", "Light Side"), details("1_128").texts().stream().map(CardDetails.Text::heading).toList());
        CardDetails objective = details("7_297");
        assertEquals(2, objective.texts().size());
        assertEquals(LIBRARY.getSwccgoCardBlueprintBack("7_297").getGameText(), objective.texts().get(1).text());
    }

    @Test
    public void formatsAreThoseWhoseDeckCheckAcceptsTheCard() {
        //test6: a deck of this one card fails a format's check only for its size, exactly when the format is listed
        for (String id : List.of("1_109", "2_45", "2_45o", "2_45d", "5_149", "5_149o", "200_39", "200_39^", "1_128", "1_128*", "13_54",
                "101_1", "105_1", "7_138~", "15_1", "15_1o", "601_179", "1261_33", "2261_33", "204_32", "204_32o1", "1100_10")) {
            CardDetails details = details(id);
            assertNotNull(details, id);
            List<String> listed = details.formats().stream().map(CardDetails.Format::code).toList();
            for (SwccgFormat format : FORMATS.getAllFormats().values()) {
                if (!format.isPlaytesting())
                    assertEquals(deckCheckAccepts(format, id), listed.contains(format.getCode()), id + " in " + format.getName());
            }
        }
    }

    private static boolean deckCheckAccepts(SwccgFormat format, String id) {
        SwccgDeck deck = new SwccgDeck("one card");
        deck.addCard(id);
        try {
            format.validateDeck(deck);
            return true;
        } catch (DeckInvalidException e) {
            return e.getMessage().contains("validate-deck-size");
        }
    }

    @Test
    public void aFormatThatPlaysAnotherTextSaysSo() {
        //test7: Premiere - Death Star II plays the original printing of 5_149; the others play the text in the deck
        CardDetails card = details("5_149");
        CardDetails.Format ds2 = card.formats().stream().filter(format -> format.code().equals("premiere_ds2")).findFirst().orElseThrow();
        assertEquals("Original printing", ds2.playedText());
        assertNull(card.formats().stream().filter(format -> format.code().equals("open")).findFirst().orElseThrow().playedText());
    }

    @Test
    public void playtestCardsAreOnlyForPlaytesters() {
        //test8: Playtesting is listed for playtesters only, and a card only it has is no card for anyone else
        assertFalse(formatCodes("1_109").contains("playtesting"));
        assertTrue(CardDetails.of(LIBRARY, FORMATS.getAllFormats().values(), "1_109", true).formats().stream()
                .anyMatch(format -> format.code().equals("playtesting")));
        for (int set = 501; set < 600; set++) {
            // the campaign's own cards: only its formats have them, and no list shows those
            if (set == com.gempukku.swccgo.common.ExpansionSet.CAMPAIGN.getSetNumber())
                continue;
            for (int number = 1; number < 100; number++) {
                String id = set + "_" + number;
                if (LIBRARY.getSwccgoCardBlueprint(id) == null || CardDetails.of(LIBRARY, FORMATS.getAllFormats().values(), id, true) == null)
                    continue;
                assertTrue(details(id) == null || !details(id).formats().isEmpty(), id);
            }
        }
    }

    @Test
    public void aTextOnTwoPrintingsIsListedOnce() {
        //test11: Mace Windu's alternate-image printing has older versions of its own; each printing lists its own ones
        assertTrue(versionIds("1250_45ai").contains("2250_45ai"));
        assertFalse(versionIds("1250_45ai").contains("2250_45"));
        assertTrue(versionIds("1250_45").contains("2250_45"));
        assertFalse(versionIds("1250_45").contains("2250_45ai"));
    }

    @Test
    public void whatIsNoCardHasNoDetails() {
        //test9: unknown ids, packs and nonsense
        for (String id : List.of("1_9999", "-1_1", "(S)Booster", "1_109<b>", "", "7_138_BACK", "../1_1", "1_109****"))
            assertNull(details(id), id);
        assertNull(details(null));
    }

    @Test
    public void everyOlderTextIsReachedFromItsCurrentCard() {
        //test10: each of the older texts in the card pool is in the list of the card it is a text of
        List<String> missing = new java.util.ArrayList<>(com.gempukku.swccgo.collection.TextStateCardPool.implementedIds(LIBRARY));
        missing.addAll(com.gempukku.swccgo.collection.LegacyCardPool.implementedVersionIds(LIBRARY));
        assertTrue(missing.size() > 1500);
        missing.removeIf(id -> {
            List<CardDetails.Version> versions = CardDetails.of(LIBRARY, List.of(), id, false).versions();
            return versions.stream().anyMatch(version -> version.id().equals(id)) && versions.get(0).kind().equals("current")
                    && CardDetails.of(LIBRARY, List.of(), versions.get(0).id(), false).versions().stream().anyMatch(version -> version.id().equals(id));
        });
        assertEquals(List.of(), missing);
    }
}
