package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.db.PublicDeckDAO.PublicDeck;
import com.gempukku.swccgo.decks.DeckFinder.Choice;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.decks.DeckFinder.Question;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** Finding a deck by what is known about it and by its cards. */
public class DeckFinderTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final String VADER = "1_168", LUKE = "1_19", TROOPER = "1_194", HUNT_DOWN = "7_297", SHIELD = "13_54";
    private static final Question ALL = new Question(null, null, null, null, null, null, null, null, null);
    private final PublicDeckDAO _public = mock(PublicDeckDAO.class);
    private final DeckDAO _decks = mock(DeckDAO.class);
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private long _now = 1_000_000_000;
    private DeckFinder _finder;

    private static long day(String date) {
        return Instant.parse(date + "T12:00:00Z").toEpochMilli();
    }

    private static PublicDeck tournament(String id, String player, String event, String format, String date, String contents, int wins) {
        return new PublicDeck(id, false, "Deck " + id, player, event, "Event " + event, format, day(date), contents, wins);
    }

    private static SwccgDeck saved(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, LIBRARY);
    }

    @Before
    public void setUp() {
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                tournament("t1", "Bill", "a", "open", "2024-12-31", VADER + "," + HUNT_DOWN + "," + TROOPER + "|" + SHIELD, 3),
                tournament("t2", "Leia", "a", "open", "2024-12-31", LUKE, 1),
                tournament("t3", "Bill", "b", "old", "2026-03-01", HUNT_DOWN + "," + TROOPER, 0),
                tournament("t4", "Han", "b", "old", "2026-03-01", "9999_1", 0)));
        PublicDeck game = new PublicDeck("g7d", true, "League deck", "Han", "lr1", "Season 1", "open", day("2025-05-02"), VADER + "|", null);
        when(_public.leagueDecks(anyInt())).thenReturn(List.of(game, new PublicDeck("g5d", true, "League deck", "Han", "lr1", "Season 1", "open", day("2025-04-02"), VADER + "|", null)));
        Player librarian = new Player(1, "Librarian", "x", "u", null, null, null, null);
        when(_players.getPlayer("Librarian")).thenReturn(librarian);
        when(_decks.getAllDecksForPlayer(librarian)).thenReturn(List.of(saved("Zebra", LUKE + "," + VADER), saved("a sample", TROOPER)));
        _finder = new DeckFinder(_public, _decks, _players, LIBRARY, code -> code.equals("old") ? "new" : code, () -> _now);
    }

    private static List<String> ids(DeckFinder.Answer answer) {
        return answer.decks().stream().map(Found::id).toList();
    }

    private List<String> find(Question question) {
        return ids(_finder.find(question, List.of(), deck -> false));
    }

    private static String choices(DeckFinder.Answer answer, String name) {
        List<String> all = new ArrayList<>();
        for (Choice choice : answer.choices().get(name))
            all.add(choice.label() + " " + choice.count());
        return String.join(", ", all);
    }

    @Test
    public void EachFilterAndTwoTogether() {
        //test1: everything, the latest first, the samples last by name; a deck without a known card is not there; a list played twice is there once
        assertEquals(List.of("t3", "g7d", "t1", "t2", "sample:a sample", "sample:Zebra"), find(ALL));
        assertEquals(List.of("t1", "t2"), find(new Question(null, 2024, null, null, null, null, null, null, null)));
        assertEquals(List.of("t3"), find(new Question(null, null, "b", null, null, null, null, null, null)));
        assertEquals(List.of("t3", "t1"), find(new Question(null, null, null, "Bill", null, null, null, null, null)));
        assertEquals(List.of("t2"), find(new Question(null, null, null, null, Side.LIGHT, null, null, null, null)));
        assertEquals(List.of("g7d"), find(new Question(DeckFinder.LEAGUE, null, null, null, null, null, null, null, null)));
        assertEquals(List.of("t3"), find(new Question(null, null, null, null, null, null, "new", null, null)));
        assertEquals(List.of("g7d"), find(new Question(null, null, null, null, null, null, null, null, "SEASON han")));
        assertEquals(List.of("t1"), find(new Question(null, 2024, null, "Bill", null, null, null, null, null)));
        assertEquals(List.of(), find(new Question(null, 2025, null, "Bill", null, null, null, null, null)));
        //test2: the Objective, by the title that the answer gave
        String objective = _finder.find(ALL, List.of(), deck -> false).choices().get("start").get(0).value();
        assertEquals(List.of("t3", "t1"), find(new Question(null, null, null, null, null, objective, null, null, null)));
    }

    @Test
    public void ByCard() {
        //test1: a whole title is that card in any version; cards outside the deck count
        DeckFinder.Answer vader = _finder.find(new Question(null, null, null, null, null, null, null, "darth vader", null), List.of(), deck -> false);
        assertEquals(List.of("g7d", "t1", "sample:Zebra"), ids(vader));
        assertEquals(List.of(new Choice("Darth Vader", "Darth Vader", 3)), vader.cards());
        String shield = LIBRARY.getSwccgoCardBlueprint(SHIELD).getTitle();
        assertEquals(List.of("t1"), find(new Question(null, null, null, null, null, null, null, shield, null)));
        //test2: parts of a title find every card with them, and the answer says which
        DeckFinder.Answer parts = _finder.find(new Question(null, null, null, null, null, null, null, "sky luke", null), List.of(), deck -> false);
        assertEquals(List.of("t2", "sample:Zebra"), ids(parts));
        assertEquals("Luke Skywalker", parts.cards().get(0).label());
        assertEquals(List.of(), find(new Question(null, null, null, null, null, null, null, "no such card", null)));
        assertEquals(List.of("t1"), find(new Question(null, 2024, null, null, Side.DARK, null, null, "vader", null)));
    }

    @Test
    public void AListOffersWhatTheOthersLeave() {
        DeckFinder.Answer answer = _finder.find(new Question(null, 2024, null, "Bill", null, null, null, null, null), List.of(), deck -> false);
        assertEquals("the other years of this player", "2026 1, 2024 1", choices(answer, "year"));
        assertEquals("the other players of this year", "Bill 1, Leia 1", choices(answer, "player"));
        assertEquals("Event a 1", choices(answer, "event"));
        assertEquals("tournament 1", choices(answer, "kind"));
        assertEquals("Event b 1, Season 1 1, Event a 2", choices(_finder.find(ALL, List.of(), deck -> false), "event"));
    }

    @Test
    public void OwnDecksComeWithTheQuestionAndOnlyThen() {
        List<Found> own = _finder.own(List.of(saved("Mine", VADER), saved("My second", LUKE)), DeckFinder.MINE);
        assertEquals(List.of("mine:Mine", "g7d", "t1", "sample:Zebra"), ids(_finder.find(new Question(null, null, null, null, null, null, null, "Darth Vader", null), own, deck -> false)));
        assertNull(_finder.byId("mine:Mine"));
        assertFalse(find(ALL).contains("mine:Mine"));
        //test2: a deck that was not played in an event fits a format when it is legal there now
        assertEquals(List.of("mine:Mine", "t3"), ids(_finder.find(new Question(null, null, null, null, null, null, "new", null, null), own, deck -> deck.name().equals("Mine"))));
        assertEquals("Deck t1", _finder.byId("t1").name());
        assertNull(_finder.byId("t99"));
    }

    @Test
    public void WhatDecksWithTheSameObjectivePlayed() {
        String objective = _finder.byId("t1").start();
        List<Found> decks = _finder.startingWith(objective);
        assertEquals(2, decks.size());
        List<DeckFinder.Played> played = _finder.played(decks, 2);
        assertEquals(2, played.size());
        assertEquals(List.of(2, 2), played.stream().map(DeckFinder.Played::decks).toList());
        assertTrue(_finder.played(decks, 9).contains(new DeckFinder.Played("Darth Vader", VADER, 1)));
        assertEquals(List.of(), _finder.startingWith("Nothing"));
    }

    @Test
    public void TheDecksAreReadAgainAfterAWhileAndOneBadKindHidesNoOther() {
        find(ALL);
        _now += DeckFinder.KEEP_MILLIS;
        find(ALL);
        verify(_public, times(1)).tournamentDecks(anyInt());
        when(_public.leagueDecks(anyInt())).thenThrow(new RuntimeException("no such table"));
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(tournament("t9", "Bill", "c", null, "2026-12-01", LUKE, 0)));
        _now++;
        assertEquals(List.of("t9", "sample:a sample", "sample:Zebra"), find(ALL));
        verify(_decks, times(2)).getAllDecksForPlayer(any());
    }
}
