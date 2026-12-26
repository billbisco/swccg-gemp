package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/** Searching in the deck that is being built and in one's saved decks. */
public class OwnDeckSearchTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final String VADER = "1_168", LUKE = "1_19", HUNT_DOWN = "7_297", SHIELD = "13_54";
    private final OwnDeckSearch _search = new OwnDeckSearch(LIBRARY);

    private static SwccgDeck deck(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, LIBRARY);
    }

    /** Another version of a card: the first of the Virtual sets with this title. */
    private static String virtual(String id) {
        String title = LIBRARY.getSwccgoCardBlueprint(id).getTitle();
        for (int set = 200; set < 228; set++)
            for (int card = 1; card < 200; card++) {
                var one = LIBRARY.getSwccgoCardBlueprint(set + "_" + card);
                if (one != null && title.equals(one.getTitle()) && one.hasVirtualSuffix())
                    return set + "_" + card;
            }
        throw new AssertionError("no Virtual " + title);
    }

    @Test
    public void TheWordsAreThoseOfTheCardSearch() {
        List<String> cards = List.of(VADER, VADER + "*", LUKE, HUNT_DOWN, SHIELD);
        assertEquals(Set.of(VADER, VADER + "*"), _search.matching("name:vader name:darth", cards));
        assertEquals("a phrase", Set.of(LUKE), _search.matching(" name:Luke_Sky", cards));
        assertEquals("a card's id, as in the search for cards", Set.of(HUNT_DOWN), _search.matching("name:7_297", cards));
        assertTrue(_search.matching("gametext:vader", cards).contains(HUNT_DOWN));
        assertEquals(Set.of(), _search.matching("name:nothing", cards));
        assertEquals(Set.of(), _search.matching("name:vader", List.of()));
        assertEquals("a card that GEMP lacks", Set.of(), _search.matching("name:vader", List.of("9999_1")));
        for (String good : List.of("name:x", "lore:a gametext:b", " name:x "))
            assertTrue(good, OwnDeckSearch.isWords(good));
        for (String bad : Arrays.asList(null, "", " ", "side:UP", "name:", "rarity:R", "name:x sort:y", "name:" + "x".repeat(500)))
            assertFalse("" + bad, OwnDeckSearch.isWords(bad));
    }

    @Test
    public void DecksWithACardInAnyVersionOrInOne() {
        String other = virtual(VADER);
        List<SwccgDeck> decks = Arrays.asList(deck("Old", VADER + "," + VADER + "," + VADER + "*," + LUKE + "|"), deck("New", other + "|" + SHIELD), null, deck("Both", other + "|" + VADER), deck("None", LUKE + "|"));
        List<String> before = decks.stream().filter(deck -> deck != null).map(DeckSerialization::buildContentsFromDeck).toList();
        OwnDeckSearch.Answer any = _search.find("name:Darth_Vader", null, decks);
        assertEquals(List.of("Old 3 0", "New 1 0", "Both 1 1"), any.decks().stream().map(hit -> hit.deck() + " " + hit.inDeck() + " " + hit.outside()).toList());
        assertEquals(List.of("title:darthvader"), any.versions().stream().map(OwnDeckSearch.Version::value).filter(value -> value.startsWith("title:")).toList());
        assertEquals(Set.of("Darth Vader 3", "Darth Vader, Premiere 2", _search.name(other) + ", " + LIBRARY.getSwccgoCardBlueprint(other).getExpansionSet().getHumanReadable() + " 2"),
                Set.copyOf(any.versions().stream().map(version -> version.label() + " " + version.decks()).toList()));
        //test2: one version; a foil is the same version
        assertEquals(List.of("Old", "Both"), _search.find("name:vader", "id:" + VADER, decks).decks().stream().map(OwnDeckSearch.Hit::deck).toList());
        assertEquals(List.of("New", "Both"), _search.find("name:vader", "id:" + other, decks).decks().stream().map(OwnDeckSearch.Hit::deck).toList());
        assertEquals("the choices stay", any.versions(), _search.find("name:Darth_Vader", "id:" + other, decks).versions());
        //test3: from the details of one version, any version
        OwnDeckSearch.Answer fromCard = _search.find("name:darth name:vader", "card:" + other + "*", decks);
        assertEquals("title:darthvader", fromCard.version());
        assertEquals(any.decks(), fromCard.decks());
        assertEquals(0, _search.find("name:vader", "card:9999_1", decks).decks().size());
        assertEquals(0, _search.find("name:yoda", null, decks).decks().size());
        //test4: the words find more than one card
        assertEquals(List.of("title:darthvader", "title:lukeskywalker"), _search.find("name:a", null, List.of(deck("x", VADER + "," + LUKE))).versions().stream().map(OwnDeckSearch.Version::value).filter(value -> value.startsWith("title:")).toList());
        assertEquals("nothing is changed", before, decks.stream().filter(deck -> deck != null).map(DeckSerialization::buildContentsFromDeck).toList());
    }

    @Test
    public void TwoCardsWithOneTitleAreTwoCards() {
        List<SameTitles.Card> alter = SameTitles.all().stream().filter(card -> card.title().equals("Alter")).toList();
        List<String> ids = alter.stream().map(card -> card.ids().get(0)).toList();
        List<OwnDeckSearch.Version> versions = _search.find("name:alter", null, List.of(deck("x", String.join(",", ids)))).versions();
        assertTrue(versions.toString(), versions.stream().filter(one -> one.value().startsWith("title:")).map(OwnDeckSearch.Version::label).toList().containsAll(alter.stream().map(SameTitles.Card::name).distinct().toList()));
    }
}
