package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * Bill's 24 Dec 2026 sabacc feedback (swccg-guild/work#89): dealer lines are just the words (no quote marks); alien
 * dealers speak only their own language, every word from its word list, always with a Basic translation; dealers
 * who speak Basic have no translation; the deck choice is one of three; the rules say the player counts as a gambler.
 */
public class SabaccLinesAndDeckChoiceTests {
    private static final Pattern WORD = Pattern.compile("[A-Za-z'\\-]+");
    private static final Set<String> NAMES = Set.of("r'kik", "iasa", "sabacc");

    private static JSONObject lines() throws Exception {
        try (InputStream in = SabaccLinesAndDeckChoiceTests.class.getResourceAsStream("/sabacc/dealer-lines.json")) {
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    public void noLineHasQuoteMarksAndTheChatLineIsJustTheWords() throws Exception {
        JSONObject dealers = lines().getJSONObject("dealers");
        for (String dealer : dealers.keySet())
            for (String event : dealers.getJSONObject(dealer).keySet())
                for (Object o : dealers.getJSONObject(dealer).getJSONArray(event)) {
                    JSONObject line = (JSONObject) o;
                    for (String key : new String[]{"say", "means"}) {
                        String text = line.getString(key);
                        if (text != null)
                            assertFalse(dealer + " " + event + ": " + text, text.matches(".*[\u00ab\u00bb\u201c\u201d\"].*"));
                    }
                }
        assertEquals("Iasa: Koo-tah! Iasa koo-tah! (Ha! Iasa always wins.)",
                SabaccTableHost.chatLine("Iasa", "Koo-tah! Iasa koo-tah!", "Ha! Iasa always wins."));
        assertEquals("Lando Calrissian: Easy money.", SabaccTableHost.chatLine("Lando Calrissian", "Easy money.", null));
    }

    @Test
    public void alienDealersSpeakOnlyTheirLanguageWithATranslation() throws Exception {
        JSONObject all = lines();
        JSONObject dealers = all.getJSONObject("dealers");
        JSONObject languages = all.getJSONObject("languages");
        Set<String> aliens = new HashSet<>();
        for (String name : languages.keySet()) {
            JSONObject language = languages.getJSONObject(name);
            Set<String> words = new HashSet<>();
            for (Object w : language.getJSONArray("words"))
                words.add(((String) w).toLowerCase(Locale.ROOT));
            for (Object s : language.getJSONArray("speakers")) {
                String dealer = (String) s;
                aliens.add(dealer);
                JSONObject mine = dealers.getJSONObject(dealer);
                assertNotNull(dealer, mine);
                for (String event : mine.keySet())
                    for (Object o : mine.getJSONArray(event)) {
                        JSONObject line = (JSONObject) o;
                        String say = line.getString("say");
                        assertNotNull(dealer + " " + event + " has a translation", line.getString("means"));
                        assertFalse(line.getString("means").isEmpty());
                        Matcher m = WORD.matcher(say);
                        while (m.find()) {
                            String word = m.group().toLowerCase(Locale.ROOT).replaceAll("^['-]+|['-]+$", "");
                            if (word.isEmpty() || NAMES.contains(word))
                                continue;
                            assertTrue(dealer + " " + event + ": '" + word + "' is not " + name + " (" + say + ")", words.contains(word));
                        }
                    }
            }
        }
        assertTrue(aliens.containsAll(Set.of("rkik", "iasa", "vedain")));
        // Everyone else speaks Basic: no translation line
        for (String dealer : dealers.keySet()) {
            if (aliens.contains(dealer))
                continue;
            JSONObject mine = dealers.getJSONObject(dealer);
            for (String event : mine.keySet())
                for (Object o : mine.getJSONArray(event))
                    assertNull(dealer + " " + event + " speaks Basic", ((JSONObject) o).getString("means"));
        }
    }

    @Test
    public void everyDealerHasEveryBasicEvent() throws Exception {
        JSONObject dealers = lines().getJSONObject("dealers");
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().all()) {
            JSONObject mine = dealers.getJSONObject(dealer.getId());
            assertNotNull(dealer.getId(), mine);
            for (String event : new String[]{"open", "bet", "dealerWins", "punterWins", "draw", "close"}) {
                JSONArray list = mine.getJSONArray(event);
                assertTrue(dealer.getId() + " " + event, list != null && !list.isEmpty());
            }
        }
    }

    @Test
    public void deckChoiceIsOneOfThree() {
        SabaccDealers dealers = SabaccDealers.get();
        // Sabacc Deck: the table's dealer's own deck by default, or any dealer's deck the player picks
        SabaccDeckChoice.Chosen house = SabaccDeckChoice.read("sabacc", null, "My deck", "Some library deck", "rkik", dealers);
        assertEquals(SabaccDeckChoice.SABACC, house.choice());
        assertEquals("rkik", house.sabaccDeck());
        assertNull(house.deckName());
        assertNull(house.libraryDeck());
        assertEquals("felth", SabaccDeckChoice.read("sabacc", "felth", null, null, "rkik", dealers).sabaccDeck());
        SabaccDeckChoice.Chosen own = SabaccDeckChoice.read("own", "rkik", " My deck ", "x", "rkik", dealers);
        assertEquals(SabaccDeckChoice.OWN, own.choice());
        assertEquals("My deck", own.deckName());
        assertNull(own.sabaccDeck());
        SabaccDeckChoice.Chosen library = SabaccDeckChoice.read("library", null, "My deck", "Hoth Throne Room", "rkik", dealers);
        assertEquals(SabaccDeckChoice.LIBRARY, library.choice());
        assertEquals("Hoth Throne Room", library.libraryDeck());
        assertNull(library.deckName());
        // An older page sent a dealer's deck as its "library deck": that is that dealer's Sabacc Deck
        SabaccDeckChoice.Chosen old = SabaccDeckChoice.read("library", null, null, "iasa", "rkik", dealers);
        assertEquals(SabaccDeckChoice.SABACC, old.choice());
        assertEquals("iasa", old.sabaccDeck());
        // No choice sent
        assertEquals(SabaccDeckChoice.OWN, SabaccDeckChoice.read(null, null, "My deck", "", "rkik", dealers).choice());
        assertEquals(SabaccDeckChoice.LIBRARY, SabaccDeckChoice.read(null, null, "", "Hoth Throne Room", "rkik", dealers).choice());
        assertEquals("rkik", SabaccDeckChoice.read(null, null, null, null, "rkik", dealers).sabaccDeck());
        for (String[] bad : new String[][]{{"own", null, "", null}, {"library", null, null, ""}, {"sabacc", "nobody", null, null}, {"both", null, "x", "rkik"}}) {
            try {
                SabaccDeckChoice.read(bad[0], bad[1], bad[2], bad[3], "rkik", dealers);
                fail(String.join(",", java.util.Arrays.asList(bad)));
            } catch (IllegalArgumentException expected) {
                assertNotNull(expected.getMessage());
            }
        }
    }

    @Test
    public void rulesSayThePlayerCountsAsAGambler() {
        for (SabaccVariant variant : SabaccVariant.values()) {
            assertTrue(variant.describeTablePerks(true).contains("you count as a gambler"));
            assertTrue(variant.describeTablePerks(false).contains("no perks"));
        }
        assertTrue(SabaccVariant.CLOUD_CITY.describeTablePerks(true).contains("clone 0"));
        assertTrue(SabaccVariant.JABBAS_PALACE.describeTablePerks(true).contains("clone 4"));
        assertTrue(SabaccVariant.TROOPER.describeTablePerks(true).contains("weapons are wild"));
    }

    @Test
    public void bestValuesAidIsATableOptionOffByDefault() {
        assertFalse(SabaccTableView.bestValuesAid(null));
        assertFalse(SabaccTableView.bestValuesAid("{\"dealer\":\"R'kik D'nec\"}"));
        assertFalse(SabaccTableView.bestValuesAid("{\"bestValuesAid\":false}"));
        assertTrue(SabaccTableView.bestValuesAid("{\"bestValuesAid\":true}"));
    }

    @Test
    public void amountsAreSingularForOne() {
        assertEquals("1 credit", com.gempukku.swccgo.logic.timing.processes.sabacc.SabaccTableGameProcess.amountForTests(1, "credits"));
        assertEquals("5 credits", com.gempukku.swccgo.logic.timing.processes.sabacc.SabaccTableGameProcess.amountForTests(5, "credits"));
        assertEquals("1 point", com.gempukku.swccgo.logic.timing.processes.sabacc.SabaccTableGameProcess.amountForTests(1, "points"));
        assertFalse(SabaccVariant.DUNE_SEA.describeRules().contains("!."));
    }

    @Test
    public void rulesPanelLinesAreShort() {
        for (SabaccVariant variant : SabaccVariant.values()) {
            for (String line : new String[]{variant.shortWild(), variant.shortClone(), variant.shortTablePerk(true), variant.shortTablePerk(false)})
                assertTrue(variant + ": " + line, line.length() <= 80);
            assertTrue(variant.shortWild().startsWith("Wild "));
            assertTrue(variant.shortClone().startsWith("Clone: "));
        }
        assertTrue(SabaccVariant.CLOUD_CITY.shortTablePerk(true).contains("clone 0"));
    }
}
