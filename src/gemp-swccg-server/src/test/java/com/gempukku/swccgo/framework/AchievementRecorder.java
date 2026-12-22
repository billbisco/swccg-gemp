package com.gempukku.swccgo.framework;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.game.SwccgGame;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Records every achievement the live watcher earns during a VirtualTableScenario game.
 * The game is played with real cards; this class only listens. It is the same watcher a hall game uses,
 * with the mediator swapped for a list.
 * <p>
 * Use: {@code var awards = AchievementRecorder.attach(scn);} before {@code scn.StartGame()} or right after it,
 * then play the moment and assert with {@link #AssertEarned}, {@link #AssertNotEarned} or {@link #Count}.
 */
public final class AchievementRecorder implements BattleAchievementWatcher.Earn {
    /** One earn as the watcher delivered it. */
    public record Earned(String playerId, String achievementId, String detail) {
    }

    private final List<Earned> _earned = new ArrayList<>();
    /** Earns delivered after the game had already finished. */
    private final List<Earned> _afterGameEnd = new ArrayList<>();
    private SwccgGame _game;

    private AchievementRecorder() {
    }

    /** Puts a fresh watcher on the scenario's game and returns the recorder behind it. */
    public static AchievementRecorder attach(VirtualTableScenario scn) {
        AchievementRecorder recorder = new AchievementRecorder();
        SwccgGame game = scn.game();
        recorder._game = game;
        game.setAchievementListener(new BattleAchievementWatcher(recorder));
        return recorder;
    }

    @Override
    public void earn(String playerId, String achievementId, String detail) {
        Earned earned = new Earned(playerId, achievementId, detail);
        _earned.add(earned);
        if (_game != null && _game.isFinished())
            _afterGameEnd.add(earned);
    }

    /**
     * Fails unless {@code playerId} earned {@code achievementId} exactly once, while the game was still running.
     * The live game shows the in-game notice at that moment, so an earn in the action that ends the game still pops
     * up (and is stored with the game's other earns).
     */
    public void AssertEarnedBeforeGameEnded(String playerId, String achievementId) {
        AssertEarned(playerId, achievementId);
        for (Earned e : _afterGameEnd) {
            if (e.playerId().equals(playerId) && e.achievementId().equals(achievementId))
                fail(playerId + " earned " + achievementId + " only after the game had ended");
        }
    }

    /** Every earn so far, in order. */
    public List<Earned> All() {
        return List.copyOf(_earned);
    }

    /** How many times {@code playerId} earned {@code achievementId} so far. */
    public int Count(String playerId, String achievementId) {
        int count = 0;
        for (Earned e : _earned) {
            if (e.playerId().equals(playerId) && e.achievementId().equals(achievementId))
                count++;
        }
        return count;
    }

    /** The detail text of the last time {@code playerId} earned {@code achievementId}. Fails if never earned. */
    public String Detail(String playerId, String achievementId) {
        String detail = null;
        for (Earned e : _earned) {
            if (e.playerId().equals(playerId) && e.achievementId().equals(achievementId))
                detail = e.detail();
        }
        if (detail == null && Count(playerId, achievementId) == 0)
            fail(playerId + " never earned " + achievementId + ". Earned: " + _earned);
        return detail;
    }

    /** Fails unless {@code playerId} earned {@code achievementId} exactly once. */
    public void AssertEarned(String playerId, String achievementId) {
        assertEquals(playerId + " should earn " + achievementId + " once. Earned: " + _earned,
                1, Count(playerId, achievementId));
    }

    /** Fails if {@code playerId} earned {@code achievementId} at all. */
    public void AssertNotEarned(String playerId, String achievementId) {
        assertEquals(playerId + " should not earn " + achievementId + ". Earned: " + _earned,
                0, Count(playerId, achievementId));
    }

    /** Fails if anyone earned {@code achievementId}. */
    public void AssertNobodyEarned(String achievementId) {
        for (Earned e : _earned)
            assertTrue("Nobody should earn " + achievementId + ". Earned: " + _earned, !e.achievementId().equals(achievementId));
    }
}
