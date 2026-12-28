package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.HashSet;
import java.util.Set;

/**
 * Batch b36: Fresh From The Mon Calamari Yards, The Presence Doubles, and In Charge Of The Gamorreans.
 * Rows are in catalog-b36.json. Each row is earned at most once per player per game.
 */
public final class Batch36Module implements AchievementListener {
    static final String HOME_ONE = "fresh-from-the-mon-calamari-yards";
    static final String PRESENCE = "the-presence-doubles";
    static final String GAMORREANS = "in-charge-of-the-gamorreans";

    private final BattleAchievementWatcher.Earn _earn;
    private final Set<String> _given = new HashSet<>();

    public Batch36Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (!(result instanceof PlayCardResult played))
            return;
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null)
            return;
        String owner = card.getOwner();
        if (played.isDeployed() && Filters.Home_One.accepts(game, card)) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            if (location != null && Filters.Mon_Calamari_system.accepts(game, location))
                give(owner, HOME_ONE);
        }
        if (played.isDeployed() && Filters.character.accepts(game, card))
            checkGamorreans(game, owner);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (!"interrupt-played".equals(factId) || playerId == null || card == null)
            return;
        if (Filters.or(Filters.title(Title.Jedi_Presence), Filters.title(Title.Dark_Jedi_Presence)).accepts(game, card))
            give(playerId, PRESENCE);
    }

    private void checkGamorreans(SwccgGame game, String player) {
        if (_given.contains(player + "#" + GAMORREANS))
            return;
        int count = Filters.countActive(game, null,
                Filters.and(Filters.your(player), Filters.character, Filters.Gamorrean));
        if (count >= 3)
            give(player, GAMORREANS);
    }

    private void give(String player, String achievementId) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, null);
    }
}
