package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In Force, from one player's participating cards in one battle.
 * expendable and eject are omitted. A forfeit can satisfy attrition and battle damage together,
 * and BattleState only stores the attrition total. No result records that a character was lost to attrition.
 * no-ability and they-had-none are omitted. Participating cards are saved when the battle result is
 * determined, but their ability total is not. getTotalAbilityAtLocation is not that total.
 */
public final class AttritionAbilityAwards {
    public static final String IN_FORCE = "in-force";

    private AttritionAbilityAwards() {
    }

    /**
     * One participating card's title and unique flag.
     * {@code unique} is true only for {@code Uniqueness.UNIQUE}. Null, restricted, and diamond are not unique.
     */
    public record ParticipatingCard(String title, boolean unique) {
    }

    public static List<EarnedAchievement> inForce(String player, List<ParticipatingCard> participating) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player == null || participating == null)
            return awards;
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ParticipatingCard card : participating) {
            if (card == null || card.unique() || card.title() == null || card.title().isBlank())
                continue;
            Integer count = counts.get(card.title());
            counts.put(card.title(), count == null ? 1 : count + 1);
        }
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() >= 3)
                awards.add(new EarnedAchievement(player, IN_FORCE, entry.getKey()));
        }
        return awards;
    }
}
