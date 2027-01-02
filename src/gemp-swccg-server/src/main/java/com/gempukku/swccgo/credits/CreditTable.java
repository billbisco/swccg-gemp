package com.gempukku.swccgo.credits;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Every amount of credits that the site gives or asks (#2001), read from resources/credits.json. docs/credits.md says
 * what each one is for. An amount that is missing or below zero stops the server at its start, not a payment later.
 */
public final class CreditTable {
    private static final class Holder {
        private static final CreditTable TABLE = load();
    }

    /** What a new account gets, once. */
    public final int newAccount;
    /** What the first visit to the Game Hall in a week gives. */
    public final int weekly;
    /** What a new league asks unless its director chooses something else. */
    public final int joinLeague;
    /** The Merchant's fee for a foil, on top of four copies of the card. */
    public final int foil;
    /** What the Merchant asks for a foil without any copies (#2003). */
    public final int foilStraight;
    /** How many looks a player can give to others in a day (#2003). */
    public final int giftsPerDay;
    /** What each player gets for a finished game between two people. */
    public final int game;
    /** For how many different opponents a week a player is paid. */
    public final int opponentsPerWeek;
    /** How many turns, both players' together, a game must have had. */
    public final int minTurns;
    // For finishing something for the first time
    public final int tutorial;
    public final int sabaccChapter;
    public final int sabaccCampaign;
    // These modes don't exist yet
    public final int holocronTournament;
    public final int holocronTournamentWon;
    public final int bossRushYear;

    private CreditTable(JSONObject json) {
        newAccount = amount(json, "newAccount");
        weekly = amount(json, "weekly");
        joinLeague = amount(json, "joinLeague");
        foil = amount(json, "foil");
        foilStraight = amount(json, "foilStraight");
        giftsPerDay = amount(json, "giftsPerDay");
        JSONObject games = part(json, "game");
        game = amount(games, "credits");
        opponentsPerWeek = amount(games, "opponentsPerWeek");
        minTurns = amount(games, "minTurns");
        JSONObject first = part(json, "firstTime");
        tutorial = amount(first, "tutorial");
        sabaccChapter = amount(first, "sabaccChapter");
        sabaccCampaign = amount(first, "sabaccCampaign");
        holocronTournament = amount(first, "holocronTournament");
        holocronTournamentWon = amount(first, "holocronTournamentWon");
        bossRushYear = amount(first, "bossRushYear");
    }

    public static CreditTable get() {
        return Holder.TABLE;
    }

    public static CreditTable parse(String json) {
        return new CreditTable(JSON.parseObject(json));
    }

    private static CreditTable load() {
        try (InputStream in = CreditTable.class.getResourceAsStream("/credits.json")) {
            if (in == null)
                throw new IllegalStateException("credits.json is missing");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException exp) {
            throw new IllegalStateException("credits.json can't be read", exp);
        }
    }

    private static JSONObject part(JSONObject json, String name) {
        JSONObject part = json.getJSONObject(name);
        if (part == null)
            throw new IllegalArgumentException("credits.json has no \"" + name + "\"");
        return part;
    }

    private static int amount(JSONObject json, String name) {
        Integer amount = json.getInteger(name);
        if (amount == null || amount < 0)
            throw new IllegalArgumentException("credits.json needs a number for \"" + name + "\"");
        return amount;
    }
}
