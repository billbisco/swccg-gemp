package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/** A deck that is listed with an older text of a card is read with the text that was in force on its day. */
public class TextInForceTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    /** Three decks of the 2026 World Championship (25 October 2026, Open) as their files had them: with printed texts that were replaced in 2022 and 2024. */
    static final String ISB = "3_82,203_22,203_22,201_22,201_22,201_23,225_18,7_175,217_8,208_32,208_32,221_25,221_25,201_26,201_26,221_26,211_1,212_2,2_98,222_12,222_12,221_30,13_87,204_44,204_45,204_45,219_19,219_19,200_92,200_106,8_126,201_30,200_110,225_2,221_17,221_17,221_17,200_120,10_39,200_121,200_121,200_122,223_1,223_1,9_139,12_163,12_163,12_163,12_163,12_164,106_12,7_276,7_278,8_166,7_282,7_289,7_299,223_12,208_58,208_58|13_51,223_7,13_52,13_54,225_3,216_5,13_66,220_2,213_13,200_95,13_72,13_78,13_81,13_84,13_86,13_90,200_99o,223_26,13_95,13_98,200_100,223_29,106_13",
            WATCH_YOUR_STEP = "210_6,213_36,213_36,10_5,10_6,203_4,224_16,225_49,108_3,108_3,217_40,201_3,10_12,222_25,213_39,213_41,10_24,10_24,213_43,202_3,200_35,218_21,9_38,218_26,9_39,200_47,12_52,1_70,11_29,12_53,12_53,12_53,12_53,2_45,8_44,8_44,6_62,10_4,9_51,201_13,10_8,225_8,106_5,5_55,218_24,4_57,4_57,1_100,210_24,10_25,213_55,12_84,1_128,1_129,218_30,10_26,227_20,220_7,218_27,10_20|200_16,13_1,223_30,13_3,13_4,13_6,13_8,13_15,13_16,200_26,13_22,13_30,225_51,13_35,221_68,13_37,13_38,203_13,200_28,200_29o,209_15o,220_10,13_44,13_47,223_49,13_49,200_32,13_50,301_5",
            DIPLOMATIC_MISSION = "209_1,211_59,204_2,206_3,204_3,10_3,200_8,211_58,200_12,224_16,206_4,13_27,13_27,202_1,200_21,200_21,201_4,10_18,10_18,203_11,204_9,204_10,200_35,12_39,200_41,218_26,223_42,203_14,200_47,227_4,227_4,227_4,200_49,200_49,201_11,201_11,9_51,2_50,2_50,225_8,225_8,1_100,1_100,1_100,210_24,210_24,203_17,203_17,203_17,1_121,8_67,12_84,1_128,224_22,205_6,1_133,203_19,1_140,220_7,201_19|200_16,13_1,223_30,13_3,13_4,13_6,13_8,13_15,13_16,200_26,13_22,13_30,225_51,13_35,221_68,13_37,13_38,203_13,200_28,200_29o,209_15o,220_10,13_44,13_47,223_49,13_49,200_32,13_50,301_5";
    private final TextInForce _texts = new TextInForce(LIBRARY::getSwccgoCardBlueprint);

    private String on(String id, String day) {
        return _texts.of(id, LocalDate.parse(day), LocalDate.parse(day));
    }

    static String file(String contents) {
        String[] parts = contents.split("\\|");
        StringBuilder file = new StringBuilder("<deck>");
        for (String id : parts[0].split(","))
            file.append("<card blueprintId='").append(id).append("'/>");
        for (String id : parts[1].split(","))
            file.append("<cardOutsideDeck blueprintId='").append(id).append("'/>");
        return file + "</deck>";
    }

    private WikiDeckFile read(String contents, String day) throws Exception {
        WikiDeckFile deck = WikiDeckFile.read(file(contents).getBytes(StandardCharsets.UTF_8), id -> LIBRARY.getSwccgoCardBlueprint(id) != null);
        _texts.read(deck, day);
        return deck;
    }

    private static void validate(WikiDeckFile file) throws DeckInvalidException {
        SwccgDeck deck = new SwccgDeck("x");
        file.cards.forEach(deck::addCard);
        file.cardsOutsideDeck.forEach(deck::addCardOutsideDeck);
        SwccgFormat open = FORMATS.getFormat("open");
        open.validateDeck(open.resolveDeck(deck));
    }

    @Test
    public void TheDecksOfThe2026WorldsMayBePlayedInOpen() throws Exception {
        Map<String, Map<String, String>> decks = Map.of(ISB, Map.of("200_99", "Vote Of No Confidence [Printed]"),
                WATCH_YOUR_STEP, Map.of("200_29", "The Republic No Longer Functions [Printed]", "209_15", "There Is Another [Printed]"),
                DIPLOMATIC_MISSION, Map.of("200_29", "The Republic No Longer Functions [Printed]", "209_15", "There Is Another [Printed]"));
        for (String contents : decks.keySet()) {
            SwccgDeck before = DeckSerialization.buildDeckFromContents("x", contents, LIBRARY);
            assertThrows(DeckInvalidException.class, () -> FORMATS.getFormat("open").validateDeck(before));
            WikiDeckFile deck = read(contents, "2026-10-25");
            validate(deck);
            assertEquals("each change is noted", decks.get(contents), deck.newerTexts);
            assertEquals(before.getCards().size(), deck.cards.size());
            assertEquals(before.getCardsOutsideDeck().size(), deck.cardsOutsideDeck.size());
        }
    }

    @Test
    public void TheTextIsTheOneOfTheDay() {
        // Replaced on 22 July 2024
        assertEquals("200_99o", on("200_99o", "2024-07-21"));
        assertEquals("200_99", on("200_99o", "2024-07-22"));
        assertEquals("a picture stays", "200_99*", on("200_99o*", "2025-01-01"));
        //test2: more than one older text: Wokling (V), replaced on 14 October 2020 and on 30 December 2024
        assertEquals("200_47o", on("200_47o", "2020-10-13"));
        assertEquals("200_47o1", on("200_47o", "2022-01-01"));
        assertEquals("200_47", on("200_47o", "2025-01-01"));
        assertEquals("200_47", on("200_47o1", "2025-01-01"));
        //test3: only a year or a month is known, and the text changed in it
        assertEquals("200_99o", _texts.of("200_99o", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)));
        assertEquals("200_47o", _texts.of("200_47o", LocalDate.of(2024, 12, 1), LocalDate.of(2024, 12, 31)).replace("200_47o1", "200_47o"));
        //test4: a newer text is left as the deck has it: GEMP's days are the last ones possible
        assertEquals("1_179", on("1_179", "2000-01-01"));
        for (String other : List.of("1_168", "7_297", "9999_1", "13_54"))
            assertEquals(other, on(other, "2026-01-01"));
    }

    @Test
    public void TheFirstWordsOfFiveCardsEndInJuly2022() {
        for (var one : Map.of("601_6", "200_79", "601_195", "200_144", "601_196", "200_115", "601_238", "200_143", "601_239", "200_48").entrySet()) {
            assertEquals(one.getKey(), on(one.getKey(), "2022-07-31"));
            assertEquals(one.getValue(), on(one.getKey(), "2022-08-01"));
            assertEquals(LIBRARY.getSwccgoCardBlueprint(one.getKey()).getTitle(), LIBRARY.getSwccgoCardBlueprint(one.getValue()).getTitle());
            assertEquals(LIBRARY.getSwccgoCardBlueprint(one.getKey()).getLore(), LIBRARY.getSwccgoCardBlueprint(one.getValue()).getLore());
        }
    }

    @Test
    public void WhereGempLacksTheWordsOfADayTheCardHasItsCurrentText() {
        // Aayla Secura: the first words until 11 February 2019, the next that GEMP has from 18 February 2021
        assertEquals("200_1o", on("200_1o", "2019-02-10"));
        assertEquals("200_1", on("200_1o", "2019-09-20"));
        assertEquals("200_1o1", on("200_1o", "2021-07-17"));
    }

    @Test
    public void NothingChangesSilently() throws Exception {
        WikiDeckFile deck = read(ISB, "2020");
        assertEquals("in force in 2020", Map.of(), deck.newerTexts);
        assertTrue(deck.cardsOutsideDeck.contains("200_99o"));
        // A card that stands in for another one does so with the text of the day
        deck = WikiDeckFile.read("<deck><!-- Vote (Test) played: GEMP has no card with its text; 200_99o (Vote) stands in --><card blueprintId='200_99o'/></deck>".getBytes(StandardCharsets.UTF_8), id -> true);
        _texts.read(deck, "2026-10");
        assertEquals("{200_99=[Vote (Test)]} [200_99]", deck.standIns + " " + deck.cards);
    }

    @Test
    public void FormatsOfACertainTimeKeepTheirTexts() {
        var daily = TextInForce.dailyFormats(FORMATS);
        for (String code : List.of("open", "legacy", "classic", "jawa", "premiere_vs7"))
            assertTrue(code, daily.test(code));
        for (String code : List.of("anything_goes", "premiere_ds2", "premiere_reflections_gold", "premiere_block_9_1", "premiere_set3", "open_no_virtual_m", "Premiere - Coruscant"))
            assertFalse(code, daily.test(code));
        assertFalse(daily.test(null));
    }
}
