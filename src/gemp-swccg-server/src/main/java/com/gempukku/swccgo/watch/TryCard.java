package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * "Try this card": a {@link LookCheck} without a script, made for any card by its id. The board is chosen by the kind of
 * card, and cards and places that its text names are added, so that most cards have something to work with. The person has
 * the side of the card and plays as they like; the computer passes.
 */
public final class TryCard {
    private static final String ID_PREFIX = "card-";
    /** An id as in links: any set, an older version (211_10o), an alternate image, foil or large card (7_297~). No backs. */
    private static final Pattern CARD_ID = Pattern.compile("\\d{1,5}_\\d{1,5}[a-z]{0,3}\\d{0,2}[\\^*~]{0,3}");
    private static final int MOST_PEOPLE = 4;
    private static final int MOST_PLACES = 2;
    private static final String TESTED = "tested";

    /** Where the card is at the start. */
    public enum Start { ON_TABLE, IN_HAND }

    /** A place that a card's text can name: the words, its system and one of its sites, for either side. */
    private record Place(List<String> words, List<String> light, List<String> dark) {
    }

    private static final List<Place> PLACES = List.of(
            new Place(List.of("hoth", "echo base"), List.of("3_55", "3_59"), List.of("3_143", "3_147")),
            new Place(List.of("endor"), List.of("8_68", "8_69"), List.of("8_157", "8_159")),
            new Place(List.of("bespin", "cloud city"), List.of("5_76", "5_84"), List.of("5_164", "5_173")),
            new Place(List.of("dagobah"), List.of("4_84", "4_87"), List.of("7_279", "4_158")),
            // In orbit at Endor
            new Place(List.of("death star ii"), List.of(), List.of("8_157", "9_142", "9_147")),
            new Place(List.of("death star"), List.of("7_117", "1_124"), List.of("2_143", "1_285")),
            new Place(List.of("naboo", "theed"), List.of("12_78", "12_80"), List.of("12_169", "12_171")),
            new Place(List.of("coruscant", "galactic senate"), List.of("12_73", "12_75"), List.of("12_165", "12_167")),
            new Place(List.of("yavin 4"), List.of("1_135", "1_136"), List.of("1_296", "1_297")),
            new Place(List.of("jabba's palace", "audience chamber"), List.of("6_81"), List.of("6_162")),
            new Place(List.of("podrace"), List.of("11_44"), List.of("11_94")),
            new Place(List.of("kessel"), List.of("1_126"), List.of("1_288")),
            new Place(List.of("kashyyyk"), List.of("2_64"), List.of("2_146")));

    /** People that a card's text can name. */
    private static final Map<String, String> LIGHT_PEOPLE = new LinkedHashMap<>();
    private static final Map<String, String> DARK_PEOPLE = new LinkedHashMap<>();
    static {
        LIGHT_PEOPLE.put("luke", "1_19");
        LIGHT_PEOPLE.put("leia", "1_17");
        LIGHT_PEOPLE.put("han", "1_11");
        LIGHT_PEOPLE.put("chewie", "2_3");
        LIGHT_PEOPLE.put("chewbacca", "2_3");
        LIGHT_PEOPLE.put("obi-wan", "1_21");
        LIGHT_PEOPLE.put("yoda", "4_2");
        LIGHT_PEOPLE.put("lando", "5_5");
        LIGHT_PEOPLE.put("r2-d2", "2_14");
        LIGHT_PEOPLE.put("artoo", "2_14");
        LIGHT_PEOPLE.put("c-3po", "1_5");
        LIGHT_PEOPLE.put("threepio", "1_5");
        LIGHT_PEOPLE.put("qui-gon", "11_10");
        LIGHT_PEOPLE.put("amidala", "14_25");
        DARK_PEOPLE.put("vader", "1_168");
        DARK_PEOPLE.put("emperor", "9_109");
        DARK_PEOPLE.put("tarkin", "1_179");
        DARK_PEOPLE.put("boba fett", "5_91");
        DARK_PEOPLE.put("bounty hunter", "5_91");
        DARK_PEOPLE.put("maul", "11_54");
        DARK_PEOPLE.put("bossk", "4_92");
        DARK_PEOPLE.put("ig-88", "4_101");
        DARK_PEOPLE.put("dengar", "4_100");
    }

    private final SwccgCardBlueprintLibrary _library;
    private final String _cardId;
    private final SwccgCardBlueprint _card;
    private final Side _side;
    private final Start _start;
    /** Every other card of the board, by the name it has there. */
    private final Map<Side, Map<String, String>> _others = Map.of(Side.LIGHT, new LinkedHashMap<>(), Side.DARK, new LinkedHashMap<>());

    private TryCard(SwccgCardBlueprintLibrary library, String cardId, SwccgCardBlueprint card, Start start) {
        _library = library;
        _cardId = cardId;
        _card = card;
        _side = card.getSide();
        _start = start;
    }

    /**
     * @param start null for the usual start of this kind of card; one that the card cannot have counts as null
     * @return null when there is no such card
     */
    public static LookCheck of(SwccgCardBlueprintLibrary library, String cardId, Start start) {
        if (cardId == null || !CARD_ID.matcher(cardId).matches() || BlueprintModifiers.hasRepeatedModifier(cardId))
            return null;
        cardId = BlueprintModifiers.normalize(cardId);
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(cardId);
        if (card == null || card.getSide() == null)
            return null;
        List<Start> starts = starts(card);
        return new TryCard(library, cardId, card, start != null && starts.contains(start) ? start : starts.get(0)).lookCheck();
    }

    /** The ways a game with this card can start, the usual one first. */
    public static List<Start> starts(SwccgCardBlueprint card) {
        return switch (card.getCardCategory()) {
            case CHARACTER, CREATURE, LOCATION, STARSHIP, VEHICLE -> List.of(Start.ON_TABLE, Start.IN_HAND);
            case OBJECTIVE, DEFENSIVE_SHIELD -> List.of(Start.ON_TABLE);
            default -> List.of(Start.IN_HAND);
        };
    }

    private LookCheck lookCheck() {
        String title = _card.getTitle();
        LookCheck check = LookCheck.of(ID_PREFIX + _cardId, title, _cardId)
                .playedBy(_side)
                .why("Play this card as you like. The computer has the other side: it passes, and only answers when it must.")
                .startingLocations(firstOther(Side.LIGHT, "5_79", "1_128"), firstOther(Side.DARK, "12_176", "1_290"));
        choosePlaces();
        List<String> people = choosePeople();
        add(Side.DARK, "destroyer", "1_302");
        add(Side.DARK, "tie", "1_304");
        add(Side.LIGHT, "corvette", "1_140");
        add(Side.LIGHT, "xwing", "1_146");
        add(Side.DARK, "walker", "3_154");
        add(Side.LIGHT, "speeder", "1_149");
        add(Side.DARK, "pilot", "1_180");
        add(Side.LIGHT, "pilotL", "1_27");
        _others.get(Side.LIGHT).forEach(check::light);
        _others.get(Side.DARK).forEach(check::dark);
        if (_side == Side.DARK)
            check.dark(TESTED, _cardId);
        else
            check.light(TESTED, _cardId);

        check.arrange(table -> arrange(table, people));
        if (_start == Start.IN_HAND)
            check.step("\"" + title + "\" is in your hand. Play or deploy it when its text allows. Press Pass to go on to the next phase.");
        else
            check.step("\"" + title + "\" is on the table" + (_card.getCardCategory() == CardCategory.LOCATION ? ", or in your hand if it has no place there yet" : "") + ". Use it as its text says. Press Pass to go on to the next phase.");
        check.shouldSee("The game offers what the card's text allows, and nothing else.",
                "What happens is what the text says.",
                "If the card needs something that is not on the table, the game cannot offer it. That is not a mistake.");
        return check;
    }

    // ---- choosing the cards ----

    private void add(Side side, String name, String cardId) {
        if (!clashes(side, cardId) && !_others.get(side).containsValue(cardId))
            _others.get(side).put(name, cardId);
    }

    /** The same card or person as the one to try: two of them could not be on the table. */
    private boolean clashes(Side side, String cardId) {
        SwccgCardBlueprint other = _library.getSwccgoCardBlueprint(cardId);
        if (_card.getCardCategory() == CardCategory.LOCATION)
            return _card.getTitle().equals(other.getTitle());
        return side == _side && (_card.getTitle().equals(other.getTitle()) || !java.util.Collections.disjoint(_card.getPersonas(), other.getPersonas()));
    }

    private String firstOther(Side side, String usual, String instead) {
        return clashes(side, usual) ? instead : usual;
    }

    /** What the card says, in small letters. */
    private String text() {
        StringBuilder text = new StringBuilder(_card.getTitle());
        String[] parts = _card.getCardCategory() == CardCategory.LOCATION
                ? new String[]{_card.getLocationDarkSideGameText(), _card.getLocationLightSideGameText()} : new String[]{_card.getGameText()};
        for (String part : parts)
            if (part != null)
                text.append(' ').append(part);
        return text.toString().toLowerCase(Locale.ROOT);
    }

    private static boolean names(String text, String word) {
        return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(word) + "(?![a-z0-9])").matcher(text).find();
    }

    private void choosePlaces() {
        // Tatooine: both starting locations are on other planets for the starships
        add(Side.LIGHT, "place-tatooine", "1_127");
        String text = text();
        int places = 0;
        for (Place place : PLACES) {
            if (places == MOST_PLACES || place.words().stream().noneMatch(word -> names(text, word)))
                continue;
            // The Death Star is also in the words of the second one
            if (place.words().contains("death star") && !names(text.replace("death star ii", ""), "death star"))
                continue;
            Side side = (_side == Side.LIGHT ? place.light() : place.dark()).isEmpty() ? (_side == Side.LIGHT ? Side.DARK : Side.LIGHT) : _side;
            for (String location : side == Side.LIGHT ? place.light() : place.dark())
                add(side, "place-" + location, location);
            places++;
        }
    }

    /** Luke and Vader or, for a card that names others, those too. The names of the first ones go to the first site. */
    private List<String> choosePeople() {
        String text = text();
        List<String> people = new ArrayList<>();
        for (Side side : Side.values()) {
            Map<String, String> known = side == Side.LIGHT ? LIGHT_PEOPLE : DARK_PEOPLE;
            int before = people.size();
            for (Map.Entry<String, String> person : known.entrySet())
                if (people.size() - before < MOST_PEOPLE && names(text, person.getKey()))
                    addPerson(side, person.getValue(), people);
            for (String usual : side == Side.LIGHT ? List.of("1_19", "1_11") : List.of("1_168", "1_179"))
                if (people.size() == before)
                    addPerson(side, usual, people);
            addPerson(side, side == Side.LIGHT ? "1_28" : "1_194", people);
        }
        return people;
    }

    private void addPerson(Side side, String cardId, List<String> people) {
        String name = "person-" + cardId;
        add(side, name, cardId);
        if (_others.get(side).containsKey(name) && !people.contains(name))
            people.add(name);
    }

    // ---- the board ----

    private void arrange(LookTable table, List<String> people) {
        for (Side side : Side.values())
            for (String name : _others.get(side).keySet())
                if (name.startsWith("place-") && table.hasPlaceFor(name))
                    table.locations(name);
        boolean location = _card.getCardCategory() == CardCategory.LOCATION;
        // A site of a planet or asteroid that is not here has no place on the table yet
        boolean placed = location && _start == Start.ON_TABLE && table.hasPlaceFor(TESTED);
        if (placed)
            table.locations(TESTED);
        // Everybody at the exterior site; at a tried site instead, so that its text has somebody to work on
        boolean atTested = placed && _card.getCardSubtype() == CardSubtype.SITE;
        for (String person : people)
            table.at(atTested ? table.card(TESTED) : table.darkStart(), person);
        // One of each side also holds the other site
        table.hand(present("pilot", "pilotL"));
        table.at(table.darkStart(), present("walker", "speeder"));
        boolean systemTested = placed && _card.getCardSubtype() == CardSubtype.SYSTEM;
        String system = systemTested ? TESTED : _others.get(Side.LIGHT).containsKey("place-tatooine") ? "place-tatooine" : null;
        if (system != null)
            table.at(system, present("destroyer", "tie", "corvette", "xwing"));

        if (_start == Start.IN_HAND || location && !placed)
            table.hand(TESTED);
        else if (_card.getCardCategory() == CardCategory.OBJECTIVE)
            table.objective(TESTED);
        else if (_card.getCardCategory() == CardCategory.DEFENSIVE_SHIELD)
            table.sideOfTable(TESTED);
        else if (!location)
            table.at(inSpace() && system != null ? table.card(system) : table.darkStart(), TESTED);

        table.force(_side, 20);
        table.force(_side == Side.LIGHT ? Side.DARK : Side.LIGHT, 8);
        // The control phase is the first of the turn's phases with something to do; whatever is in the hand waits for deploy
        boolean anyPhase = _start == Start.ON_TABLE || _card.getCardCategory() == CardCategory.INTERRUPT;
        table.skipTo(_side, anyPhase ? Phase.CONTROL : Phase.DEPLOY);
    }

    private String[] present(String... names) {
        return java.util.Arrays.stream(names).filter(name -> _others.get(Side.LIGHT).containsKey(name) || _others.get(Side.DARK).containsKey(name))
                .toArray(String[]::new);
    }

    private boolean inSpace() {
        return _card.getCardCategory() == CardCategory.STARSHIP
                || _card.getCardCategory() == CardCategory.CREATURE && _card.getModelTypes().contains(ModelType.SPACE);
    }
}
