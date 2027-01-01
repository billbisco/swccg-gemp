package com.gempukku.swccgo.game;

import com.gempukku.swccgo.collection.LargeCardPool;
import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.collection.TextStateCardPool;
import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.logic.GameUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the deck builder's card details show: the text GEMP plays for a card id, the formats that allow it, and the
 * card's other versions (docs/legacy-versions.md: text states, older Legacy versions; and the large cards).
 *
 * @param id       the id asked about, with its markers in their canonical order
 * @param title    the title on the card
 * @param version  which text this id has
 * @param errata   who issued errata for the card: "D" (Decipher), "P" (Players Committee), both or empty
 * @param texts    the game text, one part per side
 * @param formats  the formats whose deck check accepts this card
 * @param versions every version of the card, the current text first, then the older ones from new to old
 */
public record CardDetails(String id, String title, Version version, String errata, List<Text> texts,
                          List<Format> formats, List<Version> versions) {

    /** A part of the game text; the heading is null when the card has only one part. back: it stands on the back side. */
    public record Text(String heading, String text, boolean back) {
    }

    /** @param playedText the text the format plays instead of the one in the deck, or null */
    public record Format(String code, String name, String playedText) {
    }

    /**
     * @param kind        current, older or large
     * @param label       what players read, e.g. "Decipher errata 1"
     * @param code        the short label GEMP puts after the title, e.g. "D-E1"; empty if there is none
     * @param date        when the text was published (for the current text: the latest day it can have replaced the one
     *                    before it); null if unknown
     */
    public record Version(String id, String kind, String label, String code, LocalDate date, String source,
                          String title, boolean horizontal, String testingText, String backSideTestingText) {
    }

    private static final Pattern CARD_ID = Pattern.compile("\\d{1,4}_\\d{1,6}(ai)?(o[1-9]?|d)?[\\^*~]{0,3}");
    private static final Pattern ERRATA_LABEL = Pattern.compile("(D|PC)-E(\\d+)");

    /** Current card id, as the library loads it -> ids of its older texts. */
    private static final Map<SwccgCardBlueprintLibrary, Map<String, List<String>>> OLDER_TEXTS = new WeakHashMap<>();

    /**
     * @param formats the formats to check, in the order to list them
     * @param mayPlaytest whether the player may see the playtesting formats and the cards only they have
     * @return the details, or null if there is no such card for this player
     */
    public static CardDetails of(SwccgCardBlueprintLibrary library, Collection<SwccgFormat> formats, String blueprintId,
                                 boolean mayPlaytest) {
        if (blueprintId == null || !CARD_ID.matcher(blueprintId).matches())
            return null;
        String id = BlueprintModifiers.normalize(blueprintId);
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
        if (card == null || card.getCardCategory() == CardCategory.GAME_AID)
            return null;

        List<Format> legal = new ArrayList<>();
        boolean playtestOnly = false;
        for (SwccgFormat format : formats) {
            if (!allows(format, id))
                continue;
            if (format.isPlaytesting() && !mayPlaytest)
                playtestOnly = true;
            else
                legal.add(new Format(format.getCode(), format.getName(), playedText(library, format, id)));
        }
        if (playtestOnly && legal.isEmpty())
            return null;

        List<Version> versions = versionsOf(library, id);
        Version shown = versions.stream().filter(version -> version.id().equals(id)).findFirst()
                .orElseGet(() -> versions.get(0));
        return new CardDetails(id, GameUtils.getDisplayTitle(card), shown,
                ErrataCards.of(library).getIssuers(id, library), textsOf(library, id, card), legal, versions);
    }

    /**
     * The same for somebody without an account, as a link to a card shows it: without playtesting, and without a card whose current text no format allows yet.
     */
    public static CardDetails forVisitor(SwccgCardBlueprintLibrary library, Collection<SwccgFormat> formats, String blueprintId) {
        CardDetails details = of(library, formats, blueprintId, false);
        return details == null || details.formats().isEmpty() && details.version().kind().equals("current") ? null : details;
    }

    /** A card that only the story campaign's own games have. Outside them nobody is told of it. */
    public static boolean isCampaignCard(String blueprintId) {
        return blueprintId != null && blueprintId.startsWith(com.gempukku.swccgo.common.ExpansionSet.CAMPAIGN.getSetNumber() + "_");
    }

    /** As validating a deck does: the format may play another text of the card, and that one is checked. */
    public static boolean allows(SwccgFormat format, String id) {
        try {
            format.validateCard(format.resolveCardId(id), false);
            return true;
        } catch (DeckInvalidException notAllowed) {
            return false;
        }
    }

    private static String playedText(SwccgCardBlueprintLibrary library, SwccgFormat format, String id) {
        String played = library.stripBlueprintModifiers(format.resolveCardId(id));
        if (played.equals(library.stripBlueprintModifiers(id)))
            return null;
        // Another card entirely (a period format's id for a former Players Committee card) has no text of its own to name
        return ErrataCards.isOlderText(played) ? describe(library, played, "older").label() : null;
    }

    private static List<Text> textsOf(SwccgCardBlueprintLibrary library, String id, SwccgCardBlueprint card) {
        List<Text> texts = new ArrayList<>();
        SwccgCardBlueprint back = library.getSwccgoCardBlueprintBack(id);
        addTexts(texts, card, back != null ? GameUtils.getDisplayTitle(card) : null, false);
        if (back != null)
            addTexts(texts, back, GameUtils.getDisplayTitle(back), true);
        return texts;
    }

    private static void addTexts(List<Text> texts, SwccgCardBlueprint card, String side, boolean back) {
        String before = side == null ? "" : side + ", ";
        if (card.getCardCategory() == CardCategory.LOCATION) {
            addText(texts, before + "Dark Side", card.getLocationDarkSideGameText(), back);
            addText(texts, before + "Light Side", card.getLocationLightSideGameText(), back);
        } else
            addText(texts, side, card.getGameText(), back);
    }

    private static void addText(List<Text> texts, String heading, String text, boolean back) {
        if (text != null && !text.isBlank())
            texts.add(new Text(heading, text, back));
    }

    private static List<Version> versionsOf(SwccgCardBlueprintLibrary library, String id) {
        boolean older = ErrataCards.isOlderText(id);
        // The current card keeps the markers of the card looked at (foil, alternate image); large cards have a line of their own
        String currentId = older ? ErrataCards.getCurrentId(id, library) : id.replace(String.valueOf(BlueprintModifiers.LARGE), "");
        String bareCurrentId = library.stripBlueprintModifiers(currentId);
        String shownId = library.stripBlueprintModifiers(id);

        // A card printed twice (an alternate image, a card on two sheets) has the same text once per printing: the printing
        // looked at goes first, and a text already listed is left out
        List<String> olderIds = new ArrayList<>(olderTexts(library).getOrDefault(library.getBaseBlueprintId(bareCurrentId), List.of()));
        olderIds.sort(Comparator.comparing((String olderId) -> !olderId.equals(shownId))
                .thenComparing(olderId -> !ErrataCards.getCurrentId(olderId, library).equals(bareCurrentId))
                .thenComparing(olderId -> olderId.endsWith(LegacyVersion.ALTERNATE_IMAGE_SUFFIX)));
        List<Version> olderTexts = new ArrayList<>();
        Set<String> listed = new HashSet<>();
        for (String olderId : olderIds) {
            Version version = describe(library, olderId.equals(shownId) ? id : olderId, "older");
            if (listed.add(version.label() + "|" + version.date()))
                olderTexts.add(version);
        }
        olderTexts.sort(Comparator.comparing(Version::date, Comparator.nullsFirst(Comparator.reverseOrder()))
                .thenComparing(Version::code, Comparator.reverseOrder()));

        List<Version> versions = new ArrayList<>();
        versions.add(describe(library, currentId, "current", replacedLastText(library, olderTexts)));
        for (String largeId : LargeCardPool.ids()) {
            if (library.stripBlueprintModifiers(largeId).equals(bareCurrentId))
                versions.add(describe(library, largeId, "large"));
        }
        versions.addAll(olderTexts);
        return versions;
    }

    /** The day the last older text was replaced, or null if that is not known of every older text. */
    private static LocalDate replacedLastText(SwccgCardBlueprintLibrary library, List<Version> olderTexts) {
        LocalDate last = null;
        for (Version version : olderTexts) {
            SwccgCardBlueprint card = library.getSwccgoCardBlueprint(version.id());
            LocalDate replaced = card.getLegacyVersion() != null ? card.getLegacyVersion().supersededOn()
                    : card.getTextState() != null ? card.getTextState().supersededOn() : null;
            if (replaced == null)
                return null;
            if (last == null || replaced.isAfter(last))
                last = replaced;
        }
        return last;
    }

    private static Version describe(SwccgCardBlueprintLibrary library, String id, String kind) {
        return describe(library, id, kind, null);
    }

    private static Version describe(SwccgCardBlueprintLibrary library, String id, String kind, LocalDate date) {
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
        SwccgCardBlueprint back = library.getSwccgoCardBlueprintBack(id);
        String code = "", source = null, label;
        LegacyVersion version = card.getLegacyVersion();
        TextState state = card.getTextState();
        if (kind.equals("current"))
            label = "Current text";
        else if (kind.equals("large"))
            label = BlueprintModifiers.isFoil(id) ? "Large foil card" : "Large card";
        else if (version != null) {
            code = version.label();
            label = readable(code);
            date = version.printedOn();
            source = version.source();
        } else if (state != null) {
            code = state.label();
            label = readable(code);
            date = state.printedOn();
            source = state.source();
        } else
            // An alias line: it has the older picture and plays as the current card (15_1o)
            label = "Older picture, current text";
        return new Version(id, kind, label, code, date, source, GameUtils.getDisplayTitle(card), card.isHorizontal(),
                testingText(card), testingText(back));
    }

    private static String readable(String code) {
        Matcher errata = ERRATA_LABEL.matcher(code);
        if (errata.matches())
            return (errata.group(1).equals("D") ? "Decipher" : "Players Committee") + " errata " + errata.group(2);
        return code.isEmpty() || code.equals("Printed") ? "Original printing" : code;
    }

    private static String testingText(SwccgCardBlueprint card) {
        return card == null || card.getTestingText() == null ? null : GameUtils.convertTestingText(card.getTestingText());
    }

    private static Map<String, List<String>> olderTexts(SwccgCardBlueprintLibrary library) {
        synchronized (OLDER_TEXTS) {
            return OLDER_TEXTS.computeIfAbsent(library, CardDetails::readOlderTexts);
        }
    }

    private static Map<String, List<String>> readOlderTexts(SwccgCardBlueprintLibrary library) {
        Map<String, List<String>> result = new HashMap<>();
        for (List<String> ids : List.of(TextStateCardPool.implementedIds(library), LegacyCardPool.implementedVersionIds(library))) {
            for (String id : ids)
                result.computeIfAbsent(library.getBaseBlueprintId(ErrataCards.getCurrentId(id, library)), key -> new ArrayList<>()).add(id);
        }
        return result;
    }
}
