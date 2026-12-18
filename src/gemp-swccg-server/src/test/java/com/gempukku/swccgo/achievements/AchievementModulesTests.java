package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The batch module and catalog-file mechanism used to build achievements in parallel batches. */
public class AchievementModulesTests {
    @Test
    public void everyModuleIsABatchModuleAndCatalogIdsAreUnique() {
        for (String name : AchievementModules.moduleNames())
            assertTrue(name, name.matches("com\\.gempukku\\.swccgo\\.achievements\\.modules\\.Batch\\d\\dModule"));
        Set<String> ids = new HashSet<>();
        for (AchievementCatalog.Entry entry : AchievementCatalog.allEntries())
            assertTrue("duplicate id " + entry.id(), ids.add(entry.id()));
    }

    @Test
    public void aFailingModuleDoesNotStopLaterModules() {
        List<String> seen = new ArrayList<>();
        AchievementListener broken = new AchievementListener() {
            @Override
            public void onEffectResult(SwccgGame game, EffectResult result) {
                throw new IllegalStateException("broken module (expected in this test)");
            }

            @Override
            public void onFact(SwccgGame game, String playerId, String factId) {
                throw new IllegalStateException("broken module (expected in this test)");
            }

            @Override
            public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
                throw new IllegalStateException("broken module (expected in this test)");
            }

            @Override
            public void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
                throw new IllegalStateException("broken module (expected in this test)");
            }
        };
        AchievementListener working = new AchievementListener() {
            @Override
            public void onEffectResult(SwccgGame game, EffectResult result) {
                seen.add("result");
            }

            @Override
            public void onFact(SwccgGame game, String playerId, String factId) {
                seen.add("fact " + factId);
            }

            @Override
            public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
                seen.add("card fact " + factId);
            }

            @Override
            public void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
                seen.add("finished " + winnerPlayerId);
            }
        };
        long before = AchievementModules.failures();
        AchievementModules modules = AchievementModules.of(List.of(broken, working));
        modules.onEffectResult(null, null);
        modules.onFact(null, "p1", "a");
        modules.onCardFact(null, "p1", "b", null);
        modules.onGameFinished(null, "p2", "Life Force");
        assertEquals(List.of("result", "fact a", "card fact b", "finished p2"), seen);
        assertEquals(4, AchievementModules.failures() - before);
    }
}
