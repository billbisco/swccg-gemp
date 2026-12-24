package com.gempukku.swccgo.game;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The names of the bots at a table (docs/multiplayer-bots.md, #25). The first bot of a kind has the plain name it
 * always had ("~OzzelBot"); more of the same kind in one game are numbered ("~OzzelBot 2", "~OzzelBot 3"). Anything
 * that wants to know what kind of bot a player is asks here instead of comparing names.
 */
public final class BotIds {
    public static final String BEGINNER = "BEGINNER";
    public static final String ADVANCED = "ADVANCED";
    public static final String RANDO = "RANDO";

    private static final Pattern NUMBERED = Pattern.compile("(.+) ([2-9]|[1-9]\\d+)");
    private static final List<String> SKILLS = Collections.unmodifiableList(Arrays.asList(BEGINNER, ADVANCED, RANDO));

    private BotIds() {
    }

    /** The skills a hall bot can have, weakest first. */
    public static List<String> skills() {
        return SKILLS;
    }

    /** The skill as this class writes it; anything unknown or empty is a beginner. */
    public static String normalizeSkill(String skill) {
        String normalized = skill == null ? "" : skill.trim().toUpperCase(Locale.ROOT);
        return SKILLS.contains(normalized) ? normalized : BEGINNER;
    }

    /** The plain name of the bot with this skill. */
    public static String baseIdForSkill(String skill) {
        switch (normalizeSkill(skill)) {
            case ADVANCED: return Player.AI_ADVANCED_ID;
            case RANDO: return Player.AI_ELITE_ID;
            default: return Player.AI_BEGINNER_ID;
        }
    }

    /**
     * A name for one more bot of this skill at a table.
     * @param taken the players already at the table (people and bots), or null
     */
    public static String nextId(String skill, Collection<String> taken) {
        String base = baseIdForSkill(skill);
        String id = base;
        for (int number = 2; taken != null && taken.contains(id); number++)
            id = Player.numberedBot(base, number);
        return id;
    }

    /** The plain name behind a bot's name ("~OzzelBot 2" is "~OzzelBot"). Any other name is returned as it is. */
    public static String baseId(String playerId) {
        if (!Player.isBot(playerId))
            return playerId;
        Matcher matcher = NUMBERED.matcher(playerId);
        return matcher.matches() ? matcher.group(1) : playerId;
    }

    /** The skill of a hall bot, or null when the player is a person or some other bot (a sabacc dealer). */
    public static String skillOf(String playerId) {
        String base = baseId(playerId);
        for (String skill : SKILLS)
            if (baseIdForSkill(skill).equals(base))
                return skill;
        return null;
    }
}
