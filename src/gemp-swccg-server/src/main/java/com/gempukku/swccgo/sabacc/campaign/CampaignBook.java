package com.gempukku.swccgo.sabacc.campaign;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Sabacc campaign's story and structure (ticket 1802), read from resources/sabacc/campaign.json:
 * the prologue, five chapters (each a location, a variant, its regular opponents and a boss, with story pages before
 * and after), the pity grant for a player who goes broke, and the finale (Lando, Light or Dark at random).
 */
public final class CampaignBook {
    /** A page of the story: a title, a few sentences, an optional picture. */
    public record Page(String id, String title, String text, String art, JSONArray beats, JSONObject flights) {
        Map<String, Object> toJson() {
            Map<String, Object> page = new LinkedHashMap<>();
            page.put("id", id);
            page.put("title", title);
            page.put("text", text);
            if (art != null)
                page.put("art", webPath(art));
            if (beats != null && !beats.isEmpty())
                page.put("beats", beats);
            if (flights != null && !flights.isEmpty())
                page.put("flights", flights);
            return page;
        }
    }

    /**
     * The book's art paths are relative to images/sabacc/ (as the dealers' art is); the pages want them from the web
     * root. A path already under images/ is left alone.
     */
    public static String webPath(String art) {
        if (art == null || art.isEmpty() || art.startsWith("images/") || art.startsWith("/") || art.contains("://"))
            return art;
        return "images/sabacc/" + art;
    }

    /** An opponent in a chapter. {@code requires} lists who must be beaten first and the purse needed to sit down. */
    public record Opponent(String dealerId, String role, int bank, int minBet, int maxBet, String blurb,
                           List<String> requiresBeaten, int requiresPurse, double pays, int requiresAny) {
        public boolean isBoss() {
            return "boss".equals(role);
        }
    }

    /** A chapter: one location, one variant of sabacc, its opponents in order (the boss last). */
    public record Chapter(String id, String title, String location, SabaccVariant variant, String art,
                          List<Page> intro, List<Page> outro, List<Page> arrival, String prizeTitle, String prizeText,
                          List<Opponent> opponents) {
        public Opponent opponent(String dealerId) {
            for (Opponent opponent : opponents)
                if (opponent.dealerId().equals(dealerId))
                    return opponent;
            return null;
        }

        public Opponent boss() {
            for (Opponent opponent : opponents)
                if (opponent.isBoss())
                    return opponent;
            return opponents.isEmpty() ? null : opponents.get(opponents.size() - 1);
        }
    }

    private final int _startPurse;
    private final int _pityBelow;
    private final int _pityGrant;
    private final String _pityFrom;
    private final List<Page> _pityPages;
    private final List<Page> _prologue;
    private final List<Chapter> _chapters;
    private final List<String> _landoDealers;
    private final List<Page> _epilogue;
    private List<Page> _badEnding = List.of();
    private Map<String, Double> _landoPays = Map.of();
    private boolean _bankRefills = true;
    private int _pityBets = 3;
    private java.util.Set<String> _hidden = java.util.Set.of();

    private CampaignBook(int startPurse, int pityBelow, int pityGrant, String pityFrom, List<Page> pityPages,
                         List<Page> prologue, List<Chapter> chapters, List<String> landoDealers, List<Page> epilogue) {
        _startPurse = startPurse;
        _pityBelow = pityBelow;
        _pityGrant = pityGrant;
        _pityFrom = pityFrom;
        _pityPages = pityPages;
        _prologue = prologue;
        _chapters = chapters;
        _landoDealers = landoDealers;
        _epilogue = epilogue;
    }

    private static volatile CampaignBook _default;

    /** The campaign in resources/sabacc/campaign.json. */
    public static CampaignBook get() {
        CampaignBook book = _default;
        if (book == null) {
            try (InputStream in = CampaignBook.class.getResourceAsStream("/sabacc/campaign.json")) {
                if (in == null)
                    throw new IllegalStateException("No /sabacc/campaign.json");
                book = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read the sabacc campaign", e);
            }
            _default = book;
        }
        return book;
    }

    /** Reads a campaign from its JSON text (tests use their own). */
    public static CampaignBook parse(String json) {
        JSONObject root = JSON.parseObject(json);
        JSONObject pity = root.getJSONObject("pity");
        JSONObject finale = root.getJSONObject("finale");
        List<Chapter> chapters = new ArrayList<>();
        java.util.Set<String> hidden = new java.util.HashSet<>();
        JSONArray chapterArray = root.getJSONArray("chapters");
        if (chapterArray != null)
            for (int i = 0; i < chapterArray.size(); i++) {
                JSONObject c = chapterArray.getJSONObject(i);
                if (c.getBooleanValue("hidden"))
                    hidden.add(c.getString("id"));
                List<Opponent> opponents = new ArrayList<>();
                JSONArray opponentArray = c.getJSONArray("opponents");
                if (opponentArray != null)
                    for (int j = 0; j < opponentArray.size(); j++) {
                        JSONObject o = opponentArray.getJSONObject(j);
                        JSONObject requires = o.getJSONObject("requires");
                        List<String> beaten = new ArrayList<>();
                        int purse = 0;
                        int any = 0;
                        if (requires != null) {
                            JSONArray b = requires.getJSONArray("beaten");
                            if (b != null)
                                for (Object id : b)
                                    beaten.add(String.valueOf(id).toLowerCase());
                            purse = requires.getIntValue("purse");
                            any = requires.getIntValue("any");
                        }
                        opponents.add(new Opponent(o.getString("dealerId").toLowerCase(),
                                o.getString("role") != null ? o.getString("role") : "regular",
                                Math.max(1, o.getIntValue("bank")), Math.max(1, o.containsKey("minBet") ? o.getIntValue("minBet") : 1),
                                o.containsKey("maxBet") ? o.getIntValue("maxBet") : 0, o.getString("blurb"),
                                Collections.unmodifiableList(beaten), purse, o.getDoubleValue("pays"), any));
                    }
                JSONObject prize = c.getJSONObject("prize");
                SabaccVariant variant = SabaccVariant.forName(c.getString("variant"));
                if (variant == null)
                    throw new IllegalArgumentException("Chapter " + c.getString("id") + " has no sabacc variant '" + c.getString("variant") + "'");
                chapters.add(new Chapter(c.getString("id"), c.getString("title"), c.getString("location"), variant,
                        c.getString("art"), pages(c.getJSONArray("intro")), pages(c.getJSONArray("outro")),
                        pages(c.getJSONArray("arrival")),
                        prize != null ? prize.getString("title") : null, prize != null ? prize.getString("text") : null,
                        Collections.unmodifiableList(opponents)));
            }
        List<String> landos = new ArrayList<>();
        if (finale != null && finale.getJSONArray("landoDealers") != null)
            for (Object id : finale.getJSONArray("landoDealers"))
                landos.add(String.valueOf(id).toLowerCase());
        CampaignBook book = new CampaignBook(root.containsKey("startPurse") ? root.getIntValue("startPurse") : 50,
                pity != null ? pity.getIntValue("below") : 5, pity != null ? pity.getIntValue("grant") : 25,
                pity != null ? pity.getString("from") : null, pity != null ? pages(pity.getJSONArray("pages")) : List.of(),
                pages(root.getJSONArray("prologue")), Collections.unmodifiableList(chapters),
                Collections.unmodifiableList(landos), finale != null ? pages(finale.getJSONArray("epilogue")) : List.of());
        if (finale != null && finale.getJSONObject("landoPays") != null) {
            Map<String, Double> pays = new HashMap<>();
            for (String id : finale.getJSONObject("landoPays").keySet())
                pays.put(id.toLowerCase(), finale.getJSONObject("landoPays").getDoubleValue(id));
            book._landoPays = Collections.unmodifiableMap(pays);
        }
        book._hidden = Collections.unmodifiableSet(hidden);
        if (finale != null)
            book._badEnding = pages(finale.getJSONArray("badEnding"));
        if (root.containsKey("bankRefills"))
            book._bankRefills = root.getBooleanValue("bankRefills");
        if (pity != null && pity.containsKey("bets"))
            book._pityBets = Math.max(1, pity.getIntValue("bets"));
        return book;
    }

    private static List<Page> pages(JSONArray array) {
        List<Page> pages = new ArrayList<>();
        if (array != null)
            for (int i = 0; i < array.size(); i++) {
                JSONObject p = array.getJSONObject(i);
                pages.add(new Page(p.getString("id"), p.getString("title"), p.getString("text"), p.getString("art"), p.getJSONArray("beats"), p.getJSONObject("flights")));
            }
        return Collections.unmodifiableList(pages);
    }

    public int startPurse() {
        return _startPurse;
    }

    public int pityBelow() {
        return _pityBelow;
    }

    public int pityGrant() {
        return _pityGrant;
    }

    /** How many of the chapter's smallest bets the pity money tops the purse up to (pity.bets, default 3). */
    public int pityBets() {
        return _pityBets;
    }

    /** Who sends the pity money (a dealer id), or null. */
    public String pityFrom() {
        return _pityFrom;
    }

    public List<Page> pityPages() {
        return _pityPages;
    }

    public List<Page> prologue() {
        return _prologue;
    }

    public List<Chapter> chapters() {
        return _chapters;
    }

    /** The dealers Lando may be in the finale (one is picked per playthrough). */
    /** The odds at the finale's table for whichever Lando sits there (a win pays this times the bet), or 0 for his own. */
    public double landoPays(String dealerId) {
        Double pays = dealerId == null ? null : _landoPays.get(dealerId.toLowerCase());
        return pays != null ? pays : 0;
    }

    /** True if what the punter loses goes back into the opponent's bank; false if a bank only drains. */
    public boolean bankRefills() {
        return _bankRefills;
    }

    public List<String> landoDealers() {
        return _landoDealers;
    }

    public List<Page> epilogue() {
        return _epilogue;
    }

    /** Lando's last stand, and nobody called his cheat: the other ending. */
    public List<Page> badEnding() {
        return _badEnding;
    }

    /**
     * True for a chapter the journey map keeps out of sight until it opens ("hidden": true in campaign.json; Bill,
     * 25 Dec 2026: show the way to Jabba's Palace, not what comes after).
     */
    public boolean isHidden(String chapterId) {
        return _hidden.contains(chapterId);
    }

    /** The chapter with this id, or null. */
    public Chapter chapter(String id) {
        for (Chapter chapter : _chapters)
            if (chapter.id().equals(id))
                return chapter;
        return null;
    }

    /** Any page of the book by id (to show a pending page), or null. */
    /** Every story page in the order the story tells them: prologue, each chapter's intro then outro, epilogue. */
    public List<Page> storyPages() {
        List<Page> pages = new ArrayList<>(prologue());
        for (Chapter chapter : chapters()) {
            pages.addAll(chapter.intro());
            pages.addAll(chapter.outro());
        }
        pages.addAll(epilogue());
        return pages;
    }

    public Page page(String id) {
        List<List<Page>> all = new ArrayList<>();
        all.add(_prologue);
        all.add(_pityPages);
        all.add(_epilogue);
        all.add(_badEnding);
        for (Chapter chapter : _chapters) {
            all.add(chapter.intro());
            all.add(chapter.outro());
            all.add(chapter.arrival());
        }
        for (List<Page> pages : all)
            for (Page page : pages)
                if (page.id().equals(id))
                    return page;
        return null;
    }
}
