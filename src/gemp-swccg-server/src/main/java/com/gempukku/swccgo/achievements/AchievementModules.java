package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Achievement modules: one class per build batch (swccg-guild/work#1673), so batches built in parallel never edit
 * the same file. A module is {@code com.gempukku.swccgo.achievements.modules.BatchNNModule} (NN = 01..99), a public
 * class implementing {@link AchievementListener} with a public constructor taking a {@link BattleAchievementWatcher.Earn}.
 * Its catalog rows live in {@code /achievements/catalog-bNN.json}. Modules are found once per JVM; each game's
 * watcher gets fresh module instances, so per-game state in a module is safe.
 */
public final class AchievementModules {
    private static final String PATTERN = "com.gempukku.swccgo.achievements.modules.Batch%02dModule";
    private static final List<Constructor<? extends AchievementListener>> CONSTRUCTORS = find();

    private final List<AchievementListener> _modules;

    private AchievementModules(List<AchievementListener> modules) {
        _modules = modules;
    }

    static AchievementModules create(BattleAchievementWatcher.Earn earn) {
        List<AchievementListener> modules = new ArrayList<>(CONSTRUCTORS.size());
        for (Constructor<? extends AchievementListener> constructor : CONSTRUCTORS) {
            try {
                modules.add(constructor.newInstance(earn));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Achievement module " + constructor.getDeclaringClass().getName() + " could not start", e);
            }
        }
        return new AchievementModules(List.copyOf(modules));
    }

    /** The module classes found, in batch order (for tests). */
    public static List<String> moduleNames() {
        List<String> names = new ArrayList<>();
        for (Constructor<? extends AchievementListener> constructor : CONSTRUCTORS)
            names.add(constructor.getDeclaringClass().getName());
        return names;
    }

    @SuppressWarnings("unchecked")
    private static List<Constructor<? extends AchievementListener>> find() {
        List<Constructor<? extends AchievementListener>> found = new ArrayList<>();
        for (int i = 1; i <= 99; i++) {
            Class<?> type;
            try {
                type = Class.forName(String.format(PATTERN, i));
            } catch (ClassNotFoundException e) {
                continue;
            }
            if (!AchievementListener.class.isAssignableFrom(type))
                throw new IllegalStateException(type.getName() + " must implement AchievementListener");
            try {
                found.add((Constructor<? extends AchievementListener>) type.getConstructor(BattleAchievementWatcher.Earn.class));
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(type.getName() + " needs a public constructor taking BattleAchievementWatcher.Earn", e);
            }
        }
        return List.copyOf(found);
    }

    void onEffectResult(SwccgGame game, EffectResult result) {
        for (AchievementListener module : _modules)
            module.onEffectResult(game, result);
    }

    void onResponsesFinished(SwccgGame game, Collection<? extends EffectResult> results) {
        for (AchievementListener module : _modules)
            module.onResponsesFinished(game, results);
    }

    void onFact(SwccgGame game, String playerId, String factId) {
        for (AchievementListener module : _modules)
            module.onFact(game, playerId, factId);
    }

    void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        for (AchievementListener module : _modules)
            module.onCardFact(game, playerId, factId, card);
    }

    void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
        for (AchievementListener module : _modules)
            module.onGameFinished(game, winnerPlayerId, winReason);
    }
}
