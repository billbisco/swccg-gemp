package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.OccupancyRewriter;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Assume;
import org.junit.Test;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertTrue;

/**
 * Whole games with bots and every deck of the hall's deck library, looking for card faults with more than two seats
 * (docs/multiplayer-bots.md). Does nothing without hunt.pass. Settings: hunt.pass (a number: the same pass deals the
 * same games), hunt.person (true: one seat is a {@link ScriptedPerson}), hunt.fights (true: the bots seek battles with
 * several players), hunt.modes (such as ffa3,2v2: every deck once in each, instead of the usual mix), hunt.decks (a pattern for
 * deck names or card numbers), hunt.maxMillis (for each game), hunt.podraces (true: Podraces in every deck),
 * hunt.special (true: Jawas, Brainiac, Beggar, U-3PO, Bluffs and insert cards in every deck), hunt.games (first-last, to play some of them again), hunt.report (the file to write).
 */
public class SeatsFaultHuntTests {
    record Deal(SeatPlan.Mode mode, List<SwccgDeck> decks, long seed) {
    }

    @Test
    public void everyDeckInWholeGames() throws Exception {
        //test1: every library deck plays 3 or more games in different modes; games end, and what must always be true is true
        Assume.assumeTrue("set hunt.pass", System.getProperty("hunt.pass") != null);
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        long pass = Long.getLong("hunt.pass");
        List<SwccgDeck> decks = library(library);
        // Part of the library: decks whose name fits the pattern, or that hold a card with such a number
        String wanted = System.getProperty("hunt.decks");
        if (wanted != null)
            decks.removeIf(deck -> !Pattern.compile(wanted).matcher(deck.getDeckName()).find() && deck.getCards().stream().noneMatch(card -> card.matches(wanted)));
        // Few decks of the library hold Boonta Eve Podrace: put it with the Podrace Arena and two Podracers in each
        if (Boolean.getBoolean("hunt.podraces"))
            for (SwccgDeck deck : decks)
                for (String card : deck.getSide(library) == Side.DARK ? new String[]{"11_94", "11_94", "11_79", "11_79", "11_97", "11_95"} : new String[]{"11_44", "11_44", "11_24", "11_24", "11_47", "11_47"})
                    deck.addCard(card);
        // The cards Bill ruled on (docs/multiplayer-special-cards.md), with sites on Tatooine for the Jawas
        if (Boolean.getBoolean("hunt.special"))
            for (SwccgDeck deck : decks)
                for (String card : (deck.getSide(library) == Side.DARK ? "1_290 1_290 1_291 2_150 2_150 1_182 1_182 12_108 12_108 6_135 1_219 1_219 2_107 2_107 4_114 4_114 1_208 1_208"
                        : "1_128 1_128 1_132 1_12 1_12 12_9 12_9 6_22 1_51 1_51 2_2 2_2 2_2 1_44 1_44 4_27 4_27 1_42 1_42").split(" "))
                    deck.addCard(card);
        System.out.println("[hunt] " + decks.size() + " decks");
        List<Deal> deals = deals(decks, pass, library, System.getProperty("hunt.modes"));
        String[] range = System.getProperty("hunt.games", "1-" + deals.size()).split("-");
        Path report = Paths.get(System.getProperty("hunt.report", "target/fault-hunt.txt"));
        int faults = 0;
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(report))) {
            out.println(deals.size() + " games in pass " + pass);
            for (int number = Integer.parseInt(range[0]); number <= Integer.parseInt(range[range.length - 1]); number++) {
                Deal deal = deals.get(number - 1);
                MultiSeatBotRunner.Config config = new MultiSeatBotRunner.Config();
                config.mode = deal.mode;
                config.seed = deal.seed;
                config.seatDecks = deal.decks;
                config.skills = List.of(BotIds.ADVANCED, BotIds.BEGINNER);
                config.personSeat = Boolean.getBoolean("hunt.person") ? number % deal.mode.getSeats() : -1;
                config.eager = Boolean.getBoolean("hunt.fights");
                config.maxDecisions = 40_000;
                config.maxMillis = Long.getLong("hunt.maxMillis", 180_000L);
                TableChecks[] checks = new TableChecks[1];
                config.watcher = new MultiSeatBotRunner.Watcher() {
                    private GameCommunicationChannel _page;

                    @Override
                    public void start(DefaultSwccgGame game) {
                        checks[0] = new TableChecks(game);
                        _page = new GameCommunicationChannel("watcher", 1) {
                            @Override
                            public void sendMessage(String message) {
                                super.sendMessage(message);
                                // Sent while the battle can still be asked about; the events are only read at the next question
                                if (message.endsWith(" ends"))
                                    checks[0].atBattleEnd();
                            }
                        };
                        game.addGameStateListener("watcher", _page);
                    }

                    @Override
                    public void atQuestion(String asked, AwaitingDecision decision) throws Exception {
                        for (GameEvent event : _page.consumeGameEvents())
                            checks[0].onEvent(event);
                        checks[0].atQuestion(asked, decision);
                    }

                    @Override
                    public void answered(String player, AwaitingDecision decision, String answer) {
                        checks[0].answered(player, decision, answer);
                    }
                };
                MultiSeatBotRunner.Result result = MultiSeatBotRunner.play(config, library, formats);
                List<String> names = new ArrayList<>();
                for (SwccgDeck deck : deal.decks)
                    names.add(deck.getDeckName());
                out.println("GAME " + number + " " + deal.mode.getId() + " seed " + deal.seed + ": " + result.stopped + ", round " + result.turns + ", "
                        + result.decisions + " decisions, " + result.millis + " ms, won by " + result.winner + ", refused " + result.invalidAnswers
                        + ", decks " + names + ", checked " + (checks[0] == null ? "nothing" : checks[0].getCounts()));
                Map<String, String> breaches = checks[0] == null ? Map.of() : checks[0].getBreaches();
                for (Map.Entry<String, String> breach : breaches.entrySet())
                    out.println("  BREACH " + breach.getKey() + " | " + breach.getValue());
                if (!result.firstInvalid.isEmpty())
                    out.println("  REFUSED " + result.firstInvalid);
                if (!result.finished)
                    out.println(MultiSeatBotBatchTests.report(result).indent(2));
                out.flush();
                if (!result.finished || !breaches.isEmpty() || result.invalidAnswers > 0)
                    faults++;
            }
        }
        System.out.println("[hunt] " + faults + " games with something to look at, see " + report.toAbsolutePath());
        if (Boolean.parseBoolean(System.getProperty("hunt.fail", "false")))
            assertTrue(faults + " games with faults", faults == 0);
    }

    /** The hall's library and the Jawa decks, as the database scripts have them. */
    static List<SwccgDeck> library(SwccgCardBlueprintLibrary library) throws Exception {
        List<SwccgDeck> decks = new ArrayList<>();
        Pattern line = Pattern.compile("'Librarian'\\),\\s*'((?:[^']|'')*)',\\s*'([^']*)'\\)");
        for (String file : new String[]{"sample_decks.sql", "utinni_sample_decks.sql"}) {
            Matcher deck = line.matcher(Files.readString(Path.of("..", "db-scripts", file), StandardCharsets.UTF_8));
            while (deck.find())
            {
                SwccgDeck built = DeckSerialization.buildDeckFromContents(deck.group(1).replace("''", "'"), deck.group(2), library);
                // the Jawa decks have some card numbers that were given to other cards since: play the cards they meant
                decks.add(file.startsWith("utinni") ? OccupancyRewriter.applyDeck(built, LocalDate.of(2000, 1, 1)) : built);
            }
        }
        assertTrue("decks: " + decks.size(), decks.size() > 50);
        return decks;
    }

    /** Every deck once in ffa3, once in 2 against 2 and once in ffa4; some also in ffa6. */
    static List<Deal> deals(List<SwccgDeck> decks, long pass, SwccgCardBlueprintLibrary library, String chosen) {
        Random random = new Random(pass);
        List<Deal> deals = new ArrayList<>();
        List<SeatPlan.Mode> modes = new ArrayList<>(List.of(SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO, SeatPlan.Mode.FREE_FOR_ALL_4, SeatPlan.Mode.FREE_FOR_ALL_6));
        if (chosen != null) {
            modes.clear();
            for (String id : chosen.split(","))
                for (SeatPlan.Mode mode : SeatPlan.Mode.values())
                    if (mode.getId().equals(id))
                        modes.add(mode);
        }
        for (SeatPlan.Mode mode : modes) {
            List<SwccgDeck> order = new ArrayList<>(decks);
            Collections.shuffle(order, random);
            if (mode.isTeams() || mode == SeatPlan.Mode.ONE_ON_ONE)
                order = bySide(order, library);
            if (chosen == null && mode == SeatPlan.Mode.FREE_FOR_ALL_6)
                order = order.subList(0, 30);
            for (int first = 0; first < order.size(); first += mode.getSeats()) {
                List<SwccgDeck> table = new ArrayList<>();
                for (int seat = 0; seat < mode.getSeats(); seat++)
                    table.add(order.get((first + seat) % order.size()));
                deals.add(new Deal(mode, table, 1000 * pass + deals.size() + 1));
            }
        }
        return deals;
    }

    /** Dark, Light, Dark, Light ...; the shorter side starts again. */
    private static List<SwccgDeck> bySide(List<SwccgDeck> decks, SwccgCardBlueprintLibrary library) {
        List<SwccgDeck> dark = new ArrayList<>(), light = new ArrayList<>(), mixed = new ArrayList<>();
        for (SwccgDeck deck : decks)
            (deck.getSide(library) == Side.DARK ? dark : light).add(deck);
        int pairs = Math.max(dark.size(), light.size());
        pairs += pairs % 2;
        for (int i = 0; i < pairs; i++) {
            mixed.add(dark.get(i % dark.size()));
            mixed.add(light.get(i % light.size()));
        }
        return mixed;
    }
}
