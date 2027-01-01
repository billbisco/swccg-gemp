package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.decks.DeckFinder;
import com.gempukku.swccgo.events.EventPageService;
import com.gempukku.swccgo.game.CardDetails;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.FormatInfo;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.lrevent.EventPairing;
import com.gempukku.swccgo.lrevent.EventParticipant;
import com.gempukku.swccgo.lrevent.LongRunningEvent;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.service.PlayerNames;
import io.netty.handler.codec.http.QueryStringDecoder;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * What Discord, a forum or another site shows when somebody posts a link to a page of GEMP: a title, a line about it and, where there is one, a picture. The page
 * itself carries it in its head ({@link WebRequestHandler}), so every link that anybody copies works (docs/share-links.md).
 * <p>
 * It says only what the page says to a visitor who is not signed in. For anything else (no such id, a private event, a playtesting card) it says what kind of page
 * this is, and nothing about what was asked.
 */
class LinkPreviews {
    private static final Logger LOG = LogManager.getLogger(LinkPreviews.class);
    static final long KEEP_MILLIS = 60_000;
    private static final int KEPT = 500, LONGEST_VALUE = 200, LONGEST_TITLE = 120, LONGEST_TEXT = 300;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH), MONTH = DateTimeFormatter.ofPattern("MMM uuuu", Locale.ENGLISH);

    /** @param large the picture is what matters: a card */
    record Preview(String title, String text, String picture, String pictureText, boolean large) {
        Preview(String title, String text) {
            this(title, text, null, null, false);
        }
    }

    /** What each page says about itself, and which parts of its address say more. */
    private enum Page {
        DECK("decks.html", "Find a deck", "Star Wars CCG decklists: from tournaments since 1996, from games on GEMP, and sample decks.", "deck"),
        EVENT("event.html", "An event on GEMP", "Standings and games of a Star Wars CCG tournament or league.", "event", "player", "game"),
        LEAGUE("includes/league.html", "A league on GEMP", "Standings and games of a Star Wars CCG league.", "event", "player"),
        LEAGUE_GAME("includes/league-game.html", "A league game on GEMP", "A game of a Star Wars CCG league.", "pairing"),
        FORMAT("formats.html", "Formats on GEMP", "Which Star Wars CCG cards each format allows, and how a deck is built for it.", "format"),
        CARD("card.html", "A Star Wars CCG card", "The text of the card, its older versions, and the formats that allow it.", "card");

        final String file;
        final Preview neutral;
        final List<String> names;

        Page(String file, String title, String text, String... names) {
            this.file = file;
            this.neutral = new Preview(title, text);
            this.names = List.of(names);
        }
    }

    private static final Map<String, Page> PAGES = Arrays.stream(Page.values()).collect(Collectors.toMap(page -> page.file, page -> page));

    private record Kept(Preview preview, long until) {
    }

    private final DeckFinder _decks;
    private final EventPageService _events;
    private final LongRunningEventService _leagues;
    private final SwccgoFormatLibrary _formats;
    private final SwccgCardBlueprintLibrary _library;
    private final PlayerDAO _players;
    private final CardPictures _pictures;
    private final LongSupplier _clock;
    private final Map<List<String>, Kept> _kept = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<List<String>, Kept> eldest) {
            return size() > KEPT;
        }
    };

    /** Each part can be missing; then its pages say only what kind of page they are. */
    LinkPreviews(Map<Type, Object> context, DeckFinder decks, CardPictures pictures, LongSupplier clock) {
        _decks = decks;
        _events = (EventPageService) context.get(EventPageService.class);
        _leagues = (LongRunningEventService) context.get(LongRunningEventService.class);
        _formats = (SwccgoFormatLibrary) context.get(SwccgoFormatLibrary.class);
        _library = (SwccgCardBlueprintLibrary) context.get(SwccgCardBlueprintLibrary.class);
        _players = (PlayerDAO) context.get(PlayerDAO.class);
        _pictures = pictures;
        _clock = clock;
    }

    static boolean has(String file) {
        return PAGES.containsKey(file);
    }

    /** The page with its preview in the head. */
    String addTo(String html, String file, String address) {
        int head = html.indexOf("</head>");
        return head < 0 || !has(file) ? html : html.substring(0, head) + tags(preview(file, address)) + html.substring(head);
    }

    static String tags(Preview preview) {
        StringBuilder tags = new StringBuilder();
        tag(tags, "name", "description", preview.text());
        tag(tags, "property", "og:type", "website");
        tag(tags, "property", "og:site_name", "GEMP, Star Wars CCG online");
        tag(tags, "property", "og:title", preview.title());
        tag(tags, "property", "og:description", preview.text());
        if (preview.picture() != null) {
            tag(tags, "property", "og:image", preview.picture());
            tag(tags, "property", "og:image:alt", preview.pictureText());
        }
        tag(tags, "name", "twitter:card", preview.large() ? "summary_large_image" : "summary");
        return tags.toString();
    }

    private static void tag(StringBuilder tags, String kind, String name, String value) {
        tags.append("    <meta ").append(kind).append("=\"").append(name).append("\" content=\"").append(StringEscapeUtils.escapeHtml4(value)).append("\">\n");
    }

    Preview preview(String file, String address) {
        Page page = PAGES.get(file);
        List<String> asked = new ArrayList<>();
        try {
            Map<String, List<String>> query = new QueryStringDecoder(address).parameters();
            for (String name : page.names) {
                List<String> values = query.get(name);
                asked.add(values == null || values.get(0).isBlank() ? null : values.get(0));
            }
        } catch (IllegalArgumentException exp) {
            return page.neutral; // not an address
        }
        if (asked.get(0) == null || asked.stream().anyMatch(value -> value != null && value.length() > LONGEST_VALUE))
            return page.neutral;
        List<String> key = new ArrayList<>(asked);
        key.add(page.name());
        synchronized (_kept) {
            Kept known = _kept.get(key);
            if (known != null && known.until() > _clock.getAsLong())
                return known.preview();
        }
        Preview found = null;
        try {
            found = switch (page) {
                case DECK -> deck(asked.get(0));
                case EVENT -> asked.get(0).matches("lr\\d+") ? asked.get(2) != null ? leagueGame(asked.get(2)) : league(asked.get(0).substring(2), asked.get(1))
                        : event(asked.get(0), asked.get(1), asked.get(2));
                case LEAGUE -> league(asked.get(0), asked.get(1));
                case LEAGUE_GAME -> leagueGame(asked.get(0));
                case FORMAT -> format(asked.get(0));
                case CARD -> card(asked.get(0));
            };
        } catch (RuntimeException exp) {
            // The page is sent in any case
            LOG.warn("No preview for a link to " + page.file + ": " + exp);
        }
        Preview preview = found == null ? page.neutral
                : new Preview(shortened(found.title(), LONGEST_TITLE), shortened(found.text(), LONGEST_TEXT), found.picture(), shortened(found.pictureText(), LONGEST_TITLE), found.large());
        synchronized (_kept) {
            _kept.put(key, new Kept(preview, _clock.getAsLong() + KEEP_MILLIS));
        }
        return preview;
    }

    /** On one line, and not longer than this. */
    private static String shortened(String text, int most) {
        if (text == null)
            return null;
        String line = text.replaceAll("[\\s\\p{Cntrl}]+", " ").strip();
        if (line.length() <= most)
            return line;
        int end = line.lastIndexOf(' ', most - 1);
        end = end < most / 2 ? most - 1 : end;
        return line.substring(0, Character.isHighSurrogate(line.charAt(end - 1)) ? end - 1 : end) + "\u2026";
    }

    private static String joined(Object... parts) {
        return Stream.of(parts).filter(Objects::nonNull).map(Object::toString).filter(part -> !part.isBlank()).collect(Collectors.joining(" \u00b7 "));
    }

    private static String day(long millis) {
        return DAY.format(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC));
    }

    private static String count(int number, String one, String more) {
        return number + " " + (number == 1 ? one : more);
    }

    private static String side(Side side) {
        return side == Side.DARK ? "Dark Side" : side == Side.LIGHT ? "Light Side" : null;
    }

    // ---- a deck ----

    private Preview deck(String id) {
        DeckFinder.Found deck = _decks == null ? null : _decks.byId(id);
        if (deck == null || deck.kind().equals(DeckFinder.MINE))
            return null;
        SwccgFormat format = deck.format() == null || _formats == null ? null : _formats.getFormat(deck.format());
        String event = deck.event() == null ? null : deck.event() + (deck.stage() == null ? "" : ", " + deck.stage());
        String text = joined(deck.player() == null ? null : PlayerNames.forDisplay(deck.player()), event,
                deck.date() != null ? knownDate(deck.date()) : deck.time() > 0 ? day(deck.time()) : null,
                deck.formatName() != null ? deck.formatName() : format != null ? format.getName() : deck.format(), deck.finish() == null ? null : place(deck.finish()),
                deck.wins() == null || deck.wins() == 0 ? null : count(deck.wins(), "win", "wins"), deck.kind().equals(DeckFinder.SAMPLE) ? "Sample deck" : null, side(deck.side()),
                deck.start() == null || deck.start().equalsIgnoreCase(deck.name()) ? null : deck.start());
        String shown = cardThatStands(deck);
        return new Preview(deck.name(), text.isEmpty() ? "A Star Wars CCG deck" : text, shown == null ? null : picture(shown), shown == null ? null : _library.getSwccgoCardBlueprint(shown).getTitle(), false);
    }

    /** The card that says most about the deck: its Objective, else the location that it starts with, else its first location. {@code null} when its cards are not here. */
    private String cardThatStands(DeckFinder.Found deck) {
        if (deck.source().page() != null && !deck.source().ready() || _library == null)
            return null;
        SwccgDeck cards = deck.deck();
        if (cards == null)
            return null;
        String location = null;
        for (String id : cards.getCards()) {
            SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(id);
            if (card == null)
                continue;
            if (card.getCardCategory() == CardCategory.OBJECTIVE || card.getTitle() != null && card.getTitle().equals(deck.start()))
                return id;
            if (location == null && card.getCardCategory() == CardCategory.LOCATION)
                location = id;
        }
        return location;
    }

    /** "2001", "2001-07" or "2001-07-14", said as exactly as it is known. */
    private static String knownDate(String date) {
        return switch (date.length()) {
            case 10 -> DAY.format(LocalDate.parse(date));
            case 7 -> MONTH.format(LocalDate.parse(date + "-01"));
            default -> date;
        };
    }

    /** The wiki has "1", "2nd", "Top 8" and "5th-8th". */
    private static String place(String finish) {
        if (!finish.matches("\\d{1,4}"))
            return finish;
        int place = Integer.parseInt(finish), last = place % 10;
        boolean teen = place % 100 > 10 && place % 100 < 14;
        return place + (teen ? "th" : last == 1 ? "st" : last == 2 ? "nd" : last == 3 ? "rd" : "th") + " place";
    }

    // ---- a tournament or a league ----

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(Map<String, Object> page, String name) {
        return (List<Map<String, Object>>) page.get(name);
    }

    /** From the same answer that the page gets, so it can't say more. */
    private Preview event(String id, String player, String game) {
        Map<String, Object> page = _events == null ? null : _events.page(id);
        if (page == null)
            return null;
        String name = (String) page.get("name");
        List<Map<String, Object>> standings = rows(page, "standings");
        if (game != null)
            return rows(page, "games").stream().filter(row -> game.equals(row.get("id"))).findFirst().map(row -> game(row, name)).orElse(null);
        if (player != null)
            return standings.stream().filter(row -> player.equals(row.get("player"))).findFirst().map(row -> new Preview(player + " in " + name,
                    joined("Place " + row.get("standing") + " of " + standings.size(), count((Integer) row.get("won"), "win", "wins") + ", " + count((Integer) row.get("lost"), "loss", "losses"),
                            page.get("format")))).orElse(null);
        boolean over = Boolean.TRUE.equals(page.get("over"));
        String first = standings.stream().limit(3).map(row -> row.get("standing") + ". " + row.get("player")).collect(Collectors.joining(", "));
        return new Preview(name, joined(page.get("start") == null ? null : day((Long) page.get("start")), page.get("format"), count(standings.size(), "player", "players"),
                over ? "Finished" : null, rows(page, "games").isEmpty() ? null : first));
    }

    private static Preview game(Map<String, Object> game, String event) {
        String dark = (String) game.get("dark"), light = (String) game.get("light"), winner = (String) game.get("winner");
        String round = game.get("round") instanceof Integer number ? "Round " + number : (String) game.get("round");
        if (light == null)
            return new Preview(dark + ", " + event, joined(round, "No opponent this round"));
        return new Preview(dark + " and " + light + ", " + event, joined(round, winner == null ? null : winner + " won", game.get("why"), game.get("at") == null ? null : day((Long) game.get("at"))));
    }

    // ---- the Players Championship and the Challenger League ----

    private Preview league(String id, String player) {
        LongRunningEvent event = _leagues == null || !id.matches("\\d{1,9}") ? null : _leagues.event(Integer.parseInt(id));
        if (event == null)
            return null;
        if (player == null || player.equals("all"))
            return new Preview(event.name(), "Standings, all games and the schedule.");
        Player account = _players.getPlayer(player);
        // Only a name that is in this league is repeated
        return account == null || _leagues.seatOf(event.id(), account.getId()) == null ? null
                : new Preview(PlayerNames.forDisplay(account.getName()) + " in " + event.name(), "The games of this player, and the standings.");
    }

    private Preview leagueGame(String id) {
        EventPairing game = _leagues == null || !id.matches("\\d{1,9}") ? null : _leagues.pairing(Integer.parseInt(id));
        LongRunningEvent event = game == null ? null : _leagues.event(game.eventId());
        if (event == null)
            return null;
        SwccgFormat format = _formats == null ? null
                : _leagues.legs(event.id()).stream().filter(leg -> leg.id() == game.legId()).findFirst().map(leg -> _formats.getFormat(leg.formatCode())).orElse(null);
        String winner = game.winnerId() == null ? null : seat(event.id(), game.winnerId());
        return new Preview(seat(event.id(), game.playerA()) + " and " + seat(event.id(), game.playerB()) + ", " + event.name(),
                joined(format == null ? null : format.getName(), "Week of " + day(game.windowStart()), winner == null ? null : winner + " won"));
    }

    private String seat(int event, int seat) {
        EventParticipant one = _leagues.participants(event).stream().filter(participant -> participant.id() == seat).findFirst().orElse(null);
        Player account = one == null || one.playerId() == null ? null : _players.getPlayer(one.playerId().intValue());
        return account != null ? PlayerNames.forDisplay(account.getName()) : one != null && one.label() != null ? one.label() : "Seat " + seat;
    }

    // ---- a format ----

    private Preview format(String code) {
        SwccgFormat format = _formats == null ? null : _formats.getFormat(code);
        if (format == null || format.isPlaytesting())
            return null;
        FormatInfo info = _formats.getFormatInfo(format.getCode());
        return new Preview(format.getName() + ", a Star Wars CCG format", info == null || info.description() == null ? "Its sets, banned cards and rules." : info.description());
    }

    // ---- a card ----

    private Preview card(String id) {
        CardDetails card = _formats == null || _library == null ? null : CardDetails.forVisitor(_library, _formats.getAllFormats().values(), id);
        if (card == null)
            return null;
        SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(card.id());
        String text = card.texts().stream().map(part -> (part.heading() == null ? "" : part.heading() + ": ") + part.text()).collect(Collectors.joining(" "));
        String older = card.version().kind().equals("older") ? card.version().label() : null;
        return new Preview(card.title(), joined(side(blueprint.getSide()), blueprint.getCardCategory().getHumanReadable(), older, text), picture(card.id()), card.title(), true);
    }

    /** Of this version; one that only differs in how it looks has the picture of the card itself when it has none of its own. */
    private String picture(String id) {
        String picture = _pictures.of(id);
        return picture != null || !BlueprintModifiers.isModified(id) ? picture : _pictures.of(_library.stripBlueprintModifiers(id));
    }
}
