package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.CardNotFoundException;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.asking.KeptAsking;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.Map;

/**
 * Passing in advance (docs/passing.md) as the game page and My Account read and change it. Nothing here waits for the
 * game: the settings have no lock in common with the answers being worked out.
 */
final class PassingRequests {
    private final KeptAsking _kept;
    private final SwccgCardBlueprintLibrary _library;

    /** @param kept null when nothing can be stored */
    PassingRequests(KeptAsking kept, SwccgCardBlueprintLibrary library) {
        _kept = kept;
        _library = library;
    }

    /**
     * Changes the settings of one seat.
     * @param account the player's account, or null for a guest
     */
    void change(SwccgGameMediator game, String seat, Integer account, String what, String card, String value, boolean keep) throws HttpProcessingException {
        AskingSettings asking = game.getPassing(seat);
        if (what == null || value == null)
            throw new HttpProcessingException(400);
        switch (what) {
            case "preset" -> {
                AskingSettings.Preset preset = need(AskingSettings.Preset.class, value);
                asking.setPreset(preset);
                if (keep && account != null && _kept != null)
                    _kept.keepPreset(account, game.getSeatCount() > 2, preset);
            }
            case "card" -> {
                String id = card(card);
                AskingSettings.Mark mark = "NONE".equals(value) ? null : need(AskingSettings.Mark.class, value);
                if (mark != null && !asking.getMarks().containsKey(id) && asking.getMarks().size() >= KeptAsking.MOST_CARDS)
                    throw new HttpProcessingException(400);
                asking.setMark(id, mark);
                if (account != null && _kept != null)
                    _kept.keepCard(account, id, keep ? mark : null);
            }
            case "until" -> asking.setUntil(need(AskingSettings.Until.class, value));
            case "next" -> {
                if (!"true".equals(value) && !"false".equals(value))
                    throw new HttpProcessingException(400);
                asking.setNext("true".equals(value));
            }
            default -> throw new HttpProcessingException(400);
        }
        game.tellPassing(seat);
    }

    /** Everything the page shows about it, as JSON. */
    String state(SwccgGameMediator game, String seat, Integer account) {
        AskingSettings asking = game.getPassing(seat);
        KeptAsking.Kept kept = account == null || _kept == null ? null : _kept.load(account);
        JsonObject state = new JsonObject();
        state.addProperty("preset", asking.getPreset().name());
        state.addProperty("until", asking.getUntil().name());
        state.addProperty("next", asking.isNext());
        state.addProperty("kept", kept != null);
        JsonArray cards = new JsonArray();
        for (Map.Entry<String, AskingSettings.Mark> mark : asking.getMarks().entrySet()) {
            JsonObject card = marked(mark.getKey(), mark.getValue());
            card.addProperty("kept", kept != null && kept.cards().get(mark.getKey()) == mark.getValue());
            cards.add(card);
        }
        state.add("cards", cards);
        state.addProperty("passedCount", asking.getPassedCount());
        JsonArray passes = new JsonArray();
        for (AskingSettings.Passed passed : asking.getPassed()) {
            JsonObject pass = new JsonObject();
            pass.addProperty("what", plain(passed.what()));
            JsonArray could = new JsonArray();
            for (AskingSettings.Option option : passed.could()) {
                JsonObject card = new JsonObject();
                card.addProperty("card", option.blueprintId());
                card.addProperty("title", plain(option.title()));
                could.add(card);
            }
            pass.add("could", could);
            passes.add(pass);
        }
        state.add("passed", passes);
        return state.toString();
    }

    /** Changes what an account keeps for later games, from My Account. */
    void changeKept(Player player, String what, String card, String value) throws HttpProcessingException {
        boolean stored;
        if ("two".equals(what) || "more".equals(what))
            stored = _kept != null && _kept.keepPreset(player.getId(), "more".equals(what), need(AskingSettings.Preset.class, value));
        else if ("card".equals(what))
            stored = _kept != null && _kept.keepCard(player.getId(), card(card), "NONE".equals(value) ? null : need(AskingSettings.Mark.class, value));
        else
            throw new HttpProcessingException(400);
        if (!stored)
            throw new HttpProcessingException(503);
    }

    /** What an account keeps: {"kept", "two", "more", "cards": [{"card", "title", "value"}]}. */
    String kept(Player player) {
        KeptAsking.Kept kept = _kept == null ? null : _kept.load(player.getId());
        JsonObject state = new JsonObject();
        state.addProperty("kept", kept != null);
        for (boolean more : new boolean[]{false, true})
            state.addProperty(more ? "more" : "two", (kept == null ? KeptAsking.usual(more) : kept.preset(more)).name());
        JsonArray cards = new JsonArray();
        if (kept != null)
            kept.cards().forEach((id, mark) -> cards.add(marked(id, mark)));
        state.add("cards", cards);
        return state.toString();
    }

    private JsonObject marked(String id, AskingSettings.Mark mark) {
        JsonObject card = new JsonObject();
        card.addProperty("card", id);
        card.addProperty("title", title(id));
        card.addProperty("value", mark.name());
        return card;
    }

    private String title(String id) {
        try {
            SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(id);
            return blueprint == null ? id : blueprint.getTitle();
        } catch (CardNotFoundException | RuntimeException exp) {
            return id;
        }
    }

    /** The words of a question without its card links. */
    static String plain(String html) {
        if (html == null)
            return "";
        return html.replaceAll("<[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&nbsp;", " ").replace("&amp;", "&").replaceAll("\\s+", " ").trim();
    }

    /** A card that exists, without the marks of its foil. */
    private String card(String id) throws HttpProcessingException {
        if (id == null || !id.matches("[0-9]{1,5}_[0-9A-Za-z]{1,12}[*^]{0,2}"))
            throw new HttpProcessingException(400);
        String plain = _library.stripBlueprintModifiers(id);
        try {
            if (_library.getSwccgoCardBlueprint(plain) != null)
                return plain;
        } catch (CardNotFoundException | RuntimeException exp) {
            // refused below
        }
        throw new HttpProcessingException(400);
    }

    private static <T extends Enum<T>> T need(Class<T> type, String value) throws HttpProcessingException {
        T found = KeptAsking.parse(type, value);
        if (found == null)
            throw new HttpProcessingException(400);
        return found;
    }
}
