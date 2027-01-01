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
    public void TheFormatTheDeckBuilderOpensOnIsKept() {
        for (String key : new String[]{"last", "format"}) {
            assertEquals("{\"" + key + "\":\"open\"}", SavedPickerSettings.normalize(LIBRARY, "deckbuilder", Map.of(key, "open,jawa")));
            assertEquals("{}", SavedPickerSettings.normalize(LIBRARY, "deckbuilder", Map.of(key, "<b>")));
        }
        for (String open : new String[]{"last", "chosen"})
            assertEquals("{\"open\":\"" + open + "\"}", SavedPickerSettings.normalize(LIBRARY, "deckbuilder", Map.of("open", open)));
        assertEquals("{}", SavedPickerSettings.normalize(LIBRARY, "deckbuilder", Map.of("open", "nonsense")));
    }

    @Test
    public void EachDeckKeepsTheFormatItWasSavedWith() {
        assertEquals("{\"My Ewoks\":\"ewok\"}", SavedPickerSettings.normalize(LIBRARY, "deckformats", Map.of("My Ewoks", "ewok", "Other", "no_such_format", "x".repeat(61), "open")));
        Map<String, String> many = new java.util.LinkedHashMap<>();
        for (int i = 0; i < 120; i++)
            many.put("deck " + i, "open");
        String kept = SavedPickerSettings.normalize(LIBRARY, "deckformats", many);
        assertTrue(kept, kept.startsWith("{\"deck 20\"") && kept.contains("\"deck 119\""));
    }

    /** Every choice of the deck builder's own list (CardFilter.js) can be kept. */
    @Test
    public void EveryFormatOfTheDeckBuilderCanBeKept() throws Exception {
        String js = java.nio.file.Files.readString(java.nio.file.Path.of("../gemp-swccg-async/src/main/web/js/gemp-016/cards/CardFilter.js"));
        String list = js.substring(js.indexOf("<select id='formatSelect'"), js.indexOf("this.setLabel"));
        java.util.regex.Matcher option = java.util.regex.Pattern.compile("\\+ \"<option value='([^']+)'").matcher(list);
        int count = 0;
        for (; option.find(); count++)
            assertEquals("{\"last\":\"" + option.group(1) + "\"}", SavedPickerSettings.normalize(LIBRARY, "deckbuilder", Map.of("last", option.group(1))));
        assertTrue(count > 30);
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
