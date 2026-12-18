package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.cards.conditions.FiredWeaponsInBattleCondition;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WeaponFiringState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.CancelCardOnTableResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.DamagedPodracerResult;
import com.gempukku.swccgo.logic.timing.results.EndOfTurnResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PodraceFinishedResult;
import com.gempukku.swccgo.logic.timing.results.RaceDestinyStackedResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedDeviceOrWeaponBetweenCharactersResult;
import com.gempukku.swccgo.logic.timing.results.ReturnedCardToHandFromTableResult;
import com.gempukku.swccgo.logic.timing.results.TransferredDeviceOrWeaponResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 24 (swccg-guild/work#1701): weapons not yet covered, Podracing and Senate extras, equipment loadouts and
 * starship devices (sections 12, 15 and 16 of achievement-tests/proposals/strategy-and-card-types.md). Rows are in
 * catalog-b24.json. Every row is earned at most once per player per game.
 */
public final class Batch24Module implements AchievementListener {
    static final String YOTO = "yoto-yoto";
    static final String LOST_IN_THE_BLAST = "lost-in-the-blast";
    static final String SEEKER = "let-go-your-conscious-self";
    static final String ARTILLERY = "target-that-gun";
    static final String FIRE_EVERYTHING = "fire-everything";
    static final String SHARPSHOOTER = "sharpshooter";
    static final String LASER_PROJECTOR = "too-accurate-for-sand-people";
    static final String NO_DISINTEGRATIONS = "no-disintegrations";
    static final String FIRE_IN_THE_HOLE = "fire-in-the-hole";
    static final String BIG_GAME = "big-game-hunter";
    static final String DAMAGE_PODRACER = "you-wont-walk-away-from-this-one-slave-scum";
    static final String BAD_TRACK = "bad-track";
    static final String TUSKENS = "tuskens-on-the-dune-turn";
    static final String LIGHT_WINS_RACE = "youve-never-won-a-race";
    static final String DARK_LOSES_RACE = "you-swindled-me";
    static final String DARK_WINS_RACE = "mind-tricks-dont-work-on-me-only-money";
    static final String LIGHT_LOSES_RACE = "a-close-race";
    static final String NO_PODRACER = "who-needs-a-podracer";
    static final String SENATORS = "the-true-rulers-of-the-republic";
    static final String VOTE_NOW = "a-vote-of-no-confidence";
    static final String DEVICES = "hero-of-a-thousand-devices";
    static final String KIT = "all-troops-will-debark-for-ground-assault";
    static final String MANDALORIAN = "this-is-the-way";
    static final String STARSHIP_DEVICES = "ive-made-a-lot-of-special-modifications-myself";
    static final String MANEUVER = "a-few-maneuvers";
    static final String LATERAL_DAMAGE = "you-hear-me-baby-hold-together";

    private static final String THERMAL_DETONATOR = "Thermal Detonator";
    private static final String LATERAL_DAMAGE_TITLE = "Lateral Damage";
    private static final Set<String> BLAST_WEAPONS = Set.of("Concussion Grenade", "Bossk's Mortar Gun");
    private static final Set<String> HUNTING_RIFLES = Set.of("Luke's Hunting Rifle", "URoRRuR'R'R's Hunting Rifle");

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Players who stacked a race destiny on a Podracer of their own during the Podrace. */
    private final Set<String> _racedOnPodracer = new HashSet<>();
    /** Lateral Damage permanent card id -> the starship it targets, remembered when it deploys. */
    private final Map<Integer, PhysicalCard> _lateralDamageTargets = new HashMap<>();
    /** Players who played a maneuver Interrupt this turn: their starships are checked until the turn ends. */
    private final Set<String> _maneuverWatch = new HashSet<>();

    public Batch24Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (!_maneuverWatch.isEmpty())
            checkWatchedManeuver(game, result);
        if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(game, captured);
        else if (result instanceof ReturnedCardToHandFromTableResult returned)
            onReturnedToHand(game, returned);
        else if (result instanceof DamagedPodracerResult damaged)
            onPodracerDamaged(damaged);
        else if (result instanceof RaceDestinyStackedResult stacked)
            onRaceDestinyStacked(game, stacked);
        else if (result instanceof PodraceFinishedResult)
            onPodraceFinished(game);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof TransferredDeviceOrWeaponResult transferred)
            onCarried(game, transferred.getTransferredTo());
        else if (result instanceof RelocatedDeviceOrWeaponBetweenCharactersResult relocated)
            onCarried(game, relocated.getTransferredTo());
        else if (result instanceof RelocatedBetweenLocationsResult relocated)
            onMoved(game, relocated.getMovedCards());
        else if (result instanceof CancelCardOnTableResult canceled)
            onCanceled(canceled);
        else if (result instanceof BattleInitiatedResult)
            checkAllManeuver(game, null);
        else if (result instanceof EndOfTurnResult)
            _maneuverWatch.clear();
        if (result instanceof MovedResult moved && moved.isMoveComplete())
            onMoved(game, moved.getMovedCards());
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null)
            return;
        if ("race-destiny-removed".equals(factId)) {
            // Only a race destiny of the other player's counts.
            if (card != null && card.getOwner() != null && !playerId.equals(card.getOwner()))
                give(playerId, TUSKENS, card.getTitle());
        }
        else if (factId.startsWith("vote-now-drew|")) {
            if (parse(factId.substring(factId.indexOf('|') + 1)) >= 4)
                give(playerId, VOTE_NOW, factId.substring(factId.indexOf('|') + 1));
        }
        else if ("lateral-damage-canceled".equals(factId)) {
            // Lateral Damage (a Dark Side card) canceled as it is played, by a Light Side card (Major Haash'n, Han's Toolkit...).
            if (card != null && playerId.equals(card.getOwner()) && playerId.equals(game.getLightPlayer()))
                give(playerId, LATERAL_DAMAGE, card.getTitle());
        }
        else if ("interrupt-played".equals(factId) && card != null && card.getTitle() != null && card.getTitle().contains("Maneuvers")) {
            // A Few Maneuvers / Dark Maneuvers (and their combos) add maneuver for the rest of the turn once they resolve.
            _maneuverWatch.add(playerId);
        }
    }

    // ---- Section 12: weapons -------------------------------------------------------------------------------------

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        PhysicalCard source = lost.getSourceCard();
        if (card == null || card.getOwner() == null)
            return;
        // The Utinni rule's action (no source card, or Lateral Damage itself) makes it lost when its target is no longer valid.
        if (LATERAL_DAMAGE_TITLE.equals(card.getTitle()) && (source == null || source == card))
            onLateralDamageLostByRule(game, card);
        PhysicalCard weapon = weaponOf(game, source);
        if (weapon == null || weapon.getOwner() == null || weapon.getOwner().equals(card.getOwner()))
            return;
        String owner = weapon.getOwner();
        String title = weapon.getTitle();
        if (THERMAL_DETONATOR.equals(title)) {
            give(owner, YOTO, card.getTitle());
            give(card.getOwner(), LOST_IN_THE_BLAST, card.getTitle());
        }
        else if (BLAST_WEAPONS.contains(title))
            give(owner, FIRE_IN_THE_HOLE, card.getTitle());
        else if (Filters.seeker.accepts(game, weapon) && Filters.character.accepts(game, card))
            give(owner, SEEKER, card.getTitle());
    }

    /** The weapon behind a loss: the action's source if it is a weapon, else the weapon being fired right now. */
    private static PhysicalCard weaponOf(SwccgGame game, PhysicalCard source) {
        if (source != null && Filters.weapon.accepts(game, source))
            return source;
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        return firing == null ? null : firing.getCardFiring();
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard weapon = hit.getHitByCard();
        if (target == null || weapon == null)
            return;
        boolean permanent = hit.getHitByPermanentWeapon() != null;
        if (!permanent && !Filters.weapon.accepts(game, weapon))
            return;
        String owner = weapon.getOwner();
        if (owner == null)
            return;
        String title = weapon.getTitle();
        if (!permanent && Filters.artillery_weapon.accepts(game, weapon))
            give(owner, ARTILLERY, title);
        if (!permanent && "Laser Projector".equals(title) && Filters.character.accepts(game, target) && !owner.equals(target.getOwner()))
            give(owner, LASER_PROJECTOR, target.getTitle());
        if (!permanent && HUNTING_RIFLES.contains(title) && (Filters.character.accepts(game, target) || Filters.creature.accepts(game, target)))
            give(owner, BIG_GAME, target.getTitle());
        // Sharpshooter: the weapon (or the card firing it) is at a site and the target at an adjacent site. Electro-Rangefinder
        // fires 2 sites away; that also counts (proposal).
        PhysicalCard from = hit.getCardFiringWeapon() != null ? hit.getCardFiringWeapon() : weapon;
        GameState gameState = game.getGameState();
        PhysicalCard weaponSite = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, from);
        PhysicalCard targetSite = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, target);
        if (weaponSite != null && targetSite != null && Filters.site.accepts(game, weaponSite) && Filters.site.accepts(game, targetSite)) {
            Integer distance = game.getModifiersQuerying().getDistanceBetweenSites(gameState, weaponSite, targetSite);
            if (distance != null && (distance == 1 || distance == 2))
                give(owner, SHARPSHOOTER, target.getTitle());
        }
    }

    /** Aim High (Endor, Reflections Gold Effect): total power +5 once you have fired two weapons (not lightsabers) this battle. */
    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        String player = fired.getPerformingPlayerId();
        GameState gameState = game.getGameState();
        if (player == null || !gameState.isDuringBattle())
            return;
        if (!new FiredWeaponsInBattleCondition(player, 2, Filters.except(Filters.lightsaber)).isFulfilled(gameState, game.getModifiersQuerying()))
            return;
        // The Effect versions only (the Defensive Shield versions have no power text); active, so not canceled or suspended.
        if (!Filters.filterActive(game, null, Filters.and(Filters.title("Aim High"), Filters.Effect, Filters.owner(player))).isEmpty())
            give(player, FIRE_EVERYTHING, null);
    }

    private void onCaptured(SwccgGame game, CaptureCharacterResult captured) {
        PhysicalCard character = captured.getCapturedCard();
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        PhysicalCard weapon = firing == null ? null : firing.getCardFiring();
        if (character == null || weapon == null || weapon.getOwner() == null || weapon.getOwner().equals(character.getOwner()))
            return;
        give(weapon.getOwner(), NO_DISINTEGRATIONS, character.getTitle());
    }

    private void onReturnedToHand(SwccgGame game, ReturnedCardToHandFromTableResult returned) {
        PhysicalCard character = returned.getCard();
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        PhysicalCard weapon = firing == null ? null : firing.getCardFiring();
        if (character == null || weapon == null || weapon.getOwner() == null || weapon.getOwner().equals(character.getOwner())
                || !Filters.character.accepts(game, character))
            return;
        give(weapon.getOwner(), NO_DISINTEGRATIONS, character.getTitle());
    }

    // ---- Section 15: Podracing and Senate ------------------------------------------------------------------------

    private void onPodracerDamaged(DamagedPodracerResult damaged) {
        PhysicalCard podracer = damaged.getPodracer();
        String player = damaged.getPerformingPlayerId();
        if (podracer == null || player == null || podracer.getOwner() == null || player.equals(podracer.getOwner()))
            return;
        give(player, DAMAGE_PODRACER, podracer.getTitle());
        give(podracer.getOwner(), BAD_TRACK, podracer.getTitle());
    }

    private void onRaceDestinyStacked(SwccgGame game, RaceDestinyStackedResult stacked) {
        PhysicalCard card = stacked.getCard();
        PhysicalCard on = stacked.getStackedOn();
        if (card == null || on == null || on.getOwner() == null || !Filters.Podracer.accepts(game, on))
            return;
        _racedOnPodracer.add(on.getOwner());
        // Ben Quadinaros' Podracer swaps the topmost race destinies: the opponent's race destiny lands on your Podracer.
        String player = stacked.getPerformingPlayerId();
        if (player != null && player.equals(on.getOwner()) && card.getOwner() != null && !player.equals(card.getOwner()))
            give(player, TUSKENS, card.getTitle());
    }

    private void onPodraceFinished(SwccgGame game) {
        GameState gameState = game.getGameState();
        String winner = gameState.getPodraceWinner();
        String loser = gameState.getPodraceLoser();
        if (winner == null)
            return;
        boolean lightWon = winner.equals(game.getLightPlayer());
        give(winner, lightWon ? LIGHT_WINS_RACE : DARK_WINS_RACE, null);
        if (loser != null)
            give(loser, lightWon ? DARK_LOSES_RACE : LIGHT_LOSES_RACE, null);
        if (!_racedOnPodracer.contains(winner))
            give(winner, NO_PODRACER, null);
    }

    /** A senator deployed or moved: count that player's senators at Galactic Senate. */
    private void checkSenators(SwccgGame game, String player) {
        int count = 0;
        GameState gameState = game.getGameState();
        for (PhysicalCard card : gameState.getCardsInPlay()) {
            if (player.equals(card.getOwner()) && Filters.senator.accepts(game, card)) {
                PhysicalCard at = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, card);
                if (at != null && Filters.Galactic_Senate.accepts(game, at))
                    count++;
            }
        }
        if (count >= 5)
            give(player, SENATORS, String.valueOf(count));
    }

    private void onMoved(SwccgGame game, Collection<PhysicalCard> moved) {
        if (moved == null)
            return;
        for (PhysicalCard card : moved) {
            if (card != null && card.getOwner() != null && Filters.senator.accepts(game, card)) {
                checkSenators(game, card.getOwner());
                return;
            }
        }
    }

    // ---- Deploys: senators, loadouts, starship devices, maneuver, Lateral Damage -----------------------------------

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null)
            return;
        if (Filters.senator.accepts(game, card))
            checkSenators(game, card.getOwner());
        if (LATERAL_DAMAGE_TITLE.equals(card.getTitle())) {
            PhysicalCard target = card.getTargetedCard(game.getGameState(), TargetId.UTINNI_EFFECT_TARGET_1);
            if (target != null)
                _lateralDamageTargets.put(card.getPermanentCardId(), target);
        }
        PhysicalCard attachedTo = played.getAttachedTo();
        if (attachedTo != null && (Filters.weapon.accepts(game, card) || Filters.device.accepts(game, card)))
            onCarried(game, attachedTo);
        PhysicalCard starship = starshipOf(game, card);
        if (starship != null)
            checkManeuver(game, starship);
    }

    /** A weapon or device was just put on {@code holder}: check the loadout rows (character) or the device row (starship). */
    private void onCarried(SwccgGame game, PhysicalCard holder) {
        if (holder == null || holder.getOwner() == null)
            return;
        String owner = holder.getOwner();
        boolean character = Filters.character.accepts(game, holder);
        boolean starship = Filters.starship.accepts(game, holder);
        if (!character && !starship)
            return;
        int weaponsAndDevices = 0;
        int devices = 0;
        boolean backpack = false;
        boolean belt = false;
        boolean armor = false;
        boolean jetPack = false;
        for (PhysicalCard attached : game.getGameState().getAttachedCards(holder)) {
            if (!owner.equals(attached.getOwner()))
                continue;
            boolean isDevice = Filters.device.accepts(game, attached);
            if (!isDevice && !Filters.weapon.accepts(game, attached))
                continue;
            weaponsAndDevices++;
            if (isDevice)
                devices++;
            String title = attached.getTitle() == null ? "" : attached.getTitle();
            backpack |= isDevice && title.contains("Backpack");
            belt |= isDevice && title.contains("Utility Belt");
            armor |= "Mandalorian Armor".equals(title);
            jetPack |= "Jet Pack".equals(title);
        }
        if (character) {
            if (weaponsAndDevices >= 4)
                give(owner, DEVICES, holder.getTitle());
            if (backpack && belt)
                give(owner, KIT, holder.getTitle());
            if (armor && jetPack)
                give(owner, MANDALORIAN, holder.getTitle());
        }
        else if (devices >= 3)
            give(owner, STARSHIP_DEVICES, holder.getTitle());
    }

    /** The starship a just-deployed card is, or is on (a pilot aboard, a device, Special Modifications, a pilot's flight suit). */
    private static PhysicalCard starshipOf(SwccgGame game, PhysicalCard card) {
        PhysicalCard at = card;
        for (int depth = 0; at != null && depth < 4; depth++) {
            if (Filters.starship.accepts(game, at))
                return at;
            at = at.getAttachedTo();
        }
        return null;
    }

    private void checkManeuver(SwccgGame game, PhysicalCard starship) {
        if (starship.getOwner() == null || !starship.getZone().isInPlay())
            return;
        float maneuver = game.getModifiersQuerying().getManeuver(game.getGameState(), starship);
        if (maneuver >= 8)
            give(starship.getOwner(), MANEUVER, String.valueOf((int) maneuver));
    }

    private void checkAllManeuver(SwccgGame game, String player) {
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (Filters.starship.accepts(game, card) && (player == null || player.equals(card.getOwner())))
                checkManeuver(game, card);
        }
    }

    /** While a maneuver Interrupt played this turn may have raised maneuver, check that player's starships after each result. */
    private void checkWatchedManeuver(SwccgGame game, EffectResult result) {
        for (String player : Set.copyOf(_maneuverWatch)) {
            if (_given.contains(player + "\0" + MANEUVER))
                _maneuverWatch.remove(player);
            else
                checkAllManeuver(game, player);
        }
    }

    /** A card (not Lateral Damage's own destiny draw) cancels an opponent's Lateral Damage. */
    private void onCanceled(CancelCardOnTableResult canceled) {
        PhysicalCard card = canceled.getCard();
        PhysicalCard source = canceled.getSourceCard();
        String player = canceled.getPerformingPlayerId();
        if (card == null || source == null || player == null || source == card || !LATERAL_DAMAGE_TITLE.equals(card.getTitle()))
            return;
        if (player.equals(source.getOwner()) && !player.equals(card.getOwner()))
            give(player, LATERAL_DAMAGE, source.getTitle());
    }

    /** The Utinni rule makes Lateral Damage lost; it counts when its starship is still on table and immune to it. */
    private void onLateralDamageLostByRule(SwccgGame game, PhysicalCard lateralDamage) {
        PhysicalCard target = _lateralDamageTargets.remove(lateralDamage.getPermanentCardId());
        if (target == null)
            target = lateralDamage.getTargetedCard(game.getGameState(), TargetId.UTINNI_EFFECT_TARGET_1);
        if (target == null || target.getOwner() == null || target.getOwner().equals(lateralDamage.getOwner()) || !target.getZone().isInPlay())
            return;
        if (game.getModifiersQuerying().isImmuneToCardTitle(game.getGameState(), target, LATERAL_DAMAGE_TITLE))
            give(target.getOwner(), LATERAL_DAMAGE, target.getTitle());
    }

    private static int parse(String number) {
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
