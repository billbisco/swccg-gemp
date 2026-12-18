package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.List;

/**
 * Title checks for achievements. A combo card (for example Sense &amp; Recoil In Fear) has the whole name as its
 * title and each half in {@link PhysicalCard#getTitles()}; any card that does the thing counts, so an achievement
 * about one half asks for that half here instead of comparing the whole title.
 */
public final class AchievementTitles {

    private AchievementTitles() {
    }

    /** True when the card is titled {@code title}, including as one half of a combo card. */
    public static boolean hasTitle(PhysicalCard card, String title) {
        if (card == null || title == null)
            return false;
        if (title.equals(card.getTitle()))
            return true;
        List<String> titles = card.getTitles();
        return titles != null && titles.contains(title);
    }

    /**
     * The first of {@code wanted} that the card carries (whole title or a combo half), so a combo card reads as
     * the half an achievement is about; otherwise the card's own title. Null for a null card.
     */
    public static String titleFor(PhysicalCard card, String... wanted) {
        if (card == null)
            return null;
        for (String title : wanted) {
            if (hasTitle(card, title))
                return title;
        }
        return card.getTitle();
    }
}
