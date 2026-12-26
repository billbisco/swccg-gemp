package com.gempukku.swccgo.lightsaber;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.EarnedAchievement;
import com.gempukku.swccgo.achievements.LightsaberAwards;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The duelists' decks, what they say, and which achievements a lightsaber match gives. */
public class DuelistsTests {
    private static final String[] EVENTS = {"start", "attack", "hit", "gotHit", "blocked", "canceled", "behind", "ahead", "tie", "riposte", "press", "win", "lose"};

    @Test
    public void everyDeckIsWhole() {
        assertEquals(10, Duelists.get().all().size());
        Set<String> seats = new HashSet<>();
        for (Duelists.Entry duelist : Duelists.get().all()) {
            String id = duelist.getId();
            assertEquals(id, 24, duelist.getCards().size());
            SwccgDeck deck = duelist.deck("Deck");
            assertEquals(id, duelist.getLightsaber() != null ? 27 : 26, deck.getCards().size());
            assertEquals(id, duelist.getCharacter(), deck.getCards().get(0));
            if (duelist.getLightsaber() != null)
                assertEquals(id, duelist.getLightsaber(), deck.getCards().get(1));
            for (String card : deck.getCards()) {
                SwccgCardBlueprint blueprint = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card);
                assertNotNull(id + ": " + card, blueprint);
                assertEquals(id + ": " + card + " " + blueprint.getTitle(), Side.valueOf(duelist.getSide()), blueprint.getSide());
            }
            assertEquals(id, 5, Duelists.get().opponentsOf(duelist).size());
            assertTrue(id, duelist.getSeatId().matches("~[A-Za-z0-9_]+"));
            assertTrue(id, seats.add(duelist.getSeatId()));
            assertFalse(id, duelist.getPerkText().isEmpty());
            assertFalse(id, duelist.getBlurb().isEmpty());
            assertEquals("images/lightsaber/duelist-" + id + ".webp", duelist.getPortrait());
        }
        assertEquals("~Lord_Vader", Duelists.get().byId(" Vader ").getSeatId());
        assertEquals("the name without its title", "Mara Jade", Duelists.get().byId("mara").getShortName());
        assertNull(Duelists.get().byId("jarjar"));
        assertNull(Duelists.get().byId(null));
    }

    /** Every deck has something for each kind of fight, low cards to feint with, and few cards that are only a number. */
    @Test
    public void everyDeckHasAnswersForEveryFight() {
        for (Duelists.Entry duelist : Duelists.get().all()) {
            String id = duelist.getId();
            int text = 0, ones = 0, twos = 0;
            float sum = 0;
            Map<Attack, Set<FightCard>> answers = new EnumMap<>(Attack.class);
            Map<Attack, Integer> behind = new EnumMap<>(Attack.class);
            for (String card : duelist.getCards()) {
                SwccgCardBlueprint blueprint = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card);
                float destiny = blueprint.getDestiny();
                sum += destiny;
                if (destiny == 1)
                    ones++;
                if (destiny == 2)
                    twos++;
                FightCard fightCard = FightCard.forBlueprint(card);
                if (fightCard == null) {
                    assertTrue(id + ": " + blueprint.getTitle() + " only has its destiny, " + destiny, destiny >= 5 && destiny <= 7);
                    continue;
                }
                text++;
                for (Attack attack : Attack.values()) {
                    if (!fightCard.isFor(attack))
                        continue;
                    if (fightCard.getWhen() == FightCard.When.ANSWER)
                        answers.computeIfAbsent(attack, a -> new HashSet<>()).add(fightCard);
                    if (fightCard.getWhen().isBehind())
                        behind.merge(attack, 1, Integer::sum);
                }
            }
            assertTrue(id + " has " + text + " cards with text", text >= 18);
            assertTrue(id + " has " + ones + " cards of destiny 1", ones >= 3);
            assertTrue(id + " has " + twos + " cards of destiny 2", twos >= 4);
            float average = sum / duelist.getCards().size();
            assertTrue(id + " has an average destiny of " + average, average > 3.29f && average < 3.91f);
            for (Attack attack : Attack.values()) {
                assertTrue(id + " has two different answers to " + attack, answers.getOrDefault(attack, Set.of()).size() >= 2);
                assertTrue(id + " has three cards for when it is behind in " + attack, behind.getOrDefault(attack, 0) >= 3);
            }
        }
    }

    @Test
    public void theHallShowsTheDeckWithThePowerCardsFirst() {
        for (Duelists.Entry duelist : Duelists.get().all()) {
            List<Map<String, Object>> deck = duelist.shownDeck(VirtualTableScenario._cardLibrary);
            assertEquals(duelist.getId(), 24, deck.size());
            boolean filler = false;
            for (Map<String, Object> card : deck) {
                String id = (String) card.get("blueprintId");
                String what = duelist.getId() + ": " + id + " " + card.get("title");
                assertNotNull(what, card.get("destiny"));
                FightCard fightCard = FightCard.forBlueprint(id);
                assertEquals(what, fightCard != null ? fightCard.getText() : null, card.get("text"));
                assertFalse(what + " comes after the filler", filler && fightCard != null);
                filler = fightCard == null;
            }
            assertTrue(duelist.getId() + " has filler", filler);
        }
    }

    @Test
    public void theSitesAreCards() {
        List<Map<String, Object>> sites = Duelists.get().getSites();
        assertTrue(sites.size() >= 5);
        for (Map<String, Object> site : sites)
            assertEquals("the title is the card's", VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint((String) site.get("card")).getTitle(), site.get("title"));
    }

    @Test
    public void aMatchStartsAtOneOfTheTwoHomes() {
        Duelists duelists = Duelists.get();
        Set<Object> first = new HashSet<>();
        for (int i = 0; i < 40; i++) {
            List<Map<String, Object>> sites = duelists.sitesFor(duelists.byId("luke"), duelists.byId("vader"), new Random(i));
            assertEquals("every site once", new HashSet<>(duelists.getSites()), new HashSet<>(sites));
            assertEquals(duelists.getSites().size(), sites.size());
            first.add(sites.get(0).get("card"));
        }
        assertEquals(Set.of(duelists.byId("luke").getHome(), duelists.byId("vader").getHome()), first);
    }

    @Test
    public void everyDuelistHasSomethingToSay() {
        JSONObject duelists = LightsaberTableHost.loadLines().getJSONObject("duelists");
        for (Duelists.Entry duelist : Duelists.get().all())
            for (String event : EVENTS) {
                JSONArray lines = duelists.getJSONObject(duelist.getId()).getJSONArray(event);
                assertNotNull(duelist.getId() + " " + event, lines);
                assertFalse(duelist.getId() + " " + event, lines.isEmpty());
                for (Object line : lines)
                    assertFalse(duelist.getId() + " " + event, ((JSONObject) line).getString("say").isEmpty());
            }
    }

    @Test
    public void duelistsDoNotTalkAllTheTime() {
        LightsaberTableHost host = new LightsaberTableHost(new Random(5), LightsaberTableHost.loadLines());
        String first = EVENTS[0], other = EVENTS[1];
        assertNotNull("always at the start", host.lineFor("vader", first, 0));
        int said = 0;
        for (int exchange = 1; exchange <= 400; exchange++)
            if (host.lineFor("vader", other, exchange) != null) {
                said++;
                assertNull("one line an exchange", host.lineFor("vader", other, exchange));
                assertNotNull("but always when it is over", host.lineFor("vader", "win", exchange));
            }
        assertTrue("about every second time: " + said, said > 150 && said < 250);
        assertNull("nothing written for it", host.lineFor("vader", "win-by-a-nose", 500));
        assertNull("no lines at all", new LightsaberTableHost(new Random(), JSON.parseObject("{}")).lineFor("ben", "win", 1));
    }

    private static Set<String> round(String kind, String winner, String winning, String loser, String losing, String player) {
        Set<String> ids = new TreeSet<>();
        for (EarnedAchievement earned : LightsaberAwards.round(kind, winner, winning, loser, losing)) {
            assertNotNull(earned.achievementId(), AchievementCatalog.name(earned.achievementId()));
            assertTrue(earned.achievementId(), AchievementCatalog.ids().contains(earned.achievementId()));
            if (earned.playerId().equals(player))
                ids.add(earned.achievementId());
        }
        return ids;
    }

    @Test
    public void aRoundGivesWhatADuelOrLightsaberCombatGives() {
        assertEquals(Set.of("higher-total"), round("combat", "Me", "Luke Skywalker, Jedi Knight", "~Lord_Vader", "Lord Vader", "Me"));
        assertEquals(Set.of("lowest-total", "no-match-for-a-sith"), round("combat", "~Darth_Maul", "Darth Maul", "Me", "Qui-Gon Jinn", "Me"));
        assertEquals(Set.of("full-of-surprises", "only-a-master-of-evil"), round("duel", "Me", "Ben Kenobi", "~Lord_Vader", "Lord Vader", "Me"));
        assertEquals(Set.of("now-i-am-the-master"), round("duel", "Me", "Lord Vader", "~Ben_Kenobi", "Ben Kenobi", "Me"));
        assertEquals(Set.of("obi-wan-has-taught-you-well"), round("duel", "~Mace_Windu", "Mace Windu, Jedi Master", "Me", "Lord Vader", "Me"));
        assertEquals("a strike is neither", Set.of(), round("strike", "Me", "Darth Maul", "~Mace_Windu", "Mace Windu, Jedi Master", "Me"));
    }

    @Test
    public void theHostGivesEachRoundOnce() {
        Duelists duelists = Duelists.get();
        LightsaberTableHost host = new LightsaberTableHost();
        List<String> given = new java.util.ArrayList<>();
        host.setAwards(earned -> given.add(earned.playerId() + " " + earned.achievementId()));
        LightsaberTable table = new LightsaberTable(duelists.byId("luke").atTable("Player", false),
                duelists.byId("vader").atTable("~Lord_Vader", true), LightsaberTable.FULL_MATCH, 9, host);
        SwccgGame game = Mockito.mock(SwccgGame.class, Mockito.RETURNS_DEEP_STUBS);
        table.event(game, "attack", table.getDuelist("Player")).with("kind", "combat");
        table.event(game, "score", table.getDuelist("Player"));
        host.onDuelEvent(null, table, "hit", "Player");
        host.onDuelEvent(null, table, "gotHit", "Player");
        assertEquals(List.of("Player higher-total", "~Lord_Vader lowest-total"), given);
    }

    @Test
    public void onlyThePersonEarnsAndOnlyForTheFight() {
        Duelists duelists = Duelists.get();
        LightsaberTable table = new LightsaberTable(duelists.byId("luke").atTable("Player", false),
                duelists.byId("vader").atTable("~Lord_Vader", true), LightsaberTable.FULL_MATCH, 9, null);
        assertTrue(LightsaberAwards.atLightsaberTable(table, "Player", LightsaberAwards.HIGHER));
        assertTrue(LightsaberAwards.atLightsaberTable(table, "Player", "full-of-surprises"));
        assertFalse(LightsaberAwards.atLightsaberTable(table, "Player", LightsaberAwards.DIFFERENCE_IS_5));
        assertFalse(LightsaberAwards.atLightsaberTable(table, "Player", "the-house"));
        assertFalse(LightsaberAwards.atLightsaberTable(table, "~Lord_Vader", LightsaberAwards.HIGHER));
        assertTrue("a normal game gives everything", LightsaberAwards.atLightsaberTable(null, "~Lord_Vader", LightsaberAwards.DIFFERENCE_IS_5));
    }
}
