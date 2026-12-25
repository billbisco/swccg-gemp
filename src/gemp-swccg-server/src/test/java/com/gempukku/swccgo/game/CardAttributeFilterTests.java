package com.gempukku.swccgo.game;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The deck builder filters on uniqueness, system, characteristic, species and the newer number filters, checked over
 * every card in the card pool.
 */
public class CardAttributeFilterTests {
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;
    private static Collection<? extends CardItem> pool;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
        pool = new CollectionsManager(null, null, null, library).getDefaultCollection(false).getAll().values();
    }

    private static List<String> find(String filter) {
        return new SortAndFilterCards().process(filter, pool, library, formats, Collections.emptyMap())
                .stream().map(CardItem::getBlueprintId).toList();
    }

    /** The filter returns exactly the cards with a side that has the attribute. */
    private static void assertFindsExactly(String filter, Predicate<SwccgCardBlueprint> attribute) {
        Set<String> unfiltered = new HashSet<>(find(""));
        Set<String> expected = pool.stream().map(CardItem::getBlueprintId).filter(unfiltered::contains).filter(id -> {
            SwccgCardBlueprint front = library.getSwccgoCardBlueprint(id);
            return attribute.test(front)
                    || (front.isFrontOfDoubleSidedCard() && attribute.test(library.getSwccgoCardBlueprint(id + "_BACK")));
        }).collect(Collectors.toSet());
        assertFalse(filter + " finds nothing", expected.isEmpty());
        assertEquals(filter, expected, new HashSet<>(find(filter)));
    }

    private static Uniqueness uniquenessOf(String id) {
        return CardAttributeFilter.getPrintedUniqueness(library.getSwccgoCardBlueprint(id));
    }

    @Test
    public void EachUniquenessFindsOnlyItsOwnCardsAndTogetherTheyCoverThePool() {
        int total = 0;
        for (Uniqueness uniqueness : Uniqueness.values()) {
            List<String> found = find("uniqueness:" + uniqueness);
            for (String id : found)
                assertEquals(id, uniqueness, uniquenessOf(id));
            total += found.size();
        }
        assertEquals(find("").size(), total);
    }

    @Test
    public void TwoOrMoreDotsLeavesOutUniqueDiamondAndUnrestrictedCards() {
        List<String> found = find("uniqueness:DOTS_2_OR_MORE");
        assertEquals(find("uniqueness:RESTRICTED_2").size() + find("uniqueness:RESTRICTED_3").size()
                + find("uniqueness:RESTRICTED_6").size(), found.size());
        assertTrue(found.contains("1_227")); // ••Presence Of The Force
        assertTrue(found.contains("1_30")); // •••Shistavanen Wolfman
        assertFalse(found.contains("1_2")); // •Beru Lars
    }

    @Test
    public void DiamondFindsSitesLimitedToOnePerSystem() {
        List<String> sites = find("cardType:LOCATION_SITE uniqueness:DIAMOND_1");
        Set<String> titles = sites.stream().map(id -> library.getSwccgoCardBlueprint(id).getTitle()).collect(Collectors.toSet());
        assertTrue(titles.toString(), titles.contains("Spaceport Prefect's Office"));
        for (String id : sites)
            assertTrue(id, library.getSwccgoCardBlueprint(id).getUniqueness().isPerSystem());
        assertFalse(sites.contains("1_123")); // •Death Star: Detention Block Control Room
        assertEquals(find("uniqueness:DIAMOND_1").size() + find("uniqueness:DIAMOND_3").size(), find("uniqueness:ANY_DIAMOND").size());
    }

    @Test
    public void EveryPublishedOlderTextGivesItsCardErrata() {
        ErrataCards errataCards = ErrataCards.of(library);
        int published = 0;
        for (CardItem item : pool) {
            String id = item.getBlueprintId(), label = labelOf(id);
            if (label == null || label.startsWith("Preview") || label.startsWith("Playtest") || id.startsWith("15_"))
                continue;
            published++;
            String issuers = errataCards.getIssuers(id, library);
            assertFalse(id, issuers.isEmpty());
            if (label.startsWith("PC-E") || LegacyVersion.isVersionBlueprint(id))
                assertTrue(id, issuers.contains("P"));
            if (label.startsWith("D-E"))
                assertTrue(id, issuers.contains("D"));
        }
        assertTrue(published > 1000);
        assertFalse(find("errata:HAS_ERRATA").contains("15_2")); // Reflections Gold: a remaster, not errata
        assertTrue(find("errata:OLD").contains("15_2o"));
    }

    private static String labelOf(String id) {
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
        if (card.getLegacyVersion() != null)
            return card.getLegacyVersion().label();
        return card.getTextState() != null ? card.getTextState().label() : null;
    }

    @Test
    public void ErrataFiltersSplitThePool() {
        List<String> all = find("");
        List<String> errata = find("errata:HAS_ERRATA"), old = find("errata:OLD"), never = find("errata:NO_ERRATA");
        assertEquals(all.size(), errata.size() + old.size() + never.size());
        assertFalse(errata.stream().anyMatch(ErrataCards::isOlderText));
        assertTrue(old.stream().allMatch(ErrataCards::isOlderText));
        assertFalse(never.stream().anyMatch(ErrataCards::isOlderText));

        List<String> both = find("errata:OLD_AND_NEW");
        assertTrue(both.containsAll(errata));
        assertTrue(both.size() > errata.size());
        assertTrue(Collections.disjoint(both, never));

        Set<String> issued = new HashSet<>(find("errata:DECIPHER"));
        issued.addAll(find("errata:PLAYERS_COMMITTEE"));
        assertEquals(new HashSet<>(errata), issued);
    }

    @Test
    public void ErrataExamples() {
        // Luke Skywalker: Decipher Glossary; Aayla Secura: Players Committee E1; Blast The Door, Kid!: printed, D-E1 and today's text
        assertTrue(find("errata:DECIPHER").contains("1_19"));
        assertTrue(find("errata:PLAYERS_COMMITTEE").contains("200_1"));
        assertFalse(find("errata:DECIPHER").contains("200_1"));
        // Rebel Commander: Decipher changed the words on the Revised card, the Players Committee never did
        assertTrue(find("errata:DECIPHER").contains("2_17"));
        assertFalse(find("errata:PLAYERS_COMMITTEE").contains("2_17"));
        assertEquals(Set.of("2_45", "2_45o", "2_45d"), new HashSet<>(find("errata:OLD_AND_NEW set:2 name:Blast_The_Door")));
        assertEquals(Set.of("2_45o", "2_45d"), new HashSet<>(find("errata:OLD set:2 name:Blast_The_Door")));
        assertTrue(find("errata:NONSENSE").isEmpty());
        // An older Legacy text and its current card, which GEMP lists under another id
        assertFalse(find("errata:HAS_ERRATA set:601").isEmpty());
    }

    @Test
    public void SystemFindsTheSystemAndItsSitesAndSectors() {
        for (String system : List.of("Tatooine", "Yavin 4", "Bespin", "Death Star"))
            assertFindsExactly("system:" + system.replace(' ', '_'),
                    b -> b.getCardCategory() == CardCategory.LOCATION && system.equals(b.getSystemName()));
        List<String> found = find("system:Tatooine");
        assertTrue(found.contains("1_127")); // the system
        assertTrue(found.contains("1_132")); // Lars' Moisture Farm
        assertFalse(find("system:Death_Star").contains("9_142")); // Death Star II is another system
        assertFalse(find("system:D_Qar").isEmpty());
        assertTrue(find("system:Alderaan").contains("1113_1")); // Alderaan (Blown Away)
    }

    @Test
    public void CharacteristicAndSpecies() {
        assertFindsExactly("keyword:SPY", b -> b.hasKeyword(Keyword.SPY));
        assertFindsExactly("keyword:DOCKING_BAY", b -> b.hasKeyword(Keyword.DOCKING_BAY));
        assertFindsExactly("species:WOOKIEE", b -> b.hasSpeciesAttribute() && b.getSpecies() == Species.WOOKIEE);
    }

    @Test
    public void NumberFilters() {
        assertFindsExactly("lightForceCompare:GREATER_THAN_OR_EQUAL_TO lightForce:2",
                b -> b.getCardCategory() == CardCategory.LOCATION && b.getIconCount(Icon.LIGHT_FORCE) >= 2);
        assertFindsExactly("darkForceCompare:EQUALS darkForce:0",
                b -> b.getCardCategory() == CardCategory.LOCATION && b.getIconCount(Icon.DARK_FORCE) == 0);
        assertFindsExactly("politicsCompare:GREATER_THAN politics:2", b -> b.hasPoliticsAttribute() && b.getPolitics() > 2);
        assertFindsExactly("ferocityCompare:EQUALS ferocity:3",
                b -> b.hasFerocityAttribute() && Objects.equals(b.getFerocity(), 3f));
        assertFindsExactly("parsecCompare:LESS_THAN parsec:1", b -> b.getCardCategory() == CardCategory.LOCATION
                && b.getCardSubtype() == CardSubtype.SYSTEM && b.getParsec() < 1);
    }

    @Test
    public void FiltersCombine() {
        List<String> found = find("side:DARK cardType:CHARACTER_IMPERIAL uniqueness:UNIQUE keyword:SPY icon:PILOT,WARRIOR");
        assertFalse(found.isEmpty());
        for (String id : found) {
            SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
            assertTrue(id, card.hasKeyword(Keyword.SPY) && card.hasIcon(Icon.PILOT) && card.hasIcon(Icon.WARRIOR));
            assertEquals(id, Uniqueness.UNIQUE, card.getUniqueness());
        }
    }

    @Test
    public void UnknownValuesFindNothingInsteadOfFailing() {
        for (String filter : List.of("uniqueness:NONSENSE", "system:Nowhere", "keyword:NONSENSE", "species:NONSENSE",
                "parsecCompare:EQUALS parsec:x"))
            assertTrue(filter, find(filter).isEmpty());
    }

    @Test
    public void PhraseFindsTheWordsTogether() {
        List<String> phrase = find("gametext:Force_drain");
        List<String> words = find("gametext:Force gametext:drain");
        assertFalse(phrase.isEmpty());
        assertTrue(words.containsAll(phrase));
        assertTrue(words.size() > phrase.size());
    }

    @Test
    public void SortByNumberPutsCardsWithoutTheNumberLast() {
        List<Float> power = find("sort:power,name,set").stream().map(library::getSwccgoCardBlueprint)
                .map(b -> b.hasPowerAttribute() ? b.getPower() : null).toList();
        for (int i = 1; i < power.size(); i++)
            assertTrue(power.get(i) == null || (power.get(i - 1) != null && power.get(i - 1) >= power.get(i)));
        List<Float> deploy = find("sort:deploy,name,set").stream().map(library::getSwccgoCardBlueprint)
                .map(b -> b.isCardTypeDeployed() ? b.getDeployCost() : null).toList();
        for (int i = 1; i < deploy.size(); i++)
            assertTrue(deploy.get(i) == null || (deploy.get(i - 1) != null && deploy.get(i - 1) <= deploy.get(i)));
        assertFalse(find("sort:destiny,name,set").isEmpty());
        assertFalse(find("sort:ability,name,set").isEmpty());
    }
}
