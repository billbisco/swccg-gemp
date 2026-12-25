package com.gempukku.swccgo.async;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.game.CardItem;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The choices listed in the deck builder (CardFilter.js) against the card pool: every choice finds a card, and every
 * card's uniqueness, system, species, characteristic and icon can be chosen.
 */
public class DeckBuilderFilterChoicesTests {
    /** Rules bookkeeping that is not offered as a characteristic. Male is set on two cards only. */
    private static final Set<Keyword> NOT_OFFERED = EnumSet.of(Keyword.ARTILLERY_WEAPON_MAY_USE_DB_TRANSIT,
            Keyword.CAN_RELEASE_CAPTIVES, Keyword.DEPLOYS_ON_CHARACTERS, Keyword.DEPLOYS_ON_LOCATION, Keyword.DEPLOYS_ON_SITE,
            Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS, Keyword.DISARMING_CARD, Keyword.FORCE_DRAIN_MULTI_PARTICIPANT, Keyword.MALE,
            Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS, Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
    /** Icons that repeat the Card type filter or the Force icon filters. */
    private static final Set<Icon> NOT_OFFERED_ICONS = EnumSet.of(Icon.ADMIRALS_ORDER, Icon.ALIEN, Icon.CREATURE,
            Icon.DARK_JEDI_MASTER, Icon.DEFENSIVE_SHIELD, Icon.DEVICE, Icon.DROID, Icon.EFFECT, Icon.EPIC_EVENT, Icon.IMPERIAL,
            Icon.INTERRUPT, Icon.JEDI_MASTER, Icon.JEDI_TEST, Icon.MISSION, Icon.OBJECTIVE, Icon.PODRACER, Icon.REBEL,
            Icon.SITH, Icon.STARSHIP, Icon.VEHICLE, Icon.WEAPON, Icon.LIGHT_FORCE, Icon.DARK_FORCE);

    private static String source;
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;
    private static Collection<? extends CardItem> pool;
    private static final List<SwccgCardBlueprint> faces = new ArrayList<>();

    @BeforeAll
    public static void setUpClass() throws Exception {
        source = Files.readString(Path.of("src/main/web/js/gemp-016/cards/CardFilter.js"));
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
        pool = new CollectionsManager(null, null, null, library).getDefaultCollection(false).getAll().values();
        for (CardItem item : pool) {
            SwccgCardBlueprint front = library.getSwccgoCardBlueprint(item.getBlueprintId());
            faces.add(front);
            if (front.isFrontOfDoubleSidedCard())
                faces.add(library.getSwccgoCardBlueprint(item.getBlueprintId() + "_BACK"));
        }
    }

    private static Set<String> choices(String name) {
        Matcher list = Pattern.compile("\\n    " + name + ": \\[\\n(.*?)\\n    \\]", Pattern.DOTALL).matcher(source);
        assertTrue(list.find(), name);
        return all("\\['([A-Za-z0-9_]+)', \"", list.group(1));
    }

    private static Set<String> all(String regex, String text) {
        Set<String> result = new TreeSet<>();
        Matcher matcher = Pattern.compile(regex).matcher(text);
        while (matcher.find())
            result.add(matcher.group(1));
        assertFalse(result.isEmpty(), regex);
        return result;
    }

    private static boolean finds(String filter) {
        return !new SortAndFilterCards().process(filter, pool, library, formats, Collections.emptyMap()).isEmpty();
    }

    @Test
    public void EveryChoiceFindsACard() {
        for (String name : List.of("uniqueness", "errata", "system", "keyword", "species"))
            for (String choice : choices(name))
                assertTrue(finds(name + ":" + choice), name + ":" + choice);
    }

    @Test
    public void EveryCardAttributeCanBeChosen() {
        Set<String> uniqueness = new TreeSet<>(), systems = new TreeSet<>(), keywords = new TreeSet<>(), species = new TreeSet<>(), icons = new TreeSet<>();
        for (SwccgCardBlueprint face : faces) {
            if (face.getUniqueness() != null)
                uniqueness.add(face.getUniqueness().name());
            if (face.getCardCategory() == CardCategory.LOCATION && face.getSystemName() != null)
                systems.add(face.getSystemName().replace(" (Blown Away)", "").replaceAll("[^A-Za-z0-9]", "_"));
            if (face.hasSpeciesAttribute() && face.getSpecies() != null)
                species.add(face.getSpecies().name());
            for (Keyword keyword : Keyword.values())
                if (face.hasKeyword(keyword) && !NOT_OFFERED.contains(keyword))
                    keywords.add(keyword.name());
            for (Icon icon : Icon.values())
                if (face.hasIcon(icon) && !NOT_OFFERED_ICONS.contains(icon))
                    icons.add(icon.name());
        }
        assertTrue(choices("uniqueness").containsAll(uniqueness), uniqueness.toString());
        assertEquals(systems, choices("system"));
        assertEquals(keywords, choices("keyword"));
        assertEquals(species, choices("species"));

        String iconList = source.substring(source.indexOf("var iconOptions"), source.indexOf("this.iconSelect = "));
        icons.removeAll(all("<option value='([A-Z0-9_]+)'", iconList));
        assertEquals(Set.of(), icons);
    }

    @Test
    public void DeckBuilderDoesNotLeaveThePageToSearch() {
        assertFalse(source.contains("searchPilot"));
    }
}
