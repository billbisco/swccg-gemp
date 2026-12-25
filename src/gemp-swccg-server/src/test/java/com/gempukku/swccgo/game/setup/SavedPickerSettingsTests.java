package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.formats.FormatInfo;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/** What the pickers of the hall and the deck builder save on the account, and what the format picker shows. */
public class SavedPickerSettingsTests {
    private static final SwccgoFormatLibrary LIBRARY = VirtualTableScenario._formatLibrary;

    @Test
    public void FavouriteAndRecentFormatsAreKeptInOrderWithoutUnknownOnes() {
        assertEquals("{\"favorites\":\"premiere_ovs1,open,open_no_shields\"}", SavedPickerSettings.normalize(LIBRARY, "formats",
                Map.of("favorites", "premiere_ovs1,<script>,open,open,no_such_format,open_no_shields")));
        assertEquals("{\"recent\":\"open,classic,jawa,ewok,legacy\"}", SavedPickerSettings.normalize(LIBRARY, "formats",
                Map.of("recent", "open,classic,jawa,ewok,legacy,premiere")));
        assertEquals("{}", SavedPickerSettings.normalize(LIBRARY, "formats", Map.of("favorites", "")));
    }

    @Test
    public void TheFilterOfTheHallIsKeptWithinItsLimits() {
        assertEquals("{\"format\":\"open\"}", SavedPickerSettings.normalize(LIBRARY, "hall", Map.of("format", "open,jawa")));
        assertEquals("{\"player\":\"" + "x".repeat(60) + "\"}", SavedPickerSettings.normalize(LIBRARY, "hall", Map.of("player", "x".repeat(200))));
        assertEquals("{\"status\":\"watch\"}", SavedPickerSettings.normalize(LIBRARY, "hall", Map.of("status", "watch")));
        assertEquals("{}", SavedPickerSettings.normalize(LIBRARY, "hall", Map.of("status", "nonsense", "sort", "nonsense")));
    }

    @Test
    public void TheLastDeckOfAFormatIsKeptForTheNewestFormats() {
        assertEquals("{\"open light\":\"mine:Speeders <1>\"}", SavedPickerSettings.normalize(LIBRARY, "decks", Map.of("open light", "mine:Speeders <1>")).replace("\\u003c", "<").replace("\\u003e", ">"));
        Map<String, String> many = new java.util.LinkedHashMap<>();
        for (int i = 0; i < 50; i++)
            many.put("f" + i, "library:d" + i);
        String kept = SavedPickerSettings.normalize(LIBRARY, "decks", many);
        assertTrue(kept, kept.startsWith("{\"f10\"") && kept.contains("\"f49\""));
        assertThrows(IllegalArgumentException.class, () -> SavedPickerSettings.normalize(LIBRARY, "decks", Map.of("<b>", "mine:x")));
        assertThrows(IllegalArgumentException.class, () -> SavedPickerSettings.normalize(LIBRARY, "decks", Map.of("open", "x")));
    }

    @Test
    public void TagsOfADeckAreTidiedAndLimited() {
        assertEquals("Control,Worlds 2027", com.gempukku.swccgo.db.DeckTags.normalize(" Control , control,, Worlds \n 2027 ,\uD83D\uDE00"));
        assertEquals("a,b,c,d,e,f,g,h", com.gempukku.swccgo.db.DeckTags.normalize("a,b,c,d,e,f,g,h,i"));
        assertEquals(24, com.gempukku.swccgo.db.DeckTags.normalize("x".repeat(99)).length());
        assertEquals("", com.gempukku.swccgo.db.DeckTags.normalize(null));
    }

    @Test
    public void UnknownPickersAndSettingsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> SavedPickerSettings.normalize(LIBRARY, "cards", Map.of("favorites", "open")));
        assertThrows(IllegalArgumentException.class, () -> SavedPickerSettings.normalize(LIBRARY, "formats", Map.of("else", "open")));
    }

    @Test
    public void EveryFormatHasAFamilyAndADescription() {
        for (String code : LIBRARY.getAllFormats().keySet()) {
            FormatInfo info = LIBRARY.getFormatInfo(code);
            assertTrue(code + " needs a family in swccgFormats.json", info.family() != null && !info.family().isEmpty());
            assertTrue(code + " needs a one-line description in swccgFormats.json",
                    info.description() != null && !info.description().isEmpty() && info.description().length() <= 100);
        }
        assertEquals("8 sealed formats", 8, LIBRARY.getAllFormats().keySet().stream()
                .filter(code -> LIBRARY.getFormatInfo(code).family().equals("Sealed")).count());
    }
}
