package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.state.DuelState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.LightsaberCombatState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.CancelCardOnTableResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BlownAwayCalculateForceLossStepResult;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;
import com.gempukku.swccgo.logic.timing.results.CancelBattleResult;
import com.gempukku.swccgo.logic.timing.results.CaptureStarshipResult;
import com.gempukku.swccgo.logic.timing.results.CollapsedSiteResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.CoverBrokenResult;
import com.gempukku.swccgo.logic.timing.results.DefeatedResult;
import com.gempukku.swccgo.logic.timing.results.DisarmedResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import com.gempukku.swccgo.logic.timing.results.GoneMissingResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.IonizedResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatEndedResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PodraceFinishedResult;
import com.gempukku.swccgo.logic.timing.results.PutUndercoverResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.SquadronReplacementResult;
import com.gempukku.swccgo.logic.timing.results.StackedCardResult;
import com.gempukku.swccgo.logic.timing.results.StolenResult;
import com.gempukku.swccgo.logic.timing.results.TrampleDestinySuccessfulResult;
import com.gempukku.swccgo.logic.timing.results.CrossedOverResult;
import com.gempukku.swccgo.logic.timing.results.FrozenResult;
import com.gempukku.swccgo.logic.timing.results.JediTestCompletedResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.ReleaseCaptiveResult;
import com.gempukku.swccgo.logic.timing.results.RetargetedEffectResult;
import com.gempukku.swccgo.logic.timing.results.VehicleCrashedResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns engine results the game already emits into achievement earns.
 * Called while the battle or combat state is still on the game. swccg-guild/work#1578.
 */
public final class BattleAchievementWatcher implements AchievementListener {
    /** Where an earn is delivered. The live game uses the mediator. A test records the same calls. */
    public interface Earn {
        void earn(String playerId, String achievementId, String detail);
    }

    private final Earn _earn;
    private final AchievementModules _modules;
    /** Identity set. A card is given a new card id when it leaves the table, before the loss result is emitted. */
    private final Set<PhysicalCard> _justHit = Collections.newSetFromMap(new IdentityHashMap<PhysicalCard, Boolean>());
    /** Characters whose 'just Disarmed' response window is still open. */
    private final Set<PhysicalCard> _justDisarmed = Collections.newSetFromMap(new IdentityHashMap<PhysicalCard, Boolean>());
    /** Characters just eaten by a creature whose eaten cards are placed out of play (Sarlacc) -> that creature's owner. */
    private final Map<PhysicalCard, String> _eatenOutOfPlay = new IdentityHashMap<PhysicalCard, String>();
    /** player + turn + achievement, so a later start in the same turn does not report three-battles again. */
    private final Set<String> _battlesReported = new HashSet<String>();
    /** playerId#turn -> location card ids where that player completed a Force drain. */
    private final Map<String, Set<Integer>> _drainSites = new HashMap<String, Set<Integer>>();
    /** playerId#turn -> locations that player deployed this turn. */
    private final Map<String, Integer> _locationsDeployed = new HashMap<String, Integer>();
    /** playerId#turn#interrupt title -> times that Interrupt was played this turn. */
    private final Map<String, Integer> _interruptPlays = new HashMap<String, Integer>();
    /** playerId#battle location -> reacts to that battle. */
    private final Map<String, Integer> _reacts = new HashMap<String, Integer>();
    /** Players whose Lando added or subtracted 1 during the current sabacc hand. */
    private final Set<String> _sabaccLando = new HashSet<String>();
    /** Grabs this game, per player. */
    private final Map<String, Integer> _grabs = new HashMap<String, Integer>();
    /** Force drains canceled this game, per player. */
    private final Map<String, Integer> _drainsCanceled = new HashMap<String, Integer>();
    /** Reach awards already given this game, so a later result does not record them again. */
    private final Set<String> _reachGiven = new HashSet<String>();

    public BattleAchievementWatcher(com.gempukku.swccgo.game.SwccgGameMediator mediator) {
        this(mediator::earnAchievement);
    }

    public BattleAchievementWatcher(Earn earn) {
        // A retired catalog row is never awarded, whichever code still detects its moment (the main watcher or a batch
        // module); old awards of it still show on the board.
        Earn current = (playerId, achievementId, detail) -> {
            if (!AchievementCatalog.retired(achievementId))
                earn.earn(playerId, achievementId, detail);
        };
        _earn = current;
        _modules = AchievementModules.create(current);
    }

    @Override
    public void onResponsesFinished(SwccgGame game, Collection<? extends EffectResult> results) {
        _modules.onResponsesFinished(game, results);
        for (EffectResult result : results) {
            if (result instanceof HitResult hit && hit.getCardHit() != null)
                _justHit.remove(hit.getCardHit());
            else if (result instanceof DisarmedResult disarmed && disarmed.getCardDisarmed() != null)
                _justDisarmed.remove(disarmed.getCardDisarmed());
        }
    }

    @Override
    public void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
        _modules.onGameFinished(game, winnerPlayerId, winReason);
        give(GameAwards.oneLifeForce(game, winnerPlayerId));
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        _modules.onEffectResult(game, result);
        String format = formatCode(game);
        if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, format, ended);
        else if (result instanceof BattleInitiatedResult)
            onBattleStarted(game, format, result.getPerformingPlayerId());
        else if (result instanceof HitResult hit)
            onHit(game, format, hit);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, format, fired);
        else if (result instanceof LostCardFromTableResult lost) {
            onLeftTable(game, format, lost.getCard(), lost.getSourceCard());
            onGravel(format, lost);
            onPeopleLoss(game, format, lost);
            onIconicLoss(game, format, lost);
            onTrench(game, format, lost.getCard());
            onAsteroid(game, format, lost);
            onKesselLoss(game, lost);
        }
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onForfeited(game, format, forfeited.getCard());
        else if (result instanceof ForfeitedCardToUsedPileFromTableResult forfeited)
            onForfeited(game, format, forfeited.getCard());
        else if (result instanceof DestinyDrawnResult drawn) {
            onSubstitute(format, drawn);
            onRaceDestiny(format, drawn);
        }
        else if (result instanceof PlacedCardOutOfPlayFromTableResult placed)
            onPlacedOutOfPlay(game, format, placed);
        else if (result instanceof DefeatedResult defeated)
            onDefeated(format, defeated);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(game, format, captured);
        else if (result instanceof PutUndercoverResult undercover)
            onUndercover(format, undercover);
        else if (result instanceof CoverBrokenResult cover)
            onCover(format, cover);
        else if (result instanceof RetrieveForceResult retrieved)
            onBounty(game, format, retrieved);
        else if (result instanceof IonizedResult ionized)
            onIonized(format, ionized);
        else if (result instanceof VehicleCrashedResult crashed)
            onCrashed(format, crashed);
        else if (result instanceof CollapsedSiteResult collapsed)
            onCollapsed(format, collapsed);
        else if (result instanceof CaptureStarshipResult starship)
            onStarshipCaptured(format, starship);
        else if (result instanceof SquadronReplacementResult squadron)
            onSquadron(format, squadron);
        else if (result instanceof StolenResult stolen)
            onStolen(format, stolen);
        else if (result instanceof PodraceFinishedResult)
            onPodrace(game, format);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, format, lost);
        else if (result instanceof ForceDrainCompletedResult drain)
            onDrainCompleted(game, format, drain);
        else if (result instanceof CancelBattleResult canceled)
            onLeftBattle(format, canceled.getPerformingPlayerId());
        else if (result instanceof GoneMissingResult missing)
            onMissing(format, missing);
        else if (result instanceof EatenResult eaten)
            onEaten(game, format, eaten);
        else if (result instanceof DisarmedResult disarmed)
            onDisarmed(format, disarmed);
        else if (result instanceof LightsaberCombatEndedResult)
            onLightsaber(game, format);
        else if (result instanceof DuelResultDeterminedResult duel)
            onDuel(game, format, duel);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, format, played);
        else if (result instanceof MovedResult moved && moved.isReact())
            onReact(game, format, result.getPerformingPlayerId());
        else if (result instanceof FrozenResult frozen)
            onFrozen(format, frozen);
        else if (result instanceof JediTestCompletedResult jedi)
            onJediTest(game, format, jedi);
        else if (result instanceof ReleaseCaptiveResult released)
            onReleased(game, format, released);
        else if (result instanceof CrossedOverResult crossed)
            onCrossed(game, format, crossed);
        else if (result instanceof BlownAwayCalculateForceLossStepResult blown)
            onBlownAway(game, format, blown);
        else if (result instanceof BattleResultDeterminedResult determined)
            onBombingRun(game, format, determined);
        else if (result instanceof CancelCardOnTableResult canceledCard)
            onDarkDealCanceled(game, format, canceledCard);
        else if (result instanceof StackedCardResult stacked)
            onStacked(game, format, stacked);
        else if (result instanceof RetargetedEffectResult retargeted && retargeted.getEffectRetargeted() != null)
            give(PlaysGroupAwards.retarget(retargeted.getPerformingPlayerId(), retargeted.getEffectRetargeted().getOwner()));
        if (result instanceof TrampleDestinySuccessfulResult trample)
            onTrample(game, trample);
        noteReach(game);
    }

    @Override
    public void onFact(SwccgGame game, String playerId, String factId) {
        _modules.onFact(game, playerId, factId);
        String format = formatCode(game);
        if ("drain-canceled".equals(factId)) {
            int count = _drainsCanceled.merge(playerId, 1, Integer::sum);
            if (count == 8)
                give(ReachAwards.drainsCanceled(playerId, opponentOf(game, playerId), count));
            return;
        }
        else if ("tallon-roll".equals(factId)) {
            give(ReachAwards.tallon(playerId, opponentOf(game, playerId)));
            return;
        }
        if ("hidden-weapons".equals(factId) && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(RecordedFactAwards.hiddenWeapons(playerId));
        else if ("hide-from-battle".equals(factId))
            onLeftBattle(format, playerId);
        else if ("attack-run".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(ShipsGroupAwards.attackRun(playerId));
        else if ("captive-fury".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(PeopleMoreAwards.captiveFury(playerId, opponentOf(game, playerId)));
        else if ("human-shield".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(PeopleMoreAwards.humanShield(playerId, opponentOf(game, playerId), false));
        else if ("human-shield-redirect".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(PeopleMoreAwards.humanShield(playerId, opponentOf(game, playerId), true));
        else if ("greedo-threat".equals(factId) && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(PeopleMoreAwards.greedo(playerId, opponentOf(game, playerId), "Greedo"));
        else if ("lightning-own".equals(factId) && FormatLadder.allows(format, FormatLadder.DEATH_STAR_II))
            give(PeopleMoreAwards.lightningTarget(playerId));
        else if ("new-order".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(ShipsGroupAwards.newOrder(playerId));
        else if ("utinni".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(ShipsGroupAwards.utinni(playerId));
        else if ("forfeit-zero".equals(factId) && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(ShipsGroupAwards.forfeitZero(playerId));
        else if ("sabacc-lando".equals(factId) && playerId != null)
            _sabaccLando.add(playerId);
        else if (factId != null && factId.startsWith("sabacc-win|"))
            onSabacc(game, format, playerId, factId);
        else if ("wager-win".equals(factId) && FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            give(PlaysGroupAwards.wager(playerId, opponentOf(game, playerId)));
        else if ("vul".equals(factId) && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(PlaysGroupAwards.vulTazaene(playerId, 2, 2, false));
        else if ("vul-kiffex".equals(factId) && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(PlaysGroupAwards.vulTazaene(playerId, 4, 4, true));
        else if (factId != null && factId.startsWith("rennek|") && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            onRennek(game, playerId, factId);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        _modules.onCardFact(game, playerId, factId, card);
        String format = formatCode(game);
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        boolean ejp = FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE);
        if ("insert-resolved".equals(factId) && card != null)
            give(ForceGroupAwards.insertResolved(card.getOwner(), opponentOf(game, card.getOwner()), card.getTitle(), ejp));
        else if ("insert-canceled".equals(factId) && card != null)
            give(ForceGroupAwards.insertCanceled(playerId, card.getOwner(), ejp));
        else if ("could-be-worse".equals(factId))
            give(ForceGroupAwards.couldBeWorse(playerId));
        else if ("its-worse".equals(factId))
            give(ForceGroupAwards.itsWorse(playerId, opponentOf(game, playerId)));
        else if ("mindscan".equals(factId) && card != null && ejp)
            give(PeopleMoreAwards.mindscan(playerId != null ? playerId : card.getOwner(), card.getTitle()));
        else if ("objective-flipped".equals(factId) && card != null)
            give(IconicAwards.objectiveFlipped(format, card.getOwner(), card.getTitle()));
        else if ("docking-bay".equals(factId) && card != null && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE))
            give(ShipsGroupAwards.dockingBay(playerId != null ? playerId : card.getOwner(), card.getTitle()));
        else if ("bounty-victim".equals(factId) && card != null)
            give(PeopleMoreAwards.bounty(null, card.getOwner(), PeopleMoreAwards.BOUNTY_CARD));
        else if ("revolution".equals(factId) && card != null)
            give(ShipsGroupAwards.revolution(playerId, card.getOwner(), ShipsGroupAwards.REVOLUTION_CARD));
        else if ("grab".equals(factId) && card != null && playerId != null) {
            int count = _grabs.merge(playerId, 1, Integer::sum);
            give(PlaysGroupAwards.grab(playerId, card.getOwner(), count));
        }
        else if (factId != null && factId.startsWith("sense-alter:"))
            onSenseAlter(game, format, playerId, factId);
        else if ("interrupt-played".equals(factId) && card != null)
            noteInterrupt(game, playerId != null ? playerId : card.getOwner(), card.getTitle());
        else if ("retarget".equals(factId) && card != null)
            give(PlaysGroupAwards.retarget(playerId, card.getOwner()));
        else if ("scanning-crew".equals(factId) && card != null)
            give(PlaysGroupAwards.scanningCrew(playerId, card.getTitle()));
        else if (factId != null && factId.startsWith("hand-lost|") && card != null)
            give(PlaysGroupAwards.fairMove(card.getOwner(), playerId, amount(factId)));
        else if (factId != null && factId.startsWith("battle-damage-canceled|") && card != null)
            give(PlaysGroupAwards.beast(card.getOwner(), opponentOf(game, card.getOwner()), PlaysGroupAwards.beastTitle(card.getTitle(), card.getTitles()), amount(factId)));
    }

    /** The number after the '|' in a fact id such as "hand-lost|2". */
    private static int amount(String factId) {
        String digits = factId.substring(factId.indexOf('|') + 1);
        return digits.matches("\\d+") ? Integer.parseInt(digits) : 0;
    }

    private void onLostForce(SwccgGame game, String format, LostForceResult lost) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        String victim = lost.getPerformingPlayerId();
        if (lost.isFromForceDrain()) {
            give(ForceGroupAwards.drain(opponentOf(game, victim), victim, lost.getAmountOfForceLost()));
            return;
        }
        if (!FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE) || lost.getSourceCard() == null)
            return;
        String title = lost.getSourceCard().getTitle();
        String causer = lost.getSourceCard().getOwner();
        give(ForceGroupAwards.numbers(causer, victim, title));
        give(ForceGroupAwards.atrocity(causer, victim, title));
    }

    private void onDrainCompleted(SwccgGame game, String format, ForceDrainCompletedResult drain) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || drain.getLocation() == null)
            return;
        String drainer = drain.getPerformingPlayerId();
        if (drainer == null)
            return;
        String key = drainer + "#" + game.getGameState().getPlayersLatestTurnNumber(drainer);
        Set<Integer> sites = _drainSites.computeIfAbsent(key, ignored -> new HashSet<Integer>());
        sites.add(drain.getLocation().getCardId());
        give(ForceGroupAwards.locations(drainer, game.getOpponent(drainer), sites.size()));
    }

    private void onMissing(String format, GoneMissingResult missing) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || missing.getMissingCharacter() == null)
            return;
        String title = missing.getSourceCard() == null ? null : missing.getSourceCard().getTitle();
        String causer = missing.getPerformingPlayerId();
        if (causer == null && missing.getSourceCard() != null)
            causer = missing.getSourceCard().getOwner();
        give(PeopleGroupAwards.missing(causer, missing.getMissingCharacter().getOwner(), title,
                FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE)));
    }

    private void onEaten(SwccgGame game, String format, EatenResult eaten) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || eaten.getEatenByCard() == null || eaten.getCardEaten() == null)
            return;
        if (!Filters.creature.accepts(game, eaten.getEatenByCard()) || !Filters.character.accepts(game, eaten.getCardEaten()))
            return;
        // Sarlacc: "Anything eaten by Sarlacc is placed out of play." The attack has no performing player, so the
        // placed-out-of-play result that follows is credited to the creature's owner (Gone).
        if (Filters.placedOutOfPlayWhenEatenBy(eaten.getEatenByCard()).accepts(game, eaten.getCardEaten()))
            _eatenOutOfPlay.put(eaten.getCardEaten(), eaten.getEatenByCard().getOwner());
        give(PeopleGroupAwards.eaten(eaten.getEatenByCard().getOwner(), eaten.getCardEaten().getOwner(), eaten.getEatenByCard().getTitle()));
        give(IconicAwards.rancorOrSarlacc(format, eaten.getEatenByCard().getOwner(), eaten.getCardEaten().getOwner(), eaten.getEatenByCard().getTitle(), false));
    }

    private void onDisarmed(String format, DisarmedResult disarmed) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || disarmed.getCardDisarmed() == null)
            return;
        _justDisarmed.add(disarmed.getCardDisarmed());
        give(PeopleGroupAwards.disarm(disarmed.getPerformingPlayerId(), disarmed.getCardDisarmed().getOwner()));
    }

    private void onGravel(String format, LostCardFromTableResult lost) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || lost.getSourceCard() == null || lost.getCard() == null)
            return;
        if (!PeopleGroupAwards.GRAVEL_STORM.equals(lost.getSourceCard().getTitle()))
            return;
        give(PeopleGroupAwards.gravel(lost.getSourceCard().getOwner(), lost.getCard().getOwner()));
    }

    private void onLeftBattle(String format, String player) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        give(ForceGroupAwards.leftBattle(player));
    }

    private void onBattleEnded(SwccgGame game, String format, BattleEndedResult ended) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        String dark = game.getDarkPlayer();
        String light = game.getLightPlayer();
        give(BattleDamageAwards.from(dark, light, state.getBattleDamageTotal(game, dark), state.getBattleDamageTotal(game, light)));
        give(BattleDestinyAwards.from(dark, light,
                state.getNumBattleDestinyDrawn(dark), state.getBattleDestinyDrawsValues(dark),
                state.getNumBattleDestinyDrawn(light), state.getBattleDestinyDrawsValues(light)));
        give(AttritionAbilityAwards.inForce(dark, participating(state, dark)));
        give(AttritionAbilityAwards.inForce(light, participating(state, light)));
        String winner = state.isWinner(dark) ? dark : (state.isWinner(light) ? light : null);
        String loser = state.isLoser(dark) ? dark : (state.isLoser(light) ? light : null);
        if (winner != null) {
            Float ability = state.getAbilityWhenResultDetermined(winner);
            if (ability != null && ability == 0f)
                give(RecordedFactAwards.abilityZero(winner, loser));
        }
    }

    private void onBattleStarted(SwccgGame game, String format, String player) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || player == null)
            return;
        int turn = game.getGameState().getPlayersLatestTurnNumber(player);
        for (EarnedAchievement award : BattlesStartedAwards.from(player, game.getModifiersQuerying().getNumBattlesInitiatedThisTurn(player))) {
            if (_battlesReported.add(player + "#" + turn + "\0" + award.achievementId()))
                _earn.earn(award.playerId(), award.achievementId(), award.detail());
        }
    }

    private void onHit(SwccgGame game, String format, HitResult hit) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        PhysicalCard target = hit.getCardHit();
        PhysicalCard by = hit.getHitByCard();
        if (target == null || !Filters.character.accepts(game, target))
            return;
        _justHit.add(target);
        if (by == null)
            return;
        if (hit.getHitByPermanentWeapon() == null && !Filters.weapon.accepts(game, by))
            return;
        give(WeaponHitAwards.from(by.getOwner(), target.getOwner()));
        if (hit.getCauseCard() != null)
            give(SpecialBattleAwards.fromHit(AchievementTitles.titleFor(hit.getCauseCard(), SpecialBattleAwards.SNIPER, SpecialBattleAwards.SORRY_ABOUT_THE_MESS), hit.getCauseCard().getOwner(), by.getOwner(), target.getOwner()));
    }

    private void onFired(SwccgGame game, String format, FiredWeaponResult fired) {
        if (FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            noteLaser(fired);
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || fired.getCauseCard() == null || fired.getTargetsNotHit() == null)
            return;
        String title = AchievementTitles.titleFor(fired.getCauseCard(), SpecialBattleAwards.SNIPER, SpecialBattleAwards.SORRY_ABOUT_THE_MESS);
        String owner = fired.getCauseCard().getOwner();
        for (PhysicalCard missed : fired.getTargetsNotHit()) {
            if (missed != null && Filters.character.accepts(game, missed))
                give(SpecialBattleAwards.fromMiss(title, owner, missed.getOwner()));
        }
    }

    /** A card made this character lost. Operate only while the hit or Disarm it answers is still open. */
    private void onLeftTable(SwccgGame game, String format, PhysicalCard card, PhysicalCard source) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || card == null || !Filters.character.accepts(game, card))
            return;
        if (source != null && (_justHit.contains(card) || _justDisarmed.contains(card)))
            give(RecordedFactAwards.operate(source.getOwner()));
        noteAttrition(game, card);
    }

    /** Forfeit and battle damage are a later way to lose a character that was hit. They are not Operate. */
    private void onForfeited(SwccgGame game, String format, PhysicalCard card) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || card == null || !Filters.character.accepts(game, card))
            return;
        noteAttrition(game, card);
    }

    private void noteAttrition(SwccgGame game, PhysicalCard card) {
        BattleState battle = game.getGameState().getBattleState();
        if (battle != null && battle.wasForfeitedToAttrition(card))
            give(RecordedFactAwards.attrition(card.getOwner(), game.getOpponent(card.getOwner())));
    }

    private void onSubstitute(String format, DestinyDrawnResult drawn) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || drawn.isCanceled() || !drawn.wasSubstituteInsteadOfDraw())
            return;
        give(RecordedFactAwards.substitution(drawn.getPerformingPlayerId()));
    }

    private void onPlacedOutOfPlay(SwccgGame game, String format, PlacedCardOutOfPlayFromTableResult placed) {
        PhysicalCard card = placed.getCard();
        String performer = placed.getPerformingPlayerId();
        String eater = card == null ? null : _eatenOutOfPlay.remove(card);
        if (performer == null)
            performer = eater;
        if (card != null && FormatLadder.allows(format, FormatLadder.CLOUD_CITY) && Filters.character.accepts(game, card))
            give(PeopleMoreAwards.placedOut(performer, card.getOwner()));
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        String cause = placed.getCauseCard() == null ? null : placed.getCauseCard().getTitle();
        String placedTitle = card == null ? null : card.getTitle();
        give(RecordedFactAwards.chosenOne(placed.getPerformingPlayerId(), cause, placedTitle));
    }

    private void onDefeated(String format, DefeatedResult defeated) {
        if (!FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE) || defeated.getCardDefeated() == null)
            return;
        give(PeopleMoreAwards.dragon(defeated.getPerformingPlayerId(), defeated.getCardDefeated().getOwner(), defeated.getCardDefeated().getTitle()));
    }

    private void onCaptured(SwccgGame game, String format, CaptureCharacterResult captured) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || captured.getCapturedCard() == null)
            return;
        String owner = captured.getCapturedCard().getOwner();
        String capturer = captured.getPerformingPlayerId();
        if (capturer == null && captured.getSourceCard() != null)
            capturer = captured.getSourceCard().getOwner();
        give(PeopleMoreAwards.captured(capturer, owner));
        // Capturing an undercover spy breaks its cover (Hutt Smooch: "'cover is broken'") without a cover result.
        if (captured.cardWasUndercover())
            give(PeopleMoreAwards.coverBroken(capturer, owner));
        noteCaptives(game, capturer);
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        String seized = captured.getSeizedBy() == null ? null : captured.getSeizedBy().getTitle();
        give(PeopleMoreAwards.maulAmidala(capturer, owner, seized, captured.getCapturedCard().getTitle()));
    }

    private void onUndercover(String format, PutUndercoverResult undercover) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        String player = undercover.getPerformingPlayerId();
        if (player == null && undercover.getUndercoverSpy() != null)
            player = undercover.getUndercoverSpy().getOwner();
        give(PeopleMoreAwards.undercover(player));
    }

    private void onCover(String format, CoverBrokenResult cover) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || cover.getUndercoverSpy() == null)
            return;
        String breaker = cover.getPerformingPlayerId();
        if (breaker == null)
            breaker = cover.getUndercoverSpy().getOwner();
        give(PeopleMoreAwards.coverBroken(breaker, cover.getUndercoverSpy().getOwner()));
    }

    private void onBounty(SwccgGame game, String format, RetrieveForceResult retrieved) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || retrieved.getSourceCard() == null)
            return;
        String title = retrieved.getSourceCard().getTitle();
        String hunter = retrieved.getSourceCard().getOwner();
        // One result per card retrieved: a bounty, a Kessel Run or Rycar's Run counts once, on its first card.
        if (retrieved.getAmountOfForceRetrieved() != 1)
            return;
        give(PeopleMoreAwards.bounty(hunter, null, title));
        give(ShipsGroupAwards.kesselRetrieve(hunter, title));
        give(ShipsGroupAwards.rycar(hunter, opponentOf(game, hunter), title));
    }

    private void onIonized(String format, IonizedResult ionized) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || ionized.getCardIonized() == null)
            return;
        give(ShipsGroupAwards.ion(ionized.getPerformingPlayerId(), ionized.getCardIonized().getOwner()));
    }

    private void onCrashed(String format, VehicleCrashedResult crashed) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || crashed.getVehicleCrashed() == null)
            return;
        give(ShipsGroupAwards.crashed(crashed.getPerformingPlayerId(), crashed.getVehicleCrashed().getOwner()));
    }

    private void onCollapsed(String format, CollapsedSiteResult collapsed) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || collapsed.getSiteCollapsed() == null)
            return;
        give(ShipsGroupAwards.collapsed(collapsed.getPerformingPlayerId(), collapsed.getSiteCollapsed().getOwner()));
    }

    private void onStarshipCaptured(String format, CaptureStarshipResult captured) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || captured.getCapturedCard() == null || captured.getSourceCard() == null)
            return;
        String source = captured.getSourceCard().getTitle();
        if (source == null || !source.toLowerCase().contains("tractor"))
            return;
        give(ShipsGroupAwards.tractor(captured.getSourceCard().getOwner(), captured.getCapturedCard().getOwner()));
    }

    private void onSquadron(String format, SquadronReplacementResult squadron) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        give(ShipsGroupAwards.squadron(squadron.getPerformingPlayerId()));
    }

    private void onStolen(String format, StolenResult stolen) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        String previous = stolen.getStolenFrom() == null ? null : stolen.getStolenFrom().getOwner();
        give(PlaysGroupAwards.stolen(stolen.getPerformingPlayerId(), previous));
    }

    private void onPodrace(SwccgGame game, String format) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD) || game.getGameState() == null)
            return;
        give(ShipsGroupAwards.podrace(game.getGameState().getPodraceWinner(), game.getGameState().getPodraceLoser()));
    }

    private void onPeopleLoss(SwccgGame game, String format, LostCardFromTableResult lost) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || lost.getSourceCard() == null || lost.getCard() == null)
            return;
        if (!Filters.character.accepts(game, lost.getCard()))
            return;
        PhysicalCard source = lost.getSourceCard();
        String causer = source.getOwner();
        String owner = lost.getCard().getOwner();
        // A combo card counts as the half each award is about (e.g. Wookiee Strangle & We'll Find Han).
        give(PeopleMoreAwards.choke(vaderChoker(game, lost), owner));
        give(PeopleMoreAwards.strangle(causer, owner, AchievementTitles.titleFor(source, PeopleMoreAwards.WOOKIEE_STRANGLE)));
        if (FormatLadder.allows(format, FormatLadder.DEATH_STAR_II))
            give(PeopleMoreAwards.lightningLost(causer, owner, AchievementTitles.titleFor(source, PeopleMoreAwards.FORCE_LIGHTNING)));
        give(IconicAwards.strangleEscort(format, causer, owner, AchievementTitles.titleFor(source, IconicAwards.STRANGLE_CARD)));
    }

    /**
     * The owner of the Vader who just choked this lost character, or null when it was not a Vader choke.
     * A choke is: a Vader card's own choke text (Darth Vader, Dark Lord Of The Sith; the Premiere Introductory Two
     * Player Game Vader, who chokes one of his own Imperials), a card on Vader whose text chokes, Physical Choke with
     * that player's Vader present, or Apology Accepted / You Have Failed Me For The Last Time, which make Vader's
     * owner lose one of his own characters, while that player has a Vader on table.
     */
    private static String vaderChoker(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard source = lost.getSourceCard();
        if (chokeText(source)) {
            if (Filters.Vader.accepts(game, source))
                return source.getOwner();
            PhysicalCard on = source.getAttachedTo();
            if (on != null && Filters.Vader.accepts(game, on))
                return on.getOwner();
        }
        if (AchievementTitles.hasTitle(source, Title.Physical_Choke)) {
            Collection<PhysicalCard> with = lost.getWasPresentWith();
            if (with != null) {
                for (PhysicalCard card : with) {
                    if (card != null && source.getOwner() != null && source.getOwner().equals(card.getOwner())
                            && Filters.Vader.accepts(game, card))
                        return card.getOwner();
                }
            }
            return null;
        }
        if (AchievementTitles.hasTitle(source, Title.Apology_Accepted)
                || AchievementTitles.hasTitle(source, PeopleMoreAwards.FAILED_ME)) {
            String victimOwner = lost.getCard().getOwner();
            if (victimOwner != null
                    && Filters.findFirstActive(game, null, Filters.and(Filters.Vader, Filters.owner(victimOwner))) != null)
                return victimOwner;
        }
        return null;
    }

    private static boolean chokeText(PhysicalCard card) {
        if (card == null || card.getBlueprint() == null)
            return false;
        String text = card.getBlueprint().getGameText();
        return text != null && text.toLowerCase().contains("choke");
    }

    private void onIconicLoss(SwccgGame game, String format, LostCardFromTableResult lost) {
        if (lost.getCard() == null)
            return;
        String owner = lost.getCard().getOwner();
        give(IconicAwards.rancorOrSarlacc(format, owner, opponentOf(game, owner), lost.getCard().getTitle(), true));
    }

    private void onLightsaber(SwccgGame game, String format) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        LightsaberCombatState state = game.getGameState().getLightsaberCombatState();
        if (state == null || state.getWinner() == null || state.getLoser() == null)
            return;
        PhysicalCard losingCharacter = state.getLosingCharacter();
        Zone lostZone = losingCharacter == null ? null : losingCharacter.getZone();
        // The card just lost is on top of the Lost Pile, which is its own zone.
        boolean losingCharacterLost = lostZone == Zone.LOST_PILE || lostZone == Zone.TOP_OF_LOST_PILE;
        give(LightsaberAwards.from(state.getWinner(), state.getLoser(),
                state.getFinalLightsaberCombatTotal(state.getWinner()),
                state.getFinalLightsaberCombatTotal(state.getLoser()),
                losingCharacterLost));
        // Maul Strikes / No Match For A Sith count lightsaber combat as well as duels (Bill, 14 Dec 2026).
        PhysicalCard winner = state.getWinningCharacter();
        give(SpecialBattleAwards.fromDuel(winner == null ? null : winner.getTitle(), state.getWinner(), state.getLoser(), true));
    }

    private void onDuel(SwccgGame game, String format, DuelResultDeterminedResult duel) {
        PhysicalCard winner = duel.getWinningCharacter();
        PhysicalCard loser = duel.getLosingCharacter();
        if (FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            give(SpecialBattleAwards.fromDuel(
                    winner == null ? null : winner.getTitle(),
                    winner == null ? null : winner.getOwner(),
                    loser == null ? null : loser.getOwner(),
                    true));
        // Full of Surprises, Obi-Wan Has Taught You Well and Now I Am the Master count any duel (Bill, 21 Dec 2026).
        give(IconicAwards.duel(duel.getWinner(), duel.getLoser(), duelPersona(game, loser)));
        if (isEpicDuel(game))
            give(IconicAwards.epicDuel(format, duel.getWinner(), duel.getLoser(),
                    winner == null ? null : winner.getTitle(),
                    loser == null ? null : loser.getTitle(),
                    false));
        if (winner != null && duel.getWinner() != null && winner.getOwner() != null
                && winner.getOwner().equals(duel.getWinner()) && Filters.ObiWan.accepts(game, winner))
            give(ReachAwards.obiWan(duel.getWinner()));
    }

    private void onTrench(SwccgGame game, String format, PhysicalCard card) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || card == null || game.getGameState() == null)
            return;
        if (!game.getGameState().isDuringAttackRun() || !Filters.starfighter.accepts(game, card))
            return;
        give(ShipsGroupAwards.trenchLoss(card.getOwner()));
    }

    /** Kessel Run's destiny of 0 makes the smuggler's starship lost. */
    private void onKesselLoss(SwccgGame game, LostCardFromTableResult lost) {
        if (lost.getSourceCard() == null || lost.getCard() == null || !Filters.starship.accepts(game, lost.getCard()))
            return;
        give(ShipsGroupAwards.kesselLost(lost.getCard().getOwner(), lost.getSourceCard().getTitle()));
    }

    private void onRaceDestiny(String format, DestinyDrawnResult drawn) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD) || drawn.getDestinyType() != DestinyType.RACE_DESTINY)
            return;
        give(ShipsGroupAwards.raceDestiny(drawn.getPerformingPlayerId(), drawn.getNumDestinyDrawnSoFar()));
    }

    private void noteLaser(FiredWeaponResult fired) {
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null || weapon.getBlueprint() == null || !weapon.getBlueprint().hasKeyword(Keyword.LASER_CANNON))
            return;
        give(ShipsGroupAwards.laserCannon(weapon.getOwner()));
    }

    private void onPlayed(SwccgGame game, String format, PlayCardResult played) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || played.getPlayedCard() == null)
            return;
        PhysicalCard card = played.getPlayedCard();
        String player = played.getPerformingPlayerId();
        if (player == null)
            player = card.getOwner();
        CardCategory category = card.getBlueprint() == null ? null : card.getBlueprint().getCardCategory();
        if (played.isDeployed() && category == CardCategory.LOCATION)
            noteLocations(game, player);
        if (category == CardCategory.DEFENSIVE_SHIELD && FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            give(PlaysGroupAwards.defensiveShield(player));
        if (played.isAsReact())
            onReact(game, format, player);
        // Squadron: "or you deploy a squadron". Replacing starfighters is its own result (onSquadron).
        if (played.isDeployed() && Filters.squadron.accepts(game, card))
            give(ShipsGroupAwards.squadron(player));
        if (played.isDeployed() && Filters.droid.accepts(game, card) && played.getAttachedTo() != null
                && (Filters.starship.accepts(game, played.getAttachedTo()) || Filters.vehicle.accepts(game, played.getAttachedTo())))
            give(ShipsGroupAwards.aboard(player));
        if (played.isDeployed() && category == CardCategory.EFFECT && FormatLadder.allows(format, FormatLadder.ENHANCED_JABBAS_PALACE)) {
            String title = card.getTitle();
            if (title != null && title.contains("Celebration"))
                give(PlaysGroupAwards.celebration(player));
            if (title != null && title.contains("Occupation"))
                give(PlaysGroupAwards.occupation(player));
        }
        if (Title.Dark_Deal.equals(card.getTitle())) {
            // Dark Deal deploys attached to Bespin: Cloud City, so that card is where it went.
            PhysicalCard where = played.getAttachedTo() != null ? played.getAttachedTo()
                    : played.getAtLocation() != null ? played.getAtLocation() : played.getToLocation();
            boolean onCloudCity = where != null && Title.Bespin_Cloud_City.equals(where.getTitle());
            give(IconicAwards.darkDeal(format, player, game.getLightPlayer(), game.getDarkPlayer(), onCloudCity, false, false));
        }
        noteChain(game, player, card.getTitle());
        noteSenate(game, format);
        noteJedi(game, player);
    }

    private void noteChain(SwccgGame game, String player, String title) {
        if (player == null || title == null || !FormatLadder.allows(formatCode(game), FormatLadder.DEATH_STAR_II))
            return;
        if (!"That's One".equals(title) && !"Count Me In".equals(title) && !"I'm With You Too".equals(title))
            return;
        boolean thatsOne = false;
        boolean countMeIn = false;
        boolean imWithYou = false;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()) || card.getTitle() == null)
                continue;
            if ("That's One".equals(card.getTitle()))
                thatsOne = true;
            else if ("Count Me In".equals(card.getTitle()))
                countMeIn = true;
            else if ("I'm With You Too".equals(card.getTitle()))
                imWithYou = true;
        }
        give(PlaysGroupAwards.chain(player, opponentOf(game, player), thatsOne, countMeIn, imWithYou));
    }

    private void noteSenate(SwccgGame game, String format) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD) || game.getModifiersQuerying() == null)
            return;
        String majority = game.getModifiersQuerying().getPlayerWithSenateMajority(game.getGameState());
        if (majority != null)
            give(PlaysGroupAwards.senate(majority));
    }

    private void noteJedi(SwccgGame game, String player) {
        if (player == null || !FormatLadder.allows(formatCode(game), FormatLadder.REFLECTIONS_GOLD))
            return;
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()))
                continue;
            if (Filters.Jedi_Knight.accepts(game, card) || Filters.Jedi_Master.accepts(game, card))
                count++;
        }
        give(PlaysGroupAwards.jediCouncil(player, opponentOf(game, player), count));
    }

    private void onStacked(SwccgGame game, String format, StackedCardResult stacked) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || stacked.getCard() == null)
            return;
        String player = stacked.getPerformingPlayerId();
        if (player == null)
            player = stacked.getCard().getOwner();
        // Stacked cards are not in the in-play list: count the face-down cards under each character and location,
        // and under any card attached to one (Cyborg Construct on a character, Hidden Base's probes on systems, combat
        // and bluff cards; Bill, 21 Dec 2026: flexible, any mix).
        int count = 0;
        for (PhysicalCard on : game.getGameState().getCardsInPlay()) {
            if (on == null || !onCharacterOrSite(game, on))
                continue;
            for (PhysicalCard card : game.getGameState().getStackedCards(on)) {
                if (card != null && player.equals(card.getOwner())
                        && (card.getZone() == Zone.STACKED_FACE_DOWN || card.isCombatCard() || card.isBluffCard()))
                    count++;
            }
        }
        give(PlaysGroupAwards.faceDown(player, count));
    }

    /** The card is a character or location, or is attached (directly or through other cards) to one. */
    private static boolean onCharacterOrSite(SwccgGame game, PhysicalCard card) {
        for (int depth = 0; card != null && depth < 5; depth++) {
            if (Filters.character.accepts(game, card) || Filters.location.accepts(game, card))
                return true;
            card = card.getAttachedTo();
        }
        return false;
    }

    private void noteLocations(SwccgGame game, String player) {
        if (player == null)
            return;
        String key = player + "#" + game.getGameState().getPlayersLatestTurnNumber(player);
        int count = _locationsDeployed.merge(key, 1, Integer::sum);
        give(ShipsGroupAwards.locationsDeployed(player, count));
    }

    private void noteInterrupt(SwccgGame game, String player, String title) {
        if (player == null || title == null)
            return;
        String key = player + "#" + game.getGameState().getPlayersLatestTurnNumber(player) + "#" + title;
        int count = _interruptPlays.merge(key, 1, Integer::sum);
        give(PlaysGroupAwards.interruptRepeats(player, count));
    }

    private void onReact(SwccgGame game, String format, String player) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || player == null)
            return;
        int count = 1;
        BattleState battle = game.getGameState().getBattleState();
        if (battle != null && battle.getBattleLocation() != null) {
            String key = player + "#" + battle.getBattleLocation().getCardId();
            count = _reacts.merge(key, 1, Integer::sum);
        }
        give(PlaysGroupAwards.react(player, opponentOf(game, player), count));
    }

    private void onFrozen(String format, FrozenResult frozen) {
        if (frozen.getCaptive() == null)
            return;
        give(IconicAwards.frozen(format, frozen.getPerformingPlayerId(), frozen.getCaptive().getOwner()));
    }

    private void onJediTest(SwccgGame game, String format, JediTestCompletedResult jedi) {
        if (jedi.getJediTest() == null)
            return;
        String completer = jedi.getJediTest().getOwner();
        String title = jedi.getJediTest().getTitle();
        if (Title.It_Is_The_Future_You_See.equals(title))
            give(IconicAwards.jediTestFive(format, completer, opponentOf(game, completer)));
        else if (Title.You_Must_Confront_Vader.equals(title))
            give(IconicAwards.confrontVader(format, completer, opponentOf(game, completer)));
    }

    private void onReleased(SwccgGame game, String format, ReleaseCaptiveResult released) {
        PhysicalCard captive = released.getCaptiveReleased();
        if (captive == null)
            return;
        String owner = captive.getOwner();
        // First Chance to Escape: any of your captured characters (Bill, 21 Dec 2026). Off the Chain: any Leia
        // (every card with the Leia persona: Princess Leia Organa, Leia Organa, Boushh, ...).
        give(IconicAwards.captiveReleased(format, owner, opponentOf(game, owner), Filters.Leia.accepts(game, captive)));
    }

    private void onCrossed(SwccgGame game, String format, CrossedOverResult crossed) {
        PhysicalCard character = crossed.getCharacter();
        if (character == null || character.getTitle() == null)
            return;
        Side side = game.getSide(character.getOwner());
        if (side == Side.LIGHT && character.getTitle().contains("Vader"))
            give(IconicAwards.vaderCrossesToLight(format, character.getOwner(), opponentOf(game, character.getOwner())));
        // By title: once crossed, the card no longer passes Filters.Luke (his persona is marked crossed over).
        if (side == Side.DARK && character.getTitle().contains("Luke")) {
            // The card has already changed sides: its owner now is the Dark player. Any crossing counts for both
            // NOOOOOOOOOOOO! and It Is Your Destiny (Take Your Father's Place too, even though it ends the game;
            // Bill, 21 Dec 2026).
            String lukeOwner = opponentOf(game, character.getOwner());
            give(IconicAwards.lukeCrossedToDark(lukeOwner, character.getOwner()));
        }
    }

    /** The duel loser's persona as the duel rows name it: Vader, Obi-Wan, or the card's title. */
    private static String duelPersona(SwccgGame game, PhysicalCard character) {
        if (character == null)
            return null;
        if (Filters.Vader.accepts(game, character))
            return "Vader";
        if (Filters.ObiWan.accepts(game, character))
            return "Obi-Wan";
        return character.getTitle();
    }

    private void onSabacc(SwccgGame game, String format, String winner, String factId) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || winner == null)
            return;
        String[] parts = factId.split("\\|");
        boolean perfect = parts.length > 1 && "1".equals(parts[1]);
        boolean clone = parts.length > 2 && "1".equals(parts[2]);
        boolean lando = _sabaccLando.contains(winner);
        // Lando's adjustment belongs to this hand only.
        _sabaccLando.clear();
        if (lando)
            perfect = false;
        List<EarnedAchievement> awards = PlaysGroupAwards.sabacc(winner, opponentOf(game, winner), perfect, clone, lando);
        // At a sabacc table only the punter earns: the house's dealer is a bot seat (swccg-guild/work#1670)
        com.gempukku.swccgo.logic.sabacc.SabaccTable table = game.getSabaccTable();
        if (table != null && !table.isBetweenPlayers())
            awards.removeIf(award -> table.getDealerPlayerId().equals(award.playerId()));
        give(awards);
    }

    private void onRennek(SwccgGame game, String player, String factId) {
        String[] parts = factId.split("\\|");
        int power = 0;
        if (parts.length > 1) {
            try {
                power = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
                return;
            }
        }
        give(PlaysGroupAwards.rennek(player, "Rennek", power));
    }

    private void onSenseAlter(SwccgGame game, String format, String actor, String factId) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        String[] parts = factId.split(":");
        if (parts.length < 4)
            return;
        boolean same = "same".equals(parts[3]);
        give(PlaysGroupAwards.senseAlter(actor, same ? actor : opponentOf(game, actor), parts[1], parts[2], same));
    }

    private void onBombingRun(SwccgGame game, String format, BattleResultDeterminedResult determined) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || determined.getLocation() == null || determined.getWinner() == null)
            return;
        if (!Filters.hasAttached(Filters.Bombing_Run).accepts(game, determined.getLocation()))
            return;
        give(ShipsGroupAwards.bombingRun(determined.getWinner(), determined.getLoser()));
    }

    private void onDarkDealCanceled(SwccgGame game, String format, CancelCardOnTableResult canceled) {
        onAlterCanceled(game, format, canceled);
        if (canceled.getCard() == null || !Title.Dark_Deal.equals(canceled.getCard().getTitle()))
            return;
        give(IconicAwards.darkDeal(format, null, game.getLightPlayer(), canceled.getCard().getOwner(), false, true, bespinOccupiedByLight(game) >= 4));
    }

    /** Alter cancels an Effect already on table (canceling one being deployed is the sense-alter card fact). */
    private void onAlterCanceled(SwccgGame game, String format, CancelCardOnTableResult canceled) {
        PhysicalCard source = canceled.getSourceCard();
        PhysicalCard card = canceled.getCard();
        if (source == null || card == null || card.getBlueprint() == null || !AchievementTitles.hasTitle(source, Title.Alter)
                || card.getBlueprint().getCardCategory() != CardCategory.EFFECT)
            return;
        String actor = source.getOwner();
        boolean same = actor != null && actor.equals(card.getOwner());
        give(PlaysGroupAwards.senseAlter(actor, card.getOwner(), PlaysGroupAwards.ALTER, PlaysGroupAwards.EFFECT, same));
    }

    private static int bespinOccupiedByLight(SwccgGame game) {
        if (game.getGameState() == null || game.getModifiersQuerying() == null || game.getLightPlayer() == null)
            return 0;
        int count = 0;
        String light = game.getLightPlayer();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card != null && card.getZone() == Zone.LOCATIONS
                    && Filters.Bespin_location.accepts(game.getGameState(), game.getModifiersQuerying(), card)
                    && game.getModifiersQuerying().occupiesLocation(game.getGameState(), card, light, SpotOverride.INCLUDE_EXCLUDED_FROM_BATTLE))
                count++;
        }
        return count;
    }

    private void onAsteroid(SwccgGame game, String format, LostCardFromTableResult lost) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || lost.getCard() == null || game.getGameState() == null)
            return;
        if (lost.getCard() != game.getGameState().getStarshipDrawingAsteroidDestinyAgainst())
            return;
        String owner = lost.getCard().getOwner();
        String causer = lost.getPerformingPlayerId();
        if (causer == null || causer.equals(owner))
            causer = opponentOf(game, owner);
        if (owner != null && owner.equals(causer))
            causer = null;
        give(ShipsGroupAwards.asteroid(causer, owner));
    }

    private void noteCaptives(SwccgGame game, String holder) {
        if (!FormatLadder.allows(formatCode(game), FormatLadder.CLOUD_CITY) || holder == null || game.getGameState() == null)
            return;
        String victim = opponentOf(game, holder);
        int held = 0;
        int ofTheirs = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !card.isCaptive() || card.getAttachedTo() == null)
                continue;
            if (!holder.equals(card.getAttachedTo().getOwner()))
                continue;
            held++;
            if (victim != null && victim.equals(card.getOwner()))
                ofTheirs++;
        }
        give(PeopleMoreAwards.captives(holder, victim, held, ofTheirs));
    }

    /** Epic Duel is a duel, not an epic-event state. Attack Run and Commence Primary Ignition use that other state. */
    private static boolean isEpicDuel(SwccgGame game) {
        if (game.getGameState() == null)
            return false;
        DuelState duel = game.getGameState().getDuelState();
        return duel != null && duel.isEpicDuel();
    }

    private static List<AttritionAbilityAwards.ParticipatingCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        List<AttritionAbilityAwards.ParticipatingCard> rows = new ArrayList<>();
        if (cards == null)
            return rows;
        for (PhysicalCard card : cards) {
            if (card == null || card.getBlueprint() == null)
                continue;
            boolean unique = card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE;
            rows.add(new AttritionAbilityAwards.ParticipatingCard(card.getTitle(), unique));
        }
        return rows;
    }

    private void onBlownAway(SwccgGame game, String format, BlownAwayCalculateForceLossStepResult blown) {
        PhysicalCard card = blown.getBlownAwayCard();
        if (card == null)
            return;
        String sourceTitle = blown.getSourceCard() == null ? null : blown.getSourceCard().getTitle();
        boolean deathStar = Filters.Death_Star_system.accepts(game, card);
        boolean deathStarII = Filters.Death_Star_II_system.accepts(game, card);
        // DeathStarAwards is the only source for a Death Star system. IconicAwards.blownAwayIconic
        // also gives Great Shot, Kid and Our Moment of Triumph, so calling both reported them twice.
        if (!deathStar && !deathStarII)
            give(IconicAwards.blownAwayIconic(format, blown.getPerformingPlayerId(), card.getOwner(), card.getTitle(), sourceTitle));
        if (Filters.planet_system.accepts(game, card))
            give(IconicAwards.planetBlownAway(format, blown.getPerformingPlayerId(), opponentOf(game, blown.getPerformingPlayerId())));
        if (deathStar && !FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            deathStar = false;
        if (deathStarII && !FormatLadder.allows(format, FormatLadder.DEATH_STAR_II))
            deathStarII = false;
        if (!deathStar && !deathStarII)
            return;
        give(DeathStarAwards.from(blown.getPerformingPlayerId(), card.getOwner(), deathStar, deathStarII, sourceTitle));
    }

    private void onTrample(SwccgGame game, TrampleDestinySuccessfulResult trample) {
        PhysicalCard target = trample.getTarget();
        if (target != null && Filters.Jedi.accepts(game, target))
            give(ReachAwards.trample(trample.getPerformingPlayerId(), target.getOwner()));
    }

    /** Power and landspeed can change without a card moving, so each result looks again until the award is given. */
    private void noteReach(SwccgGame game) {
        if (game.getGameState() == null || game.getModifiersQuerying() == null)
            return;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || card.getOwner() == null || !Filters.character.accepts(game, card))
                continue;
            String owner = card.getOwner();
            boolean needPower = !_reachGiven.contains(owner + "#power");
            boolean needLand = !_reachGiven.contains(owner + "#land");
            if (!needPower && !needLand)
                continue;
            try {
                if (needPower && game.getModifiersQuerying().getPower(game.getGameState(), card) >= 20f) {
                    _reachGiven.add(owner + "#power");
                    give(ReachAwards.twentyPower(owner));
                }
                if (needLand && game.getModifiersQuerying().getLandspeed(game.getGameState(), card) >= 3f) {
                    _reachGiven.add(owner + "#land");
                    give(ReachAwards.landspeed(owner));
                }
            } catch (RuntimeException ex) {
                // A stat check must not stop the action that produced the result.
            }
        }
    }

    private void give(List<EarnedAchievement> awards) {
        for (EarnedAchievement award : awards)
            _earn.earn(award.playerId(), award.achievementId(), award.detail());
    }

    private static String opponentOf(SwccgGame game, String player) {
        if (player == null)
            return null;
        return game.getOpponent(player);
    }

    private static String formatCode(SwccgGame game) {
        if (game.getFormat() == null)
            return null;
        return game.getFormat().getBaseCode();
    }
}
