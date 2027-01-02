package com.gempukku.swccgo.sabacc.campaign;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One player's Sabacc campaign (ticket 1802), saved as JSON after every change: the purse, which chapters are
 * open, who is beaten, each opponent's bank left, the story pages still to show, Lando's side this playthrough.
 * Plain fields so it reads and writes as JSON.
 */
public class CampaignState {
    public int version = 1;
    public boolean started;
    public boolean finished;
    /** True after a missed last-stand cheat, until the player catches it and finishes. */
    public boolean badEnding;
    public int purse;
    /** The furthest chapter open (its id). */
    public String chapter;
    public Set<String> openChapters = new LinkedHashSet<>();
    public Set<String> doneChapters = new LinkedHashSet<>();
    /** Opponents beaten, as "chapterId/dealerId". */
    public Set<String> beaten = new LinkedHashSet<>();
    /** Bank left per opponent ("chapterId/dealerId"); missing means a full bank. */
    public Map<String, Integer> bankLeft = new LinkedHashMap<>();
    /** Story pages to show next, in order. */
    public List<String> pending = new ArrayList<>();
    public Set<String> seen = new LinkedHashSet<>();
    /** The dealer Lando is this playthrough ("lando-light" or "lando-dark"), chosen when the campaign starts. */
    public String landoDealer;
    public int pityCount;
    /** True while the purse is under the pity line and the grant for this drop has been given. */
    public boolean pityGiven;
    public boolean brokeEver;
    /** The campaign table open now, if any. */
    public String activeGameId;
    public String activeOpponent;
    /**
     * The playable prologue (prologue.json): false while it is still to play, true once played or skipped. Null in a
     * campaign started before there was a prologue, which counts as done.
     */
    public Boolean prologueDone;
    /** The prologue item being played (an index into prologue.json's sequence). */
    public int prologueStep;
    /** True once the prologue has been played to its end (a skip doesn't count: Bill's "Fleeced" achievement). */
    public boolean prologueCompleted;
    /** The prologue table open now, if any. */
    public String prologueGameId;
    /** What was finished and is still to be shown with its credits (#2001). */
    public List<com.gempukku.swccgo.credits.CampaignRewards.News> rewards = new ArrayList<>();
    public long startedAt;
    public long updatedAt;

    /** True while the prologue is still to be played. */
    public boolean inPrologue() {
        return started && Boolean.FALSE.equals(prologueDone);
    }

    public static String key(String chapterId, String dealerId) {
        return chapterId + "/" + dealerId;
    }

    public String toJson() {
        return JSON.toJSONString(this);
    }

    public static CampaignState fromJson(String json) {
        if (json == null || json.isBlank())
            return new CampaignState();
        CampaignState state = JSON.parseObject(json, CampaignState.class);
        return state != null ? state : new CampaignState();
    }
}
