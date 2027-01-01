package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.CardItem;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.hall.HallGameTimer;
import com.gempukku.swccgo.logic.GameUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The Format Definitions page as data: what each format allows, and what the formats say about one card. Everything comes
 * from the format library; whether a card is legal is asked of the format itself ({@link SwccgFormat#validateCard}), the
 * same check a deck goes through.
 */
public final class FormatDefinitions {
    public static final int MAX_MATCHES = 12;
    private static final int MAX_NAMED_TEXTS = 8;
    private static final String PLAYTESTING_CARD = ExpansionSet.PLAYTESTING.getSetNumber() + "_";

    private final SwccgCardBlueprintLibrary _library;
    private final SwccgoFormatLibrary _formats;

    public FormatDefinitions(SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) {
        _library = library;
        _formats = formats;
    }

    /**
     * {@code {formats: [...], cards: {id: {...}}}}: every format with its lists of card ids, and each listed card once.
     *
     * @param mayPlaytest whether to include the playtesting formats and cards
     */
    public JsonObject all(boolean mayPlaytest) {
        JsonArray formats = new JsonArray();
        Set<String> listed = new LinkedHashSet<>();
        for (SwccgFormat format : _formats.getAllFormats().values())
            if (mayPlaytest || !format.isPlaytesting())
                formats.add(definition(format, listed, mayPlaytest));
        JsonObject cards = new JsonObject();
        for (String id : listed)
            cards.add(id, card(id));
        JsonObject result = new JsonObject();
        result.add("formats", formats);
        result.add("cards", cards);
        return result;
    }

    private JsonObject definition(SwccgFormat format, Set<String> listed, boolean mayPlaytest) {
        FormatInfo info = _formats.getFormatInfo(format.getCode());
        JsonObject json = new JsonObject();
        json.addProperty("code", format.getCode());
        json.addProperty("name", format.getName());
        json.addProperty("family", info.family());
        json.addProperty("description", info.description());
        json.addProperty("wiki", info.wiki());
        json.addProperty("tenets", format.getTenetsLink());
        json.addProperty("minDeckSize", format.getMinimumDeckSize());
        json.addProperty("maxDeckSize", format.getMaximumDeckSize());
        json.addProperty("gameTimer", HallGameTimer.DEFAULT.getBankMinutes());
        JsonArray sets = new JsonArray();
        format.getValidSets().stream().map(ExpansionSet::getSetFromNumber).filter(set -> set != null)
                .forEach(set -> sets.add(set.getHumanReadable()));
        json.add("sets", sets);
        JsonArray icons = new JsonArray();
        format.getBannedIcons().stream().map(Icon::getIconFromName).filter(icon -> icon != null)
                .forEach(icon -> icons.add(icon.getHumanReadable()));
        json.add("bannedIcons", icons);
        JsonArray rarities = new JsonArray();
        format.getBannedRarities().stream().map(Rarity::getRarityFromString).filter(rarity -> rarity != null)
                .forEach(rarity -> rarities.add(rarity.getHumanReadable()));
        json.add("bannedRarities", rarities);
        json.add("banned", cardIds(format.getBannedCards(), listed, mayPlaytest));
        json.add("restricted", cardIds(format.getRestrictedCards(), listed, mayPlaytest));
        json.add("alsoValid", cardIds(format.getValidCards(), listed, mayPlaytest));
        json.add("rules", array(rules(format)));
        json.add("texts", array(texts(format)));
        json.add("formerCodes", array(_formats.getRetiredCodes(format.getCode())));
        return json;
    }

    /** The rules that only some formats have, each as a sentence. Empty when nothing but the game's usual rules applies. */
    static List<String> rules(SwccgFormat format) {
        List<String> rules = new ArrayList<>();
        if (format.hasDownloadBattlegroundRule())
            rules.add("Once per game, may \u25BC a unique battleground not already on table.");
        if (format.hasJpSealedRule())
            rules.add("Any character of ability 1 who has a printed deploy number of 3 or greater is considered, for all purposes, to be ability 2.");
        if (format.allowsMultipleObjectives())
            rules.add("A deck may have more than one Objective.");
        if (format.supportsStartingCredits())
            rules.add("Players choose cards for their starting hand with " + format.getDefaultStartingCredits() + " starting credits, unless the table says otherwise.");
        if (format.hasLoreHeroicRule())
            rules.add("The few cards whose lore says \"heroic\" are Heroic.");
        if (format.hasPackRule())
            rules.add("Selective creatures with landspeed above 1 (Scurrier, Rock Wart) attack, and are attacked, as one pack.");
        return rules;
    }

    /** Which cards are played with another text than their current one. Empty when none are. */
    List<String> texts(SwccgFormat format) {
        List<String> texts = new ArrayList<>();
        if (!(format instanceof DefaultSwccgFormat defaults))
            return texts;
        if (defaults.allowsTextStates())
            texts.add("Older texts of a card may be played beside its current one.");
        Map<String, Integer> bySet = new TreeMap<>();
        List<String> names = new ArrayList<>();
        for (String id : defaults.getCardTextOverrides().keySet()) {
            bySet.merge(setName(id), 1, Integer::sum);
            names.add(GameUtils.getFullName(_library.getSwccgoCardBlueprint(id)));
        }
        if (names.size() > MAX_NAMED_TEXTS)
            bySet.forEach((set, count) -> texts.add(count + " cards of " + set + " have an older text."));
        else if (!names.isEmpty())
            texts.add("An older text is used for: " + String.join(", ", names) + ".");
        return texts;
    }

    /**
     * What a player should know before choosing a deck or a table, in a few short lines: only what is not so in every
     * format, and only what the format itself says.
     */
    public List<String> notes(SwccgFormat format) {
        List<String> notes = new ArrayList<>();
        int least = format.getMinimumDeckSize(), most = format.getMaximumDeckSize();
        if (least != 60 || most != 60)
            notes.add("Decks of " + (least == most ? least : least + " to " + most) + " cards.");
        long banned = format.getBannedCards().stream().filter(id -> !id.startsWith(PLAYTESTING_CARD) && _library.getSwccgoCardBlueprint(id) != null).count();
        if (banned > 0)
            notes.add(banned == 1 ? "1 card is banned." : banned + " cards are banned.");
        if (!format.getRestrictedCards().isEmpty())
            notes.add(format.getRestrictedCards().size() + " restricted: one copy in a deck.");
        List<String> icons = format.getBannedIcons().stream().map(Icon::getIconFromName).filter(icon -> icon != null).map(Icon::getHumanReadable).toList();
        if (!icons.isEmpty())
            notes.add("No cards with: " + String.join(", ", icons) + ".");
        List<String> rarities = format.getBannedRarities().stream().map(Rarity::getRarityFromString).filter(rarity -> rarity != null).map(Rarity::getHumanReadable).toList();
        if (!rarities.isEmpty())
            notes.add("No cards of these rarities: " + String.join(", ", rarities) + ".");
        notes.addAll(texts(format));
        notes.addAll(rules(format));
        return notes;
    }

    private static JsonArray array(List<String> texts) {
        JsonArray result = new JsonArray();
        texts.forEach(result::add);
        return result;
    }

    private JsonArray cardIds(List<String> ids, Set<String> listed, boolean mayPlaytest) {
        JsonArray result = new JsonArray();
        for (String id : ids) {
            if (_library.getSwccgoCardBlueprint(id) == null || (!mayPlaytest && id.startsWith(PLAYTESTING_CARD)))
                continue;
            result.add(id);
            listed.add(id);
        }
        return result;
    }

    private JsonObject card(String id) {
        SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(id);
        SwccgCardBlueprint back = _library.getSwccgoCardBlueprintBack(id);
        JsonObject json = new JsonObject();
        json.addProperty("name", GameUtils.getFullName(blueprint));
        if (blueprint.getSide() != null)
            json.addProperty("side", blueprint.getSide() == Side.DARK ? "dark" : "light");
        json.addProperty("set", setName(id));
        if (blueprint.isHorizontal())
            json.addProperty("horizontal", true);
        // a card without a picture is drawn from its text
        if (blueprint.getTestingText() != null)
            json.addProperty("testingText", GameUtils.convertTestingText(blueprint.getTestingText()));
        if (back != null && back.getTestingText() != null)
            json.addProperty("backSideTestingText", GameUtils.convertTestingText(back.getTestingText()));
        return json;
    }

    private static String setName(String id) {
        ExpansionSet set = ExpansionSet.getSetFromNumber(Integer.parseInt(id.substring(0, id.indexOf('_'))));
        return set == null ? "Set " + id.substring(0, id.indexOf('_')) : set.getHumanReadable();
    }

    /** The names of these cards, each with its ids; an older text of a card (docs/legacy-versions.md) is left out. */
    public Map<String, List<String>> names(Collection<? extends CardItem> cards) {
        Map<String, List<String>> names = new TreeMap<>();
        for (CardItem item : cards) {
            String id = item.getBlueprintId();
            SwccgCardBlueprint blueprint = id.matches("\\d+_\\d+") ? _library.getSwccgoCardBlueprint(id) : null;
            if (blueprint != null && blueprint.getTextState() == null && blueprint.getLegacyVersion() == null)
                names.computeIfAbsent(GameUtils.getFullName(blueprint), name -> new ArrayList<>()).add(id);
        }
        return names;
    }

    /** The names that have every typed word, or its beginning: exact names first, then those that begin with it. */
    public static List<String> search(Map<String, List<String>> names, String typed) {
        String wanted = fold(typed);
        if (wanted.length() < 2)
            return List.of();
        return names.keySet().stream()
                .filter(name -> List.of(wanted.split(" ")).stream().allMatch(word -> (" " + fold(name)).contains(" " + word)))
                .sorted(Comparator.comparingInt((String name) -> fold(name).equals(wanted) ? 0 : fold(name).startsWith(wanted) ? 1 : 2)
                        .thenComparing(Comparator.naturalOrder()))
                .limit(MAX_MATCHES).toList();
    }

    /** "Jabba's Pal\u00e1ce (V)" as "jabbas palace v" */
    static String fold(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD).replaceAll("[\\p{M}'\u2019]", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /**
     * What every format says about a card: {@code {name, cards: {id: {...}}, formats: [{code, status, reason, sets}]}}.
     * status: "allowed", "restricted" (allowed, on the restricted list), "banned", or "sets" (none of the sets that have it
     * are in the format). Several cards can have one name (each "(V)" of a character): sets says which of them are allowed.
     */
    public JsonObject verdicts(String name, List<String> ids, boolean mayPlaytest) {
        JsonObject result = new JsonObject();
        result.addProperty("name", name);
        JsonObject cards = new JsonObject();
        ids.forEach(id -> cards.add(id, card(id)));
        result.add("cards", cards);
        JsonArray formats = new JsonArray();
        for (SwccgFormat format : _formats.getAllFormats().values())
            if (mayPlaytest || !format.isPlaytesting())
                formats.add(verdict(format, ids));
        result.add("formats", formats);
        return result;
    }

    private JsonObject verdict(SwccgFormat format, List<String> ids) {
        Set<String> sets = new LinkedHashSet<>();
        boolean restricted = false;
        String reason = null;
        String status = "sets";
        for (String id : ids) {
            try {
                format.validateCard(format.resolveCardId(id), false);
                sets.add(setName(id));
                restricted |= format.getRestrictedCards().contains(_library.getBaseBlueprintId(id));
            } catch (DeckInvalidException refused) {
                // the span around the name says which check refused it: the set, or a ban of the card, icon or rarity
                boolean bySet = refused.getMessage().contains("validate-invalid-card-set");
                if (reason == null || (status.equals("sets") && !bySet)) {
                    reason = org.apache.commons.text.StringEscapeUtils.unescapeHtml4(refused.getMessage().replaceAll("<[^>]*>", ""));
                    status = bySet ? "sets" : "banned";
                }
            }
        }
        JsonObject json = new JsonObject();
        json.addProperty("code", format.getCode());
        json.addProperty("status", sets.isEmpty() ? status : restricted ? "restricted" : "allowed");
        if (sets.isEmpty()) {
            json.addProperty("reason", reason);
        } else if (ids.size() > 1) {
            JsonArray from = new JsonArray();
            sets.forEach(from::add);
            json.add("sets", from);
        }
        return json;
    }
}
