package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.HashSet;
import java.util.Set;

/**
 * Batch b35: "You have 3 or more [species] on table." Checked when one of that player's characters deploys.
 * Joh Yowza is already species Yuzzum, so he counts for whichever player has him, on either side of the Force.
 * Rows are in catalog-b35.json.
 */
public final class Batch35Module implements AchievementListener {
    static final String AMANIN = "amanin";
    static final String DEFEL = "defel";
    static final String ORTOLANS = "ortolans";
    static final String TALZ = "talz";
    static final String SULLUSTANS = "sullustans";
    static final String LOBELS = "lobels";
    static final String SIC_SIX = "sic-six";
    static final String YUZZUM = "yuzzum";
    static final String ABYSSINS = "abyssins";
    static final String AQUALISH = "aqualish";
    static final String CHADRA_FANS = "chadra-fans";
    static final String CHEVIN = "chevin";
    static final String ELOMS = "eloms";
    static final String FLORN_LAMPROIDS = "florn-lamproids";
    static final String ISHI_TIBS = "ishi-tibs";
    static final String SAURINS = "saurins";
    static final String SKRILLINGS = "skrillings";
    static final String TUSKEN_RAIDERS = "tusken-raiders";
    static final String WHIPHIDS = "whiphids";

    private static final Row[] ROWS = {
            new Row(AMANIN, Filters.species(Species.AMANIN)),
            new Row(DEFEL, Filters.species(Species.DEFEL)),
            new Row(ORTOLANS, Filters.species(Species.ORTOLAN)),
            new Row(TALZ, Filters.species(Species.TALZ)),
            new Row(SULLUSTANS, Filters.species(Species.SULLUSTAN)),
            new Row(LOBELS, Filters.species(Species.LOBEL)),
            new Row(SIC_SIX, Filters.species(Species.SICSIX)),
            new Row(YUZZUM, Filters.species(Species.YUZZUM)),
            new Row(ABYSSINS, Filters.species(Species.ABYSSIN)),
            new Row(AQUALISH, Filters.species(Species.AQUALISH)),
            new Row(CHADRA_FANS, Filters.species(Species.CHADRAFAN)),
            new Row(CHEVIN, Filters.species(Species.CHEVIN)),
            new Row(ELOMS, Filters.species(Species.ELOM)),
            new Row(FLORN_LAMPROIDS, Filters.species(Species.FLORN_LAMPROID)),
            new Row(ISHI_TIBS, Filters.species(Species.ISHI_TIB)),
            new Row(SAURINS, Filters.species(Species.SAURIN)),
            new Row(SKRILLINGS, Filters.species(Species.SKRILLING)),
            new Row(TUSKEN_RAIDERS, Filters.species(Species.TUSKEN_RAIDER)),
            new Row(WHIPHIDS, Filters.species(Species.WHIPHID)),
    };

    private final BattleAchievementWatcher.Earn _earn;
    private final Set<String> _given = new HashSet<String>();

    public Batch35Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            PhysicalCard card = played.getPlayedCard();
            if (played.isDeployed() && card != null && card.getOwner() != null && Filters.character.accepts(game, card))
                checkBoard(game, card.getOwner());
        }
    }

    private void checkBoard(SwccgGame game, String player) {
        for (Row row : ROWS) {
            if (_given.contains(player + "#" + row.id))
                continue;
            int count = Filters.countActive(game, null,
                    Filters.and(Filters.your(player), Filters.character, row.filter));
            if (count >= 3)
                give(player, row.id);
        }
    }

    private void give(String player, String achievementId) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, null);
    }

    private static final class Row {
        private final String id;
        private final Filter filter;

        private Row(String id, Filter filter) {
            this.id = id;
            this.filter = filter;
        }
    }
}
