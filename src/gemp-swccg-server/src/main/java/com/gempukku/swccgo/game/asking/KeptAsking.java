package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.TreeMap;

/**
 * What a player keeps with the account about passing in advance (docs/passing.md): a preset for games for two, one for
 * bigger games, and the cards they are always or never asked about. It is in the table of the saved game settings,
 * player_game_settings, under the form "passing". When the database can't be used, games start with the usual presets.
 */
public final class KeptAsking {
    private static final Logger LOG = LogManager.getLogger(KeptAsking.class);
    private static final String FORM = "passing", PRESETS = "presets", CARDS = "cards";
    /** So that a row always fits its column. */
    public static final int MOST_CARDS = 500;

    /** @param two null when the player has not chosen; also {@code more} */
    public record Kept(AskingSettings.Preset two, AskingSettings.Preset more, Map<String, AskingSettings.Mark> cards) {
        static final Kept NOTHING = new Kept(null, null, Map.of());

        /** The preset a game starts with. */
        public AskingSettings.Preset preset(boolean moreThanTwo) {
            AskingSettings.Preset chosen = moreThanTwo ? more : two;
            return chosen != null ? chosen : usual(moreThanTwo);
        }
    }

    private final PlayerGameSettingsDAO _dao;
    private final PlayerDAO _players;

    /** @param dao null keeps nothing: every game starts with the usual presets */
    public KeptAsking(PlayerGameSettingsDAO dao, PlayerDAO players) {
        _dao = dao;
        _players = players;
    }

    /** What applies to somebody who has not chosen: asked every time in a game for two, as always. */
    public static AskingSettings.Preset usual(boolean moreThanTwo) {
        return moreThanTwo ? AskingSettings.Preset.CONCERNS_ME : AskingSettings.Preset.EVERY_TIME;
    }

    /** What an account keeps; null when it can't be read. */
    public Kept load(int playerId) {
        if (_dao == null)
            return null;
        try {
            Map<String, String> all = _dao.load(playerId);
            JsonObject presets = object(all.get(FORM + "|" + PRESETS)), cards = object(all.get(FORM + "|" + CARDS));
            Map<String, AskingSettings.Mark> marks = new TreeMap<>();
            for (Map.Entry<String, JsonElement> card : cards.entrySet()) {
                AskingSettings.Mark mark = value(AskingSettings.Mark.class, card.getValue());
                if (mark != null)
                    marks.put(card.getKey(), mark);
            }
            return new Kept(value(AskingSettings.Preset.class, presets.get("two")), value(AskingSettings.Preset.class, presets.get("more")), marks);
        } catch (RuntimeException exp) {
            LOG.warn("The passing settings of player " + playerId + " can't be read", exp);
            return null;
        }
    }

    /** @return false if it could not be stored */
    public synchronized boolean keepPreset(int playerId, boolean moreThanTwo, AskingSettings.Preset preset) {
        Kept kept = load(playerId);
        if (kept == null)
            return false;
        JsonObject presets = new JsonObject();
        AskingSettings.Preset two = moreThanTwo ? kept.two() : preset, more = moreThanTwo ? preset : kept.more();
        if (two != null)
            presets.addProperty("two", two.name());
        if (more != null)
            presets.addProperty("more", more.name());
        return save(playerId, PRESETS, presets);
    }

    /**
     * @param mark null forgets the card
     * @return false if it could not be stored
     */
    public synchronized boolean keepCard(int playerId, String blueprintId, AskingSettings.Mark mark) {
        Kept kept = load(playerId);
        if (kept == null)
            return false;
        if (kept.cards().get(blueprintId) == mark)
            return true;
        if (mark == null)
            kept.cards().remove(blueprintId);
        else if (kept.cards().size() >= MOST_CARDS && !kept.cards().containsKey(blueprintId))
            return false;
        else
            kept.cards().put(blueprintId, mark);
        JsonObject cards = new JsonObject();
        kept.cards().forEach((card, value) -> cards.addProperty(card, value.name()));
        return save(playerId, CARDS, cards);
    }

    private boolean save(int playerId, String what, JsonObject json) {
        try {
            _dao.save(playerId, FORM, what, json.toString());
            return true;
        } catch (RuntimeException exp) {
            LOG.warn("The passing settings of player " + playerId + " can't be stored", exp);
            return false;
        }
    }

    /** Gives everybody at the table of a new game their own settings. Bots are left alone. */
    public void startGame(SwccgGameMediator game) {
        for (SwccgGameParticipant participant : game.getPlayersPlaying()) {
            String name = participant.getPlayerId();
            if (Player.isBot(name))
                continue;
            Player player = null;
            try {
                player = _players == null ? null : _players.getPlayer(name);
            } catch (RuntimeException exp) {
                LOG.warn("The account of " + name + " can't be read", exp);
            }
            Kept kept = player == null ? null : load(player.getId());
            AskingSettings asking = game.getPassing(name);
            if (asking == null)
                continue;
            asking.setPreset((kept == null ? Kept.NOTHING : kept).preset(game.getSeatCount() > 2));
            if (kept != null)
                kept.cards().forEach(asking::setMark);
        }
    }

    private static JsonObject object(String json) {
        try {
            JsonElement element = json == null ? null : JsonParser.parseString(json);
            return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException damaged) {
            return new JsonObject(); // choosing again replaces it
        }
    }

    private static <T extends Enum<T>> T value(Class<T> type, JsonElement text) {
        return text == null || !text.isJsonPrimitive() ? null : parse(type, text.getAsString());
    }

    /** The value of this name, or null. */
    public static <T extends Enum<T>> T parse(Class<T> type, String name) {
        for (T value : type.getEnumConstants())
            if (value.name().equals(name))
                return value;
        return null;
    }
}
