package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.DuelState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.DoubleSidedCardFlippedResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import com.gempukku.swccgo.logic.timing.results.JediTestCompletedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.ProbedHiddenBasedResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.UtinniEffectCompletedResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 22 (swccg-guild/work#1699): objectives' second, harder rows and Jedi Tests #1 to #4, from
 * achievement-tests/proposals/strategy-and-card-types.md sections 9 and 13. Rows are in catalog-b22.json.
 * <p>
 * Every row is earned at most once per player per game. Each check is a type test on one result or fact plus a
 * title compare; the only table count is the probe droid count, made when a probe droid is deployed.
 */
public final class Batch22Module implements AchievementListener {
    static final String REBEL_BASE = "where-is-the-rebel-base";
    static final String SKYWALKER_IS_WITH_THEM = "im-sure-skywalker-is-with-them";
    static final String THOUSANDS_OF_PROBE_DROIDS = "we-have-thousands-of-probe-droids";
    static final String VISUAL = "we-have-a-visual";
    static final String FREE_US_OR_DIE = "free-us-or-die";
    static final String TWELVE_PARSECS = "twelve-parsecs";
    static final String INTO_THE_PIT = "into-the-pit";
    static final String FEEBLE_SKILLS = "your-feeble-skills-are-no-match-for-the-power-of-the-dark-side";
    static final String NEVER_TURN = "ill-never-turn-to-the-dark-side";
    static final String ONE_OF_OUR_OWN = "one-of-our-own";
    static final String WARS_NOT = "wars-not-make-one-great";
    static final String FLOWS = "flows-from-the-force";
    static final String TAKE_WITH_YOU = "only-what-you-take-with-you";
    static final String JUDGE_ME = "judge-me-by-my-size-do-you";
    static final String THERE_IS_ANOTHER = "there-is-another";

    /** Card facts reported by the probe droid cards and That's It, The Rebels Are There! (report-only hooks). */
    public static final String FACT_PROBE_PEEK = "probe-droid-peek";
    public static final String FACT_REBELS_ARE_THERE = "rebels-are-there-moved";
    /** Card fact reported by No Love For The Empire / Fearless And Inventive when a copy of the Rep cancels a battle destiny. */
    public static final String FACT_REP_CANCELED_DESTINY = "rep-canceled-battle-destiny";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Kessel Runs completed this game, per player. */
    private final Map<String, Integer> _kesselRuns = new HashMap<>();
    /** Force drains and battle destinies canceled by a copy of the Rep this game, per player. */
    private final Map<String, Integer> _repCancels = new HashMap<>();
    /** Owners whose Court Of The Vile Gangster is showing I Shall Enjoy Watching You Die. */
    private final Set<String> _pitUp = new HashSet<>();
    /** Owners whose Rancor or Sarlacc ate an opponent's character while I Shall Enjoy Watching You Die was up. */
    private final Set<String> _fedThePit = new HashSet<>();

    public Batch22Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof ProbedHiddenBasedResult probed)
            onHiddenBaseProbed(game, probed.getPerformingPlayerId());
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof UtinniEffectCompletedResult completed)
            onUtinniCompleted(completed);
        else if (result instanceof EatenResult eaten)
            onEaten(eaten);
        else if (result instanceof DoubleSidedCardFlippedResult flipped)
            onFlipped(flipped.getCardFlipped());
        else if (result instanceof DuelResultDeterminedResult duel)
            onDuel(game, duel);
        else if (result instanceof JediTestCompletedResult jedi)
            onJediTest(game, jedi);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (FACT_PROBE_PEEK.equals(factId) || FACT_REBELS_ARE_THERE.equals(factId))
            give(playerId, VISUAL);
        else if (FACT_REP_CANCELED_DESTINY.equals(factId))
            onRepCancel(playerId);
        else if ("drain-canceled-with".equals(factId) && card != null && isRepObjectiveBack(card))
            onRepCancel(playerId);
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || !Filters.probe_droid.accepts(game, card))
            return;
        String owner = card.getOwner();
        if (Filters.countActive(game, card, Filters.and(Filters.owner(owner), Filters.probe_droid)) >= 3)
            give(owner, THOUSANDS_OF_PROBE_DROIDS);
    }

    /** Systems Will Slip Through Your Fingers reports the prober (the dark side) as the performing player. */
    private void onHiddenBaseProbed(SwccgGame game, String prober) {
        if (prober == null)
            return;
        give(prober, REBEL_BASE);
        give(game.getOpponent(prober), SKYWALKER_IS_WITH_THEM);
    }

    /** One result per card retrieved, each carrying the running amount: the 10th card makes it 10. */
    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        if (source == null || source.getOwner() == null || !Title.Or_Be_Destroyed.equals(source.getTitle()))
            return;
        if (retrieved.getAmountOfForceRetrieved() >= 10)
            give(source.getOwner(), FREE_US_OR_DIE);
    }

    private void onUtinniCompleted(UtinniEffectCompletedResult completed) {
        PhysicalCard utinni = completed.getUtinniEffect();
        if (utinni == null || utinni.getOwner() == null || !Title.Kessel_Run.equals(utinni.getTitle()))
            return;
        String owner = utinni.getOwner();
        int runs = _kesselRuns.merge(owner, 1, Integer::sum);
        if (runs >= 2)
            give(owner, TWELVE_PARSECS);
    }

    private void onEaten(EatenResult eaten) {
        PhysicalCard creature = eaten.getEatenByCard();
        PhysicalCard victim = eaten.getCardEaten();
        if (creature == null || victim == null || creature.getOwner() == null || creature.getOwner().equals(victim.getOwner()))
            return;
        if (!Title.Rancor.equals(creature.getTitle()) && !Title.Sarlacc.equals(creature.getTitle()))
            return;
        if (_pitUp.contains(creature.getOwner()))
            _fedThePit.add(creature.getOwner());
    }

    /** Emitted after the flip, both ways, so the card already shows its new side. */
    private void onFlipped(PhysicalCard card) {
        if (card == null || card.getOwner() == null)
            return;
        String owner = card.getOwner();
        String title = card.getTitle();
        if (card.isFlipped() && Title.I_Shall_Enjoy_Watching_You_Die.equals(title))
            _pitUp.add(owner);
        else if (!card.isFlipped() && Title.Court_Of_The_Vile_Gangster.equals(title)) {
            _pitUp.remove(owner);
            if (_fedThePit.remove(owner))
                give(owner, INTO_THE_PIT);
        }
    }

    /** The duel state still names the card that initiated the duel when the result is determined. */
    private void onDuel(SwccgGame game, DuelResultDeterminedResult duel) {
        DuelState state = game.getGameState() == null ? null : game.getGameState().getDuelState();
        PhysicalCard initiatedBy = state == null ? null : state.getCardInitiatedDuel();
        if (initiatedBy == null || !Title.Take_Your_Fathers_Place.equals(initiatedBy.getTitle()))
            return;
        PhysicalCard winner = duel.getWinningCharacter();
        if (winner != null && duel.getWinner() != null && duel.getWinner().equals(winner.getOwner()) && Filters.Vader.accepts(game, winner))
            give(duel.getWinner(), FEEBLE_SKILLS);
        PhysicalCard loser = duel.getLosingCharacter();
        if (loser != null && duel.getLoser() != null && duel.getLoser().equals(loser.getOwner()) && Filters.Luke.accepts(game, loser))
            give(duel.getLoser(), NEVER_TURN);
    }

    private void onJediTest(SwccgGame game, JediTestCompletedResult jedi) {
        PhysicalCard test = jedi.getJediTest();
        if (test == null || test.getOwner() == null)
            return;
        String owner = test.getOwner();
        String title = test.getTitle();
        if (Title.Great_Warrior.equals(title))
            give(owner, WARS_NOT);
        else if ("A Jedi's Strength".equals(title))
            give(owner, FLOWS);
        else if (Title.Domain_Of_Evil.equals(title))
            give(owner, TAKE_WITH_YOU);
        else if ("Size Matters Not".equals(title))
            give(owner, JUDGE_ME);
        PhysicalCard apprentice = jedi.getCompletedBy();
        if (apprentice != null && owner.equals(apprentice.getOwner())
                && !Filters.Luke.accepts(game, apprentice) && !Filters.Leia.accepts(game, apprentice))
            give(owner, THERE_IS_ANOTHER);
    }

    private void onRepCancel(String player) {
        if (player == null)
            return;
        if (_repCancels.merge(player, 1, Integer::sum) >= 2)
            give(player, ONE_OF_OUR_OWN);
    }

    /** The back sides of Agents In The Court and My Kind Of Scum, which cancel with copies of the Rep. */
    private static boolean isRepObjectiveBack(PhysicalCard card) {
        String title = card.getTitle();
        return card.isFlipped() && (Title.No_Love_For_The_Empire.equals(title) || Title.Fearless_And_Inventive.equals(title));
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + '\0' + id))
            _earn.earn(player, id, null);
    }
}
