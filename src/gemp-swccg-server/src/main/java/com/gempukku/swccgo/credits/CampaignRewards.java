package com.gempukku.swccgo.credits;

import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.SabaccCampaignAwards;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestIdentity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The credits of the Sabacc Campaign (#2001): each chapter, the whole campaign, and its prologue, which is sabacc's
 * tutorial. Each is paid once per account, whatever happens to the campaign. A chapter goes by its place, as its
 * achievement does, so it can move or change its boss. A visitor gets nothing; once they have an account, the campaign
 * and the achievements that came with them say what is to be paid.
 */
public class CampaignRewards {
    /** Something the player finished, for the page to show once. Plain fields: it is saved with the campaign. */
    public static class News {
        /** "prologue", "chapter" or "campaign". */
        public String what;
        /** The chapter's number, from 1. */
        public int chapter;
        /** What was paid; 0 when it had been paid before. */
        public int credits;
        /** The name of the achievement that goes with it, or null. */
        public String achievement;
    }

    private static final String CAMPAIGN = "sabacc-campaign/", CHAPTER = CAMPAIGN + "chapter/", FINISHED = CAMPAIGN + "finished";
    private static final String SABACC = "sabacc";

    private final CreditRewards _credits;
    private final PlayerDAO _players;
    private final AchievementAwardDAO _awards;

    public CampaignRewards(CreditRewards credits, PlayerDAO players, AchievementAwardDAO awards) {
        _credits = credits;
        _players = players;
        _awards = awards;
    }

    /**
     * Pays what the player has finished and was not paid for yet.
     *
     * @param done     the places of the chapters finished in this campaign, from 0
     * @param chapters how many chapters there are; finishing the last one finishes the campaign
     * @return what was paid now
     */
    public List<News> payWhatIsDue(String playerName, Collection<Integer> done, int chapters) {
        List<News> news = new ArrayList<>();
        Player player = GuestIdentity.isGuestId(playerName) ? null : _players.getPlayer(playerName);
        if (player == null)
            return news;
        Set<String> paid = _credits.paid(playerName, CAMPAIGN);
        boolean prologuePaid = _credits.tutorialStillPays(playerName, SABACC) == 0;
        if (prologuePaid && paid.size() > chapters)
            return news;
        // An earlier campaign that was started over, or a visitor's, is still there in the achievements
        Set<String> owned = _awards.ownedAchievementIds(player.getId());
        if (!prologuePaid && owned.contains(SabaccCampaignAwards.FLEECED))
            add(news, prologue(playerName));
        Set<Integer> finished = new TreeSet<>(done);
        for (int i = 0; i < chapters; i++)
            if (owned.contains(SabaccCampaignAwards.forBoss(i, chapters)))
                finished.add(i);
        for (int i : finished)
            if (!paid.contains(CHAPTER + (i + 1)))
                add(news, chapter(playerName, i, chapters));
        if (chapters > 0 && finished.contains(chapters - 1) && !paid.contains(FINISHED))
            add(news, campaign(playerName));
        return news;
    }

    private static void add(List<News> news, News one) {
        if (one.credits > 0)
            news.add(one);
    }

    /** The prologue was played to its end. */
    public News prologue(String playerName) {
        return news("prologue", 0, _credits.finishedTutorial(playerName, SABACC, "Sabacc"), SabaccCampaignAwards.FLEECED);
    }

    /** The chapter at this place, from 0, is finished. */
    public News chapter(String playerName, int place, int chapters) {
        int credits = _credits.getTable().sabaccChapter;
        boolean paid = _credits.payOnce(playerName, CHAPTER + (place + 1), credits, "Sabacc Campaign, chapter " + (place + 1));
        return news("chapter", place + 1, paid ? credits : 0, SabaccCampaignAwards.forBoss(place, chapters));
    }

    /** The whole campaign is finished. */
    public News campaign(String playerName) {
        int credits = _credits.getTable().sabaccCampaign;
        boolean paid = _credits.payOnce(playerName, FINISHED, credits, "Finished the Sabacc Campaign");
        return news("campaign", 0, paid ? credits : 0, null);
    }

    private static News news(String what, int chapter, int credits, String achievement) {
        News news = new News();
        news.what = what;
        news.chapter = chapter;
        news.credits = credits;
        news.achievement = achievement == null ? null : AchievementCatalog.name(achievement);
        return news;
    }

    /** For the campaign's page: the amounts, and which of them this player had. */
    public Map<String, Object> describe(String playerName, int count) {
        CreditTable table = _credits.getTable();
        Set<String> paid = _credits.paid(playerName, CAMPAIGN);
        List<Integer> chapters = new ArrayList<>();
        for (String name : paid)
            if (name.startsWith(CHAPTER))
                chapters.add(Integer.parseInt(name.substring(CHAPTER.length())));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("chapter", table.sabaccChapter);
        body.put("campaign", table.sabaccCampaign);
        body.put("foil", table.foil);
        body.put("chapters", count);
        body.put("paidChapters", chapters);
        body.put("paidCampaign", paid.contains(FINISHED));
        body.put("visitor", GuestIdentity.isGuestId(playerName));
        return body;
    }
}
