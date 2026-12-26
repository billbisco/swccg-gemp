package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.OccupancyRewriter;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.*;

/** Which Defensive Shields were legal on a day, and with which text. */
public class DatedShieldsTests {
    static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;

    private static DatedShields.Answer of(String format, String date, Side side, String... recorded) {
        return DatedShields.of(LIBRARY, FORMATS.getFormat(format), date, side, List.of(recorded));
    }

    private static boolean has(String date, Side side, String id) {
        return of("open", date, side).cards().contains(id);
    }

    @Test
    public void AShieldIsThereFromItsFirstDay() {
        // Drop! (V) and Thrown Back (V): Set 20, 12 December 2022
        for (String date : List.of("2018-08-12", "2022-12-11"))
            assertTrue(date, of("open", date, Side.DARK).cards().stream().noneMatch(id -> id.startsWith("220_")));
        assertTrue(has("2022-12-12", Side.DARK, "220_2o"));
        assertTrue(has("2022-12-12", Side.LIGHT, "220_10o"));
        assertFalse("the other side", has("2022-12-12", Side.LIGHT, "220_2o"));
        assertFalse(has("2023-06-17", Side.LIGHT, "221_68"));
        assertTrue(has("2023-06-18", Side.LIGHT, "221_68"));
        assertTrue("nothing of 2025 in 2023", of("open", "2023-10-07", Side.DARK).cards().stream().noneMatch(id -> id.startsWith("225_") || id.startsWith("223_")));
        assertTrue("shown in April, legal with its set in August", of("open", "2025-05-01", Side.DARK).unsure().contains("Come Here You Big Coward (V)"));
        assertTrue(has("2025-08-08", Side.DARK, "225_3"));
    }

    @Test
    public void EachWithTheTextOfTheDay() {
        assertEquals("200_26o 200_26o1 200_26o1 200_26", String.join(" ", List.of("2020-03-21", "2020-03-22", "2024-07-21", "2024-07-22").stream()
                .map(date -> of("open", date, Side.LIGHT).cards().stream().filter(id -> id.startsWith("200_26")).reduce("", String::concat)).toList()));
        assertTrue(has("2024-07-21", Side.DARK, "200_99o"));
        assertTrue(has("2024-07-22", Side.DARK, "200_99"));
        // A withdrawn shield: until the day before
        assertTrue(has("2024-07-21", Side.DARK, "702_200093"));
        assertFalse(has("2024-07-22", Side.DARK, "702_200093"));
        assertTrue(has("2020-10-24", Side.LIGHT, "702_200030"));
        assertFalse(has("2020-10-25", Side.LIGHT, "702_200030"));
    }

    @Test
    public void OneCardOnceAndTheListKeepsItsOwn() {
        for (Side side : Side.values())
            for (String date : List.of("2001-11-10", "2014-09-24", "2017-01-01", "2018-08-12", "2021-10-10", "2023-10-07", "2024-07-22", "2024-08-10", "2026-10-24")) {
                List<String> cards = of(date.startsWith("2001") ? "open_no_virtual" : "open", date, side).cards();
                Set<String> names = new HashSet<>();
                for (String id : cards) {
                    SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
                    assertEquals(id, side, card.getSide());
                    assertTrue(id + " on " + date, names.add(card.getTitle() + card.hasVirtualSuffix()));
                }
                assertTrue(date + " " + cards, cards.size() >= 16);
            }
        // Another text, another base card, another printing: none is added. The one that is not Virtual is another card
        for (String own : List.of("200_26o", "200_149", "200_26*"))
            assertTrue(own, of("open", "2026-10-24", Side.LIGHT, own).cards().stream().noneMatch(id -> id.startsWith("200_26")));
        assertTrue(of("open", "2026-10-24", Side.LIGHT, "13_16").cards().contains("200_26"));
    }

    @Test
    public void WhatIsNotKnownIsSaidAndNotGuessed() {
        assertNull(of("open", "2014-09-24", Side.LIGHT).problem());
        assertTrue(of("open", "2014-10-02", Side.LIGHT).unsure().contains("Simple Tricks And Nonsense"));
        assertFalse(has("2014-10-02", Side.LIGHT, "200_28"));
        assertTrue(has("2014-10-03", Side.LIGHT, "200_28"));
        // The month alone: only what holds on all of its days
        DatedShields.Answer july = of("open", "2024-07", Side.DARK), march = of("open", "2020-04", Side.LIGHT);
        assertTrue(july.unsure().contains("Vote Of No Confidence"));
        assertTrue(july.cards().stream().noneMatch(id -> id.startsWith("200_99")));
        assertEquals("April 2020", march.day());
        assertTrue(march.cards().contains("200_26o1"));
        for (DatedShields.Answer answer : List.of(DatedShields.of(LIBRARY, FORMATS.getFormat("open"), null, Side.DARK, List.of()), DatedShields.of(LIBRARY, null, "2018-08-12", Side.DARK, List.of()),
                of("open", "2018-08-12", null), of("open", "2018", Side.DARK), of("open", "2018-13-40", Side.DARK), of("open", "2012-08-12", Side.DARK), of("legacy", "2013-08-12", Side.DARK),
                of("anything_goes", "2018-08-12", Side.DARK), of("premiere_block_8_3", "2013-08-09", Side.LIGHT), of("classic", "2018-08-12", Side.DARK), of("premiere_ds2", "2001-07-14", Side.DARK),
                of("open_no_virtual", "2001-10-30", Side.DARK))) {
            assertNotNull(answer.problem());
            assertEquals(List.of(), answer.cards());
        }
        // The format's bans and sets of today
        assertTrue(of("premiere_set3", "2018-08-12", Side.LIGHT).cards().stream().allMatch(id -> id.matches("(13|200|203|209|702)_.*")));
        assertTrue(of("open_no_virtual", "2026-10-24", Side.LIGHT).cards().stream().allMatch(id -> id.startsWith("13_")));
    }

    /** When GEMP gets a new shield, or another date for a text or a withdrawn card, the list has to follow. */
    @Test
    public void TheListAgreesWithTheCards() {
        Set<String> listed = new HashSet<>(), kinds = new HashSet<>();
        for (DatedShields.Card card : DatedShields.all()) {
            listed.addAll(card.ids());
            for (String id : card.ids()) {
                SwccgCardBlueprint blueprint = LIBRARY.getSwccgoCardBlueprint(id);
                assertNotNull(id, blueprint);
                assertEquals(id, !card.noShield, blueprint.getCardCategory() == CardCategory.DEFENSIVE_SHIELD);
                assertEquals(id, card.name, blueprint.getTitle() + (blueprint.hasVirtualSuffix() ? " (V)" : ""));
                kinds.add(blueprint.getSide() + blueprint.getTitle() + blueprint.hasVirtualSuffix());
                TextState state = blueprint.getTextState();
                if (state != null) {
                    // In force by the cards' own dates, a few days apart at most where the sources differ
                    LocalDate first = LocalDate.parse(card.from(id)), before = state.supersededOn().minusDays(7).isBefore(first) ? first : state.supersededOn().minusDays(7);
                    assertTrue(id + " on " + before, card.isUnsure(before, before) || id.equals(card.on(before, before)));
                    assertNotEquals(id, id, card.on(state.supersededOn(), state.supersededOn()));
                }
            }
            if (card.former != null) {
                assertEquals(card.name, OccupancyRewriter.currentIdOf(card.former), TextState.isTextStateBlueprint(card.ids().get(0)) ? TextState.currentIdOf(card.ids().get(0)) : card.ids().get(0));
                LocalDate until = LocalDate.parse(card.until());
                assertEquals(card.name, card.former, OccupancyRewriter.apply(card.former, until));
                assertNotEquals(card.name, card.former, OccupancyRewriter.apply(card.former, until.minusDays(1)));
            }
        }
        Set<String> missing = new TreeSet<>();
        for (int set = 1; set < 400; set++)
            if (DatedShields.isListed(set))
                for (int number = 1; number <= 260; number++) {
                    SwccgCardBlueprint card = LegacyVersion.isVersionBlueprint(set + "_" + number) ? null : LIBRARY.getSwccgoCardBlueprint(set + "_" + number);
                    if (card != null && card.getCardCategory() == CardCategory.DEFENSIVE_SHIELD && !kinds.contains(card.getSide() + card.getTitle() + card.hasVirtualSuffix()))
                        missing.add(set + "_" + number + " " + card.getTitle());
                }
        assertEquals("add them to defensive-shield-dates.json", Set.of(), missing);
    }

    static byte[] alperstein() throws Exception {
        try (InputStream in = DatedShieldsTests.class.getResourceAsStream("/decks/2026-worlds-alperstein-ls.txt")) {
            return in.readAllBytes();
        }
    }

    /** The real file of a player at the 2026 Worlds, who listed 28 shields and The Mythrol: the same cards as the computed ones. */
    @Test
    public void ARealListAndTheComputedPool() throws Exception {
        WikiDeckFile file = WikiDeckFile.read(alperstein(), id -> LIBRARY.getSwccgoCardBlueprint(id) != null);
        assertEquals(29, file.cardsOutsideDeck.size());
        List<String> pool = of("open", "2026-10-24", Side.LIGHT).cards();
        new TextInForce(LIBRARY::getSwccgoCardBlueprint).read(file, "2026-10-24");
        assertEquals(new TreeSet<>(pool), new TreeSet<>(file.cardsOutsideDeck));
        List<String> all = new ArrayList<>(file.cards);
        all.addAll(file.cardsOutsideDeck);
        assertEquals(List.of(), DatedShields.of(LIBRARY, FORMATS.getFormat("open"), "2026-10-24", Side.LIGHT, all).cards());
        // Without its shields it gets them; saved and read again it is the same deck, and legal
        SwccgDeck deck = new SwccgDeck("x");
        file.cards.forEach(deck::addCard);
        DatedShields.of(LIBRARY, FORMATS.getFormat("open"), "2026-10-24", Side.LIGHT, file.cards).cards().forEach(deck::addCardOutsideDeck);
        SwccgDeck saved = DeckSerialization.buildDeckFromContents("x", DeckSerialization.buildContentsFromDeck(deck), LIBRARY);
        assertEquals(deck.getCardsOutsideDeck(), saved.getCardsOutsideDeck());
        FORMATS.getFormat("open").validateDeck(saved);
    }
}
