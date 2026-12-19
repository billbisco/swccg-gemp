package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WeaponFiringState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.VehicleCrashedResult;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Batch 33 (swccg-guild/work#1722): weapons with a moment of their own (pass 3, weapons, devices and pilots,
 * section 4). Each row is earned at most once per player per game.
 */
public final class Batch33Module implements AchievementListener {
    public static final String DISINTEGRATED = "disintegrated";
    public static final String SABER_THROW = "saber-throw";
    public static final String BOUNTY_HUNTERS = "bounty-hunters-we-dont-need-their-scum";
    public static final String COVERING_FIRE = "covering-fire";
    public static final String EWOK_ARCHERS = "ewok-archers";
    public static final String GROUND_BUZZER = "ground-buzzer";
    public static final String GOT_HIM = "got-him-i-got-him";
    public static final String LATERAL_THRUSTERS = "lateral-thrusters";
    public static final String COVER_ME = "cover-me";
    public static final String BLOW_THE_BUNKER = "blow-the-bunker";
    public static final String CAUGHT_IN_THE_BLAST = "caught-in-the-blast";
    public static final String PRECISE_ATTACK = "precise-attack";
    public static final String GO_FOR_THE_LEGS = "go-for-the-legs";

    /** Facts reported by card hooks (Darth Vader's Lightsaber; Power Pivot / Relentless Pursuit). */
    public static final String FACT_SABER_THROW = "saber-throw";
    public static final String FACT_POWER_TO_ZERO = "starship-power-reset-to-zero";

    private static final String DISRUPTOR_PISTOL = "Disruptor Pistol";
    private static final String PULSE_CANNON = "IG-88's Pulse Cannon";
    private static final String EWOK_BOW = "Ewok Bow";
    private static final String SURFACE_DEFENSE_CANNON = "Surface Defense Cannon";
    private static final String BOOSTED_TIE_CANNON = "Boosted TIE Cannon";
    private static final String EXPLOSIVE_CHARGE = "Explosive Charge";
    private static final String PRECISE_ATTACK_TITLE = "Precise Attack";
    private static final Set<String> X_EQUALS_3_CANNONS = Set.of("X-wing Laser Cannon", "SFS L-s9.3 Laser Cannons");
    private static final Set<String> PIVOT_INTERRUPTS = Set.of("Power Pivot", "Relentless Pursuit");

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** Weapon (or card with a permanent weapon) -> times it fired during the current battle. */
    private final Map<PhysicalCard, Integer> _firedThisBattle = new IdentityHashMap<>();
    /** The weapon firing the Pulse Cannon hits were counted in, and the characters it hit. */
    private WeaponFiringState _pulseFiring;
    private final Set<PhysicalCard> _pulseHits = Collections.newSetFromMap(new IdentityHashMap<>());

    public Batch33Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof VehicleCrashedResult crashed)
            onCrashed(game, crashed);
        else if (result instanceof BattleInitiatedResult || result instanceof BattleEndedResult)
            _firedThisBattle.clear();
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (FACT_SABER_THROW.equals(factId))
            give(playerId, SABER_THROW);
        else if (FACT_POWER_TO_ZERO.equals(factId) && card != null && opponents(playerId, card.getOwner()))
            give(playerId, LATERAL_THRUSTERS);
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard by = hit.getHitByCard();
        if (target == null)
            return;
        PhysicalCard cause = hit.getCauseCard();
        if (cause != null && PRECISE_ATTACK_TITLE.equals(cause.getTitle()) && opponents(cause.getOwner(), target.getOwner())
                && (Filters.character.accepts(game, target) || Filters.vehicle.accepts(game, target)))
            give(cause.getOwner(), PRECISE_ATTACK);
        if (by == null)
            return;
        boolean permanent = hit.getHitByPermanentWeapon() != null;
        if (!permanent && !Filters.weapon.accepts(game, by))
            return;
        String shooter = by.getOwner();
        if (Filters.vehicle.accepts(game, target) && opponents(shooter, target.getOwner()))
            give(shooter, GO_FOR_THE_LEGS);
        if (permanent)
            return;
        String title = by.getTitle();
        if (EWOK_BOW.equals(title))
            give(shooter, EWOK_ARCHERS);
        else if (SURFACE_DEFENSE_CANNON.equals(title) && Filters.character.accepts(game, target))
            give(shooter, GROUND_BUZZER);
        else if (BOOSTED_TIE_CANNON.equals(title) && Filters.starfighter.accepts(game, target))
            give(shooter, COVER_ME);
        else if (PULSE_CANNON.equals(title) && Filters.character.accepts(game, target))
            onPulseCannonHit(game, shooter, target);
    }

    /** IG-88's Pulse Cannon: the characters one firing (one weapon firing state) hits. */
    private void onPulseCannonHit(SwccgGame game, String shooter, PhysicalCard target) {
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        if (firing == null)
            return;
        if (firing != _pulseFiring) {
            _pulseFiring = firing;
            _pulseHits.clear();
        }
        if (_pulseHits.add(target) && _pulseHits.size() >= 2)
            give(shooter, BOUNTY_HUNTERS);
    }

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        if (game.getGameState().getBattleState() == null)
            return;
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null && fired.getPermanentWeaponFired() != null)
            weapon = fired.getCardFiringWeapon();
        if (weapon == null || weapon.getOwner() == null)
            return;
        if (_firedThisBattle.merge(weapon, 1, Integer::sum) >= 3)
            give(weapon.getOwner(), COVERING_FIRE);
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        PhysicalCard source = lost.getSourceCard();
        if (card == null || card.getOwner() == null)
            return;
        // Power Pivot / Relentless Pursuit: "Place one opponent's starship just 'hit' in Lost Pile."
        if (source != null && PIVOT_INTERRUPTS.contains(source.getTitle()) && opponents(source.getOwner(), card.getOwner())
                && Filters.starship.accepts(game, card)) {
            give(source.getOwner(), GOT_HIM);
            return;
        }
        // Explosive Charge: "All cards (except Effects) here are lost if destiny > 4."
        if (source != null && EXPLOSIVE_CHARGE.equals(source.getTitle()) && opponents(source.getOwner(), card.getOwner())) {
            give(source.getOwner(), BLOW_THE_BUNKER);
            give(card.getOwner(), CAUGHT_IN_THE_BLAST);
            return;
        }
        PhysicalCard weapon = weaponOf(game, source);
        if (weapon == null || !opponents(weapon.getOwner(), card.getOwner()))
            return;
        String title = weapon.getTitle();
        if (DISRUPTOR_PISTOL.equals(title) && Filters.character.accepts(game, card))
            give(weapon.getOwner(), DISINTEGRATED);
        else if (X_EQUALS_3_CANNONS.contains(title) && Filters.starfighter.accepts(game, card))
            give(weapon.getOwner(), GOT_HIM);
    }

    private void onCrashed(SwccgGame game, VehicleCrashedResult crashed) {
        PhysicalCard vehicle = crashed.getVehicleCrashed();
        PhysicalCard weapon = weaponOf(game, crashed.getCrashedByCard());
        if (vehicle != null && weapon != null && opponents(weapon.getOwner(), vehicle.getOwner()))
            give(weapon.getOwner(), GO_FOR_THE_LEGS);
    }

    /** The weapon card behind a result: the card itself when it is a weapon, else the weapon firing now. */
    private static PhysicalCard weaponOf(SwccgGame game, PhysicalCard card) {
        if (card != null && Filters.weapon.accepts(game, card))
            return card;
        WeaponFiringState firing = game.getGameState() == null ? null : game.getGameState().getWeaponFiringState();
        PhysicalCard firingCard = firing == null ? null : firing.getCardFiring();
        return firingCard != null && Filters.weapon.accepts(game, firingCard) ? firingCard : null;
    }

    private static boolean opponents(String a, String b) {
        return a != null && b != null && !a.equals(b);
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
