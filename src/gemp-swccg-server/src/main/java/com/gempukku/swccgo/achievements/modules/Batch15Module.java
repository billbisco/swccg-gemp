package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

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
 * Batch 15 (swccg-guild/work#1692): starship weapons; space battles, systems and the battles of the films.
 * Each row is earned at most once per player per game.
 */
public final class Batch15Module implements AchievementListener {
    public static final String FIRE_AT_WILL = "fire-at-will-commander";
    public static final String THAT_BLAST = "that-blast-came-from-the-death-star";
    public static final String THREE_FROM_ABOVE = "three-from-above";
    public static final String COMBINED_ATTACK = "combined-attack";
    public static final String INTRUDER = "intruder";
    public static final String TURBOLASER_BATTERIES = "turbolaser-batteries";
    public static final String STAY_SHARP = "stay-sharp";
    public static final String CROSSFIRE = "crossfire";
    public static final String DIRECT_HIT = "direct-hit";
    public static final String CLOSE_UP_FORMATION = "close-up-formation";
    public static final String DIRECT_CONTROL = "direct-control";
    public static final String INTO_THE_SUPERSTRUCTURE = "into-the-superstructure";
    public static final String LOST_IN_THE_SUPERSTRUCTURE = "lost-in-the-superstructure";
    public static final String TRADE_FEDERATION_BLOCKADE = "trade-federation-blockade";
    public static final String INTO_THE_ASTEROID_FIELD = "into-the-asteroid-field";
    public static final String HIDING_IN_THE_ASTEROIDS = "hiding-in-the-asteroids";
    public static final String RECOVERED_FROM_SPACE = "recovered-from-space";

    private static final String SUPERLASER_MARK_II = "Superlaser Mark II";
    private static final String INTRUDER_MISSILE = "Intruder Missile";
    private static final Set<String> TURBOLASERS = Set.of("Turbolaser Battery", "Heavy Turbolaser Battery");
    private static final String COMBINED_ATTACK_TITLE = "Combined Attack";
    private static final String STAY_SHARP_TITLE = "Stay Sharp!";
    private static final String CROSSFIRE_TITLE = "Crossfire";
    private static final String ASTEROID_SANCTUARY = "Asteroid Sanctuary";
    private static final String LOST_IN_SPACE = "Lost In Space";
    private static final Filter TRADE_FEDERATION = Filters.icon(Icon.TRADE_FEDERATION);
    private static final Filter CONTROLLED_BATTLEGROUND_SYSTEM = Filters.battleground_system;

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** player -> starships their starship weapons hit during the current battle. */
    private final Map<String, Set<PhysicalCard>> _hitThisBattle = new HashMap<>();
    /** opponent's starship hit by a Stay Sharp! firing -> the turn it was hit in. */
    private final Map<PhysicalCard, Integer> _staySharpHits = new IdentityHashMap<>();

    public Batch15Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof BattleEndedResult ended) {
            _hitThisBattle.clear();
            onBattleEnded(game, ended.getBattleState());
            checkControl(game);
        }
        else if (result instanceof BattleInitiatedResult)
            _hitThisBattle.clear();
        else if (result instanceof LostFromTableResult lost) {
            if (lost instanceof LostCardFromTableResult lostCard)
                onLost(game, lostCard);
            checkControl(game);
        }
        else if (result instanceof PlayCardResult played) {
            if (played.isDeployed())
                checkControl(game);
        }
        else if (result instanceof MovedResult)
            checkControl(game);
        else if (result instanceof LostForceResult lostForce)
            onLostForce(game, lostForce);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(captured);
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard by = hit.getHitByCard();
        if (target == null || by == null || !Filters.starship.accepts(game, target))
            return;
        boolean permanent = hit.getHitByPermanentWeapon() != null;
        if (!permanent && !Filters.weapon.accepts(game, by))
            return;
        String shooter = by.getOwner();
        String victim = target.getOwner();
        boolean opponents = shooter != null && victim != null && !shooter.equals(victim);
        if (opponents)
            give(victim, DIRECT_HIT);
        boolean capital = Filters.capital_starship.accepts(game, target);
        String title = by.getTitle();
        if (!permanent && capital) {
            if (SUPERLASER_MARK_II.equals(title) && shooter.equals(game.getDarkPlayer())) {
                give(shooter, FIRE_AT_WILL);
                if (opponents)
                    give(victim, THAT_BLAST);
            }
            if (INTRUDER_MISSILE.equals(title))
                give(shooter, INTRUDER);
            if (TURBOLASERS.contains(title))
                give(shooter, TURBOLASER_BATTERIES);
        }
        // Three From Above: a starship weapon card, or a starship's permanent weapon, hits starships during a battle.
        boolean starshipWeapon = permanent ? Filters.starship.accepts(game, by) : Filters.starship_weapon.accepts(game, by);
        if (starshipWeapon && opponents && game.getGameState().getBattleState() != null) {
            Set<PhysicalCard> hits = _hitThisBattle.computeIfAbsent(shooter, p -> Collections.newSetFromMap(new IdentityHashMap<>()));
            if (hits.add(target) && hits.size() >= 3)
                give(shooter, THREE_FROM_ABOVE);
        }
        if (!opponents || !shooter.equals(game.getLightPlayer()))
            return;
        PhysicalCard cause = hit.getCauseCard();
        if (cause == null || !shooter.equals(cause.getOwner()))
            return;
        if (COMBINED_ATTACK_TITLE.equals(cause.getTitle()))
            give(shooter, COMBINED_ATTACK);
        if (STAY_SHARP_TITLE.equals(cause.getTitle()))
            _staySharpHits.put(target, game.getGameState().getPlayersLatestTurnNumber(shooter));
    }

    /** Stay Sharp!: "'Hit' target is lost." The loss follows the hit in the same turn. */
    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        if (card == null)
            return;
        Integer turn = _staySharpHits.remove(card);
        if (turn != null && turn == game.getGameState().getPlayersLatestTurnNumber(game.getLightPlayer()))
            give(game.getLightPlayer(), STAY_SHARP);

        // Into The Superstructure: a Death Star II sector's "draw movement destiny ... starship is lost".
        PhysicalCard source = lost.getSourceCard();
        if (source != null && Filters.starship.accepts(game, card) && Filters.Death_Star_II_sector.accepts(game, source)) {
            String sectorOwner = source.getOwner();
            String victim = card.getOwner();
            if (sectorOwner != null && victim != null && !sectorOwner.equals(victim)) {
                give(sectorOwner, INTO_THE_SUPERSTRUCTURE);
                give(victim, LOST_IN_THE_SUPERSTRUCTURE);
            }
        }
    }

    /** Crossfire: "When you fire two weapons (except lightsabers) in a battle, your total power is +5." */
    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        GameState gameState = game.getGameState();
        BattleState battle = gameState.getBattleState();
        String player = fired.getPerformingPlayerId();
        if (battle == null || player == null || !player.equals(game.getDarkPlayer()) || _given.contains(player + "\0" + CROSSFIRE))
            return;
        PhysicalCard location = battle.getBattleLocation();
        if (location == null)
            return;
        for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, ModifierType.TOTAL_POWER_AT_LOCATION, location)) {
            PhysicalCard source = modifier.getSource(gameState);
            if (source != null && CROSSFIRE_TITLE.equals(source.getTitle()) && player.equals(source.getOwner())
                    && modifier.getTotalPowerModifier(player, gameState, game.getModifiersQuerying(), location) >= 5) {
                give(player, CROSSFIRE);
                return;
            }
        }
    }

    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String dark = game.getDarkPlayer();
        String light = game.getLightPlayer();
        String winner = state.isWinner(dark) ? dark : (state.isWinner(light) ? light : null);
        PhysicalCard location = state.getBattleLocation();
        if (winner == null || location == null)
            return;
        boolean atSystem = Filters.system.accepts(game, location);
        if (!atSystem && !Filters.sector.accepts(game, location))
            return;
        List<PhysicalCard> ships = starships(game, participating(state, winner));
        if (ships.size() >= 6)
            give(winner, CLOSE_UP_FORMATION);
        if (atSystem && winner.equals(dark) && !ships.isEmpty()) {
            boolean all = true;
            for (PhysicalCard ship : ships)
                all &= TRADE_FEDERATION.accepts(game, ship);
            if (all)
                give(winner, TRADE_FEDERATION_BLOCKADE);
        }
    }

    /** Direct Control: checked only when something deploys, moves, is lost or a battle ends. */
    private void checkControl(SwccgGame game) {
        for (String player : List.of(game.getDarkPlayer(), game.getLightPlayer())) {
            if (_given.contains(player + "\0" + DIRECT_CONTROL))
                continue;
            if (Filters.countTopLocationsOnTable(game, Filters.and(CONTROLLED_BATTLEGROUND_SYSTEM, Filters.controls(player))) >= 3)
                give(player, DIRECT_CONTROL);
        }
    }

    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || lost.isFromForceDrain() || !ASTEROID_SANCTUARY.equals(source.getTitle())
                || victim.equals(source.getOwner()) || lost.getAmountOfForceLost() < 2)
            return;
        give(source.getOwner(), INTO_THE_ASTEROID_FIELD);
        give(victim, HIDING_IN_THE_ASTEROIDS);
    }

    /** Lost In Space: "Pilot may be ... captured by any capital starship present here during any move phase". */
    private void onCaptured(CaptureCharacterResult captured) {
        PhysicalCard source = captured.getSourceCard();
        PhysicalCard captive = captured.getCapturedCard();
        String capturer = captured.getPerformingPlayerId();
        if (source == null || captive == null || capturer == null || !LOST_IN_SPACE.equals(source.getTitle())
                || capturer.equals(captive.getOwner()))
            return;
        give(capturer, RECOVERED_FROM_SPACE);
    }

    private static Collection<PhysicalCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    private static List<PhysicalCard> starships(SwccgGame game, Collection<PhysicalCard> cards) {
        List<PhysicalCard> ships = new ArrayList<>();
        if (cards == null)
            return ships;
        for (PhysicalCard card : cards) {
            if (card != null && Filters.starship.accepts(game, card))
                ships.add(card);
        }
        return ships;
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
