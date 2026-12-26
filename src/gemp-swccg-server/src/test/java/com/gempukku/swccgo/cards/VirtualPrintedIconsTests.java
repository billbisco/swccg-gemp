package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

/**
 * The expansion and Episode icons of Virtual cards are those on the card's own picture. An icon that only the card underneath has
 * does not count, nor one that the game text names; the Players Committee can print an icon low on the card, beside the text.
 */
public class VirtualPrintedIconsTests {
    private static final Set<Icon> EXPANSION_AND_EPISODE = EnumSet.of(Icon.A_NEW_HOPE, Icon.HOTH, Icon.DAGOBAH, Icon.CLOUD_CITY,
            Icon.JABBAS_PALACE, Icon.SPECIAL_EDITION, Icon.ENDOR, Icon.DEATH_STAR_II, Icon.REFLECTIONS_II, Icon.TATOOINE,
            Icon.CORUSCANT, Icon.REFLECTIONS_III, Icon.THEED_PALACE, Icon.EPISODE_I, Icon.EPISODE_VII);

    private static final Map<String, List<Icon>> ON_THE_PICTURE = Map.ofEntries(
            Map.entry("200_134", List.of()), // Elis In Hinthra
            Map.entry("200_134o", List.of(Icon.REFLECTIONS_II)), // its picture of 2018 has the icon
            Map.entry("210_17", List.of(Icon.EPISODE_I)), // Jedi Business
            Map.entry("211_1", List.of()), // Mitth'raw'nuruodo
            Map.entry("211_9", List.of()), // Pride Of The Empire (V)
            Map.entry("213_33", List.of()), // Black Sun Blaster
            Map.entry("215_16", List.of(Icon.A_NEW_HOPE, Icon.EPISODE_I)), // Let The Wookiee Win (V)
            Map.entry("216_1", List.of()), // A Sith Legend
            Map.entry("222_16", List.of()), // Vader's Machination: its text names a [Cloud City] site
            Map.entry("226_27", List.of(Icon.TATOOINE, Icon.EPISODE_I)), // Something About This Boy
            Map.entry("227_19", List.of(Icon.REFLECTIONS_II)), // Do, Or Do Not & Wise Advice (V)
            Map.entry("227_27", List.of(Icon.HOTH)), // Watch That Crossfire, Boys
            Map.entry("301_8", List.of())); // Red 12

    @Test
    public void ExpansionAndEpisodeIconsAreThoseOnThePicture() {
        var library = new SwccgCardBlueprintLibrary();
        ON_THE_PICTURE.forEach((id, icons) -> {
            var card = library.getSwccgoCardBlueprint(id);
            for (Icon icon : EXPANSION_AND_EPISODE) {
                assertEquals(id + " " + card.getTitle() + " " + icon, icons.contains(icon), card.hasIcon(icon));
            }
        });
    }
}
