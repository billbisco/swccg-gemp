package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.achievements.GameAwards;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.CancelBattleResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.CaptureStarshipResult;
import com.gempukku.swccgo.logic.timing.results.EndOfTurnResult;
import com.gempukku.swccgo.logic.timing.results.ExcludedFromBattleResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.MovedUsingHyperspeedResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 18 (swccg-guild/work#1695): game results and play styles, from
 * achievement-tests/proposals/strategy-and-card-types.md section 2. Rows are in catalog-b18.json.
 * <p>
 * Game-result rows are awarded once, in {@link #onGameFinished}; any win counts, however it came (DESIGN.md,
 * "Concessions", Bill 15 Dec 2026), since no row's wording asks for a Life Force win. The other rows are earned at
 * most once per player per game. Everything here is a few counters per player; nothing scans the table except one
 * look for the winner's objective when the game ends.
 */
public final class Batch18Module implements AchievementListener {
    static final String NO_BATTLE = "a-jedi-craves-not-these-things";
    static final String AGGRESSIVE = "aggressive-negotiations";
    static final String FEINT = "feint";
    static final String UNBEATEN = "unbeaten";
    static final String NOT_A_SCRATCH = "not-a-scratch";
    static final String HIGH_GROUND = "i-have-the-high-ground";
    static final String UNDERESTIMATE = "you-underestimate-my-power";
    static final String MY_DESIGN = "according-to-my-design";
    static final String LACK_OF_VISION = "your-lack-of-vision";
    static final String STRIKES_BACK = "the-empire-strikes-back";
    static final String RETURN_OF_THE_JEDI = "return-of-the-jedi";
    static final String OVERCONFIDENCE = "your-overconfidence-is-your-weakness";
    static final String FORESEEN = "everything-is-proceeding-as-i-have-foreseen";
    static final String POINT_FIVE = "point-five-past-lightspeed";
    /** Retired by Bill 21 Dec 2026 (too easy to earn); no longer awarded. */
    static final String DOOMED = "were-doomed";
    static final String QUICKER = "quicker-easier-more-seductive";
    static final String BIGGER_FISH = "theres-always-a-bigger-fish";
    static final String LONG_TIME_AGO = "a-long-time-ago";
    static final String RUNNING_ON_EMPTY = "running-on-empty";
    static final String BLED_DRY = "bled-dry";
    static final String NO_MATCH = "no-match-for-a-good-blaster";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Battles started this game, per player. */
    private final Map<String, Integer> _battlesStarted = new HashMap<>();
    /** Players who lost a battle this game. */
    private final Set<String> _lostABattle = new HashSet<>();
    /** Players whose character, vehicle or starship was lost, forfeited, captured or placed out of play. */
    private final Set<String> _scratched = new HashSet<>();
    /** Largest Life Force deficit seen at the end of a turn, per player. */
    private final Map<String, Integer> _largestDeficit = new HashMap<>();
    /** Owners of objectives that flipped to their back side this game. */
    private final Set<String> _objectiveFlipped = new HashSet<>();
    /** Force lost to each player's Force drains this game (one LostForceResult per card lost). */
    private final Map<String, Integer> _drained = new HashMap<>();
    /** Players who played an Interrupt this game. */
    private final Set<String> _playedInterrupt = new HashSet<>();
    /** Players whose own card excluded, hid or moved cards out of the current battle. Cleared when a battle starts. */
    private final Set<String> _emptiedBattle = new HashSet<>();

    public Batch18Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof BattleInitiatedResult)
            onBattleStarted(result.getPerformingPlayerId());
        else if (result instanceof BattleResultDeterminedResult determined) {
            if (determined.getLoser() != null)
                _lostABattle.add(determined.getLoser());
        }
        else if (result instanceof CancelBattleResult canceled)
            onBattleCanceled(game, canceled);
        else if (result instanceof ExcludedFromBattleResult excluded) {
            if (game.getGameState().getBattleState() != null && excluded.getPerformingPlayerId() != null)
                _emptiedBattle.add(excluded.getPerformingPlayerId());
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(ended);
        else if (result instanceof EndOfTurnResult)
            onEndOfTurn(game.getGameState());
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof LostCardFromTableResult lost)
            scratch(lost.getCard());
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            scratch(forfeited.getCard());
        else if (result instanceof ForfeitedCardToUsedPileFromTableResult forfeited)
            scratch(forfeited.getCard());
        else if (result instanceof CaptureCharacterResult captured)
            scratch(captured.getCapturedCard());
        else if (result instanceof CaptureStarshipResult captured)
            scratch(captured.getCapturedCard());
        else if (result instanceof PlacedCardOutOfPlayFromTableResult placed)
            scratch(placed.getCard());
        if (result instanceof MovedResult moved && moved.isMoveComplete()) {
            onMoved(game, moved);
            if (moved instanceof MovedUsingHyperspeedResult hyperspeed)
                onHyperspeed(hyperspeed);
        }
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if ("interrupt-played".equals(factId)) {
            String player = playerId != null ? playerId : card != null ? card.getOwner() : null;
            if (player != null)
                _playedInterrupt.add(player);
        }
        else if ("objective-flipped".equals(factId) && card != null && card.getOwner() != null
                && card.getBlueprint().getCardCategory() == CardCategory.OBJECTIVE)
            _objectiveFlipped.add(card.getOwner());
    }

    @Override
    public void onGameFinished(SwccgGame game, String winner, String winReason) {
        if (winner == null || game.getGameState() == null)
            return;
        String loser = game.getOpponent(winner);
        if (loser == null || loser.equals(winner))
            return;
        GameState state = game.getGameState();

        if (_battlesStarted.getOrDefault(winner, 0) == 0)
            give(winner, NO_BATTLE, null);
        if (!_lostABattle.contains(winner))
            give(winner, UNBEATEN, null);
        if (!_scratched.contains(winner))
            give(winner, NOT_A_SCRATCH, null);
        if (!_playedInterrupt.contains(winner))
            give(winner, NO_MATCH, null);

        int lifeForce = GameAwards.lifeForce(state, winner);
        if (lifeForce >= 20) {
            give(winner, HIGH_GROUND, String.valueOf(lifeForce));
            give(loser, UNDERESTIMATE, String.valueOf(lifeForce));
        }
        if (lifeForce >= 30) {
            give(winner, MY_DESIGN, String.valueOf(lifeForce));
            give(loser, LACK_OF_VISION, String.valueOf(lifeForce));
        }

        int deficit = _largestDeficit.getOrDefault(winner, 0);
        if (deficit >= 10)
            give(winner, STRIKES_BACK, String.valueOf(deficit));
        if (deficit >= 20)
            give(winner, RETURN_OF_THE_JEDI, String.valueOf(deficit));

        if (_objectiveFlipped.contains(loser))
            give(winner, OVERCONFIDENCE, null);
        PhysicalCard objective = flippedObjective(state, winner);
        if (objective != null)
            give(winner, FORESEEN, objective.getTitle());

        int turn = state.getPlayersLatestTurnNumber(winner);
        if (turn >= 1 && turn <= 5) {
            give(winner, QUICKER, String.valueOf(turn));
            give(loser, BIGGER_FISH, String.valueOf(turn));
        }
        if (turn >= 15)
            give(winner, LONG_TIME_AGO, String.valueOf(turn));

        if (state.getReserveDeckSize(winner) == 0)
            give(winner, RUNNING_ON_EMPTY, null);
    }

    private void onBattleStarted(String player) {
        _emptiedBattle.clear();
        if (player == null)
            return;
        int count = _battlesStarted.merge(player, 1, Integer::sum);
        if (count >= 15)
            give(player, AGGRESSIVE, String.valueOf(count));
    }

    /** Feint, cancel half: the player who canceled the battle is the one who initiated it. Read before the battle state is cleared. */
    private void onBattleCanceled(SwccgGame game, CancelBattleResult canceled) {
        BattleState battle = game.getGameState().getBattleState();
        String player = canceled.getPerformingPlayerId();
        if (battle != null && player != null && player.equals(battle.getPlayerInitiatedBattle()))
            give(player, FEINT, canceled.canceledBy() == null ? null : canceled.canceledBy().getTitle());
    }

    /** Feint, early-end half: cards of the player who moves them away from the battle location during the battle. */
    private void onMoved(SwccgGame game, MovedResult moved) {
        BattleState battle = game.getGameState().getBattleState();
        if (battle == null || moved.getMovedFrom() == null || battle.getBattleLocation() == null
                || moved.getMovedFrom().getCardId() != battle.getBattleLocation().getCardId())
            return;
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card.getOwner() != null)
                _emptiedBattle.add(card.getOwner());
        }
    }

    /**
     * Feint, early-end half: the battle ended without being canceled and without reaching the damage segment, so a
     * side was left with no cards in it; the initiator earns it when their own card excluded, hid or moved cards out.
     */
    private void onBattleEnded(BattleEndedResult ended) {
        BattleState battle = ended.getBattleState();
        if (battle == null || battle.isCanceled() || battle.isReachedDamageSegment())
            return;
        String initiator = battle.getPlayerInitiatedBattle();
        if (initiator != null && _emptiedBattle.contains(initiator))
            give(initiator, FEINT, null);
    }

    /**
     * Point Five Past Lightspeed (changed by Bill 21 Dec 2026): a starship's hyperspeed move between systems 6 or more
     * parsecs apart. The distance is the one GEMP's own hyperspeed check uses: the difference of the two systems'
     * current parsec numbers ({@link PhysicalCard#getParsec()}, which follows a mobile system's moves). A mobile
     * system's own move reports no from/to systems and does not count. A 'react' by hyperspeed counts too.
     */
    private void onHyperspeed(MovedUsingHyperspeedResult moved) {
        PhysicalCard from = moved.getMovedFrom();
        PhysicalCard to = moved.getMovedTo();
        if (from == null || to == null)
            return;
        int parsecs = Math.abs(to.getParsec() - from.getParsec());
        if (parsecs < 6)
            return;
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card != null && card.getOwner() != null && card.getBlueprint().getCardCategory() == CardCategory.STARSHIP)
                give(card.getOwner(), POINT_FIVE, card.getTitle() + " (" + parsecs + " parsecs)");
        }
    }

    /** The Empire Strikes Back / Return Of The Jedi: one Life Force comparison per turn, from pile sizes. */
    private void onEndOfTurn(GameState state) {
        String dark = state.getDarkPlayer();
        String light = state.getLightPlayer();
        if (dark == null || light == null)
            return;
        int darkLife = GameAwards.lifeForce(state, dark);
        int lightLife = GameAwards.lifeForce(state, light);
        if (darkLife < lightLife)
            _largestDeficit.merge(dark, lightLife - darkLife, Math::max);
        else if (lightLife < darkLife)
            _largestDeficit.merge(light, darkLife - lightLife, Math::max);
    }

    private void onLostForce(SwccgGame game, LostForceResult lost) {
        String victim = lost.getPerformingPlayerId();
        if (!lost.isFromForceDrain() || victim == null)
            return;
        String drainer = game.getOpponent(victim);
        if (drainer == null || drainer.equals(victim))
            return;
        int total = _drained.merge(drainer, 1, Integer::sum);
        if (total >= 25)
            give(drainer, BLED_DRY, String.valueOf(total));
    }

    /** Not A Scratch: the owner's character, vehicle or starship left the table the hard way. */
    private void scratch(PhysicalCard card) {
        if (card == null || card.getOwner() == null)
            return;
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category == CardCategory.CHARACTER || category == CardCategory.VEHICLE || category == CardCategory.STARSHIP)
            _scratched.add(card.getOwner());
    }

    /** The winner's objective, if it is on the table on its back side. */
    private static PhysicalCard flippedObjective(GameState state, String player) {
        PhysicalCard objective = state.getObjectivePlayed(player);
        if (isFlippedObjectiveOnTable(objective, player))
            return objective;
        for (PhysicalCard card : state.getCardsInPlay()) {
            if (isFlippedObjectiveOnTable(card, player))
                return card;
        }
        return null;
    }

    private static boolean isFlippedObjectiveOnTable(PhysicalCard card, String player) {
        return card != null && player.equals(card.getOwner()) && card.isFlipped()
                && card.getZone() != null && card.getZone().isInPlay()
                && card.getBlueprint().getCardCategory() == CardCategory.OBJECTIVE;
    }

    private void give(String player, String id, String detail) {
        if (player != null && _given.add(player + '\0' + id))
            _earn.earn(player, id, detail);
    }
}
