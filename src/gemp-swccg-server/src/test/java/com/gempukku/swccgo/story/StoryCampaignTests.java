package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.hall.StoryCampaignRig;
import com.gempukku.swccgo.logic.story.StoryScenario;
import com.gempukku.swccgo.logic.story.StoryState;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The prologue from beginning to end, with games that end as the test says. */
public class StoryCampaignTests {
    private static final String ME = "Traveller";

    private static final class Games implements StoryCampaigns.Table {
        StoryCampaigns.GameToOpen last;
        int opened;
        boolean alive;

        @Override
        public String open(StoryCampaigns.GameToOpen game) {
            last = game;
            alive = true;
            return "game" + ++opened;
        }

        @Override
        public boolean resume(String player, String campaignId, String gameId) {
            return alive;
        }

        @Override
        public void forget(String gameId) {
            alive = false;
        }

        @Override
        public void checkDeck(String formatCode, com.gempukku.swccgo.logic.vo.SwccgDeck deck) {
        }

        @Override
        public boolean isCharacter(String blueprintId) {
            return VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(blueprintId).getCardCategory() == com.gempukku.swccgo.common.CardCategory.CHARACTER;
        }

        @Override
        public String titleOf(String blueprintId) {
            return VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(blueprintId).getTitle();
        }
    }

    private final Games _games = new Games();
    private final StoryCampaignDAO.InMemory _dao = new StoryCampaignDAO.InMemory();
    private StoryCampaigns _campaigns = new StoryCampaigns(_dao, StoryBook.lightPrologue(), new Random(3));
    private String _id;

    {
        _campaigns.setTable(_games);
    }

    private final List<String> _earned = new java.util.ArrayList<>();

    private JSONObject now() throws Exception {
        // as a page that was opened again, on a server that was started again
        _campaigns = new StoryCampaigns(_dao, StoryBook.lightPrologue(), new Random(3));
        _campaigns.setTable(_games);
        _campaigns.setAchievements((player, achievement) -> _earned.add(player + " " + achievement));
        return JSON.parseObject(JSON.toJSONString(_campaigns.get(ME, _id), com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect));
    }

    private StoryProgress progress() {
        return StoryProgress.fromJson(_dao.load(ME, _id));
    }

    private void begin() throws Exception {
        _id = (String) _campaigns.create(ME, "  Dann Okar ", "rodian", "smuggler").get("id");
    }

    /** Reads scenes until there is something else to do. */
    private String readOn() throws Exception {
        for (int i = 0; i < 30 && now().getString("step").startsWith("scene:"); i++)
            _campaigns.read(ME, _id, now().getJSONObject("scene").getString("id"), 0, true);
        return now().getString("step");
    }

    private void game(boolean won, String outcome) throws Exception {
        String gameId = (String) _campaigns.play(ME, _id).get("gameId");
        assertEquals(gameId, _campaigns.play(ME, _id).get("gameId"), "the same game, not a second one");
        StoryState state = new StoryState(_games.last.scenario());
        if (outcome != null) {
            var method = StoryState.class.getDeclaredMethod("setOutcome", String.class);
            method.setAccessible(true);
            method.invoke(state, outcome);
        }
        _campaigns.finished(ME, _id, "another game", !won, state);
        assertTrue(now().getString("step").startsWith("game:"), "only its own game counts");
        _campaigns.finished(ME, _id, gameId, won, state);
        String after = progress().toJson();
        _campaigns.finished(ME, _id, gameId, won, state);
        assertEquals(after, progress().toJson(), "and only once");
        _games.alive = false;
    }

    private void toTheMap() throws Exception {
        begin();
        assertEquals("choose:filter", readOn());
        _campaigns.choose(ME, _id, "keep");
        assertEquals("map", readOn());
    }

    private void toTheAnswer(boolean fight) throws Exception {
        toTheMap();
        _campaigns.walk(ME, _id, "mos_eisley", 1, 1);
        _campaigns.act(ME, _id, "mos_eisley", "prefects_office", "office");
        assertEquals("choose:entry", readOn());
        if (fight) {
            _campaigns.choose(ME, _id, "fight");
            game(false, null);
            assertEquals("choose:entry_lost", readOn());
            _campaigns.choose(ME, _id, "retry");
            game(true, StoryState.WON);
        } else {
            _campaigns.choose(ME, _id, "sneak");
            assertEquals("sneak", readOn());
            for (String move : List.of("wait", "cross", "cross", "crate"))
                _campaigns.sneak(ME, _id, move);
        }
        assertEquals("terminal", readOn());
        _campaigns.copyFiles(ME, _id);
        _campaigns.choose(ME, _id, fight ? "fight" : "run");
        if (fight) {
            game(false, null);
            _campaigns.choose(ME, _id, "retry");
            game(true, StoryState.WON);
        }
        assertEquals("choose:answer", readOn());
    }

    @Test
    public void namesAreCheckedAndKeptAsWritten() throws Exception {
        for (String bad : new String[]{null, "", "   ", "x".repeat(25), "a\nb"})
            assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.create(ME, bad, "corellian", "spy"), String.valueOf(bad));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.create(ME, "Dann", "gungan", "spy"));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.create(ME, "Dann", "corellian", null));
        for (String good : List.of("x", "x".repeat(24), "<b>Test</b>"))
            assertEquals(good, _campaigns.create(ME, good, "corellian", "spy").get("name"));
        for (int i = 3; i < StoryCampaigns.MOST_CAMPAIGNS; i++)
            _campaigns.create(ME, "Dann", "corellian", "spy");
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.create(ME, "Dann", "corellian", "spy"));
    }

    @Test
    public void aNameIsNeverMarkupInTheGamesLog() throws Exception {
        _id = (String) _campaigns.create(ME, "<b>Test</b>", "corellian", "spy").get("id");
        readOn();
        _campaigns.choose(ME, _id, "keep");
        readOn();
        _campaigns.walk(ME, _id, "mos_eisley", 1, 1);
        _campaigns.patrol(ME, _id, "mos_eisley", 5, 5, "troopers");
        _campaigns.answerPatrol(ME, _id, true);
        _campaigns.play(ME, _id);
        assertTrue(_games.last.scenario().banter.stream().flatMap(b -> b.lines.stream()).anyMatch(line -> "&lt;b&gt;Test&lt;/b&gt;".equals(line.speaker)));
    }

    @Test
    public void theWholeStoryByRunningAndTheFreighter() throws Exception {
        toTheAnswer(false);
        assertEquals(1, progress().copies("7_9"));
        assertEquals(1, progress().copies("502_1"));
        _campaigns.choose(ME, _id, "yes");
        assertEquals("map", readOn());
        assertTrue(progress().has("joined_willingly") && !progress().has("reluctant"));
        assertNotNull(now().getJSONObject("map").getJSONObject("places").get("hidden_landing_site"));
        finish("a", "7_144", false);
        assertEquals(List.of(ME + " story-could-use-a-friend", ME + " story-didnt-see-a-thing", ME + " story-read-only", ME + " story-repossessed"), _earned.stream().sorted().toList());
        assertEquals(List.of("Could Use A Friend", "Didn't See A Thing", "Read Only", "Repossessed"), now().getJSONArray("achievements"));
    }

    @Test
    public void theWholeStoryByFightingAndTheSentinel() throws Exception {
        toTheAnswer(true);
        _campaigns.choose(ME, _id, "yes");
        readOn();
        _campaigns.restoreCheckpoint(ME, _id);
        assertNull(now().getJSONObject("map"));
        _campaigns.choose(ME, _id, "unsure");
        readOn();
        assertTrue(progress().has("reluctant") && !progress().has("joined_willingly"));
        finish("b", "7_307", true);
        // going back to Biggs's question gave nothing twice, and nobody ran
        assertEquals(List.of(ME + " story-could-use-a-friend", ME + " story-imperial-colors", ME + " story-read-only"), _earned.stream().sorted().toList());
    }

    private void finish(String branch, String ship, boolean reluctant) throws Exception {
        _campaigns.walk(ME, _id, "hidden_landing_site", 1, 1);
        _campaigns.act(ME, _id, "hidden_landing_site", null, "signal");
        _campaigns.choose(ME, _id, "wait");
        _campaigns.act(ME, _id, "hidden_landing_site", null, "signal");
        _campaigns.choose(ME, _id, "light");
        assertEquals("choose:branch", readOn());
        _campaigns.choose(ME, _id, branch);
        JSONObject briefing = now().getJSONObject("briefing");
        assertEquals(3, briefing.getJSONArray("enemies").size());
        assertFalse(briefing.getJSONArray("loans").isEmpty());
        _campaigns.leaveBriefing(ME, _id, true);
        game(false, null);
        assertEquals("choose:failed", readOn());
        int before = StoryDecks.size(progress().collection);
        _campaigns.choose(ME, _id, "retry");
        _campaigns.choose(ME, _id, branch);
        assertEquals(before, StoryDecks.size(progress().collection));
        _campaigns.leaveBriefing(ME, _id, true);
        game(true, StoryState.WON);
        assertEquals(_games.last.light().getCards().size(), _games.last.dark().getCards().size());
        String last = "";
        for (int i = 0; i < 5 && now().getString("step").startsWith("scene:"); i++) {
            last = now().getJSONObject("scene").getJSONArray("beats").toString();
            _campaigns.read(ME, _id, now().getJSONObject("scene").getString("id"), 0, true);
        }
        assertEquals(reluctant, last.contains("this is transportation"));
        assertEquals("galaxy", now().getString("step"));
        assertEquals("Cell organizer", now().getString("rank"));
        StoryProgress done = progress();
        for (String card : List.of("1_3", "1_145", ship, "6_26", "502_1", "2_75", "7_9", "1115_22"))
            assertEquals(1, done.copies(card), card);
    }

    @Test
    public void jobsAreDoneOnce() throws Exception {
        toTheAnswer(false);
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.act(ME, _id, "jawa_camp", null, "job_jawas"));
        _campaigns.choose(ME, _id, "yes");
        readOn();
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.act(ME, _id, "mos_eisley", "cantina", "job_debnoli"));
        _campaigns.act(ME, _id, "jawa_camp", null, "job_jawas");
        readOn();
        assertEquals(3, progress().copies("1_12"));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.act(ME, _id, "jawa_camp", null, "job_jawas"));
        _campaigns.act(ME, _id, "mos_eisley", "cantina", "warn_debnoli");
        readOn();
        _campaigns.act(ME, _id, "mos_eisley", "cantina", "job_debnoli");
        readOn();
        game(false, null);
        assertEquals("map", readOn());
        _campaigns.act(ME, _id, "mos_eisley", "cantina", "job_debnoli");
        readOn();
        game(true, StoryState.WON);
        readOn();
        assertEquals(1, progress().copies("7_14"));
        assertEquals(1, progress().copies("8_80"));
        _campaigns.act(ME, _id, "moisture_farm", null, "job_tuskens");
        game(true, StoryState.WON);
        readOn();
        assertEquals(1, progress().copies("6_2"));
        int before = StoryDecks.size(progress().collection);
        for (int i = 0; i < 10; i++) {
            _campaigns.act(ME, _id, "tosche_station", null, "delivery");
            assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.act(ME, _id, "tosche_station", null, "delivery"));
            _campaigns.act(ME, _id, "moisture_farm", null, "delivery");
        }
        assertEquals(before + 10, StoryDecks.size(progress().collection));
    }

    @Test
    public void aPatrolWaitsForAnAnswerAndThenLeavesThePlayerAlone() throws Exception {
        toTheMap();
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.patrol(ME, _id, "jawa_camp", 5, 5, "raiders"), "the first way is safe");
        _campaigns.walk(ME, _id, "mos_eisley", 1, 1);
        _campaigns.patrol(ME, _id, "jawa_camp", 5, 5, "raiders");
        String met = now().getJSONObject("map").getString("patrol");
        _campaigns.patrol(ME, _id, "dune_sea", 9, 9, "hunters");
        assertEquals(met, now().getJSONObject("map").getString("patrol"), "looking again changes nothing");
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.walk(ME, _id, "mos_eisley", 1, 1));
        _campaigns.answerPatrol(ME, _id, false);
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.patrol(ME, _id, "jawa_camp", 5, 5, "raiders"));
        _campaigns.walk(ME, _id, "jawa_camp", 1, 1);
        int before = StoryDecks.size(progress().collection), credits = progress().credits;
        _campaigns.patrol(ME, _id, "jawa_camp", 5, 5, "raiders");
        _campaigns.answerPatrol(ME, _id, true);
        game(true, StoryState.WON);
        assertEquals("1_131", _games.last.scenario().sites.get(0).card);
        assertEquals(before + 1, StoryDecks.size(progress().collection));
        assertEquals(credits + 70, progress().credits);
        _campaigns.walk(ME, _id, "jawa_camp", 1, 1);
        _campaigns.patrol(ME, _id, "jawa_camp", 5, 5, "raiders");
        _campaigns.answerPatrol(ME, _id, true);
        game(false, null);
        assertEquals("tosche_station", progress().at);
        assertEquals(credits + 70 - 35, progress().credits, "a loss costs credits and no card");
        assertEquals(before + 1, StoryDecks.size(progress().collection));
    }

    @Test
    public void seenByAGuard() throws Exception {
        toTheMap();
        _campaigns.act(ME, _id, "mos_eisley", "prefects_office", "office");
        readOn();
        _campaigns.choose(ME, _id, "sneak");
        readOn();
        _campaigns.sneak(ME, _id, "cross");
        assertTrue(progress().sneak.spotted);
        _campaigns.sneak(ME, _id, "dodge");
        _campaigns.sneak(ME, _id, "cross");
        assertEquals(1, progress().sneak.guard);
        _campaigns.sneak(ME, _id, "wait");
        _campaigns.sneak(ME, _id, "cross");
        assertEquals("game:entry", now().getString("step"));
    }

    @Test
    public void everyAchievementHasARowAndFlagsTheStoryGives() {
        StoryBook book = StoryBook.lightPrologue();
        Set<String> flags = new HashSet<>();
        Set<String> effects = new HashSet<>();
        book.scenes.values().forEach(scene -> effects.addAll(scene.effects));
        book.choices.values().forEach(choice -> choice.options.forEach(option -> effects.addAll(option.effects)));
        book.games.values().forEach(game -> game.results.values().forEach(result -> effects.addAll(result.effects)));
        effects.stream().filter(effect -> effect.startsWith("flag:")).forEach(effect -> flags.add(effect.substring(5)));
        assertEquals(7, book.achievements.size());
        for (StoryBook.Achievement achievement : book.achievements) {
            assertTrue(com.gempukku.swccgo.achievements.AchievementCatalog.ids().contains(achievement.id), achievement.id);
            assertTrue(flags.containsAll(achievement.with) && flags.containsAll(achievement.unless), achievement.id);
        }
    }

    @Test
    public void everyDoorInMosEisleyIsForAllFiveJobsBeforeTheSignal() throws Exception {
        String id = ME + " story-every-door-in-mos-eisley";
        for (boolean late : new boolean[]{false, true}) {
            _earned.clear();
            toTheAnswer(false);
            _campaigns.choose(ME, _id, "yes");
            readOn();
            StoryProgress progress = progress();
            progress.flags.addAll(List.of("job_jawas", "job_water", "job_ronto", "job_luke"));
            progress.flags.add(late ? "signal" : "warned_debnoli");
            _dao.save(ME, _id, progress.toJson());
            _campaigns.walk(ME, _id, "tosche_station", 1, 1);
            assertFalse(_earned.contains(id));
            progress = progress();
            progress.flags.add("job_debnoli");
            _dao.save(ME, _id, progress.toJson());
            _campaigns.walk(ME, _id, "tosche_station", 1, 1);
            assertFalse(_earned.contains(id), "four of five");
            progress = progress();
            progress.flags.add("job_canyon");
            _dao.save(ME, _id, progress.toJson());
            _campaigns.walk(ME, _id, "tosche_station", 1, 1);
            assertEquals(!late, _earned.contains(id));
        }
    }

    @Test
    public void biggsComesInAStoryAndStays() throws Exception {
        begin();
        assertEquals("scene:crawl", now().getString("step"));
        assertNotNull(now().getJSONObject("scene").getJSONObject("crawl"));
        assertEquals(10, StoryDecks.size(progress().collection), "the cards of a Rodian and of a smuggler");
        assertTrue(progress().decks.isEmpty());
        assertEquals("choose:filter", readOn());
        _campaigns.choose(ME, _id, "give");
        while (!"scene:scene2".equals(now().getString("step")))
            _campaigns.read(ME, _id, now().getJSONObject("scene").getString("id"), 0, true);
        assertEquals(0, _games.opened, "no game before the map");
        assertEquals(Set.of("1_3", "1_145", "1_152"), new HashSet<>(now().getJSONArray("newCards").stream().map(c -> ((JSONObject) c).getString("card")).toList()));
        assertEquals(List.of(ME + " story-could-use-a-friend"), _earned);
        assertEquals("map", readOn());
        assertEquals(1, progress().copies("1_3"));
        assertEquals(25, StoryDecks.size(progress().collection));
        assertEquals(List.of(progress().collection), progress().decks, "the first deck is every card there is");
        assertEquals(100, progress().credits);
        assertTrue(now().getJSONArray("galacticState").contains("You gave Ardon Crell a water filter on trust"));
    }

    @Test
    public void everySpeciesAndProfessionBringsItsCards() throws Exception {
        StoryBook book = StoryBook.lightPrologue();
        assertEquals(16, book.species.size());
        assertEquals(13, book.professions.size());
        Map<String, Integer> operatives = new LinkedHashMap<>();
        for (StoryBook.Background one : book.species)
            one.pack().forEach((card, copies) -> {
                if (_games.titleOf(card).endsWith(" Operative"))
                    assertNull(operatives.put(card, copies), "one pack for each Operative: " + card);
            });
        assertEquals(10, operatives.size());
        List<StoryBook.Background> all = new java.util.ArrayList<>(book.species);
        all.addAll(book.professions);
        for (StoryBook.Background one : all) {
            assertEquals(5, StoryDecks.size(one.pack()), one.id);
            for (String card : one.pack().keySet())
                assertEquals(com.gempukku.swccgo.common.Side.LIGHT, VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card).getSide(), card);
        }
        // every pair makes a legal first deck of 25 that a game takes
        for (StoryBook.Background people : book.species) {
            for (StoryBook.Background trade : book.professions) {
                _id = (String) _campaigns.create("Pairs", "Dann", people.id, trade.id).get("id");
                StoryProgress progress = StoryProgress.fromJson(_dao.load("Pairs", _id));
                progress.flags.add("scene2");
                progress.step = "game:entry";
                progress.running = new StoryProgress.Running();
                progress.running.game = "entry";
                _dao.save("Pairs", _id, progress.toJson());
                _campaigns.play("Pairs", _id);
                assertEquals(25, StoryDecks.size(StoryProgress.fromJson(_dao.load("Pairs", _id)).decks.get(0)), people.id + " " + trade.id);
                int size = _games.last.light().getCards().size();
                assertTrue(size >= 25 && size <= 30, "a few cards lent at most: " + size);
                assertEquals(size, _games.last.dark().getCards().size());
                for (var deck : List.of(_games.last.light(), _games.last.dark()))
                    VirtualTableScenario._formatLibrary.getFormat(_games.last.formatCode()).validateDeck(deck);
                _campaigns.delete("Pairs", _id);
            }
        }
    }

    /** A campaign from before the opening was rewritten stood at a game that is gone. */
    @Test
    public void aCampaignAtAStepThatIsGoneBeginsThePartAgain() throws Exception {
        begin();
        StoryProgress progress = progress();
        progress.step = "game:arrest";
        progress.running = new StoryProgress.Running();
        progress.running.game = "arrest";
        _dao.save(ME, _id, progress.toJson());
        assertEquals("scene:crawl", now().getString("step"));
    }

    @Test
    public void decksAreMadeOfOwnCardsAndGrowWithForceLinks() throws Exception {
        toTheMap();
        Map<String, Integer> first = progress().decks.get(0);
        Map<String, Integer> more = new LinkedHashMap<>(first);
        more.merge("1_152", 1, Integer::sum);
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.saveDeck(ME, _id, 1, more), "one Blaster is owned");
        StoryProgress progress = progress();
        progress.collection.merge("1_152", 1, Integer::sum);
        _dao.save(ME, _id, progress.toJson());
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.saveDeck(ME, _id, 1, more), "26 cards without a Force Link");
        progress.links = 1;
        _dao.save(ME, _id, progress.toJson());
        _campaigns.saveDeck(ME, _id, 1, more);
        assertEquals(1, progress().deck);
        assertEquals(26, now().getIntValue("largest"));
        Map<String, Integer> fewer = new LinkedHashMap<>(first);
        fewer.remove("1_152");
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.saveDeck(ME, _id, 0, fewer), "24 cards");
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.saveDeck(ME, _id, 3, first), "there are three");
        _campaigns.useDeck(ME, _id, 0);
        assertEquals(0, progress().deck);
    }

    @Test
    public void aShopBuysAndSells() throws Exception {
        toTheMap();
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.shop(ME, _id, "dune_sea", null, "look", null), "no shop there");
        JSONObject shop = JSON.parseObject(JSON.toJSONString(_campaigns.shop(ME, _id, "tosche_station", null, "look", null))).getJSONObject("shop");
        assertEquals(6, shop.getJSONArray("buy").size());
        assertEquals(shop, JSON.parseObject(JSON.toJSONString(_campaigns.shop(ME, _id, "tosche_station", null, "look", null))).getJSONObject("shop"), "the same cards until games were played");
        String common = null, rare = null;
        for (Object one : shop.getJSONArray("buy")) {
            JSONObject card = (JSONObject) one;
            if (card.getIntValue("price") == 30)
                common = card.getString("card");
            if (card.getIntValue("price") == 300)
                rare = card.getString("card");
        }
        String cheap = common, dear = rare;
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.shop(ME, _id, "tosche_station", null, "buy", dear), "100 credits are not enough");
        int had = progress().copies(cheap);
        _campaigns.shop(ME, _id, "tosche_station", null, "buy", cheap);
        assertEquals(70, progress().credits);
        assertEquals(had + 1, progress().copies(cheap));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.shop(ME, _id, "tosche_station", null, "buy", cheap), "sold");
        _campaigns.shop(ME, _id, "tosche_station", null, "sell", cheap);
        assertEquals(80, progress().credits);
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.shop(ME, _id, "tosche_station", null, "sell", "1_3"), "nobody buys Biggs");
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.shop(ME, _id, "tosche_station", null, "pack", null));
        StoryProgress progress = progress();
        progress.credits = 1000;
        progress.games = 3;
        _dao.save(ME, _id, progress.toJson());
        int before = StoryDecks.size(progress.collection);
        _campaigns.shop(ME, _id, "tosche_station", null, "pack", null);
        assertEquals(750, progress().credits);
        assertEquals(before + 8, StoryDecks.size(progress().collection));
        assertEquals(3, progress().shops.get("tosche_station").since, "new cards came in");
    }

    @Test
    public void theWellCostsAndIsRemembered() throws Exception {
        toTheAnswer(false);
        _campaigns.choose(ME, _id, "yes");
        readOn();
        StoryProgress progress = progress();
        progress.credits = 59;
        _dao.save(ME, _id, progress.toJson());
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.act(ME, _id, "wayfar", null, "job_well"));
        progress.credits = 60;
        _dao.save(ME, _id, progress.toJson());
        _campaigns.act(ME, _id, "wayfar", null, "job_well");
        readOn();
        assertEquals(0, progress().credits);
        assertEquals(1, progress().links);
        JSONObject shop = JSON.parseObject(JSON.toJSONString(_campaigns.shop(ME, _id, "wayfar", null, "look", null))).getJSONObject("shop");
        assertEquals(Set.of(24, 72, 240), new HashSet<>(shop.getJSONArray("buy").stream().map(c -> ((JSONObject) c).getInteger("price")).toList()));
    }

    /** Chapter 1: lost once, left and come back to, won, and won again. */
    @Test
    public void ralltiir() throws Exception {
        toTheMap();
        StoryProgress progress = progress();
        progress.flags.add("prologue_biggs_recruit");
        progress.revealed.add("hidden_landing_site");
        progress.step = "galaxy";
        progress.credits = 200;
        _dao.save(ME, _id, progress.toJson());
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.travel(ME, _id, "ralltiir", "port"));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.travel(ME, _id, "yavin", "land"));
        _campaigns.travel(ME, _id, "ralltiir", "begin");
        readOn();
        assertEquals("choose:ral_checkpoint", now().getString("step"));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.choose(ME, _id, "home"), "only for somebody from Ralltiir");
        _campaigns.choose(ME, _id, "fight");
        game(false, null);
        _campaigns.choose(ME, _id, "ship");
        _campaigns.travel(ME, _id, "tatooine", "land");
        assertEquals("hidden_landing_site", progress().at);
        _campaigns.act(ME, _id, "hidden_landing_site", null, "fly");
        _campaigns.travel(ME, _id, "ralltiir", "street");
        _campaigns.choose(ME, _id, "pay");
        assertEquals(80, progress().credits);
        readOn();
        game(true, StoryState.WON);
        readOn();
        assertEquals("brief:ral_uprising", now().getString("step"));
        assertEquals("Mig's lists show where they stand:", now().getJSONObject("briefing").getString("intel"));
        _campaigns.leaveBriefing(ME, _id, false);
        assertEquals("galaxy", now().getString("step"));
        for (boolean first : new boolean[]{true, false}) {
            int links = progress().links, credits = progress().credits, operatives = progress().copies("7_39"), cards = StoryDecks.size(progress().collection);
            _campaigns.travel(ME, _id, "ralltiir", first ? "port" : "again");
            _campaigns.leaveBriefing(ME, _id, true);
            game(true, StoryState.WON);
            assertEquals(credits + 250, progress().credits);
            readOn();
            assertEquals("galaxy", now().getString("step"));
            assertEquals(links + (first ? 3 : 0), progress().links);
            assertTrue(progress().copies("7_39") >= operatives + (first ? 3 : 0));
            assertTrue(first ? progress().copies("7_146") == 1 : StoryDecks.size(progress().collection) == cards + 1);
        }
        assertEquals("Leader of a cell", now().getString("rank"));
    }

    @Test
    public void nobodyElseReadsOrChangesACampaign() throws Exception {
        begin();
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.get("Somebody", _id));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.read("Somebody", _id, "intro", 0, true));
        assertThrows(StoryCampaigns.StoryException.class, () -> _campaigns.delete("Somebody", _id));
        _campaigns.delete(ME, _id);
        assertThrows(StoryCampaigns.StoryException.class, this::now);
    }

    /** Every name the book uses is there, so a typing error in the story is found here and not by a player. */
    @Test
    public void theBookIsWhole() {
        StoryBook book = StoryBook.lightPrologue();
        JSONObject map = JSON.parseObject(StoryBook.tatooineMap()).getJSONObject("places");
        Set<String> next = new HashSet<>(List.of(book.start, book.sneak.next, book.sneak.caught, book.terminal.getString("next")));
        book.scenes.values().forEach(scene -> next.add(scene.next));
        book.choices.values().forEach(choice -> choice.options.forEach(option -> next.add(option.next)));
        book.games.values().forEach(game -> game.results.values().forEach(result -> next.add(result.next)));
        book.places.forEach((id, place) -> {
            assertTrue(map.containsKey(id), id);
            assertTrue(map.getJSONObject(id).getBooleanValue("enterable"), id);
            place.actions.forEach(action -> next.add(action.next));
            place.spots.values().forEach(spot -> spot.actions.forEach(action -> next.add(action.next)));
        });
        for (String step : next) {
            String what = step.substring(step.indexOf(':') + 1);
            switch (step.substring(0, Math.max(0, step.indexOf(':')))) {
                case "scene" -> assertTrue(book.scenes.containsKey(what), step);
                case "choose" -> assertTrue(book.choices.containsKey(what), step);
                case "game", "brief" -> assertTrue(book.games.containsKey(what), step);
                default -> assertTrue(Set.of("map", "sneak", "terminal", "galaxy").contains(step), step);
            }
        }
        book.decks.forEach((name, deck) -> {
            assertTrue(StoryDecks.size(StoryDecks.read(deck)) >= 25, name);
            StoryDecks.read(deck).keySet().forEach(card -> assertNotNull(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card), card));
        });
        assertEquals(15, StoryDecks.size(StoryDecks.read(book.startDeck)));
        JSON.parseObject(StoryBook.read("/story/light-cards.json")).values().forEach(set -> ((JSONObject) set).values().forEach(cards ->
                ((com.alibaba.fastjson.JSONArray) cards).forEach(card -> assertEquals(com.gempukku.swccgo.common.Side.LIGHT,
                        VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint((String) card).getSide(), (String) card))));
        JSON.parseObject(StoryBook.tatooineMap()).getJSONObject("patrols").getJSONArray("home").forEach(home ->
                assertTrue(book.wandering.contains(((com.alibaba.fastjson.JSONArray) home).getString(2))));
        book.games.forEach((id, game) -> {
            assertNotNull(VirtualTableScenario._formatLibrary.getFormat(game.format), game.format);
            assertFalse(VirtualTableScenario._formatLibrary.getAllFormats().containsKey(game.format), game.format);
            assertFalse(VirtualTableScenario._formatLibrary.getHallFormats().containsKey(game.format), game.format);
            assertTrue(game.results.containsKey("won") && game.results.containsKey("lost"), id);
        });
    }

    /** The campaign's own cards are legal nowhere else. */
    @Test
    public void formatsTakeTheCampaignsCards() {
        for (String format : VirtualTableScenario._formatLibrary.getHallFormats().keySet())
            for (String card : List.of("502_1", "502_2"))
                assertThrows(com.gempukku.swccgo.game.DeckInvalidException.class,
                        () -> VirtualTableScenario._formatLibrary.getFormat(format).validateCard(card, false), format);
    }

    /** With the real Hall, engine and bot: every game starts, goes on from its save, ends, and brings the story on. */
    private void onTheRealTables(com.gempukku.swccgo.game.save.InMemoryGameSaveDAO saves) throws Exception {
        StoryBook book = StoryBook.lightPrologue();
        for (String game : book.games.keySet()) {
            StoryCampaignRig rig = new StoryCampaignRig(ME, saves);
            // straight to this game
            String id = (String) rig.campaigns.create(ME, "Dann", "corellian", "spy").get("id");
            StoryProgress progress = StoryProgress.fromJson(rig.dao.load(ME, id));
            progress.step = "game:" + game;
            progress.running = new StoryProgress.Running();
            progress.running.game = game;
            progress.running.site = book.games.get(game).place ? "7_120" : null;
            progress.flags.add("scene2");
            rig.dao.save(ME, id, progress.toJson());

            String gameId = (String) rig.campaigns.play(ME, id).get("gameId");
            assertEquals("story-campaign.html", rig.game(gameId).getCampaignPage());
            assertEquals(book.games.get(game).format, rig.game(gameId).getFormat().getBaseCode());
            if (!rig.play(gameId, 60)) {
                String before = rig.hash(gameId);
                assertTrue(rig.unload(gameId));
                assertNull(rig.game(gameId));
                assertTrue(rig.server.hallServer.getSavedPlayNowGames(ME).isEmpty(), "not among the Play now games");
                assertEquals(gameId, rig.campaigns.play(ME, id).get("gameId"), game + " goes on from its save");
                assertEquals(before, rig.hash(gameId), game);
                assertNotNull(rig.game(gameId).getGameState().getStory(), game);
                rig.playToTheEnd(gameId);
            }
            String step = (String) rig.campaigns.get(ME, id).get("step");
            assertFalse(step.startsWith("game:"), game + " ended, and the story stands at " + step);
            assertNull(saves.getOwner(gameId), "the save of a finished game is deleted");
        }
    }

    @Test
    public void onTheRealTablesFromSnapshots() throws Exception {
        onTheRealTables(new com.gempukku.swccgo.game.save.InMemoryGameSaveDAO());
    }

    /** As after an update of the server: the saved moves are played again. */
    @Test
    public void onTheRealTablesFromTheMoves() throws Exception {
        onTheRealTables(new com.gempukku.swccgo.game.save.InMemoryGameSaveDAO() {
            @Override
            public void save(String gameId, String owner, com.gempukku.swccgo.game.save.GameSave save) {
                super.save(gameId, owner, new com.gempukku.swccgo.game.save.GameSave(save.getHeader(), save.getLog(), null, 0, null));
            }
        });
    }
}
