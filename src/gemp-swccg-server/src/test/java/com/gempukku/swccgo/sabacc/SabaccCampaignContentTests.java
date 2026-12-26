package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * The Sabacc Campaign's content (swccg-guild/work#1802): the story and chapters (campaign.json), the campaign-only
 * dealers (campaign-dealers.json) and what they say (campaign-lines.json). Every opponent is a real dealer with a
 * legal 60-card deck for its chapter's variant, every dealer has a line for every event, aliens speak only their own
 * language with a translation, and no line has quote marks. {@code -Dsabacc.campaign.hands=N} also prints each
 * campaign table's odds from the AI-vs-AI simulation (the punter plays the chapter's house deck of the other side).
 */
public class SabaccCampaignContentTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final Pattern WORD = Pattern.compile("[A-Za-z'\\-]+");
    /** The table events every dealer has a line for (missing ones fall back, but campaign dealers have them all). */
    static final List<String> EVENTS = List.of("open", "bet", "bigBet", "dealerWins", "dealerPerfect", "punterWins",
            "punterPerfect", "punterStreak", "dealerBust", "draw", "close", "leaveUp", "leaveDown");
    /** The campaign's own events, for every dealer who sits in the campaign. */
    static final List<String> CAMPAIGN_EVENTS = List.of("campaignIntro", "bankLow", "overBank", "bankBroken");

    static JSONObject resource(String name) throws Exception {
        try (InputStream in = SabaccCampaignContentTests.class.getResourceAsStream("/sabacc/" + name)) {
            assertNotNull(name, in);
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    static Map<String, JSONObject> allDealers() throws Exception {
        Map<String, JSONObject> dealers = new LinkedHashMap<>();
        for (String file : new String[]{"dealer-decks.json", "campaign-dealers.json"}) {
            JSONArray decks = resource(file).getJSONArray("decks");
            for (int i = 0; i < decks.size(); i++) {
                JSONObject deck = decks.getJSONObject(i);
                assertNull("dealer ids are unique across both files: " + deck.getString("id"), dealers.put(deck.getString("id"), deck));
            }
        }
        return dealers;
    }

    static List<JSONObject> opponents(JSONObject campaign) {
        List<JSONObject> list = new ArrayList<>();
        JSONArray chapters = campaign.getJSONArray("chapters");
        for (int c = 0; c < chapters.size(); c++) {
            JSONArray opponents = chapters.getJSONObject(c).getJSONArray("opponents");
            for (int o = 0; o < opponents.size(); o++) {
                JSONObject opponent = opponents.getJSONObject(o);
                opponent.put("_chapter", chapters.getJSONObject(c));
                list.add(opponent);
            }
        }
        return list;
    }

    /** Every dealer who can sit at a campaign table: the chapters' opponents and the finale's two Landos. */
    static Set<String> campaignDealerIds(JSONObject campaign) {
        Set<String> ids = new LinkedHashSet<>();
        for (JSONObject opponent : opponents(campaign))
            ids.add(opponent.getString("dealerId"));
        for (Object id : campaign.getJSONObject("finale").getJSONArray("landoDealers"))
            ids.add((String) id);
        return ids;
    }

    @Test
    public void everyOpponentIsARealDealerWithALegalDeckForItsChapter() throws Exception {
        JSONObject campaign = resource("campaign.json");
        Map<String, JSONObject> dealers = allDealers();
        Set<String> pages = new HashSet<>();
        assertTrue(campaign.getIntValue("startPurse") > 0);
        JSONArray chapters = campaign.getJSONArray("chapters");
        assertEquals("five chapters, Tatooine to Cloud City", 5, chapters.size());
        for (int c = 0; c < chapters.size(); c++) {
            JSONObject chapter = chapters.getJSONObject(c);
            SabaccVariant variant = SabaccVariant.forName(chapter.getString("variant"));
            assertNotNull(chapter.getString("id") + " variant", variant);
            int bosses = 0;
            Set<String> inChapter = new HashSet<>();
            for (Object o : chapter.getJSONArray("opponents")) {
                JSONObject opponent = (JSONObject) o;
                String id = opponent.getString("dealerId");
                JSONObject deck = dealers.get(id);
                assertNotNull(chapter.getString("id") + ": dealer " + id + " exists", deck);
                assertEquals(id + " plays the chapter's variant", variant, SabaccVariant.forName(deck.getString("variant")));
                assertTrue(id + " bank", opponent.getIntValue("bank") > 0);
                assertTrue(id + " bets", 0 < opponent.getIntValue("minBet") && opponent.getIntValue("minBet") <= opponent.getIntValue("maxBet"));
                assertTrue(id + " odds", opponent.getDoubleValue("pays") > 0);
                assertNotNull(id + " blurb", opponent.getString("blurb"));
                if ("boss".equals(opponent.getString("role"))) {
                    bosses++;
                    JSONObject requires = opponent.getJSONObject("requires");
                    assertNotNull(id + " requires", requires);
                    // Either everyone named, or any so many of the chapter's regulars (Jabba, 26 Dec 2026)
                    JSONArray named = requires.getJSONArray("beaten");
                    int count = requires.getIntValue("beatenCount");
                    assertTrue(id + " requires some regulars beaten, named or counted", named != null ^ count > 0);
                    assertTrue(id + ": enough regulars to beat " + count, count <= inChapter.size());
                    for (Object b : named != null ? named : new JSONArray())
                        assertTrue(id + " requires " + b + " from its own chapter", inChapter.contains(b));
                    assertTrue(id + ": the boss's required purse is reachable from the regulars' banks", requires.getIntValue("purse") <= campaign.getIntValue("startPurse") + bankOfRegulars(chapter));
                } else {
                    assertEquals("regular", opponent.getString("role"));
                }
                inChapter.add(id);
            }
            assertEquals(chapter.getString("id") + " has one boss, last", 1, bosses);
            assertEquals("boss", chapter.getJSONArray("opponents").getJSONObject(chapter.getJSONArray("opponents").size() - 1).getString("role"));
            for (String part : new String[]{"intro", "outro"})
                for (Object p : chapter.getJSONArray(part))
                    checkPage((JSONObject) p, pages);
            assertNotNull(chapter.getJSONObject("prize").getString("title"));
        }
        for (Object p : campaign.getJSONArray("prologue"))
            checkPage((JSONObject) p, pages);
        for (Object p : campaign.getJSONObject("pity").getJSONArray("pages"))
            checkPage((JSONObject) p, pages);
        for (Object p : campaign.getJSONObject("finale").getJSONArray("epilogue"))
            checkPage((JSONObject) p, pages);
        JSONArray landos = campaign.getJSONObject("finale").getJSONArray("landoDealers");
        assertEquals(2, landos.size());
        for (Object id : landos)
            assertTrue("Lando's odds for " + id, campaign.getJSONObject("finale").getJSONObject("landoPays").getDoubleValue((String) id) > 0);
        for (Object id : landos)
            assertNotNull("Lando " + id, dealers.get((String) id));
        JSONObject last = chapters.getJSONObject(chapters.size() - 1).getJSONArray("opponents").getJSONObject(chapters.getJSONObject(chapters.size() - 1).getJSONArray("opponents").size() - 1);
        assertTrue("the finale's boss is one of the Landos", landos.contains(last.getString("dealerId")));
        assertNotNull(dealers.get(campaign.getJSONObject("pity").getString("from")));

        // Every campaign-only dealer's deck: 60 real cards of its side, its variant's Interrupt once, its own card in it
        JSONArray decks = resource("campaign-dealers.json").getJSONArray("decks");
        for (int i = 0; i < decks.size(); i++) {
            JSONObject deck = decks.getJSONObject(i);
            String id = deck.getString("id");
            assertFalse(id + " is campaign-only", deck.getBooleanValue("hall"));
            JSONArray cards = deck.getJSONArray("cards");
            assertEquals(id, 60, cards.size());
            int interrupts = 0;
            for (Object card : cards) {
                SwccgCardBlueprint blueprint = LIBRARY.getSwccgoCardBlueprint((String) card);
                assertNotNull(id + " " + card, blueprint);
                assertEquals(id + " " + card + " is on the dealer's side", deck.getString("side"), blueprint.getSide().name());
                if (SabaccVariant.forBlueprint((String) card) != null) {
                    interrupts++;
                    assertEquals(id + " has its own variant's Interrupt", SabaccVariant.forName(deck.getString("variant")), SabaccVariant.forBlueprint((String) card));
                }
            }
            assertEquals(id + " has its variant's Interrupt", 1, interrupts);
            assertTrue(id + " holds its own card", cards.contains(deck.getString("card")));
            assertNotNull(id + " lair " + deck.getString("lair"), LIBRARY.getSwccgoCardBlueprint(deck.getString("lair")));
            assertTrue(id + " art", deck.getString("art").startsWith("campaign/"));
        }
    }

    /** Jabba's Palace: six residents, each in a room of their own story, and any two of them get you to Jabba. */
    @Test
    public void thePalaceHasSixResidentsInTheirRooms() throws Exception {
        JSONObject palace = null;
        for (Object c : resource("campaign.json").getJSONArray("chapters"))
            if ("palace".equals(((JSONObject) c).getString("id")))
                palace = (JSONObject) c;
        assertNotNull(palace);
        Map<String, JSONObject> dealers = allDealers();
        List<String> seats = new ArrayList<>();
        for (Object o : palace.getJSONArray("opponents")) {
            JSONObject opponent = (JSONObject) o;
            String id = opponent.getString("dealerId"), room = opponent.getString("room");
            seats.add(id + " " + room);
            assertEquals(id, room, opponent.getString("roomTitle").replace("Jabba's Palace: ", "").toLowerCase(Locale.ROOT).replace(' ', '-'));
            // The site on the table is the room, for the dealers whose side has a card of it
            if (Set.of("max-rebo", "ev-9d9", "malakili", "jabba").contains(id)) {
                JSONObject dealer = dealers.get(id);
                assertEquals(id, opponent.getString("roomTitle"), dealer.getString("lairTitle"));
                assertEquals(id, dealer.getString("lairTitle"), LIBRARY.getSwccgoCardBlueprint(dealer.getString("lair")).getTitle());
                assertTrue(id + "'s site is in the deck", dealer.getJSONArray("cards").contains(dealer.getString("lair")));
            }
        }
        assertEquals(List.of("doallyn entrance-cavern", "max-rebo antechamber", "ev-9d9 droid-workshop", "thul-fain antechamber",
                "vedain lower-passages", "malakili rancor-pit", "jabba audience-chamber"), seats);
        JSONObject requires = palace.getJSONArray("opponents").getJSONObject(6).getJSONObject("requires");
        assertEquals(2, requires.getIntValue("beatenCount"));
        assertEquals(160, requires.getIntValue("purse"));
    }

    /** Every dealer's picture is there. */
    @Test
    public void everyCampaignDealersPortraitIsThere() throws Exception {
        java.io.File web = new java.io.File("../gemp-swccg-async/src/main/web/images/sabacc");
        org.junit.Assume.assumeTrue("the web module sits next to this one", web.isDirectory());
        for (JSONObject dealer : allDealers().values())
            assertTrue(dealer.getString("art"), new java.io.File(web, dealer.getString("art")).isFile());
    }

    /** Every picture the campaign names exists, where the pages load it from (the web root, via CampaignBook.webPath). */
    @Test
    public void everyChapterAndStoryPictureIsThere() throws Exception {
        java.io.File web = new java.io.File("../gemp-swccg-async/src/main/web");
        org.junit.Assume.assumeTrue("the web module sits next to this one", web.isDirectory());
        JSONObject campaign = JSON.parseObject(new String(SabaccCampaignContentTests.class.getResourceAsStream("/sabacc/campaign.json").readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
        java.util.List<String> arts = new java.util.ArrayList<>();
        java.util.List<Object> pages = new java.util.ArrayList<>(campaign.getJSONArray("prologue"));
        pages.addAll(campaign.getJSONObject("pity").getJSONArray("pages"));
        pages.addAll(campaign.getJSONObject("finale").getJSONArray("epilogue"));
        for (Object c : campaign.getJSONArray("chapters")) {
            JSONObject chapter = (JSONObject) c;
            arts.add(chapter.getString("art"));
            pages.addAll(chapter.getJSONArray("intro"));
            pages.addAll(chapter.getJSONArray("outro"));
        }
        for (Object p : pages)
            arts.add(((JSONObject) p).getString("art"));
        for (String art : arts) {
            if (art == null)
                continue;
            String path = com.gempukku.swccgo.sabacc.campaign.CampaignBook.webPath(art);
            assertTrue(art + " is served from " + path, new java.io.File(web, path).isFile());
        }
        assertEquals("images/sabacc/bg-dune-ls.png", com.gempukku.swccgo.sabacc.campaign.CampaignBook.webPath("bg-dune-ls.png"));
        assertEquals("images/sabacc/x.png", com.gempukku.swccgo.sabacc.campaign.CampaignBook.webPath("images/sabacc/x.png"));
    }

    private static int bankOfRegulars(JSONObject chapter) {
        int sum = 0;
        for (Object o : chapter.getJSONArray("opponents"))
            if (!"boss".equals(((JSONObject) o).getString("role")))
                sum += ((JSONObject) o).getIntValue("bank");
        return sum;
    }

    private static void checkPage(JSONObject page, Set<String> ids) {
        String id = page.getString("id");
        assertNotNull(page.toJSONString(), id);
        assertTrue("story page ids are unique: " + id, ids.add(id));
        assertNotNull(id + " title", page.getString("title"));
        String text = page.getString("text");
        assertNotNull(id + " text", text);
        assertNoQuoteMarks(id, text);
        assertTrue(id + " is short (Bill: not wordy)", text.length() <= 420);
    }

    static void assertNoQuoteMarks(String where, String text) {
        assertFalse(where + ": " + text, text.matches("(?s).*[\u00ab\u00bb\u201c\u201d\"].*"));
    }

    @Test
    public void everyCampaignDealerHasEveryLineAndAliensSpeakOnlyTheirLanguage() throws Exception {
        JSONObject campaign = resource("campaign.json");
        JSONObject hall = resource("dealer-lines.json");
        JSONObject mine = resource("campaign-lines.json");
        Map<String, JSONObject> dealers = allDealers();
        // Word lists: the Hall's languages, plus the campaign's words for them and its own languages
        Map<String, Set<String>> words = new HashMap<>();
        Map<String, String> speaks = new HashMap<>();
        for (JSONObject languages : new JSONObject[]{hall.getJSONObject("languages"), mine.getJSONObject("languages")})
            for (String name : languages.keySet()) {
                JSONObject language = languages.getJSONObject(name);
                for (Object w : language.getJSONArray("words"))
                    words.computeIfAbsent(name, k -> new HashSet<>()).add(((String) w).toLowerCase(Locale.ROOT));
                if (language.containsKey("speakers"))
                    for (Object s : language.getJSONArray("speakers"))
                        speaks.put((String) s, name);
            }
        Set<String> names = new HashSet<>();
        for (Object n : mine.getJSONArray("names"))
            names.add(((String) n).toLowerCase(Locale.ROOT));

        JSONObject hallLines = hall.getJSONObject("dealers");
        JSONObject campaignLines = mine.getJSONObject("dealers");
        for (String id : campaignDealerIds(campaign)) {
            boolean campaignOnly = !hallLines.containsKey(id);
            JSONObject own = campaignLines.getJSONObject(id);
            assertNotNull(id + " has campaign lines", own);
            List<String> needed = new ArrayList<>(CAMPAIGN_EVENTS);
            if (campaignOnly)
                needed.addAll(EVENTS);
            if (isBoss(campaign, id))
                needed.add("bossIntro");
            for (String event : needed) {
                JSONArray lines = own.getJSONArray(event);
                assertTrue(id + " has a line for " + event, lines != null && !lines.isEmpty());
            }
            String language = speaks.get(id);
            if (campaignOnly)
                assertEquals(id + " speaks as its species says", dealers.get(id).getString("species") == null, language == null);
            for (String event : own.keySet())
                for (Object o : own.getJSONArray(event)) {
                    JSONObject line = (JSONObject) o;
                    String say = line.getString("say");
                    assertNotNull(id + " " + event, say);
                    assertNoQuoteMarks(id + " " + event, say);
                    assertNotNull(id + " " + event + " mood", line.getString("mood"));
                    if (language == null) {
                        assertNull(id + " speaks Basic: no translation for " + say, line.getString("means"));
                    } else {
                        assertNotNull(id + " " + event + ": an alien line has a translation: " + say, line.getString("means"));
                        assertNoQuoteMarks(id + " " + event, line.getString("means"));
                        Matcher m = WORD.matcher(say);
                        while (m.find()) {
                            String w = m.group().toLowerCase(Locale.ROOT);
                            assertTrue(id + " " + event + ": '" + w + "' is " + language + " (" + say + ")",
                                    words.get(language).contains(w) || names.contains(w));
                        }
                    }
                }
        }
        // The pity grant comes with a line from whoever sends it
        assertNotNull(campaignLines.getJSONObject(campaign.getJSONObject("pity").getString("from")).getJSONArray("pity"));
    }

    private static boolean isBoss(JSONObject campaign, String id) {
        if (campaign.getJSONObject("finale").getJSONArray("landoDealers").contains(id))
            return true;
        for (JSONObject opponent : opponents(campaign))
            if (id.equals(opponent.getString("dealerId")) && "boss".equals(opponent.getString("role")))
                return true;
        return false;
    }

    /**
     * Each campaign table, AI against AI: the opponent's deck against the punter's deck (the house deck of the other
     * side in the same variant), at the table's campaign odds. A smoke run of a few hands by default;
     * {@code -Dsabacc.campaign.hands=N} prints the odds (the punter's edge per unit bet, and win/loss/draw rates).
     */
    @Test
    public void campaignTablesPlayOut() throws Exception {
        int hands = Integer.getInteger("sabacc.campaign.hands", 6);
        String only = System.getProperty("sabacc.dealer");
        JSONObject campaign = resource("campaign.json");
        Map<String, JSONObject> dealers = allDealers();
        JSONArray hallDecks = resource("dealer-decks.json").getJSONArray("decks");
        StringBuilder report = new StringBuilder();
        List<JSONObject> tables = new ArrayList<>(opponents(campaign));
        for (Object lando : campaign.getJSONObject("finale").getJSONArray("landoDealers")) {
            JSONObject finale = new JSONObject();
            finale.put("dealerId", lando);
            finale.put("pays", campaign.getJSONObject("finale").getJSONObject("landoPays").getDoubleValue((String) lando));
            if (!tables.get(tables.size() - 1).getString("dealerId").equals(lando))
                tables.add(finale);
            else
                tables.get(tables.size() - 1).put("pays", finale.getDoubleValue("pays"));
        }
        int seed = 0;
        for (JSONObject opponent : tables) {
            String id = opponent.getString("dealerId");
            if (only != null && !only.equals(id))
                continue;
            JSONObject deck = dealers.get(id);
            JSONObject punters = null;
            for (int i = 0; i < hallDecks.size(); i++) {
                JSONObject d = hallDecks.getJSONObject(i);
                if (d.getString("variant").equals(deck.getString("variant")) && !d.getString("side").equals(deck.getString("side")))
                    punters = d;
            }
            assertNotNull(id + ": a punter's deck for the other side", punters);
            double pays = opponent.getDoubleValue("pays");
            SabaccDealers.Dealer dealer = SabaccDealers.get().byId(id);
            double cheat = dealer != null ? dealer.getCheatRate() : 0;
            SabaccTableTests.Bank bank = new SabaccTableTests.Bank(1_000_000);
            SabaccTableTests.Bot bot = new SabaccTableTests.Bot(++seed, 10);
            // As at a campaign table: Lando shows false tells too, and the punter (the AI always calls) can call him
            boolean calls = !Boolean.getBoolean("sabacc.campaign.noCalls");
            LandoSleight sleight = cheat > 0 ? new LandoSleight(cheat, 2000 + seed, null).withFalseTells(calls ? LandoSleight.CAMPAIGN_FALSE_TELLS : 0) : null;
            SabaccTableTests.Table table = new SabaccTableTests.Table(deck, punters, bank, bot, hands, true, true,
                    t -> {
                        SabaccTable with = t.withHousePays(pays).withHandHook(sleight);
                        return sleight != null && calls ? with.withCheatCalls(sleight) : with;
                    })
                    .withAi("dealer", new SabaccAi())
                    .withAi("punter", new SabaccAi(10))
                    .start();
            table.playOut();
            assertEquals(id, hands, bank.results.size());
            int dealerWins = 0, punterWins = 0, draws = 0;
            for (SabaccHandResult r : bank.results) {
                if (r.isDraw()) draws++;
                else if ("dealer".equals(r.winner())) dealerWins++;
                else punterWins++;
            }
            double punterEdge = (bank.balance - 1_000_000) / (10.0 * hands);
            report.append(String.format("CAMPAIGN %-12s pays=%.2f hands=%d punterWins=%d dealerWins=%d draws=%d punterEdge=%+.1f%%%n",
                    id, pays, hands, punterWins, dealerWins, draws, punterEdge * 100));
        }
        System.out.print(report);
    }

    /** The server reads the campaign as written: each table's odds, Lando's odds per side, and banks that only drain. */
    @Test
    public void theServerReadsTheCampaignsOddsAndBanks() throws Exception {
        com.gempukku.swccgo.sabacc.campaign.CampaignBook book = com.gempukku.swccgo.sabacc.campaign.CampaignBook.get();
        JSONObject campaign = resource("campaign.json");
        assertFalse(book.bankRefills());
        assertEquals(5, book.chapters().size());
        for (JSONObject opponent : opponents(campaign)) {
            String chapter = opponent.getJSONObject("_chapter").getString("id");
            com.gempukku.swccgo.sabacc.campaign.CampaignBook.Opponent read = null;
            for (com.gempukku.swccgo.sabacc.campaign.CampaignBook.Chapter c : book.chapters())
                if (c.id().equals(chapter))
                    read = c.opponent(opponent.getString("dealerId"));
            assertNotNull(opponent.getString("dealerId"), read);
            assertEquals(opponent.getDoubleValue("pays"), read.pays(), 1e-9);
        }
        for (Object id : campaign.getJSONObject("finale").getJSONArray("landoDealers"))
            assertEquals(campaign.getJSONObject("finale").getJSONObject("landoPays").getDoubleValue((String) id), book.landoPays((String) id), 1e-9);
        for (String id : campaignDealerIds(campaign))
            assertNotNull(id + " is loaded", SabaccDealers.get().byId(id));
    }
}
